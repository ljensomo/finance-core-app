package com.financecore.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.financecore.app.ui.FinanceUiState
import com.financecore.app.ui.components.CurrencyText
import com.financecore.app.ui.components.EmptyStateCard
import com.financecore.app.ui.components.LeadingIconBadge
import com.financecore.app.ui.components.LoadingStateView
import com.financecore.app.ui.components.SectionHeader
import com.financecore.app.ui.components.StatusPill
import com.financecore.app.ui.theme.financeColors
import com.financecore.app.ui.util.AnalyticsCalculator
import com.financecore.app.ui.util.AnalyticsPeriod
import com.financecore.app.ui.util.AnalyticsSummary
import com.financecore.app.ui.util.CategorySpendingRow
import com.financecore.app.ui.util.CategoryVisuals
import com.financecore.app.ui.util.CurrencyFormatter
import com.financecore.app.ui.util.MonthlyComparisonBucket
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    state: FinanceUiState,
    onCategoryDrillDown: (categoryUuid: String?, startDate: String, endDate: String) -> Unit,
    onOpenLedger: () -> Unit,
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    var selectedPeriod by remember { mutableStateOf(AnalyticsPeriod.THIS_MONTH) }

    val summary = remember(state.transactions, state.categories, selectedPeriod) {
        AnalyticsCalculator.calculate(
            transactions = state.transactions,
            categories = state.categories,
            period = selectedPeriod,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnalyticsPeriod.values().forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text(period.label) },
                    )
                }
            }
        }

        item {
            IncomeVsExpenseSummaryCard(summary = summary)
        }

        item {
            SavingsAndPacingCard(summary = summary)
        }

        item {
            SectionHeader(
                title = "Top Expense Categories",
                badgeText = summary.topExpenseCategories.size.toString(),
            )
        }

        if (summary.topExpenseCategories.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.BarChart,
                    title = "No expenses in ${selectedPeriod.label.lowercase(Locale.ROOT)}",
                    subtitle = "Record expenses in the Ledger or pick a wider date range to inspect category shares.",
                    actionLabel = "Open Ledger",
                    onAction = onOpenLedger,
                )
            }
        } else {
            items(summary.topExpenseCategories, key = { it.categoryUuid ?: "UNCATEGORIZED" }) { row ->
                CategoryBreakdownRowCard(
                    row = row,
                    onClick = {
                        onCategoryDrillDown(
                            row.categoryUuid,
                            summary.range.startDate,
                            summary.range.endDate,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun IncomeVsExpenseSummaryCard(summary: AnalyticsSummary) {
    val incomeColor = MaterialTheme.financeColors.income
    val expenseColor = MaterialTheme.financeColors.expense
    val netColor = if (summary.netCashFlow >= 0.0) incomeColor else expenseColor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Income vs. Expense",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${summary.range.startDate} to ${summary.range.endDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    label = "${summary.transactionCount} tx",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MetricCol(
                    label = "Total Income",
                    value = CurrencyFormatter.format(summary.totalIncome),
                    color = incomeColor,
                    align = Alignment.Start,
                    modifier = Modifier.weight(1f),
                )
                MetricCol(
                    label = "Total Expenses",
                    value = CurrencyFormatter.format(summary.totalExpense),
                    color = expenseColor,
                    align = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                )
                MetricCol(
                    label = "Net Cash Flow",
                    value = CurrencyFormatter.format(summary.netCashFlow),
                    color = netColor,
                    align = Alignment.End,
                    modifier = Modifier.weight(1f),
                )
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChartLegendItem(color = incomeColor, label = "Income")
                ChartLegendItem(color = expenseColor, label = "Expense")
            }

            if (summary.monthlyBuckets.size <= 1) {
                SinglePeriodComparisonBars(
                    income = summary.totalIncome,
                    expense = summary.totalExpense,
                    incomeColor = incomeColor,
                    expenseColor = expenseColor,
                )
            } else {
                MonthlyGroupedBarChart(
                    buckets = summary.monthlyBuckets,
                    incomeColor = incomeColor,
                    expenseColor = expenseColor,
                )
            }
        }
    }
}

@Composable
private fun MetricCol(
    label: String,
    value: String,
    color: Color,
    align: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = align) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        CurrencyText(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            textAlign = when (align) {
                Alignment.Start -> TextAlign.Start
                Alignment.CenterHorizontally -> TextAlign.Center
                else -> TextAlign.End
            },
        )
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SinglePeriodComparisonBars(
    income: Double,
    expense: Double,
    incomeColor: Color,
    expenseColor: Color,
) {
    val maxVal = maxOf(income, expense, 1.0)
    val incomeFraction = (income / maxVal).toFloat().coerceIn(0f, 1f)
    val expenseFraction = (expense / maxVal).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalBarRow(
            label = "Income",
            formattedAmount = CurrencyFormatter.format(income),
            fraction = incomeFraction,
            color = incomeColor,
        )
        HorizontalBarRow(
            label = "Expense",
            formattedAmount = CurrencyFormatter.format(expense),
            fraction = expenseFraction,
            color = expenseColor,
        )
    }
}

@Composable
private fun HorizontalBarRow(
    label: String,
    formattedAmount: String,
    fraction: Float,
    color: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CurrencyText(
                text = formattedAmount,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
                textAlign = TextAlign.End,
            )
        }
        LinearProgressIndicator(
            progress = fraction,
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
        )
    }
}

