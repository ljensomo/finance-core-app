package com.financecore.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.financecore.app.data.local.dao.BudgetDao
import com.financecore.app.data.local.dao.CategoryDao
import com.financecore.app.data.local.dao.RemoteApplyDao
import com.financecore.app.data.local.dao.SyncOutboxDao
import com.financecore.app.data.local.dao.TransactionDao
import com.financecore.app.data.local.dao.WishlistDao
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.SubCategoryEntity
import com.financecore.app.data.local.entity.SyncOutboxEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.data.local.entity.WishlistCategoryEntity
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.local.entity.WishlistGroupEntity
import com.financecore.app.data.local.entity.WishlistSavingEntity

@Database(
    entities = [
        CategoryEntity::class,
        SubCategoryEntity::class,
        BudgetEntity::class,
        BudgetItemEntity::class,
        WishlistGroupEntity::class,
        TransactionEntity::class,
        WishlistEntity::class,
        WishlistSavingEntity::class,
        WishlistCategoryEntity::class,
        SyncOutboxEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun transactionDao(): TransactionDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun syncOutboxDao(): SyncOutboxDao
    abstract fun remoteApplyDao(): RemoteApplyDao

    companion object {
        fun build(context: Context): FinanceDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                FinanceDatabase::class.java,
                "finance_core_offline.db"
            )
                .addCallback(SeedWishlistCategoriesCallback())
                .build()
        }
    }

    private class SeedWishlistCategoriesCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val seeds = listOf(
                Triple(1, "Personal Care & Wardrobe", 1 to "fa-solid fa-shirt"),
                Triple(2, "Tech & Gadgets", 1 to "fa-solid fa-laptop"),
                Triple(3, "Home & Living", 1 to "fa-solid fa-couch"),
                Triple(4, "Kitchen & Dining", 1 to "fa-solid fa-utensils"),
                Triple(5, "Health & Fitness", 1 to "fa-solid fa-dumbbell"),
                Triple(6, "Hobbies & Recreation", 1 to "fa-solid fa-guitar"),
                Triple(7, "Gifts & Events", 1 to "fa-solid fa-gift"),
                Triple(8, "Destinations & Trips", 2 to "fa-solid fa-map-location-dot"),
                Triple(9, "Flights & Transport", 2 to "fa-solid fa-plane"),
                Triple(10, "Accommodations", 2 to "fa-solid fa-hotel"),
                Triple(11, "Food & Dining", 2 to "fa-solid fa-bowl-food"),
                Triple(12, "Tours & Activities", 2 to "fa-solid fa-ticket"),
                Triple(13, "Travel Gear & Prep", 2 to "fa-solid fa-suitcase-rolling"),
            )
            seeds.forEach { (id, name, typeAndIcon) ->
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO wishlist_categories (id, name, type, icon, status, updated_at, deleted_at)
                    VALUES (?, ?, ?, ?, 1, NULL, NULL)
                    """.trimIndent(),
                    arrayOf<Any?>(id, name, typeAndIcon.first, typeAndIcon.second)
                )
            }
        }
    }
}
