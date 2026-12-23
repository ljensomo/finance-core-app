package com.financecore.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.ui.FinanceUiState
import com.financecore.app.ui.components.CurrencyText
import com.financecore.app.ui.components.EmptyStateCard
import com.financecore.app.ui.components.LeadingIconBadge
import com.financecore.app.ui.components.LoadingStateView
import com.financecore.app.ui.components.SectionHeader
import com.financecore.app.ui.components.StatusPill
import com.financecore.app.ui.theme.financeColors
import com.financecore.app.ui.util.CategoryVisuals
import com.financecore.app.ui.util.CurrencyFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: FinanceUiState,
    onOpenLedger: () -> Unit = {},
    onOpenBudgets: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onTransactionClick: (TransactionEntity) -> Unit = {},
    onSyncNow: () -> Unit = {},
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    val totalIncome = state.transactions.filter { it.type == 1 }.sumOf { it.amount }
    val totalExpense = state.transactions.filter { it.type == 2 }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense
    val categoryMap = state.categories.associateBy { it.uuid }
    val activeBudgets = state.budgets.filter { it.status == 1 }
    val recentTransactions = state.transactions.take(8)
    val isPaired = !state.syncPrefs.authToken.isNullOrBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            NetBalanceHeroCard(
                netBalance = netBalance,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                isPaired = isPaired,
                pendingCount = state.pendingSyncCount,
                onSyncBadgeClick = onOpenSettings,
            )
        }

        if (state.pendingSyncCount > 0 || state.isSyncing) {
            item {
                PendingSyncBanner(
                    pendingCount = state.pendingSyncCount,
                    isPaired = isPaired,
                    isSyncing = state.isSyncing,
                    onAction = if (isPaired) onSyncNow else onOpenSettings,
                )
            }
        }

        item {
            SectionHeader(
                title = "Active Budgets",
                badgeText = activeBudgets.size.toString(),
                actionLabel = "Manage",
                onAction = onOpenBudgets,
            )
        }

        if (activeBudgets.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No active budgets",
                    subtitle = "Create a budget to track planned spending against actual expenses.",
                    actionLabel = "Create Budget",
                    onAction = onOpenBudgets,
                )
            }
        } else {
            items(activeBudgets, key = { it.uuid }) { budget ->
                val planned = state.budgetItems
                    .filter { it.budgetUuid == budget.uuid }
                    .sumOf { it.amount }
                val actual = state.transactions
                    .filter { it.type == 2 && it.date >= budget.startDate && it.date <= budget.endDate }
                    .sumOf { it.amount }
                ActiveBudgetCard(
                    budget = budget,
                    planned = planned,
                    actual = actual,
                    onClick = onOpenBudgets,
                )
            }
        }

        item {
            SectionHeader(
                title = "Recent Activity",
                badgeText = state.transactions.size.toString(),
                actionLabel = "View All",
                onAction = onOpenLedger,
            )
        }

        if (recentTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "No transactions yet",
                    subtitle = "Record your income and expenses offline—they'll sync whenever you're ready.",
                    actionLabel = "Add Entry",
                    onAction = onOpenLedger,
                )
            }
        } else {
            items(recentTransactions, key = { it.uuid }) { tx ->
                val category = tx.categoryUuid?.let { categoryMap[it] }
                RecentTransactionCard(
                    tx = tx,
                    category = category,
                    onClick = { onTransactionClick(tx) },
                )
            }
        }
    }
}

@Composable
private fun NetBalanceHeroCard(
    netBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    isPaired: Boolean,
    pendingCount: Int,
    onSyncBadgeClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Net Balance",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
                val statusLabel = when {
                    pendingCount > 0 -> "$pendingCount pending"
                    isPaired -> "Synced"
                    else -> "Offline"
                }
                val statusIcon = when {
                    pendingCount > 0 -> Icons.Rounded.CloudUpload
                    isPaired -> Icons.Rounded.CloudDone
                    else -> Icons.Rounded.CloudOff
                }
                StatusPill(
                    label = statusLabel,
                    containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = statusIcon,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSyncBadgeClick),
                )
            }

            Spacer(Modifier.height(8.dp))

            CurrencyText(
                text = CurrencyFormatter.format(netBalance),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HeroStatColumn(
                    label = "Income",
                    amount = CurrencyFormatter.format(totalIncome),
                    isIncome = true,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .align(Alignment.CenterVertically)
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)),
                )
                HeroStatColumn(
                    label = "Expenses",
                    amount = CurrencyFormatter.format(totalExpense),
                    isIncome = false,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroStatColumn(
    label: String,
    amount: String,
    isIncome: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
            )
        }
        Spacer(Modifier.height(4.dp))
        CurrencyText(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start,
        )
    }
}

@Composable
private fun PendingSyncBanner(
    pendingCount: Int,
    isPaired: Boolean,
    isSyncing: Boolean,
    onAction: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LeadingIconBadge(
                icon = Icons.Rounded.CloudUpload,
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSyncing) {
                        "Syncing offline changes..."
                    } else {
                        "$pendingCount offline change${if (pendingCount == 1) "" else "s"} ready"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = if (isPaired) "Tap to push & pull with your LAN server" else "Pair your Laravel server to sync",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
            Button(
                onClick = onAction,
                enabled = !isSyncing,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(if (isPaired) "Sync" else "Pair")
                }
            }
        }
    }
}

@Composable
private fun ActiveBudgetCard(
    budget: BudgetEntity,
    planned: Double,
    actual: Double,
    onClick: () -> Unit,
) {
    val ratio = if (planned > 0.0) (actual / planned).toFloat() else 0f
    val clampedProgress = ratio.coerceIn(0f, 1f)
    val percent = (ratio * 100f).roundToInt()
    val remaining = planned - actual
    val isOver = planned > 0.0 && actual > planned
    val isWarning = !isOver && ratio >= 0.85f

    val accentColor = when {
        isOver -> MaterialTheme.financeColors.expense
        isWarning -> MaterialTheme.financeColors.warning
        else -> MaterialTheme.colorScheme.primary
    }
    val pillContainer = when {
        isOver -> MaterialTheme.financeColors.expenseContainer
        isWarning -> MaterialTheme.financeColors.warningContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = budget.budgetName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${budget.startDate} to ${budget.endDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    label = if (isOver) "Over $percent%" else "$percent% used",
                    containerColor = pillContainer,
                    contentColor = accentColor,
                )
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = clampedProgress,
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Spent of ${CurrencyFormatter.format(planned)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(actual),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isOver) "Over budget" else "Remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOver) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(abs(remaining)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isOver) accentColor else MaterialTheme.financeColors.income,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionCard(
    tx: TransactionEntity,
    category: CategoryEntity?,
    onClick: () -> Unit,
) {
    val isIncome = tx.type == 1
    val categoryName = category?.name ?: "Uncategorized"
    val amountColor: Color = if (isIncome) {
        MaterialTheme.financeColors.income
    } else {
        MaterialTheme.financeColors.expense
    }
    val badgeStyle = CategoryVisuals.resolveBadgeStyle(category = category, fallbackType = tx.type)

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    text = tx.description?.takeIf { it.isNotBlank() } ?: categoryName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$categoryName • ${tx.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            CurrencyText(
                text = CurrencyFormatter.formatSigned(tx.amount, isPositive = isIncome),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                textAlign = TextAlign.End,
            )
        }
    }
}