@Composable
private fun MonthlyGroupedBarChart(
    buckets: List<MonthlyComparisonBucket>,
    incomeColor: Color,
    expenseColor: Color,
) {
    val maxVal = buckets.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1.0) ?: 1.0
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val needsScroll = buckets.size > 6
    val columnModifier = if (needsScroll) {
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxWidth()
    }

    Box(modifier = columnModifier) {
        val chartWidthModifier = if (needsScroll) {
            Modifier.width((buckets.size * 52).dp)
        } else {
            Modifier.fillMaxWidth()
        }

        Column(modifier = chartWidthModifier) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
            ) {
                val h = size.height
                val w = size.width

                // Subtle horizontal reference lines at 25%, 50%, 75%, 100%
                listOf(0f, 0.33f, 0.66f, 1f).forEach { lineRatio ->
                    val y = h - (h * lineRatio)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val slotWidth = w / buckets.size.coerceAtLeast(1)
                val barWidth = (slotWidth * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())
                val gap = 4.dp.toPx()

                buckets.forEachIndexed { idx, bucket ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val incH = ((bucket.income / maxVal).toFloat().coerceIn(0f, 1f)) * (h - 6.dp.toPx())
                    val expH = ((bucket.expense / maxVal).toFloat().coerceIn(0f, 1f)) * (h - 6.dp.toPx())

                    if (incH > 0f) {
                        drawRoundRect(
                            color = incomeColor,
                            topLeft = Offset(centerX - barWidth - gap / 2f, h - incH),
                            size = Size(barWidth, incH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                    if (expH > 0f) {
                        drawRoundRect(
                            color = expenseColor,
                            topLeft = Offset(centerX + gap / 2f, h - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                buckets.forEach { bucket ->
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsAndPacingCard(summary: AnalyticsSummary) {
    val savingsRate = summary.savingsRatePercent
    val isPositiveRate = savingsRate != null && savingsRate >= 0.0
    val rateBadgeColor = when {
        savingsRate == null -> MaterialTheme.colorScheme.onSurfaceVariant
        isPositiveRate -> MaterialTheme.financeColors.income
        else -> MaterialTheme.financeColors.expense
    }
    val rateBadgeBg = when {
        savingsRate == null -> MaterialTheme.colorScheme.surfaceVariant
        isPositiveRate -> MaterialTheme.financeColors.incomeContainer
        else -> MaterialTheme.financeColors.expenseContainer
    }
    val rateText = savingsRate?.let { String.format(Locale.US, "%.1f%%", it) } ?: "N/A"

    val delta = summary.expenseDeltaPercent
    val pacingIcon = when {
        delta == null -> Icons.Rounded.Savings
        delta <= 0.0 -> Icons.Rounded.TrendingDown
        else -> Icons.Rounded.TrendingUp
    }
    val comparisonText = when {
        delta == null && summary.totalExpense == 0.0 && summary.previousExpense == 0.0 ->
            "No expenses recorded in this period or ${summary.period.comparisonTargetLabel}."
        delta == null ->
            "No expenses recorded in ${summary.period.comparisonTargetLabel} for comparison."
        abs(delta) < 0.05 ->
            "Expenses are on par with ${summary.period.comparisonTargetLabel} (${CurrencyFormatter.format(summary.previousExpense)})."
        delta < 0.0 ->
            String.format(
                Locale.US,
                "Expenses are %.1f%% lower than %s (%s).",
                abs(delta),
                summary.period.comparisonTargetLabel,
                CurrencyFormatter.format(summary.previousExpense),
            )
        else ->
            String.format(
                Locale.US,
                "Expenses are %.1f%% higher than %s (%s).",
                delta,
                summary.period.comparisonTargetLabel,
                CurrencyFormatter.format(summary.previousExpense),
            )
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LeadingIconBadge(
                        icon = Icons.Rounded.Savings,
                        containerColor = rateBadgeBg,
                        contentColor = rateBadgeColor,
                    )
                    Column {
                        Text(
                            text = "Savings Rate",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (savingsRate == null) {
                                "Add income entries to compute rate"
                            } else if (isPositiveRate) {
                                "Portion of income retained"
                            } else {
                                "Spending exceeded income"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusPill(
                    label = rateText,
                    containerColor = rateBadgeBg,
                    contentColor = rateBadgeColor,
                )
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = pacingIcon,
                    contentDescription = null,
                    tint = when {
                        delta == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        delta <= 0.0 -> MaterialTheme.financeColors.income
                        else -> MaterialTheme.financeColors.expense
                    },
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = comparisonText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRowCard(
    row: CategorySpendingRow,
    onClick: () -> Unit,
) {
    val badgeStyle = CategoryVisuals.resolveBadgeStyle(category = row.category, fallbackType = 2)
    val shareFraction = (row.sharePercent / 100.0).toFloat().coerceIn(0f, 1f)
    val shareLabel = String.format(Locale.US, "%.1f%%", row.sharePercent)

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LeadingIconBadge(
                    icon = badgeStyle.icon,
                    containerColor = badgeStyle.containerColor,
                    contentColor = badgeStyle.contentColor,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.categoryName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${row.transactionCount} ${if (row.transactionCount == 1) "entry" else "entries"} • $shareLabel of expenses",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                CurrencyText(
                    text = CurrencyFormatter.format(row.amount),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "View in Ledger",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }

            LinearProgressIndicator(
                progress = shareFraction,
                color = badgeStyle.contentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )
        }
    }
}
