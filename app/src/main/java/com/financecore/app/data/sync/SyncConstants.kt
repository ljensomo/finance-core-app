package com.financecore.app.data.sync

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

object SyncConstants {
    const val ENTITY_CATEGORIES = "categories"
    const val ENTITY_SUB_CATEGORIES = "sub_categories"
    const val ENTITY_BUDGETS = "budgets"
    const val ENTITY_BUDGET_ITEMS = "budget_items"
    const val ENTITY_WISHLIST_GROUPS = "wishlist_groups"
    const val ENTITY_TRANSACTIONS = "transactions"
    const val ENTITY_WISHLISTS = "wishlists"
    const val ENTITY_WISHLIST_SAVINGS = "wishlist_savings"

    val ENTITY_ORDER = listOf(
        ENTITY_CATEGORIES,
        ENTITY_SUB_CATEGORIES,
        ENTITY_BUDGETS,
        ENTITY_BUDGET_ITEMS,
        ENTITY_WISHLIST_GROUPS,
        ENTITY_TRANSACTIONS,
        ENTITY_WISHLISTS,
        ENTITY_WISHLIST_SAVINGS,
    )

    const val OP_UPSERT = "upsert"
    const val OP_DELETE = "delete"

    fun nowIsoUtc(): String = Instant.now().toString()

    fun formatMoney(amount: Double): String =
        BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).toPlainString()
}
