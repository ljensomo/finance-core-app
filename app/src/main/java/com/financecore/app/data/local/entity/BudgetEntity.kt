package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "budgets",
    indices = [
        Index(value = ["status"]),
        Index(value = ["start_date"]),
        Index(value = ["deleted_at"]),
    ]
)
data class BudgetEntity(
    @PrimaryKey
    val uuid: String,
    @ColumnInfo(name = "budget_name")
    val budgetName: String,
    @ColumnInfo(name = "start_date")
    val startDate: String, // YYYY-MM-DD
    @ColumnInfo(name = "end_date")
    val endDate: String,   // YYYY-MM-DD
    val status: Int = 1,   // 1 = Active, 0 = Inactive
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
