package com.financecore.app

import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.ui.util.AnalyticsCalculator
import com.financecore.app.ui.util.AnalyticsPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class AnalyticsCalculatorTest {

    private fun tx(
        uuid: String,
        type: Int,
        amount: Double,
        date: String,
        categoryUuid: String? = null,
    ) = TransactionEntity(
        uuid = uuid,
        type = type,
        amount = amount,
        date = date,
        categoryUuid = categoryUuid,
        updatedAt = "2026-12-23T00:00:00Z",
    )

    @Test
    fun calculates_income_expense_net_savings_rate_and_previous_period_delta() {
        val ref = LocalDate.of(2026, 12, 23)
        val food = CategoryEntity(
            uuid = "cat-food",
            type = 2,
            name = "Food",
            updatedAt = "2026-12-23T00:00:00Z",
        )
        val transport = CategoryEntity(
            uuid = "cat-trans",
            type = 2,
            name = "Transport",
            updatedAt = "2026-12-23T00:00:00Z",
        )

        val txs = listOf(
            // Current month (Dec 2026)
            tx("t1", 1, 10000.0, "2026-12-01"),
            tx("t2", 2, 3000.0, "2026-12-05", "cat-food"),
            tx("t3", 2, 1000.0, "2026-12-10", "cat-trans"),
            // Previous month (Nov 2026)
            tx("t4", 2, 5000.0, "2026-11-15", "cat-food"),
        )

        val summary = AnalyticsCalculator.calculate(
            transactions = txs,
            categories = listOf(food, transport),
            period = AnalyticsPeriod.THIS_MONTH,
            referenceDate = ref,
        )

        assertEquals(10000.0, summary.totalIncome, 0.001)
        assertEquals(4000.0, summary.totalExpense, 0.001)
        assertEquals(6000.0, summary.netCashFlow, 0.001)
        assertEquals(60.0, summary.savingsRatePercent ?: 0.0, 0.001)
        assertEquals(5000.0, summary.previousExpense, 0.001)
        // (4000 - 5000) / 5000 = -20%
        assertEquals(-20.0, summary.expenseDeltaPercent ?: 0.0, 0.001)

        assertEquals(2, summary.topExpenseCategories.size)
        assertEquals("Food", summary.topExpenseCategories[0].categoryName)
        assertEquals(75.0, summary.topExpenseCategories[0].sharePercent, 0.001)
        assertEquals("Transport", summary.topExpenseCategories[1].categoryName)
        assertEquals(25.0, summary.topExpenseCategories[1].sharePercent, 0.001)
    }

    @Test
    fun handles_zero_income_and_multi_month_buckets_cleanly() {
        val ref = LocalDate.of(2026, 12, 23)
        val txs = listOf(
            tx("t1", 2, 500.0, "2026-10-12"),
            tx("t2", 2, 700.0, "2026-12-03"),
        )

        val summary = AnalyticsCalculator.calculate(
            transactions = txs,
            categories = emptyList(),
            period = AnalyticsPeriod.LAST_3_MONTHS,
            referenceDate = ref,
        )

        assertNull(summary.savingsRatePercent)
        assertNull(summary.expenseDeltaPercent)
        assertEquals(3, summary.monthlyBuckets.size)
        assertEquals("Oct", summary.monthlyBuckets[0].label)
        assertEquals(500.0, summary.monthlyBuckets[0].expense, 0.001)
        assertEquals("Nov", summary.monthlyBuckets[1].label)
        assertEquals(0.0, summary.monthlyBuckets[1].expense, 0.001)
        assertEquals("Dec", summary.monthlyBuckets[2].label)
        assertEquals(700.0, summary.monthlyBuckets[2].expense, 0.001)
        assertEquals("Uncategorized", summary.topExpenseCategories.first().categoryName)
    }
}
