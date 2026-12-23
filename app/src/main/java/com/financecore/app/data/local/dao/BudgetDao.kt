package com.financecore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE deleted_at IS NULL ORDER BY start_date DESC")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE deleted_at IS NULL AND status = 1 ORDER BY start_date DESC")
    fun observeActive(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE uuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity)

    @Query("UPDATE budgets SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDelete(uuid: String, deletedAt: String)

    @Query("SELECT * FROM budget_items WHERE deleted_at IS NULL AND budget_uuid = :budgetUuid ORDER BY item_name ASC")
    fun observeItemsForBudget(budgetUuid: String): Flow<List<BudgetItemEntity>>

    @Query("SELECT * FROM budget_items WHERE deleted_at IS NULL ORDER BY item_name ASC")
    fun observeAllItems(): Flow<List<BudgetItemEntity>>

    @Query("SELECT * FROM budget_items WHERE deleted_at IS NULL AND budget_uuid = :budgetUuid")
    suspend fun getActiveItemsForBudget(budgetUuid: String): List<BudgetItemEntity>

    @Query("SELECT * FROM budget_items WHERE uuid = :uuid LIMIT 1")
    suspend fun getItemByUuid(uuid: String): BudgetItemEntity?

    @Query("SELECT * FROM budget_items WHERE deleted_at IS NULL AND category_uuid = :categoryUuid")
    suspend fun getActiveItemsByCategory(categoryUuid: String): List<BudgetItemEntity>

    @Query("SELECT * FROM budget_items WHERE deleted_at IS NULL AND sub_category_uuid = :subCategoryUuid")
    suspend fun getActiveItemsBySubCategory(subCategoryUuid: String): List<BudgetItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: BudgetItemEntity)

    @Query("UPDATE budget_items SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDeleteItem(uuid: String, deletedAt: String)
}
