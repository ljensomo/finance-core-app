package com.financecore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.SubCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE deleted_at IS NULL ORDER BY type ASC, name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE deleted_at IS NULL AND type = :type ORDER BY name ASC")
    fun observeByType(type: Int): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE deleted_at IS NULL ORDER BY type ASC, name ASC")
    suspend fun getAllActive(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE uuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(category: CategoryEntity)

    @Query("UPDATE categories SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDelete(uuid: String, deletedAt: String)

    @Query("SELECT * FROM sub_categories WHERE deleted_at IS NULL ORDER BY name ASC")
    fun observeAllSubCategories(): Flow<List<SubCategoryEntity>>

    @Query("SELECT * FROM sub_categories WHERE deleted_at IS NULL AND category_uuid = :categoryUuid")
    suspend fun getSubCategoriesByCategory(categoryUuid: String): List<SubCategoryEntity>

    @Query("SELECT * FROM sub_categories WHERE uuid = :uuid LIMIT 1")
    suspend fun getSubCategoryByUuid(uuid: String): SubCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubCategory(subCategory: SubCategoryEntity)

    @Query("UPDATE sub_categories SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE uuid = :uuid")
    suspend fun softDeleteSubCategory(uuid: String, deletedAt: String)
}
