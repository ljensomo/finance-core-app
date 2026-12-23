package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["type"]),
        Index(value = ["deleted_at"]),
    ]
)
data class CategoryEntity(
    @PrimaryKey
    val uuid: String,
    val type: Int, // 1 = Income, 2 = Expense
    val name: String,
    val color: String? = null,
    val icon: String? = null,
    val description: String? = null,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
