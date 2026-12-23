package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist_categories")
data class WishlistCategoryEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val type: Int, // 1 = Purchase, 2 = Travel
    val icon: String? = null,
    val status: Int = 1,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String? = null,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
