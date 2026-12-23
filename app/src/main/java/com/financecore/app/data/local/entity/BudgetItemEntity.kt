package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "budget_items",
    indices = [
        Index(value = ["budget_uuid"]),
        Index(value = ["category_uuid"]),
        Index(value = ["sub_category_uuid"]),
        Index(value = ["deleted_at"]),
    ]
)
data class BudgetItemEntity(
    @PrimaryKey
    val uuid: String,
    @ColumnInfo(name = "budget_uuid")
    val budgetUuid: String,
    @ColumnInfo(name = "category_uuid")
    val categoryUuid: String,
    @ColumnInfo(name = "sub_category_uuid")
    val subCategoryUuid: String? = null,
    @ColumnInfo(name = "item_name")
    val itemName: String,
    val amount: Double,
    val description: String? = null,
    val tag: String? = null,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
