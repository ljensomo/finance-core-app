package com.financecore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.financecore.app.data.local.entity.WishlistCategoryEntity
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.local.entity.WishlistGroupEntity
import com.financecore.app.data.local.entity.WishlistSavingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist_categories WHERE deleted_at IS NULL AND status = 1 ORDER BY type ASC, id ASC")
    fun observeCategories(): Flow<List<WishlistCategoryEntity>>

    @Query("SELECT * FROM wishlist_groups WHERE deleted_at IS NULL ORDER BY name ASC")
    fun observeGroups(): Flow<List<WishlistGroupEntity>>

    @Query("SELECT * FROM wishlist_groups WHERE uuid = :uuid LIMIT 1")
    suspend fun getGroupByUuid(uuid: String): WishlistGroupEntity?

    @Query("SELECT * FROM wishlist_groups WHERE deleted_at IS NULL AND LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findGroupByName(name: String): WishlistGroupEntity?

    @Query("SELECT * FROM wishlist_groups WHERE deleted_at IS NULL AND budget_uuid = :budgetUuid")
    suspend fun getGroupsByBudget(budgetUuid: String): List<WishlistGroupEntity>

    @Query("SELECT * FROM wishlist_groups WHERE deleted_at IS NULL AND budget_item_uuid = :budgetItemUuid")
    suspend fun getGroupsByBudgetItem(budgetItemUuid: String): List<WishlistGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: WishlistGroupEntity)

    @Query("UPDATE wishlist_groups SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDeleteGroup(uuid: String, deletedAt: String)

    @Query(
        """
        SELECT * FROM wishlists
        WHERE deleted_at IS NULL
        ORDER BY CASE WHEN status = 3 THEN 1 ELSE 0 END ASC, priority ASC, updated_at DESC
        """
    )
    fun observeWishlists(): Flow<List<WishlistEntity>>

    @Query("SELECT * FROM wishlists WHERE uuid = :uuid LIMIT 1")
    suspend fun getWishlistByUuid(uuid: String): WishlistEntity?

    @Query("SELECT * FROM wishlists WHERE deleted_at IS NULL AND wishlist_group_uuid = :groupUuid ORDER BY priority ASC")
    suspend fun getActiveByGroup(groupUuid: String): List<WishlistEntity>

    @Query("SELECT * FROM wishlists WHERE deleted_at IS NULL AND expense_uuid = :expenseUuid")
    suspend fun getActiveByExpense(expenseUuid: String): List<WishlistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlist(wishlist: WishlistEntity)

    @Query("UPDATE wishlists SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDeleteWishlist(uuid: String, deletedAt: String)

    @Query("SELECT * FROM wishlist_savings WHERE deleted_at IS NULL AND wishlist_uuid = :wishlistUuid ORDER BY created_at DESC")
    fun observeSavingsForWishlist(wishlistUuid: String): Flow<List<WishlistSavingEntity>>

    @Query("SELECT * FROM wishlist_savings WHERE deleted_at IS NULL AND wishlist_uuid = :wishlistUuid")
    suspend fun getActiveSavingsForWishlist(wishlistUuid: String): List<WishlistSavingEntity>

    @Query("SELECT * FROM wishlist_savings WHERE uuid = :uuid LIMIT 1")
    suspend fun getSavingByUuid(uuid: String): WishlistSavingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaving(saving: WishlistSavingEntity)

    @Query("UPDATE wishlist_savings SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDeleteSaving(uuid: String, deletedAt: String)
}
