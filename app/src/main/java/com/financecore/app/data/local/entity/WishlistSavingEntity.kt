package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wishlist_savings",
    indices = [
        Index(value = ["wishlist_uuid"]),
        Index(value = ["deleted_at"]),
    ]
)
data class WishlistSavingEntity(
    @PrimaryKey
    val uuid: String,
    @ColumnInfo(name = "wishlist_uuid")
    val wishlistUuid: String,
    val amount: Double,
    val remarks: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: String,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
