package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["date"]),
        Index(value = ["type"]),
        Index(value = ["category_uuid"]),
        Index(value = ["budget_uuid"]),
        Index(value = ["budget_item_uuid"]),
        Index(value = ["deleted_at"]),
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val uuid: String,
    val type: Int, // 1 = Income, 2 = Expense
    val amount: Double,
    val date: String, // YYYY-MM-DD
    val description: String? = null,
    @ColumnInfo(name = "category_uuid")
    val categoryUuid: String? = null,
    @ColumnInfo(name = "budget_uuid")
    val budgetUuid: String? = null,
    @ColumnInfo(name = "budget_item_uuid")
    val budgetItemUuid: String? = null,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
