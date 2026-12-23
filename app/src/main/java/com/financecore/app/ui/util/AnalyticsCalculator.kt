package com.financecore.app.ui.util

import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.TransactionEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class AnalyticsPeriod(
    val label: String,
    val comparisonTargetLabel: String,
) {
    THIS_MONTH("This Month", "last month"),
    LAST_MONTH("Last Month", "the prior month"),
    LAST_3_MONTHS("Last 3 Months", "the prior 3 months"),
    YEAR_TO_DATE("Year to Date", "same period last year"),
}

data class PeriodDateRange(
    val startDate: String,
    val endDate: String,
    val prevStartDate: String,
    val prevEndDate: String,
)

data class MonthlyComparisonBucket(
    val label: String,
    val yearMonth: String,
    val income: Double,
    val expense: Double,
)

data class CategorySpendingRow(
    val categoryUuid: String?,
    val category: CategoryEntity?,
    val categoryName: String,
    val amount: Double,
    val sharePercent: Double,
    val transactionCount: Int,
)

data class AnalyticsSummary(
    val period: AnalyticsPeriod,
    val range: PeriodDateRange,
    val totalIncome: Double,
    val totalExpense: Double,
    val netCashFlow: Double,
    val savingsRatePercent: Double?,
    val previousExpense: Double,
    val expenseDeltaPercent: Double?,
    val monthlyBuckets: List<MonthlyComparisonBucket>,
    val topExpenseCategories: List<CategorySpendingRow>,
    val transactionCount: Int,
)

object AnalyticsCalculator {

    private val shortMonthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.US)

    fun computeDateRange(
        period: AnalyticsPeriod,
        referenceDate: LocalDate = LocalDate.now(),
    ): PeriodDateRange {
        val currentYm = YearMonth.from(referenceDate)
        return when (period) {
            AnalyticsPeriod.THIS_MONTH -> {
                val prevYm = currentYm.minusMonths(1)
                PeriodDateRange(
                    startDate = currentYm.atDay(1).toString(),
                    endDate = currentYm.atEndOfMonth().toString(),
                    prevStartDate = prevYm.atDay(1).toString(),
                    prevEndDate = prevYm.atEndOfMonth().toString(),
                )
            }
            AnalyticsPeriod.LAST_MONTH -> {
                val targetYm = currentYm.minusMonths(1)
                val prevYm = targetYm.minusMonths(1)
                PeriodDateRange(
                    startDate = targetYm.atDay(1).toString(),
                    endDate = targetYm.atEndOfMonth().toString(),
                    prevStartDate = prevYm.atDay(1).toString(),
                    prevEndDate = prevYm.atEndOfMonth().toString(),
                )
            }
            AnalyticsPeriod.LAST_3_MONTHS -> {
                val startYm = currentYm.minusMonths(2)
                val prevEndYm = startYm.minusMonths(1)
                val prevStartYm = startYm.minusMonths(3)
                PeriodDateRange(
                    startDate = startYm.atDay(1).toString(),
                    endDate = currentYm.atEndOfMonth().toString(),
                    prevStartDate = prevStartYm.atDay(1).toString(),
                    prevEndDate = prevEndYm.atEndOfMonth().toString(),
                )
            }
            AnalyticsPeriod.YEAR_TO_DATE -> {
                val start = LocalDate.of(referenceDate.year, 1, 1)
                val prevStart = LocalDate.of(referenceDate.year - 1, 1, 1)
                val prevEnd = referenceDate.minusYears(1)
                PeriodDateRange(
                    startDate = start.toString(),
                    endDate = referenceDate.toString(),
                    prevStartDate = prevStart.toString(),
                    prevEndDate = prevEnd.toString(),
                )
            }
        }
    }

    fun calculate(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        period: AnalyticsPeriod,
        referenceDate: LocalDate = LocalDate.now(),
    ): AnalyticsSummary {
        val range = computeDateRange(period, referenceDate)
        val categoryMap = categories.associateBy { it.uuid }

        val periodTx = transactions.filter { tx ->
            tx.date >= range.startDate && tx.date <= range.endDate
        }
        val prevExpenseTx = transactions.filter { tx ->
            tx.type == 2 && tx.date >= range.prevStartDate && tx.date <= range.prevEndDate
        }

        val totalIncome = periodTx.asSequence().filter { it.type == 1 }.sumOf { it.amount }
        val totalExpense = periodTx.asSequence().filter { it.type == 2 }.sumOf { it.amount }
        val netCashFlow = totalIncome - totalExpense
        val savingsRatePercent = if (totalIncome > 0.0) {
            ((totalIncome - totalExpense) / totalIncome) * 100.0
        } else {
            null
        }

        val previousExpense = prevExpenseTx.sumOf { it.amount }
        val expenseDeltaPercent = if (previousExpense > 0.0) {
            ((totalExpense - previousExpense) / previousExpense) * 100.0
        } else {
            null
        }

        val startYm = YearMonth.parse(range.startDate.substring(0, 7))
        val endYm = YearMonth.parse(range.endDate.substring(0, 7))
        val buckets = mutableListOf<MonthlyComparisonBucket>()
        var cursor = startYm
        while (!cursor.isAfter(endYm)) {
            val ymPrefix = cursor.toString() // YYYY-MM
            var monthIncome = 0.0
            var monthExpense = 0.0
            for (tx in periodTx) {
                if (tx.date.startsWith(ymPrefix)) {
                    if (tx.type == 1) monthIncome += tx.amount else if (tx.type == 2) monthExpense += tx.amount
                }
            }
            buckets.add(
                MonthlyComparisonBucket(
                    label = cursor.format(shortMonthFormatter),
                    yearMonth = ymPrefix,
                    income = monthIncome,
                    expense = monthExpense,
                )
            )
            cursor = cursor.plusMonths(1)
        }

        val expenseByCategory = periodTx
            .filter { it.type == 2 }
            .groupBy { it.categoryUuid }
            .map { (catUuid, rows) ->
                val cat = catUuid?.let { categoryMap[it] }
                val sum = rows.sumOf { it.amount }
                val share = if (totalExpense > 0.0) (sum / totalExpense) * 100.0 else 0.0
                CategorySpendingRow(
                    categoryUuid = catUuid,
                    category = cat,
                    categoryName = cat?.name ?: "Uncategorized",
                    amount = sum,
                    sharePercent = share,
                    transactionCount = rows.size,
                )
            }
            .sortedByDescending { it.amount }

        return AnalyticsSummary(
            period = period,
            range = range,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netCashFlow = netCashFlow,
            savingsRatePercent = savingsRatePercent,
            previousExpense = previousExpense,
            expenseDeltaPercent = expenseDeltaPercent,
            monthlyBuckets = buckets,
            topExpenseCategories = expenseByCategory,
            transactionCount = periodTx.size,
        )
    }
}
