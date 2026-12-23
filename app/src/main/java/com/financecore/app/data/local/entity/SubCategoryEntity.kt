package com.financecore.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sub_categories",
    indices = [
        Index(value = ["category_uuid"]),
        Index(value = ["deleted_at"]),
    ]
)
data class SubCategoryEntity(
    @PrimaryKey
    val uuid: String,
    @ColumnInfo(name = "category_uuid")
    val categoryUuid: String,
    val name: String,
    val description: String? = null,
    val version: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: String? = null,
)
