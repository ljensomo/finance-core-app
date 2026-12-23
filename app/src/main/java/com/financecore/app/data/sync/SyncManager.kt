package com.financecore.app.data.sync

import androidx.room.withTransaction
import com.financecore.app.data.local.FinanceDatabase
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.SubCategoryEntity
import com.financecore.app.data.local.entity.SyncOutboxEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.data.local.entity.WishlistCategoryEntity
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.local.entity.WishlistGroupEntity
import com.financecore.app.data.local.entity.WishlistSavingEntity
import com.financecore.app.data.remote.SyncApiClient
import com.financecore.app.data.remote.dto.BudgetItemWireDto
import com.financecore.app.data.remote.dto.BudgetWireDto
import com.financecore.app.data.remote.dto.CategoryWireDto
import com.financecore.app.data.remote.dto.PullResponseDto
import com.financecore.app.data.remote.dto.PushAppliedDto
import com.financecore.app.data.remote.dto.PushChangeDto
import com.financecore.app.data.remote.dto.PushConflictDto
import com.financecore.app.data.remote.dto.PushRequestDto
import com.financecore.app.data.remote.dto.SubCategoryWireDto
import com.financecore.app.data.remote.dto.TransactionWireDto
import com.financecore.app.data.remote.dto.WishlistGroupWireDto
import com.financecore.app.data.remote.dto.WishlistSavingWireDto
import com.financecore.app.data.remote.dto.WishlistWireDto
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.put
import java.util.UUID

sealed interface SyncResult {
    data class Success(
        val pushedCount: Int,
        val pulledCount: Int,
        val conflictCount: Int,
        val errorCount: Int,
        val serverTime: String,
    ) : SyncResult

    data class Failure(val message: String) : SyncResult
}

/**
 * Manual-trigger LAN sync coordinator:
 * 1. Pushes pending sync_outbox entries with an idempotency key.
 * 2. Pulls remote changes since last server_time.
 * 3. Wraps all remote SQLite writes in SyncGuard.withRemoteApply so sync_outbox never loops.
 */
