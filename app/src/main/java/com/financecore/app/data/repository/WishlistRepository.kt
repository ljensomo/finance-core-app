package com.financecore.app.data.repository

import androidx.room.withTransaction
import com.financecore.app.data.local.FinanceDatabase
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.data.local.entity.WishlistCategoryEntity
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.local.entity.WishlistGroupEntity
import com.financecore.app.data.local.entity.WishlistSavingEntity
import com.financecore.app.data.sync.SyncConstants
import com.financecore.app.data.sync.SyncOutboxWriter
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.Locale
import java.util.UUID
import kotlin.math.max

/**
 * Mirrors Laravel WishlistController and WishlistGroup::syncBudgetItem offline
 * inside atomic Room transactions, queuing every changed entity into sync_outbox.
 */
class WishlistRepository(
    private val db: FinanceDatabase,
    private val outbox: SyncOutboxWriter,
) {
    companion object {
        const val TYPE_PURCHASE = 1
        const val TYPE_TRAVEL = 2

        const val PRIORITY_HIGH = 1
        const val PRIORITY_MEDIUM = 2
        const val PRIORITY_LOW = 3

        const val STATUS_SAVING = 1
        const val STATUS_READY = 2
        const val STATUS_DONE = 3
    }

    private val wishlistDao = db.wishlistDao()
    private val categoryDao = db.categoryDao()
    private val budgetDao = db.budgetDao()
    private val transactionDao = db.transactionDao()

    fun observeWishlistCategories(): Flow<List<WishlistCategoryEntity>> = wishlistDao.observeCategories()
    fun observeGroups(): Flow<List<WishlistGroupEntity>> = wishlistDao.observeGroups()
    fun observeWishlists(): Flow<List<WishlistEntity>> = wishlistDao.observeWishlists()
    fun observeSavings(wishlistUuid: String): Flow<List<WishlistSavingEntity>> =
        wishlistDao.observeSavingsForWishlist(wishlistUuid)

    suspend fun saveWishlist(
        uuid: String? = null,
        type: Int,
        item: String,
        categoryId: Int,
        priority: Int,
        status: Int,
        estimatedCost: Double,
        savedAmount: Double = 0.0,
        actualCost: Double? = null,
        targetDate: String? = null,
        endDate: String? = null,
        completedAt: String? = null,
        notes: String? = null,
        wishlistGroupUuid: String? = null,
    ): WishlistEntity {
        val cleanItem = item.trim()
        require(type in listOf(TYPE_PURCHASE, TYPE_TRAVEL)) { "Invalid wishlist type." }
        require(cleanItem.isNotEmpty() && cleanItem.length <= 255) { "Please enter an item or destination." }
        require(priority in listOf(PRIORITY_HIGH, PRIORITY_MEDIUM, PRIORITY_LOW)) { "Invalid priority." }
        require(status in listOf(STATUS_SAVING, STATUS_READY, STATUS_DONE)) { "Invalid status." }
        require(estimatedCost >= 0.0) { "Estimated cost cannot be negative." }
        val isDone = status == STATUS_DONE
        if (isDone) {
            require(actualCost != null && actualCost >= 0.0) { "Actual cost is required when marked as Done." }
        }
        val effectiveEndDate = if (type == TYPE_TRAVEL) endDate?.ifBlank { null } else null
        if (effectiveEndDate != null && !targetDate.isNullOrBlank()) {
            require(effectiveEndDate >= targetDate) { "End date must be on or after the start date." }
        }

        val now = SyncConstants.nowIsoUtc()
        val today = LocalDate.now().toString()

        return db.withTransaction {
            val existing = uuid?.let { wishlistDao.getWishlistByUuid(it) }
            val oldGroupUuid = existing?.wishlistGroupUuid

            val finalSaved = when {
                existing != null && isDone -> actualCost ?: existing.savedAmount
                existing != null -> existing.savedAmount
                isDone -> actualCost ?: 0.0
                else -> max(0.0, savedAmount)
            }

            val entity = WishlistEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                type = type,
                item = cleanItem,
                category = categoryId,
                wishlistCategoryId = categoryId,
                priority = priority,
                status = status,
                estimatedCost = estimatedCost,
                savedAmount = finalSaved,
                actualCost = if (isDone) actualCost else null,
                targetDate = targetDate?.ifBlank { null },
                endDate = effectiveEndDate,
                completedAt = if (isDone) (completedAt?.ifBlank { null } ?: existing?.completedAt ?: today) else null,
                notes = notes?.trim()?.ifEmpty { null },
                wishlistGroupUuid = wishlistGroupUuid,
                expenseUuid = existing?.expenseUuid,
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )

            wishlistDao.upsertWishlist(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLISTS, entity.uuid, entity.version, now)

            if (existing == null && !isDone && finalSaved > 0.0) {
                val initialSaving = WishlistSavingEntity(
                    uuid = UUID.randomUUID().toString(),
                    wishlistUuid = entity.uuid,
                    amount = finalSaved,
                    remarks = "Initial savings",
                    createdAt = now,
                    version = 0L,
                    updatedAt = now,
                    deletedAt = null,
                )
                wishlistDao.upsertSaving(initialSaving)
                outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_SAVINGS, initialSaving.uuid, 0L, now)
            }

            syncTaggedGroups(listOfNotNull(oldGroupUuid, wishlistGroupUuid), now)
            entity
        }
    }

    suspend fun addSavings(wishlistUuid: String, amount: Double, remarks: String?): WishlistEntity {
        require(amount >= 0.01) { "Savings amount must be at least 0.01." }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val wishlist = requireNotNull(wishlistDao.getWishlistByUuid(wishlistUuid)) { "Wishlist not found." }
            val saving = WishlistSavingEntity(
                uuid = UUID.randomUUID().toString(),
                wishlistUuid = wishlistUuid,
                amount = amount,
                remarks = remarks?.trim()?.ifEmpty { null },
                createdAt = now,
                version = 0L,
                updatedAt = now,
                deletedAt = null,
            )
            wishlistDao.upsertSaving(saving)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_SAVINGS, saving.uuid, 0L, now)

            val newSaved = wishlist.savedAmount + amount
            val nextStatus = if (
                wishlist.status == STATUS_SAVING &&
                wishlist.estimatedCost > 0.0 &&
                newSaved >= wishlist.estimatedCost
            ) {
                STATUS_READY
            } else {
                wishlist.status
            }

            val updated = wishlist.copy(
                savedAmount = newSaved,
                status = nextStatus,
                updatedAt = now,
            )
            wishlistDao.upsertWishlist(updated)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLISTS, updated.uuid, updated.version, now)
            updated
        }
    }

    suspend fun deleteSaving(wishlistUuid: String, savingUuid: String): WishlistEntity {
        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val wishlist = requireNotNull(wishlistDao.getWishlistByUuid(wishlistUuid)) { "Wishlist not found." }
            val saving = requireNotNull(wishlistDao.getSavingByUuid(savingUuid)) { "Savings entry not found." }

            wishlistDao.softDeleteSaving(saving.uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_WISHLIST_SAVINGS, saving.uuid, saving.version, now)

            val newSaved = max(0.0, wishlist.savedAmount - saving.amount)
            val nextStatus = if (
                wishlist.status == STATUS_READY &&
                wishlist.estimatedCost > 0.0 &&
                newSaved < wishlist.estimatedCost
            ) {
                STATUS_SAVING
            } else {
                wishlist.status
            }

            val updated = wishlist.copy(
                savedAmount = newSaved,
                status = nextStatus,
                updatedAt = now,
            )
            wishlistDao.upsertWishlist(updated)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLISTS, updated.uuid, updated.version, now)
            updated
        }
    }

    suspend fun completeWishlist(
        wishlistUuid: String,
        actualCost: Double,
        completedAt: String? = null,
        categoryUuid: String? = null,
        budgetUuid: String? = null,
    ): WishlistEntity {
        require(actualCost >= 0.0) { "Actual cost cannot be negative." }

        val now = SyncConstants.nowIsoUtc()
        val doneDate = completedAt?.ifBlank { null } ?: LocalDate.now().toString()

        return db.withTransaction {
            val wishlist = requireNotNull(wishlistDao.getWishlistByUuid(wishlistUuid)) { "Wishlist not found." }
            val group = wishlist.wishlistGroupUuid?.let { wishlistDao.getGroupByUuid(it) }
            var expenseUuid = wishlist.expenseUuid

            if (actualCost > 0.0) {
                val resolvedBudgetUuid = budgetUuid ?: group?.budgetUuid
                val resolvedBudgetItemUuid = if (group != null && resolvedBudgetUuid != null && group.budgetUuid == resolvedBudgetUuid) {
                    group.budgetItemUuid
                } else {
                    null
                }
                val resolvedCategoryUuid = categoryUuid
                    ?: group?.categoryUuid
                    ?: categoryDao.getAllActive().firstOrNull { it.type == 2 }?.uuid
                    ?: categoryDao.getAllActive().firstOrNull()?.uuid

                val existingTx = expenseUuid?.let { transactionDao.getByUuid(it) }
                val tx = TransactionEntity(
                    uuid = existingTx?.uuid ?: UUID.randomUUID().toString(),
                    type = 2,
                    amount = actualCost,
                    date = doneDate,
                    description = wishlist.item,
                    categoryUuid = resolvedCategoryUuid,
                    budgetUuid = resolvedBudgetUuid,
                    budgetItemUuid = resolvedBudgetItemUuid,
                    version = existingTx?.version ?: 0L,
                    updatedAt = now,
                    deletedAt = null,
                )
                transactionDao.upsert(tx)
                outbox.recordUpsert(SyncConstants.ENTITY_TRANSACTIONS, tx.uuid, tx.version, now)
                expenseUuid = tx.uuid
            }

            val updated = wishlist.copy(
                status = STATUS_DONE,
                actualCost = actualCost,
                savedAmount = actualCost,
                completedAt = doneDate,
                expenseUuid = expenseUuid,
                updatedAt = now,
            )
            wishlistDao.upsertWishlist(updated)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLISTS, updated.uuid, updated.version, now)

            if (updated.wishlistGroupUuid != null) {
                syncTaggedGroups(listOf(updated.wishlistGroupUuid), now)
            }
            updated
        }
    }

    suspend fun deleteWishlist(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = wishlistDao.getWishlistByUuid(uuid) ?: return@withTransaction

            for (saving in wishlistDao.getActiveSavingsForWishlist(uuid)) {
                wishlistDao.softDeleteSaving(saving.uuid, now)
                outbox.recordDelete(SyncConstants.ENTITY_WISHLIST_SAVINGS, saving.uuid, saving.version, now)
            }

            wishlistDao.softDeleteWishlist(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_WISHLISTS, uuid, existing.version, now)

            existing.wishlistGroupUuid?.let { syncTaggedGroups(listOf(it), now) }
        }
    }

    suspend fun saveGroup(
        uuid: String? = null,
        name: String,
        type: Int? = null,
        targetDate: String? = null,
        notes: String? = null,
        isActive: Boolean = true,
        budgetUuid: String? = null,
        categoryUuid: String? = null,
    ): WishlistGroupEntity {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty() && cleanName.length <= 120) { "Group name must be 1–120 characters." }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val duplicate = wishlistDao.findGroupByName(cleanName)
            require(duplicate == null || duplicate.uuid == uuid) {
                "A wishlist group with this name already exists."
            }

            val existing = uuid?.let { wishlistDao.getGroupByUuid(it) }
            val entity = WishlistGroupEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                name = cleanName,
                type = type,
                targetDate = targetDate?.ifBlank { null },
                notes = notes?.trim()?.ifEmpty { null },
                isActive = isActive,
                budgetUuid = budgetUuid,
                categoryUuid = if (budgetUuid != null) categoryUuid else null,
                budgetItemUuid = existing?.budgetItemUuid,
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )
            wishlistDao.upsertGroup(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_GROUPS, entity.uuid, entity.version, now)

            syncGroupBudgetItem(entity, now)
        }
    }

    suspend fun toggleGroupStatus(uuid: String): WishlistGroupEntity {
        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val existing = requireNotNull(wishlistDao.getGroupByUuid(uuid)) { "Wishlist group not found." }
            val updated = existing.copy(isActive = !existing.isActive, updatedAt = now)
            wishlistDao.upsertGroup(updated)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_GROUPS, updated.uuid, updated.version, now)
            updated
        }
    }

    suspend fun deleteGroup(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = wishlistDao.getGroupByUuid(uuid) ?: return@withTransaction

            existing.budgetItemUuid?.let { itemUuid ->
                budgetDao.getItemByUuid(itemUuid)?.let { item ->
                    budgetDao.softDeleteItem(item.uuid, now)
                    outbox.recordDelete(SyncConstants.ENTITY_BUDGET_ITEMS, item.uuid, item.version, now)
                }
            }

            for (w in wishlistDao.getActiveByGroup(uuid)) {
                wishlistDao.upsertWishlist(w.copy(wishlistGroupUuid = null, updatedAt = now))
                outbox.recordUpsert(SyncConstants.ENTITY_WISHLISTS, w.uuid, w.version, now)
            }

            wishlistDao.softDeleteGroup(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_WISHLIST_GROUPS, uuid, existing.version, now)
        }
    }

    private suspend fun syncTaggedGroups(groupUuids: List<String>, now: String) {
        for (groupUuid in groupUuids.distinct()) {
            val group = wishlistDao.getGroupByUuid(groupUuid) ?: continue
            if (group.deletedAt != null) continue
            if (group.budgetUuid != null || group.budgetItemUuid != null) {
                syncGroupBudgetItem(group, now)
            }
        }
    }

    private suspend fun syncGroupBudgetItem(group: WishlistGroupEntity, now: String): WishlistGroupEntity {
        if (group.budgetUuid == null) {
            group.budgetItemUuid?.let { itemUuid ->
                budgetDao.getItemByUuid(itemUuid)?.let { existingItem ->
                    budgetDao.softDeleteItem(existingItem.uuid, now)
                    outbox.recordDelete(SyncConstants.ENTITY_BUDGET_ITEMS, existingItem.uuid, existingItem.version, now)
                }
            }
            if (group.budgetItemUuid != null) {
                val cleared = group.copy(budgetItemUuid = null, updatedAt = now)
                wishlistDao.upsertGroup(cleared)
                outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_GROUPS, cleared.uuid, cleared.version, now)
                return cleared
            }
            return group
        }

        val resolvedCategoryUuid = group.categoryUuid
            ?: categoryDao.getAllActive().firstOrNull { it.type == 2 }?.uuid
            ?: categoryDao.getAllActive().firstOrNull()?.uuid
            ?: throw IllegalStateException("Please create at least one category before tagging a budget source.")

        val items = wishlistDao.getActiveByGroup(group.uuid)
        var total = 0.0
        val html = StringBuilder()
        for (item in items) {
            val cost = if (item.status == STATUS_DONE) (item.actualCost ?: item.estimatedCost) else item.estimatedCost
            total += cost
            html.append("<li>").append(item.item).append(" (₱").append(SyncConstants.formatMoney(cost)).append(")</li>")
        }
        val description = if (items.isNotEmpty()) "<ul>$html</ul>" else "<p>No wishlist items in this group yet.</p>"
        val tag = group.name.lowercase(Locale.ROOT).replace(Regex("[\\s\\W]+"), "_").trim('_').ifEmpty { null }

        val existingItem = group.budgetItemUuid?.let { budgetDao.getItemByUuid(it) }
        val budgetItem = BudgetItemEntity(
            uuid = existingItem?.uuid ?: UUID.randomUUID().toString(),
            budgetUuid = group.budgetUuid,
            categoryUuid = resolvedCategoryUuid,
            subCategoryUuid = existingItem?.subCategoryUuid,
            itemName = group.name,
            amount = total,
            description = description,
            tag = tag,
            version = existingItem?.version ?: 0L,
            updatedAt = now,
            deletedAt = null,
        )
        budgetDao.upsertItem(budgetItem)
        outbox.recordUpsert(SyncConstants.ENTITY_BUDGET_ITEMS, budgetItem.uuid, budgetItem.version, now)

        if (group.budgetItemUuid != budgetItem.uuid || group.categoryUuid != resolvedCategoryUuid) {
            val updatedGroup = group.copy(
                budgetItemUuid = budgetItem.uuid,
                categoryUuid = resolvedCategoryUuid,
                updatedAt = now,
            )
            wishlistDao.upsertGroup(updatedGroup)
            outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_GROUPS, updatedGroup.uuid, updatedGroup.version, now)
            return updatedGroup
        }

        return group
    }
}
