package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wishlists",
    indices = [
        Index(value = ["status"]),
        Index(value = ["wishlist_group_uuid"]),
        Index(value = ["expense_uuid"]),
        Index(value = ["deleted_at"]),
    ]
)
data class WishlistEntity(
    @PrimaryKey
    val uuid: String,
    val type: Int, // 1 = Purchase, 2 = Travel
    val item: String,
    val category: Int, // References wishlist_categories.id
    @ColumnInfo(name = "wishlist_category_id")
    val wishlistCategoryId: Int? = null,
    val priority: Int, // 1 = High, 2 = Medium, 3 = Low
    val status: Int,   // 1 = Saving, 2 = Ready, 3 = Done
    @ColumnInfo(name = "estimated_cost")
    val estimatedCost: Double,
    @ColumnInfo(name = "saved_amount")
    val savedAmount: Double = 0.0,
    @ColumnInfo(name = "actual_cost")
    val actualCost: Double? = null,
    @ColumnInfo(name = "target_date")
    val targetDate: String? = null,
    @ColumnInfo(name = "end_date")
    val endDate: String? = null,
    @ColumnInfo(name = "completed_at")
    val completedAt: String? = null,
    val notes: String? = null,
    @ColumnInfo(name = "wishlist_group_uuid")
    val wishlistGroupUuid: String? = null,
    @ColumnInfo(name = "expense_uuid")
    val expenseUuid: String? = null,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
