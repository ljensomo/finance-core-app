package com.financecore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.SubCategoryEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.data.local.entity.WishlistCategoryEntity
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.local.entity.WishlistGroupEntity
import com.financecore.app.data.local.entity.WishlistSavingEntity

/**
 * Internal DAO used exclusively by SyncManager while SyncGuard.applyingRemote == true.
 * Writes directly to local SQLite tables without touching sync_outbox.
 */
@Dao
interface RemoteApplyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubCategories(items: List<SubCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(items: List<BudgetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgetItems(items: List<BudgetItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlistGroups(items: List<WishlistGroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlists(items: List<WishlistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlistSavings(items: List<WishlistSavingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlistCategories(items: List<WishlistCategoryEntity>)

    @Query("UPDATE categories SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateCategorySyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE sub_categories SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateSubCategorySyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE budgets SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateBudgetSyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE budget_items SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateBudgetItemSyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE wishlist_groups SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateWishlistGroupSyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE transactions SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateTransactionSyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE wishlists SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateWishlistSyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)

    @Query("UPDATE wishlist_savings SET version = :version, updated_at = :updatedAt, deleted_at = :deletedAt WHERE uuid = :uuid")
    suspend fun updateWishlistSavingSyncState(uuid: String, version: Long, updatedAt: String, deletedAt: String?)
}
