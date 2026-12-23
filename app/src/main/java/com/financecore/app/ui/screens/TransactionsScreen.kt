package com.financecore.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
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
import com.financecore.app.ui.util.CurrencyFormatter
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    state: FinanceUiState,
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

    var filterType by remember { mutableStateOf<Int?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    val categoryMap = state.categories.associateBy { it.uuid }
    val incomeCount = state.transactions.count { it.type == 1 }
    val expenseCount = state.transactions.count { it.type == 2 }
    val filtered = state.transactions.filter { filterType == null || it.type == filterType }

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
                        label = { Text("All (${state.transactions.size})") },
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.uuid }) { tx ->
                        val catName = tx.categoryUuid?.let { categoryMap[it]?.name } ?: "Uncategorized"
                        TransactionRowCard(
                            tx = tx,
                            categoryName = catName,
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
        AddTransactionDialog(
            categories = state.categories,
            initialType = filterType ?: 2,
            onDismiss = { showAddDialog = false },
            onSave = { type, amount, date, desc, catUuid ->
                onSaveTransaction(null, type, amount, date, desc, catUuid, null, null)
                showAddDialog = false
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
    categoryName: String,
    onDeleteClick: () -> Unit,
) {
    val isIncome = tx.type == 1
    val accentColor = if (isIncome) MaterialTheme.financeColors.income else MaterialTheme.financeColors.expense
    val badgeBg = if (isIncome) MaterialTheme.financeColors.incomeContainer else MaterialTheme.financeColors.expenseContainer

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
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
                icon = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                containerColor = badgeBg,
                contentColor = accentColor,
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
private fun AddTransactionDialog(
    categories: List<CategoryEntity>,
    initialType: Int,
    onDismiss: () -> Unit,
    onSave: (type: Int, amount: Double, date: String, desc: String?, catUuid: String?) -> Unit,
) {
    var type by remember { mutableStateOf(if (initialType == 1) 1 else 2) }
    var amountText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var descText by remember { mutableStateOf("") }
    var showAmountError by remember { mutableStateOf(false) }

    val matchingCategories = categories.filter { it.type == type }
    var selectedCategory by remember(type, categories) { mutableStateOf(matchingCategories.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Transaction", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SegmentedToggle(
                    options = listOf("Expense", "Income"),
                    selectedIndex = if (type == 2) 0 else 1,
                    onSelect = { idx -> type = if (idx == 0) 2 else 1 },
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
                    onValueChange = { dateText = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = {
                        if (matchingCategories.isNotEmpty()) {
                            dropdownExpanded = !dropdownExpanded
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
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                    ) {
                        matchingCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategory = cat
                                    dropdownExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = descText,
                    onValueChange = { descText = it },
                    label = { Text("Description (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = CurrencyFormatter.parseInput(amountText)
                    if (amount == null || amount <= 0.0) {
                        showAmountError = true
                        return@Button
                    }
                    onSave(type, amount, dateText.trim(), descText.trim().ifBlank { null }, selectedCategory?.uuid)
                },
            ) {
                Text("Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
