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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.ui.FinanceUiState
import com.financecore.app.ui.components.AmountOutlinedTextField
import com.financecore.app.ui.components.CurrencyText
import com.financecore.app.ui.components.EmptyStateCard
import com.financecore.app.ui.components.LeadingIconBadge
import com.financecore.app.ui.components.LoadingStateView
import com.financecore.app.ui.components.SegmentedToggle
import com.financecore.app.ui.components.StatusPill
import com.financecore.app.ui.theme.financeColors
import com.financecore.app.ui.util.CurrencyFormatter
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    state: FinanceUiState,
    onSaveCategory: (uuid: String?, type: Int, name: String, color: String?, description: String?) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBudget: (uuid: String?, name: String, startDate: String, endDate: String, status: Int) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onSaveBudgetItem: (uuid: String?, budgetUuid: String, categoryUuid: String, itemName: String, amount: Double, tag: String?) -> Unit,
    onDeleteBudgetItem: (String) -> Unit,
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    var selectedSection by remember { mutableStateOf(0) } // 0 = Budgets, 1 = Categories
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var addItemForBudgetUuid by remember { mutableStateOf<String?>(null) }
    var budgetToDelete by remember { mutableStateOf<BudgetEntity?>(null) }
    var categoryToDelete by remember { mutableStateOf<CategoryEntity?>(null) }

    val categoryMap = state.categories.associateBy { it.uuid }
    val totalActivePlanned = state.budgets
        .filter { it.status == 1 }
        .sumOf { budget -> state.budgetItems.filter { it.budgetUuid == budget.uuid }.sumOf { it.amount } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                SegmentedToggle(
                    options = listOf(
                        "Budgets (${state.budgets.size})",
                        "Categories (${state.categories.size})",
                    ),
                    selectedIndex = selectedSection,
                    onSelect = { selectedSection = it },
                )
            }

            if (selectedSection == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.budgets.isNotEmpty()) {
                        item {
                            BudgetsOverviewCard(
                                activeCount = state.budgets.count { it.status == 1 },
                                totalCount = state.budgets.size,
                                totalPlanned = totalActivePlanned,
                            )
                        }
                    }

                    if (state.budgets.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                title = "No budgets created yet",
                                subtitle = "Set a monthly or custom date-range budget and add planned line items.",
                                actionLabel = "New Budget",
                                onAction = { showBudgetDialog = true },
                            )
                        }
                    } else {
                        items(state.budgets, key = { it.uuid }) { budget ->
                            val items = state.budgetItems.filter { it.budgetUuid == budget.uuid }
                            val planned = items.sumOf { it.amount }
                            val actual = state.transactions
                                .filter { it.type == 2 && it.date >= budget.startDate && it.date <= budget.endDate }
                                .sumOf { it.amount }

                            BudgetDetailCard(
                                budget = budget,
                                items = items,
                                categoryMap = categoryMap,
                                planned = planned,
                                actual = actual,
                                canAddItem = state.categories.isNotEmpty(),
                                onAddItem = { addItemForBudgetUuid = budget.uuid },
                                onDeleteBudget = { budgetToDelete = budget },
                                onDeleteBudgetItem = onDeleteBudgetItem,
                                onNeedCategory = { selectedSection = 1 },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (state.categories.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Category,
                                title = "No categories yet",
                                subtitle = "Organize your income and expenses with reusable categories.",
                                actionLabel = "New Category",
                                onAction = { showCategoryDialog = true },
                            )
                        }
                    } else {
                        items(state.categories, key = { it.uuid }) { cat ->
                            CategoryRowCard(
                                category = cat,
                                onDeleteClick = { categoryToDelete = cat },
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                if (selectedSection == 0) {
                    showBudgetDialog = true
                } else {
                    showCategoryDialog = true
                }
            },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = {
                Text(
                    text = if (selectedSection == 0) "New Budget" else "New Category",
                    fontWeight = FontWeight.SemiBold,
                )
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }

    if (showCategoryDialog) {
        NewCategoryDialog(
            onDismiss = { showCategoryDialog = false },
            onSave = { type, name ->
                onSaveCategory(null, type, name, null, null)
                showCategoryDialog = false
            },
        )
    }

    if (showBudgetDialog) {
        NewBudgetDialog(
            onDismiss = { showBudgetDialog = false },
            onSave = { name, start, end ->
                onSaveBudget(null, name, start, end, 1)
                showBudgetDialog = false
            },
        )
    }

    addItemForBudgetUuid?.let { budgetUuid ->
        NewBudgetItemDialog(
            categories = state.categories,
            onDismiss = { addItemForBudgetUuid = null },
            onSave = { catUuid, itemName, amount, tag ->
                onSaveBudgetItem(null, budgetUuid, catUuid, itemName, amount, tag)
                addItemForBudgetUuid = null
            },
        )
    }

    budgetToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { budgetToDelete = null },
            title = { Text("Delete budget?") },
            text = { Text("Delete \"${target.budgetName}\" and its planned items? This will sync offline.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBudget(target.uuid)
                        budgetToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { budgetToDelete = null }) { Text("Cancel") }
            },
        )
    }

    categoryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete category?") },
            text = { Text("Remove category \"${target.name}\"? Existing transactions will remain.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(target.uuid)
                        categoryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun BudgetsOverviewCard(
    activeCount: Int,
    totalCount: Int,
    totalPlanned: Double,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Active Planned Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$activeCount active of $totalCount budget${if (totalCount == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CurrencyText(
                text = CurrencyFormatter.format(totalPlanned),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun BudgetDetailCard(
    budget: BudgetEntity,
    items: List<BudgetItemEntity>,
    categoryMap: Map<String, CategoryEntity>,
    planned: Double,
    actual: Double,
    canAddItem: Boolean,
    onAddItem: () -> Unit,
    onDeleteBudget: () -> Unit,
    onDeleteBudgetItem: (String) -> Unit,
    onNeedCategory: () -> Unit,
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
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = budget.budgetName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        StatusPill(
                            label = if (budget.status == 1) "Active" else "Archived",
                            containerColor = if (budget.status == 1) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (budget.status == 1) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${budget.startDate} to ${budget.endDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDeleteBudget,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Budget",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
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
            ) {
                Column {
                    Text(
                        text = "Spent ($percent%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(actual),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Planned",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(planned),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isOver) "Over" else "Left",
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

            if (items.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))

                items.forEach { item ->
                    val catName = categoryMap[item.categoryUuid]?.name
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.itemName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val meta = listOfNotNull(catName, item.tag?.takeIf { it.isNotBlank() }).joinToString(" • ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        CurrencyText(
                            text = CurrencyFormatter.format(item.amount),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End,
                        )
                        IconButton(
                            onClick = { onDeleteBudgetItem(item.uuid) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete Budget Item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (canAddItem) {
                FilledTonalButton(
                    onClick = onAddItem,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Add Budget Item")
                }
            } else {
                TextButton(
                    onClick = onNeedCategory,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Create a category first to add budget items")
                }
            }
        }
    }
}

@Composable
private fun CategoryRowCard(
    category: CategoryEntity,
    onDeleteClick: () -> Unit,
) {
    val isIncome = category.type == 1
    val accent = if (isIncome) MaterialTheme.financeColors.income else MaterialTheme.financeColors.expense
    val container = if (isIncome) MaterialTheme.financeColors.incomeContainer else MaterialTheme.financeColors.expenseContainer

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
                containerColor = container,
                contentColor = accent,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                StatusPill(
                    label = if (isIncome) "Income" else "Expense",
                    containerColor = container,
                    contentColor = accent,
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete Category",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun NewCategoryDialog(
    onDismiss: () -> Unit,
    onSave: (type: Int, name: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(2) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SegmentedToggle(
                    options = listOf("Expense", "Income"),
                    selectedIndex = if (type == 2) 0 else 1,
                    onSelect = { idx -> type = if (idx == 0) 2 else 1 },
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text("Category Name") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) ({ Text("Please enter a category name") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        showError = true
                        return@Button
                    }
                    onSave(type, trimmed)
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun NewBudgetDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, start: String, end: String) -> Unit,
) {
    val today = LocalDate.now()
    var name by remember { mutableStateOf("") }
    var start by remember { mutableStateOf(today.withDayOfMonth(1).toString()) }
    var end by remember { mutableStateOf(today.withDayOfMonth(today.lengthOfMonth()).toString()) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Budget", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text("Budget Name") },
                    placeholder = { Text("e.g. Monthly Essentials") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) ({ Text("Please enter a budget name") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Start Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("End Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isBlank()) {
                        showError = true
                        return@Button
                    }
                    onSave(trimmed, start.trim(), end.trim())
                },
            ) { Text("Save Budget") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewBudgetItemDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (categoryUuid: String, itemName: String, amount: Double, tag: String?) -> Unit,
) {
    var itemName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var showNameError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }

    val preferredCategories = categories.sortedByDescending { it.type == 2 }
    var selectedCategory by remember(categories) { mutableStateOf(preferredCategories.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Budget Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = {
                        itemName = it
                        showNameError = false
                    },
                    label = { Text("Item Name") },
                    placeholder = { Text("e.g. Groceries") },
                    singleLine = true,
                    isError = showNameError,
                    supportingText = if (showNameError) ({ Text("Please enter an item name") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )

                AmountOutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        showAmountError = false
                    },
                    label = "Planned Amount",
                    isError = showAmountError,
                    errorText = "Enter a valid amount greater than 0",
                )

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = {
                        if (preferredCategories.isNotEmpty()) {
                            dropdownExpanded = !dropdownExpanded
                        }
                    },
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Select category",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                    ) {
                        preferredCategories.forEach { cat ->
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
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Tag (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = itemName.trim()
                    val amt = CurrencyFormatter.parseInput(amountText)
                    val catUuid = selectedCategory?.uuid
                    if (trimmedName.isBlank()) showNameError = true
                    if (amt == null || amt <= 0.0) showAmountError = true
                    if (trimmedName.isBlank() || amt == null || amt <= 0.0 || catUuid == null) return@Button
                    onSave(catUuid, trimmedName, amt, tag.trim().ifBlank { null })
                },
            ) { Text("Add Item") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
