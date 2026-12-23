package com.financecore.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.ui.FinanceUiState
import com.financecore.app.ui.components.AmountOutlinedTextField
import com.financecore.app.ui.components.CurrencyText
import com.financecore.app.ui.components.EmptyStateCard
import com.financecore.app.ui.components.LeadingIconBadge
import com.financecore.app.ui.components.LoadingStateView
import com.financecore.app.ui.components.SegmentedToggle
import com.financecore.app.ui.theme.financeColors
import com.financecore.app.ui.util.CategoryVisuals
import com.financecore.app.ui.util.CurrencyFormatter
import java.time.LocalDate

data class LedgerDrillFilter(
    val categoryUuid: String?,
    val isUncategorized: Boolean,
    val startDate: String,
    val endDate: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    state: FinanceUiState,
    drillFilter: LedgerDrillFilter? = null,
    onClearDrillFilter: () -> Unit = {},
    onSaveTransaction: (
        uuid: String?,
        type: Int,
        amount: Double,
        date: String,
        description: String?,
        categoryUuid: String?,
        budgetUuid: String?,
        budgetItemUuid: String?,
    ) -> Unit,
    onDeleteTransaction: (String) -> Unit,
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    var filterType by remember(drillFilter) { mutableStateOf(if (drillFilter != null) 2 else null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    val categoryMap = state.categories.associateBy { it.uuid }
    val baseTransactions = if (drillFilter == null) {
        state.transactions
    } else {
        state.transactions.filter { tx ->
            val inDateRange = tx.date >= drillFilter.startDate && tx.date <= drillFilter.endDate
            val matchesCategory = if (drillFilter.isUncategorized) {
                tx.categoryUuid == null
            } else {
                tx.categoryUuid == drillFilter.categoryUuid
            }
            inDateRange && matchesCategory
        }
    }

    val incomeCount = baseTransactions.count { it.type == 1 }
    val expenseCount = baseTransactions.count { it.type == 2 }
    val filtered = baseTransactions.filter { filterType == null || it.type == filterType }

    val filteredIncome = filtered.filter { it.type == 1 }.sumOf { it.amount }
    val filteredExpense = filtered.filter { it.type == 2 }.sumOf { it.amount }
    val filteredNet = filteredIncome - filteredExpense

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { Text("All (${baseTransactions.size})") },
                    )
                    FilterChip(
                        selected = filterType == 1,
                        onClick = { filterType = 1 },
                        label = { Text("Income ($incomeCount)") },
                    )
                    FilterChip(
                        selected = filterType == 2,
                        onClick = { filterType = 2 },
                        label = { Text("Expense ($expenseCount)") },
                    )
                }

                drillFilter?.let { activeDrill ->
                    val drillCatName = if (activeDrill.isUncategorized) {
                        "Uncategorized"
                    } else {
                        activeDrill.categoryUuid?.let { categoryMap[it]?.name } ?: "Category"
                    }
                    FilterChip(
                        selected = true,
                        onClick = onClearDrillFilter,
                        label = { Text("$drillCatName • ${activeDrill.startDate} to ${activeDrill.endDate}") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear filter",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }

                LedgerSummaryBar(
                    filterType = filterType,
                    count = filtered.size,
                    income = filteredIncome,
                    expense = filteredExpense,
                    net = filteredNet,
                )
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = when (filterType) {
                            1 -> "No income entries yet"
                            2 -> "No expense entries yet"
                            else -> "Your ledger is empty"
                        },
                        subtitle = "Tap Add Entry to record a transaction offline.",
                        actionLabel = "Add Entry",
                        onAction = { showAddDialog = true },
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.uuid }) { tx ->
                        val category = tx.categoryUuid?.let { categoryMap[it] }
                        TransactionRowCard(
                            tx = tx,
                            category = category,
                            onClick = { editingTransaction = tx },
                            onDeleteClick = { pendingDelete = tx },
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("Add Entry", fontWeight = FontWeight.SemiBold) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }

    if (showAddDialog) {
        TransactionEditorDialog(
            initial = null,
            categories = state.categories,
            budgets = state.budgets,
            initialType = filterType ?: 2,
            onDismiss = { showAddDialog = false },
            onSave = { type, amount, date, desc, catUuid, budgetUuid, budgetItemUuid ->
                onSaveTransaction(null, type, amount, date, desc, catUuid, budgetUuid, budgetItemUuid)
                showAddDialog = false
            },
            onDeleteRequested = null,
        )
    }

    editingTransaction?.let { target ->
        TransactionEditorDialog(
            initial = target,
            categories = state.categories,
            budgets = state.budgets,
            initialType = target.type,
            onDismiss = { editingTransaction = null },
            onSave = { type, amount, date, desc, catUuid, budgetUuid, budgetItemUuid ->
                onSaveTransaction(target.uuid, type, amount, date, desc, catUuid, budgetUuid, budgetItemUuid)
                editingTransaction = null
            },
            onDeleteRequested = {
                editingTransaction = null
                pendingDelete = target
            },
        )
    }

    pendingDelete?.let { target ->
        val isIncome = target.type == 1
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete transaction?") },
            text = {
                Text(
                    "Remove ${target.description?.takeIf { it.isNotBlank() } ?: "this entry"} (" +
                        "${CurrencyFormatter.formatSigned(target.amount, isPositive = isIncome)})? " +
                        "This change will also be queued for sync."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTransaction(target.uuid)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun LedgerSummaryBar(
    filterType: Int?,
    count: Int,
    income: Double,
    expense: Double,
    net: Double,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        if (filterType == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SummaryColumn(
                    label = "Income",
                    amount = CurrencyFormatter.format(income),
                    color = MaterialTheme.financeColors.income,
                    align = Alignment.Start,
                    modifier = Modifier.weight(1f),
                )
                SummaryColumn(
                    label = "Expense",
                    amount = CurrencyFormatter.format(expense),
                    color = MaterialTheme.financeColors.expense,
                    align = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                )
                SummaryColumn(
                    label = "Net",
                    amount = CurrencyFormatter.format(net),
                    color = if (net >= 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.financeColors.expense,
                    align = Alignment.End,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            val isIncome = filterType == 1
            val total = if (isIncome) income else expense
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (isIncome) "Total Income" else "Total Expenses",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$count ${if (count == 1) "entry" else "entries"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CurrencyText(
                    text = CurrencyFormatter.format(total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isIncome) MaterialTheme.financeColors.income else MaterialTheme.financeColors.expense,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    amount: String,
    color: androidx.compose.ui.graphics.Color,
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
            text = amount,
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
private fun TransactionRowCard(
    tx: TransactionEntity,
    category: CategoryEntity?,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val isIncome = tx.type == 1
    val categoryName = category?.name ?: "Uncategorized"
    val accentColor = if (isIncome) MaterialTheme.financeColors.income else MaterialTheme.financeColors.expense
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
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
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
                color = accentColor,
                textAlign = TextAlign.End,
            )
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete transaction",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditorDialog(
    initial: TransactionEntity?,
    categories: List<CategoryEntity>,
    budgets: List<BudgetEntity> = emptyList(),
    initialType: Int = 2,
    onDismiss: () -> Unit,
    onSave: (
        type: Int,
        amount: Double,
        date: String,
        desc: String?,
        catUuid: String?,
        budgetUuid: String?,
        budgetItemUuid: String?,
    ) -> Unit,
    onDeleteRequested: (() -> Unit)? = null,
) {
    var type by remember(initial) { mutableStateOf(initial?.type ?: if (initialType == 1) 1 else 2) }
    var descText by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var amountText by remember(initial) {
        mutableStateOf(initial?.let { CurrencyFormatter.formatEditable(it.amount) } ?: "")
    }
    var dateText by remember(initial) { mutableStateOf(initial?.date ?: LocalDate.now().toString()) }
    var showDescError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }
    var showDateError by remember { mutableStateOf(false) }

    val matchingCategories = categories.filter { it.type == type }
    var selectedCategory by remember(initial, type, categories) {
        val current = initial?.categoryUuid?.let { uuid -> matchingCategories.firstOrNull { it.uuid == uuid } }
        mutableStateOf(current ?: matchingCategories.firstOrNull())
    }
    var categoryExpanded by remember { mutableStateOf(false) }

    val activeBudgets = budgets.filter { it.status == 1 || it.uuid == initial?.budgetUuid }
    var selectedBudget by remember(initial, budgets) {
        mutableStateOf(initial?.budgetUuid?.let { bUuid -> activeBudgets.firstOrNull { it.uuid == bUuid } })
    }
    var budgetExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "New Transaction" else "Edit Transaction",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SegmentedToggle(
                    options = listOf("Expense", "Income"),
                    selectedIndex = if (type == 2) 0 else 1,
                    onSelect = { idx ->
                        type = if (idx == 0) 2 else 1
                        if (type == 1) {
                            selectedBudget = null
                        }
                    },
                )

                OutlinedTextField(
                    value = descText,
                    onValueChange = {
                        descText = it
                        showDescError = false
                    },
                    label = { Text("Title / Description") },
                    placeholder = { Text("e.g. Groceries, Salary") },
                    singleLine = true,
                    isError = showDescError,
                    supportingText = if (showDescError) ({ Text("Please enter a title or description") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )

                AmountOutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        showAmountError = false
                    },
                    label = "Amount",
                    isError = showAmountError,
                    errorText = "Enter a valid amount greater than 0",
                )

                OutlinedTextField(
                    value = dateText,
                    onValueChange = {
                        dateText = it
                        showDateError = false
                    },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    isError = showDateError,
                    supportingText = if (showDateError) ({ Text("Enter a valid YYYY-MM-DD date") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = {
                        if (matchingCategories.isNotEmpty()) {
                            categoryExpanded = !categoryExpanded
                        }
                    },
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "No matching categories",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = {
                            if (matchingCategories.isNotEmpty()) {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                    ) {
                        matchingCategories.forEach { cat ->
                            val badge = CategoryVisuals.resolveBadgeStyle(category = cat, fallbackType = type)
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = badge.icon,
                                        contentDescription = null,
                                        tint = badge.contentColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                },
                            )
                        }
                    }
                }

                if (type == 2 && activeBudgets.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = budgetExpanded,
                        onExpandedChange = { budgetExpanded = !budgetExpanded },
                    ) {
                        OutlinedTextField(
                            value = selectedBudget?.budgetName ?: "Unallocated (No budget)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Budget (optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = budgetExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                        )
                        ExposedDropdownMenu(
                            expanded = budgetExpanded,
                            onDismissRequest = { budgetExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Unallocated (No budget)") },
                                onClick = {
                                    selectedBudget = null
                                    budgetExpanded = false
                                },
                            )
                            activeBudgets.forEach { budget ->
                                DropdownMenuItem(
                                    text = { Text(budget.budgetName) },
                                    onClick = {
                                        selectedBudget = budget
                                        budgetExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                if (onDeleteRequested != null) {
                    TextButton(
                        onClick = onDeleteRequested,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Delete Transaction")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedDesc = descText.trim()
                    val amount = CurrencyFormatter.parseInput(amountText)
                    val cleanDate = dateText.trim()
                    val parsedDate = runCatching { LocalDate.parse(cleanDate) }.getOrNull()

                    if (trimmedDesc.isBlank()) showDescError = true
                    if (amount == null || amount <= 0.0) showAmountError = true
                    if (parsedDate == null) showDateError = true
                    if (trimmedDesc.isBlank() || amount == null || amount <= 0.0 || parsedDate == null) {
                        return@Button
                    }

                    val keptBudgetUuid = if (type == 2) selectedBudget?.uuid else null
                    val keptBudgetItemUuid = if (type == 2 && keptBudgetUuid != null && keptBudgetUuid == initial?.budgetUuid) {
                        initial.budgetItemUuid
                    } else {
                        null
                    }
                    onSave(
                        type,
                        amount,
                        cleanDate,
                        trimmedDesc,
                        selectedCategory?.uuid,
                        keptBudgetUuid,
                        keptBudgetItemUuid,
                    )
                },
            ) {
                Text(if (initial == null) "Save Entry" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
