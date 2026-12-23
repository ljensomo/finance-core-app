package com.financecore.app.data.repository

import androidx.room.withTransaction
import com.financecore.app.data.local.FinanceDatabase
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.SubCategoryEntity
import com.financecore.app.data.sync.SyncConstants
import com.financecore.app.data.sync.SyncOutboxWriter
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CategoryRepository(
    private val db: FinanceDatabase,
    private val outbox: SyncOutboxWriter,
) {
    private val categoryDao = db.categoryDao()
    private val budgetDao = db.budgetDao()
    private val transactionDao = db.transactionDao()

    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()
    fun observeSubCategories(): Flow<List<SubCategoryEntity>> = categoryDao.observeAllSubCategories()

    suspend fun saveCategory(
        uuid: String? = null,
        type: Int,
        name: String,
        color: String? = null,
        icon: String? = null,
        description: String? = null,
    ): CategoryEntity {
        val cleanName = name.trim()
        require(type == 1 || type == 2) { "Category type must be Income (1) or Expense (2)." }
        require(cleanName.isNotEmpty() && cleanName.length <= 100) { "Category name must be 1–100 characters." }
        if (!color.isNullOrBlank()) {
            require(Regex("^#([a-fA-F0-9]{6}|[a-fA-F0-9]{3})$").matches(color.trim())) {
                "Color must be a valid hex color (e.g. #4F46E5)."
            }
        }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val existing = uuid?.let { categoryDao.getByUuid(it) }
            val entity = CategoryEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                type = type,
                name = cleanName,
                color = color?.trim()?.ifEmpty { null },
                icon = icon?.trim()?.ifEmpty { null },
                description = description?.trim()?.ifEmpty { null },
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )
            categoryDao.upsert(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_CATEGORIES, entity.uuid, entity.version, now)
            entity
        }
    }

    suspend fun deleteCategory(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = categoryDao.getByUuid(uuid) ?: return@withTransaction

            // Cascade soft-delete sub-categories & budget items, null out transaction category_uuid
            for (sub in categoryDao.getSubCategoriesByCategory(uuid)) {
                categoryDao.softDeleteSubCategory(sub.uuid, now)
                outbox.recordDelete(SyncConstants.ENTITY_SUB_CATEGORIES, sub.uuid, sub.version, now)
            }
            for (item in budgetDao.getActiveItemsByCategory(uuid)) {
                budgetDao.softDeleteItem(item.uuid, now)
                outbox.recordDelete(SyncConstants.ENTITY_BUDGET_ITEMS, item.uuid, item.version, now)
            }
            for (tx in transactionDao.getActiveByCategory(uuid)) {
                transactionDao.upsert(tx.copy(categoryUuid = null, updatedAt = now))
                outbox.recordUpsert(SyncConstants.ENTITY_TRANSACTIONS, tx.uuid, tx.version, now)
            }

            categoryDao.softDelete(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_CATEGORIES, uuid, existing.version, now)
        }
    }

    suspend fun saveSubCategory(
        uuid: String? = null,
        categoryUuid: String,
        name: String,
        description: String? = null,
    ): SubCategoryEntity {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty() && cleanName.length <= 255) { "Sub-category name is required." }

        val now = SyncConstants.nowIsoUtc()
        return db.withTransaction {
            val existing = uuid?.let { categoryDao.getSubCategoryByUuid(it) }
            val entity = SubCategoryEntity(
                uuid = existing?.uuid ?: UUID.randomUUID().toString(),
                categoryUuid = categoryUuid,
                name = cleanName,
                description = description?.trim()?.ifEmpty { null },
                version = existing?.version ?: 0L,
                updatedAt = now,
                deletedAt = null,
            )
            categoryDao.upsertSubCategory(entity)
            outbox.recordUpsert(SyncConstants.ENTITY_SUB_CATEGORIES, entity.uuid, entity.version, now)
            entity
        }
    }

    suspend fun deleteSubCategory(uuid: String) {
        val now = SyncConstants.nowIsoUtc()
        db.withTransaction {
            val existing = categoryDao.getSubCategoryByUuid(uuid) ?: return@withTransaction
            for (item in budgetDao.getActiveItemsBySubCategory(uuid)) {
                budgetDao.upsertItem(item.copy(subCategoryUuid = null, updatedAt = now))
                outbox.recordUpsert(SyncConstants.ENTITY_BUDGET_ITEMS, item.uuid, item.version, now)
            }
            categoryDao.softDeleteSubCategory(uuid, now)
            outbox.recordDelete(SyncConstants.ENTITY_SUB_CATEGORIES, uuid, existing.version, now)
        }
    }
}
