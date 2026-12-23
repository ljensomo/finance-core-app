package com.financecore.app.data.repository

import androidx.room.withTransaction
import com.financecore.app.data.local.FinanceDatabase
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.data.sync.SyncConstants
import com.financecore.app.data.sync.SyncOutboxWriter
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TransactionRepository(
    private val db: FinanceDatabase,
    private val outbox: SyncOutboxWriter,
) {
    private val transactionDao = db.transactionDao()
    private val wishlistDao = db.wishlistDao()

    fun observeTransactions(): Flow<List<TransactionEntity>> = transactionDao.observeAll()

    suspend fun saveTransaction(
        uuid: String? = null,
        type: Int,
        amount: Double,
        date: String,
        description: String? = null,
        categoryUuid: String?,
        budgetUuid: String? = null,
        budgetItemUuid: String? = null,
    ): TransactionEntity {
        require(type == 1 || type == 2) { "Transaction type must be Income (1) or Expense (2)." }
        require(amount > 0.0) { "Amount must be greater than 0." }
        require(date.isNotBlank()) { "Date is required." }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val existing = uuid?.let { transactionDao.getByUuid(it) }
            val entity = TransactionEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                type = type,
                amount = amount,
                date = date,
                description = description?.trim()?.ifEmpty { null },
                categoryUuid = categoryUuid,
                budgetUuid = budgetUuid,
                budgetItemUuid = budgetItemUuid,
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )
            transactionDao.upsert(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_TRANSACTIONS, entity.uuid, entity.version, now)
            entity
        }
    }

    suspend fun deleteTransaction(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = transactionDao.getByUuid(uuid) ?: return@withTransaction

            for (wishlist in wishlistDao.getActiveByExpense(uuid)) {
                wishlistDao.upsertWishlist(wishlist.copy(expenseUuid = null, updatedAt = now))
                outbox.recordUpsert(SyncConstants.ENTITY_WISHLISTS, wishlist.uuid, wishlist.version, now)
            }

            transactionDao.softDelete(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_TRANSACTIONS, uuid, existing.version, now)
        }
    }
}
