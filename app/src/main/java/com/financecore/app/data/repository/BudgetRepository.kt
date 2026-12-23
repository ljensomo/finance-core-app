package com.financecore.app.data.repository

import androidx.room.withTransaction
import com.financecore.app.data.local.FinanceDatabase
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.sync.SyncConstants
import com.financecore.app.data.sync.SyncOutboxWriter
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class BudgetRepository(
    private val db: FinanceDatabase,
    private val outbox: SyncOutboxWriter,
) {
    private val budgetDao = db.budgetDao()
    private val transactionDao = db.transactionDao()
    private val wishlistDao = db.wishlistDao()

    fun observeBudgets(): Flow<List<BudgetEntity>> = budgetDao.observeAll()
    fun observeActiveBudgets(): Flow<List<BudgetEntity>> = budgetDao.observeActive()
    fun observeAllBudgetItems(): Flow<List<BudgetItemEntity>> = budgetDao.observeAllItems()
    fun observeBudgetItems(budgetUuid: String): Flow<List<BudgetItemEntity>> = budgetDao.observeItemsForBudget(budgetUuid)

    suspend fun saveBudget(
        uuid: String? = null,
        budgetName: String,
        startDate: String,
        endDate: String,
        status: Int = 1,
    ): BudgetEntity {
        val cleanName = budgetName.trim()
        require(cleanName.isNotEmpty() && cleanName.length <= 255) { "Budget name is required." }
        require(endDate >= startDate) { "End date must be on or after start date." }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val existing = uuid?.let { budgetDao.getByUuid(it) }
            val entity = BudgetEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                budgetName = cleanName,
                startDate = startDate,
                endDate = endDate,
                status = status,
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )
            budgetDao.upsert(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_BUDGETS, entity.uuid, entity.version, now)
            entity
        }
    }

    suspend fun deleteBudget(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = budgetDao.getByUuid(uuid) ?: return@withTransaction

            for (item in budgetDao.getActiveItemsForBudget(uuid)) {
                budgetDao.softDeleteItem(item.uuid, now)
                outbox.recordDelete(SyncConstants.ENTITY_BUDGET_ITEMS, item.uuid, item.version, now)
            }
            for (tx in transactionDao.getActiveByBudget(uuid)) {
                transactionDao.upsert(tx.copy(budgetUuid = null, budgetItemUuid = null, updatedAt = now))
                outbox.recordUpsert(SyncConstants.ENTITY_TRANSACTIONS, tx.uuid, tx.version, now)
            }
            for (group in wishlistDao.getGroupsByBudget(uuid)) {
                wishlistDao.upsertGroup(
                    group.copy(budgetUuid = null, categoryUuid = null, budgetItemUuid = null, updatedAt = now)
                )
                outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_GROUPS, group.uuid, group.version, now)
            }

            budgetDao.softDelete(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_BUDGETS, uuid, existing.version, now)
        }
    }

    suspend fun saveBudgetItem(
        uuid: String? = null,
        budgetUuid: String,
        categoryUuid: String,
        subCategoryUuid: String? = null,
        itemName: String,
        amount: Double,
        description: String? = null,
        tag: String? = null,
    ): BudgetItemEntity {
        val cleanName = itemName.trim()
        require(cleanName.isNotEmpty() && cleanName.length <= 255) { "Please enter a title for this budget item." }
        require(amount >= 0.0) { "Budget amount cannot be negative." }

        val cleanTag = tag?.trim()?.ifEmpty { null }
        require(cleanTag == null || cleanTag.length <= 100) { "Tag cannot exceed 100 characters." }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val existing = uuid?.let { budgetDao.getItemByUuid(it) }
            val entity = BudgetItemEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                budgetUuid = budgetUuid,
                categoryUuid = categoryUuid,
                subCategoryUuid = subCategoryUuid,
                itemName = cleanName,
                amount = amount,
                description = description?.trim()?.ifEmpty { null },
                tag = cleanTag,
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )
            budgetDao.upsertItem(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_BUDGET_ITEMS, entity.uuid, entity.version, now)
            entity
        }
    }

    suspend fun deleteBudgetItem(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = budgetDao.getItemByUuid(uuid) ?: return@withTransaction

            for (tx in transactionDao.getActiveByBudgetItem(uuid)) {
                transactionDao.upsert(tx.copy(budgetItemUuid = null, updatedAt = now))
                outbox.recordUpsert(SyncConstants.ENTITY_TRANSACTIONS, tx.uuid, tx.version, now)
            }
            for (group in wishlistDao.getGroupsByBudgetItem(uuid)) {
                wishlistDao.upsertGroup(
                    group.copy(budgetUuid = null, categoryUuid = null, budgetItemUuid = null, updatedAt = now)
                )
                outbox.recordUpsert(SyncConstants.ENTITY_WISHLIST_GROUPS, group.uuid, group.version, now)
            }

            budgetDao.softDeleteItem(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_BUDGET_ITEMS, uuid, existing.version, now)
        }
    }
}
