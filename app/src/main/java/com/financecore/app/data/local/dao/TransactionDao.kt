package com.financecore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.financecore.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE deleted_at IS NULL ORDER BY date DESC, updated_at DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE uuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE deleted_at IS NULL AND category_uuid = :categoryUuid")
    suspend fun getActiveByCategory(categoryUuid: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE deleted_at IS NULL AND budget_uuid = :budgetUuid")
    suspend fun getActiveByBudget(budgetUuid: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE deleted_at IS NULL AND budget_item_uuid = :budgetItemUuid")
    suspend fun getActiveByBudgetItem(budgetItemUuid: String): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Query("UPDATE transactions SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDelete(uuid: String, deletedAt: String)
}
