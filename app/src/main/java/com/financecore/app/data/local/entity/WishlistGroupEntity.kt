package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wishlist_groups",
    indices = [
        Index(value = ["is_active"]),
        Index(value = ["budget_uuid"]),
        Index(value = ["deleted_at"]),
    ]
)
data class WishlistGroupEntity(
    @PrimaryKey
    val uuid: String,
    val name: String,
    val type: Int? = null, // null = Mixed, 1 = Purchase, 2 = Travel
    @ColumnInfo(name = "target_date")
    val targetDate: String? = null,
    val notes: String? = null,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    @ColumnInfo(name = "budget_uuid")
    val budgetUuid: String? = null,
    @ColumnInfo(name = "category_uuid")
    val categoryUuid: String? = null,
    @ColumnInfo(name = "budget_item_uuid")
    val budgetItemUuid: String? = null,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