class SyncManager(
    private val database: FinanceDatabase,
    private val syncGuard: SyncGuard,
    private val preferences: SyncPreferences,
    private val apiClient: SyncApiClient,
) {
    private val outboxDao = database.syncOutboxDao()
    private val remoteDao = database.remoteApplyDao()

    suspend fun syncNow(): SyncResult = syncGuard.withSyncLock {
        val prefs = preferences.currentState()
        val token = prefs.authToken
        if (token.isNullOrBlank()) {
            return@withSyncLock SyncResult.Failure("Not signed in to LAN server. Pair this device in Sync settings first.")
        }

        val baseUrl = prefs.serverBaseUrl
        val deviceId = prefs.deviceId.ifBlank { preferences.getOrCreateDeviceId() }

        var pushedApplied = 0
        var conflictCount = 0
        var pushErrorCount = 0
        var pulledCount = 0
        var latestServerTime = prefs.lastPulledAt ?: SyncConstants.nowIsoUtc()

        try {
            // 1. PUSH PHASE
            val pending = outboxDao.getAllPending()
            if (pending.isNotEmpty()) {
                val orderMap = SyncConstants.ENTITY_ORDER.withIndex().associate { it.value to it.index }
                val sorted = pending.sortedWith(
                    compareBy<SyncOutboxEntity> { orderMap[it.entityType] ?: Int.MAX_VALUE }
                        .thenBy { it.id }
                )

                val existingKeys = sorted.mapNotNull { it.idempotencyKey }.distinct()
                val idempotencyKey = if (existingKeys.size == 1 && sorted.all { it.idempotencyKey == existingKeys.first() }) {
                    existingKeys.first()
                } else {
                    val freshKey = UUID.randomUUID().toString()
                    outboxDao.assignIdempotencyKey(sorted.map { it.id }, freshKey)
                    freshKey
                }

                val pushChanges = sorted.mapNotNull { entry -> buildPushChange(entry) }
                if (pushChanges.isNotEmpty()) {
                    val pushResponse = apiClient.push(
                        baseUrl = baseUrl,
                        token = token,
                        body = PushRequestDto(
                            deviceId = deviceId,
                            idempotencyKey = idempotencyKey,
                            changes = pushChanges,
                        )
                    )
                    latestServerTime = pushResponse.serverTime

                    val entryByKey = sorted.associateBy { "${it.entityType}:${it.entityUuid}" }
                    val ackedIds = mutableListOf<Long>()

                    syncGuard.withRemoteApply {
                        database.withTransaction {
                            for (applied in pushResponse.applied) {
                                applyServerAck(applied)
                                entryByKey["${applied.entity}:${applied.uuid}"]?.let { ackedIds.add(it.id) }
                                pushedApplied++
                            }

                            for (conflict in pushResponse.conflicts) {
                                applyServerConflict(conflict)
                                entryByKey["${conflict.entity}:${conflict.uuid}"]?.let { ackedIds.add(it.id) }
                                conflictCount++
                            }

                            if (ackedIds.isNotEmpty()) {
                                outboxDao.deleteByIds(ackedIds)
                            }
                        }
                    }

                    if (pushResponse.errors.isNotEmpty()) {
                        pushErrorCount = pushResponse.errors.size
                        for (err in pushResponse.errors) {
                            entryByKey["${err.entity}:${err.uuid}"]?.let { entry ->
                                outboxDao.recordFailure(listOf(entry.id), err.message)
                            }
                        }
                    }
                }
            }

            // 2. PULL PHASE
            val blockedUuids = outboxDao.getAllPending().map { "${it.entityType}:${it.entityUuid}" }.toSet()
            var cursor: String? = null
            var finalPullServerTime: String? = null

            do {
                val pullResponse = apiClient.pull(
                    baseUrl = baseUrl,
                    token = token,
                    since = prefs.lastPulledAt,
                    cursor = cursor,
                )
                pulledCount += applyPullPage(pullResponse, blockedUuids)
                cursor = pullResponse.nextCursor
                if (!pullResponse.hasMore) {
                    finalPullServerTime = pullResponse.serverTime
                    latestServerTime = pullResponse.serverTime
                }
            } while (pullResponse.hasMore && !cursor.isNullOrBlank())

            val summary = "Pushed $pushedApplied, Pulled $pulledCount" +
                (if (conflictCount > 0) ", $conflictCount server-wins conflict(s)" else "") +
                (if (pushErrorCount > 0) ", $pushErrorCount validation error(s)" else "")

            preferences.updateSyncCheckpoint(finalPullServerTime, summary)

            return@withSyncLock SyncResult.Success(
                pushedCount = pushedApplied,
                pulledCount = pulledCount,
                conflictCount = conflictCount,
                errorCount = pushErrorCount,
                serverTime = latestServerTime,
            )
        } catch (ex: Exception) {
            return@withSyncLock SyncResult.Failure(ex.message ?: "LAN sync failed.")
        }
    }

    private suspend fun buildPushChange(entry: SyncOutboxEntity): PushChangeDto? {
        if (entry.operation == SyncConstants.OP_DELETE) {
            return PushChangeDto(
                entity = entry.entityType,
                op = SyncConstants.OP_DELETE,
                uuid = entry.entityUuid,
                baseVersion = entry.baseVersion,
                clientUpdatedAt = entry.createdAt,
                payload = null,
            )
        }

        val payload: JsonObject? = when (entry.entityType) {
            SyncConstants.ENTITY_CATEGORIES -> database.categoryDao().getByUuid(entry.entityUuid)?.let { c ->
                buildJsonObject {
                    put("type", c.type)
                    put("name", c.name)
                    put("color", c.color)
                    put("icon", c.icon)
                    put("description", c.description)
                }
            }
            SyncConstants.ENTITY_SUB_CATEGORIES -> database.categoryDao().getSubCategoryByUuid(entry.entityUuid)?.let { sc ->
                buildJsonObject {
                    put("category_uuid", sc.categoryUuid)
                    put("name", sc.name)
                    put("description", sc.description)
                }
            }
            SyncConstants.ENTITY_BUDGETS -> database.budgetDao().getByUuid(entry.entityUuid)?.let { b ->
                buildJsonObject {
                    put("budget_name", b.budgetName)
                    put("start_date", b.startDate)
                    put("end_date", b.endDate)
                    put("status", b.status)
                }
            }
            SyncConstants.ENTITY_BUDGET_ITEMS -> database.budgetDao().getItemByUuid(entry.entityUuid)?.let { bi ->
                buildJsonObject {
                    put("budget_uuid", bi.budgetUuid)
                    put("category_uuid", bi.categoryUuid)
                    put("sub_category_uuid", bi.subCategoryUuid)
                    put("item_name", bi.itemName)
                    put("amount", SyncConstants.formatMoney(bi.amount))
                    put("description", bi.description)
                    put("tag", bi.tag)
                }
            }
            SyncConstants.ENTITY_WISHLIST_GROUPS -> database.wishlistDao().getGroupByUuid(entry.entityUuid)?.let { wg ->
                buildJsonObject {
                    put("name", wg.name)
                    put("type", wg.type)
                    put("target_date", wg.targetDate)
                    put("notes", wg.notes)
                    put("is_active", wg.isActive)
                    put("budget_uuid", wg.budgetUuid)
                    put("category_uuid", wg.categoryUuid)
                    put("budget_item_uuid", wg.budgetItemUuid)
                }
            }
            SyncConstants.ENTITY_TRANSACTIONS -> database.transactionDao().getByUuid(entry.entityUuid)?.let { tx ->
                buildJsonObject {
                    put("type", tx.type)
                    put("amount", SyncConstants.formatMoney(tx.amount))
                    put("date", tx.date)
                    put("description", tx.description)
                    put("category_uuid", tx.categoryUuid)
                    put("budget_uuid", tx.budgetUuid)
                    put("budget_item_uuid", tx.budgetItemUuid)
                }
            }
            SyncConstants.ENTITY_WISHLISTS -> database.wishlistDao().getWishlistByUuid(entry.entityUuid)?.let { w ->
                buildJsonObject {
                    put("type", w.type)
                    put("item", w.item)
                    put("category", w.category)
                    put("wishlist_category_id", w.wishlistCategoryId ?: w.category)
                    put("priority", w.priority)
                    put("status", w.status)
                    put("estimated_cost", SyncConstants.formatMoney(w.estimatedCost))
                    put("saved_amount", SyncConstants.formatMoney(w.savedAmount))
                    put("actual_cost", w.actualCost?.let { SyncConstants.formatMoney(it) })
                    put("target_date", w.targetDate)
                    put("end_date", w.endDate)
                    put("completed_at", w.completedAt)
                    put("notes", w.notes)
                    put("wishlist_group_uuid", w.wishlistGroupUuid)
                    put("expense_uuid", w.expenseUuid)
                }
            }
            SyncConstants.ENTITY_WISHLIST_SAVINGS -> database.wishlistDao().getSavingByUuid(entry.entityUuid)?.let { ws ->
                buildJsonObject {
                    put("wishlist_uuid", ws.wishlistUuid)
                    put("amount", SyncConstants.formatMoney(ws.amount))
                    put("remarks", ws.remarks)
                }
            }
            else -> null
        }

        if (payload == null) return null

        return PushChangeDto(
            entity = entry.entityType,
            op = SyncConstants.OP_UPSERT,
            uuid = entry.entityUuid,
            baseVersion = entry.baseVersion,
            clientUpdatedAt = entry.createdAt,
            payload = payload,
        )
    }

    private suspend fun applyServerAck(ack: PushAppliedDto) {
        when (ack.entity) {
            SyncConstants.ENTITY_CATEGORIES -> remoteDao.updateCategorySyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_SUB_CATEGORIES -> remoteDao.updateSubCategorySyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_BUDGETS -> remoteDao.updateBudgetSyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_BUDGET_ITEMS -> remoteDao.updateBudgetItemSyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_WISHLIST_GROUPS -> remoteDao.updateWishlistGroupSyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_TRANSACTIONS -> remoteDao.updateTransactionSyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_WISHLISTS -> remoteDao.updateWishlistSyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
            SyncConstants.ENTITY_WISHLIST_SAVINGS -> remoteDao.updateWishlistSavingSyncState(ack.uuid, ack.version, ack.updatedAt, ack.deletedAt)
        }
    }

    private suspend fun applyServerConflict(conflict: PushConflictDto) {
        val json = apiClient.json
        when (conflict.entity) {
            SyncConstants.ENTITY_CATEGORIES ->
                remoteDao.upsertCategories(listOf(json.decodeFromJsonElement<CategoryWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_SUB_CATEGORIES ->
                remoteDao.upsertSubCategories(listOf(json.decodeFromJsonElement<SubCategoryWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_BUDGETS ->
                remoteDao.upsertBudgets(listOf(json.decodeFromJsonElement<BudgetWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_BUDGET_ITEMS ->
                remoteDao.upsertBudgetItems(listOf(json.decodeFromJsonElement<BudgetItemWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_WISHLIST_GROUPS ->
                remoteDao.upsertWishlistGroups(listOf(json.decodeFromJsonElement<WishlistGroupWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_TRANSACTIONS ->
                remoteDao.upsertTransactions(listOf(json.decodeFromJsonElement<TransactionWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_WISHLISTS ->
                remoteDao.upsertWishlists(listOf(json.decodeFromJsonElement<WishlistWireDto>(conflict.serverRecord).toEntity()))
            SyncConstants.ENTITY_WISHLIST_SAVINGS ->
                remoteDao.upsertWishlistSavings(listOf(json.decodeFromJsonElement<WishlistSavingWireDto>(conflict.serverRecord).toEntity()))
        }
    }

    private suspend fun applyPullPage(page: PullResponseDto, blockedUuids: Set<String>): Int {
        var count = 0
        syncGuard.withRemoteApply {
            database.withTransaction {
                if (page.wishlistCategories.isNotEmpty()) {
                    remoteDao.upsertWishlistCategories(
                        page.wishlistCategories.map {
                            WishlistCategoryEntity(
                                id = it.id,
                                name = it.name,
                                type = it.type,
                                icon = it.icon,
                                status = it.status,
                                updatedAt = it.updatedAt,
                                deletedAt = it.deletedAt,
                            )
                        }
                    )
                }

                val c = page.changes
                c.categories.filterNot { "${SyncConstants.ENTITY_CATEGORIES}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertCategories(it); count += it.size }

                c.subCategories.filterNot { "${SyncConstants.ENTITY_SUB_CATEGORIES}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertSubCategories(it); count += it.size }

                c.budgets.filterNot { "${SyncConstants.ENTITY_BUDGETS}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertBudgets(it); count += it.size }

                c.budgetItems.filterNot { "${SyncConstants.ENTITY_BUDGET_ITEMS}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertBudgetItems(it); count += it.size }

                c.wishlistGroups.filterNot { "${SyncConstants.ENTITY_WISHLIST_GROUPS}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertWishlistGroups(it); count += it.size }

                c.transactions.filterNot { "${SyncConstants.ENTITY_TRANSACTIONS}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertTransactions(it); count += it.size }

                c.wishlists.filterNot { "${SyncConstants.ENTITY_WISHLISTS}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertWishlists(it); count += it.size }

                c.wishlistSavings.filterNot { "${SyncConstants.ENTITY_WISHLIST_SAVINGS}:${it.uuid}" in blockedUuids }
                    .map { it.toEntity() }
                    .takeIf { it.isNotEmpty() }
                    ?.let { remoteDao.upsertWishlistSavings(it); count += it.size }
            }
        }
        return count
    }

    private fun CategoryWireDto.toEntity() = CategoryEntity(
        uuid = uuid,
        type = type,
        name = name,
        color = color,
        icon = icon,
        description = description,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun SubCategoryWireDto.toEntity() = SubCategoryEntity(
        uuid = uuid,
        categoryUuid = categoryUuid,
        name = name,
        description = description,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun BudgetWireDto.toEntity() = BudgetEntity(
        uuid = uuid,
        budgetName = budgetName,
        startDate = startDate,
        endDate = endDate,
        status = status,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun BudgetItemWireDto.toEntity() = BudgetItemEntity(
        uuid = uuid,
        budgetUuid = budgetUuid,
        categoryUuid = categoryUuid,
        subCategoryUuid = subCategoryUuid,
        itemName = itemName,
        amount = amount.toDoubleOrNull() ?: 0.0,
        description = description,
        tag = tag,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun WishlistGroupWireDto.toEntity() = WishlistGroupEntity(
        uuid = uuid,
        name = name,
        type = type,
        targetDate = targetDate,
        notes = notes,
        isActive = isActive,
        budgetUuid = budgetUuid,
        categoryUuid = categoryUuid,
        budgetItemUuid = budgetItemUuid,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun TransactionWireDto.toEntity() = TransactionEntity(
        uuid = uuid,
        type = type,
        amount = amount.toDoubleOrNull() ?: 0.0,
        date = date,
        description = description,
        categoryUuid = categoryUuid,
        budgetUuid = budgetUuid,
        budgetItemUuid = budgetItemUuid,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun WishlistWireDto.toEntity() = WishlistEntity(
        uuid = uuid,
        type = type,
        item = item,
        category = category,
        wishlistCategoryId = wishlistCategoryId,
        priority = priority,
        status = status,
        estimatedCost = estimatedCost.toDoubleOrNull() ?: 0.0,
        savedAmount = savedAmount.toDoubleOrNull() ?: 0.0,
        actualCost = actualCost?.toDoubleOrNull(),
        targetDate = targetDate,
        endDate = endDate,
        completedAt = completedAt,
        notes = notes,
        wishlistGroupUuid = wishlistGroupUuid,
        expenseUuid = expenseUuid,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

    private fun WishlistSavingWireDto.toEntity() = WishlistSavingEntity(
        uuid = uuid,
        wishlistUuid = wishlistUuid,
        amount = amount.toDoubleOrNull() ?: 0.0,
        remarks = remarks,
        createdAt = createdAt ?: updatedAt,
        version = version,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )
}
