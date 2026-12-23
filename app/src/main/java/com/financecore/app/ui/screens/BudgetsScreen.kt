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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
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
import com.financecore.app.ui.components.LoadingStateView
import com.financecore.app.ui.components.SegmentedToggle
import com.financecore.app.ui.components.StatusPill
import com.financecore.app.ui.theme.financeColors
import com.financecore.app.ui.util.CategoryVisuals
import com.financecore.app.ui.util.CurrencyFormatter
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun BudgetsScreen(
    state: FinanceUiState,
    onSaveBudget: (uuid: String?, name: String, startDate: String, endDate: String, status: Int) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onSaveBudgetItem: (
        uuid: String?,
        budgetUuid: String,
        categoryUuid: String,
        itemName: String,
        amount: Double,
        description: String?,
        tag: String?,
    ) -> Unit,
    onDeleteBudgetItem: (String) -> Unit,
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    var showCreateBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }
    var addItemForBudgetUuid by remember { mutableStateOf<String?>(null) }
    var editingBudgetItem by remember { mutableStateOf<BudgetItemEntity?>(null) }
    var budgetToDelete by remember { mutableStateOf<BudgetEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<BudgetItemEntity?>(null) }

    val categoryMap = state.categories.associateBy { it.uuid }
    val totalActivePlanned = state.budgets
        .filter { it.status == 1 }
        .sumOf { budget -> state.budgetItems.filter { it.budgetUuid == budget.uuid }.sumOf { it.amount } }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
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
                        onAction = { showCreateBudgetDialog = true },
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
                        onEditBudget = { editingBudget = budget },
                        onDeleteBudget = { budgetToDelete = budget },
                        onEditBudgetItem = { editingBudgetItem = it },
                        onDeleteBudgetItem = { itemToDelete = it },
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showCreateBudgetDialog = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = {
                Text(
                    text = "New Budget",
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

    if (showCreateBudgetDialog) {
        BudgetFormDialog(
            initial = null,
            onDismiss = { showCreateBudgetDialog = false },
            onSave = { name, start, end, status ->
                onSaveBudget(null, name, start, end, status)
                showCreateBudgetDialog = false
            },
        )
    }

    editingBudget?.let { target ->
        BudgetFormDialog(
            initial = target,
            onDismiss = { editingBudget = null },
            onSave = { name, start, end, status ->
                onSaveBudget(target.uuid, name, start, end, status)
                editingBudget = null
            },
        )
    }

    addItemForBudgetUuid?.let { budgetUuid ->
        BudgetItemFormDialog(
            initial = null,
            categories = state.categories,
            onDismiss = { addItemForBudgetUuid = null },
            onSave = { catUuid, itemName, amount, description, tag ->
                onSaveBudgetItem(null, budgetUuid, catUuid, itemName, amount, description, tag)
                addItemForBudgetUuid = null
            },
            onDeleteRequested = null,
        )
    }

    editingBudgetItem?.let { target ->
        BudgetItemFormDialog(
            initial = target,
            categories = state.categories,
            onDismiss = { editingBudgetItem = null },
            onSave = { catUuid, itemName, amount, description, tag ->
                onSaveBudgetItem(target.uuid, target.budgetUuid, catUuid, itemName, amount, description, tag)
                editingBudgetItem = null
            },
            onDeleteRequested = {
                editingBudgetItem = null
                itemToDelete = target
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

    itemToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Delete budget item?") },
            text = { Text("Remove \"${target.itemName}\" (${CurrencyFormatter.format(target.amount)})? This will queue for sync.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBudgetItem(target.uuid)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("Cancel") }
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
    onEditBudget: () -> Unit,
    onDeleteBudget: () -> Unit,
    onEditBudgetItem: (BudgetItemEntity) -> Unit,
    onDeleteBudgetItem: (BudgetItemEntity) -> Unit,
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
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onEditBudget,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Budget",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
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
                    val cat = categoryMap[item.categoryUuid]
                    val catName = cat?.name
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditBudgetItem(item) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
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
                            val meta = listOfNotNull(
                                catName,
                                item.tag?.takeIf { it.isNotBlank() },
                                item.description?.takeIf { it.isNotBlank() },
                            ).joinToString(" • ")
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
                            onClick = { onEditBudgetItem(item) },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Budget Item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        IconButton(
                            onClick = { onDeleteBudgetItem(item) },
                            modifier = Modifier.size(30.dp),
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
                Text(
                    text = "Add categories in Settings before creating budget items.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun BudgetFormDialog(
    initial: BudgetEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, start: String, end: String, status: Int) -> Unit,
) {
    val today = LocalDate.now()
    var name by remember(initial) { mutableStateOf(initial?.budgetName ?: "") }
    var start by remember(initial) { mutableStateOf(initial?.startDate ?: today.withDayOfMonth(1).toString()) }
    var end by remember(initial) { mutableStateOf(initial?.endDate ?: today.withDayOfMonth(today.lengthOfMonth()).toString()) }
    var status by remember(initial) { mutableStateOf(initial?.status ?: 1) }
    var showNameError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "New Budget" else "Edit Budget",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (initial != null) {
                    SegmentedToggle(
                        options = listOf("Active", "Archived"),
                        selectedIndex = if (status == 1) 0 else 1,
                        onSelect = { idx -> status = if (idx == 0) 1 else 0 },
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showNameError = false
                    },
                    label = { Text("Budget Name") },
                    placeholder = { Text("e.g. Monthly Essentials") },
                    singleLine = true,
                    isError = showNameError,
                    supportingText = if (showNameError) ({ Text("Please enter a budget name") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = start,
                    onValueChange = {
                        start = it
                        dateError = null
                    },
                    label = { Text("Start Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = {
                        end = it
                        dateError = null
                    },
                    label = { Text("End Date (YYYY-MM-DD)") },
                    singleLine = true,
                    isError = dateError != null,
                    supportingText = dateError?.let { msg -> { Text(msg) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    val cleanStart = start.trim()
                    val cleanEnd = end.trim()
                    if (trimmed.isBlank()) showNameError = true
                    val startDate = runCatching { LocalDate.parse(cleanStart) }.getOrNull()
                    val endDate = runCatching { LocalDate.parse(cleanEnd) }.getOrNull()
                    if (startDate == null || endDate == null) {
                        dateError = "Enter valid YYYY-MM-DD dates"
                    } else if (endDate.isBefore(startDate)) {
                        dateError = "End date must be on or after start date"
                    }
                    if (trimmed.isBlank() || startDate == null || endDate == null || endDate.isBefore(startDate)) {
                        return@Button
                    }
                    onSave(trimmed, cleanStart, cleanEnd, status)
                },
            ) { Text(if (initial == null) "Save Budget" else "Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetItemFormDialog(
    initial: BudgetItemEntity?,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (categoryUuid: String, itemName: String, amount: Double, description: String?, tag: String?) -> Unit,
    onDeleteRequested: (() -> Unit)?,
) {
    var itemName by remember(initial) { mutableStateOf(initial?.itemName ?: "") }
    var amountText by remember(initial) {
        mutableStateOf(initial?.let { CurrencyFormatter.formatEditable(it.amount) } ?: "")
    }
    var tag by remember(initial) { mutableStateOf(initial?.tag ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var showNameError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }

    val preferredCategories = categories.sortedByDescending { it.type == 2 }
    var selectedCategory by remember(initial, categories) {
        mutableStateOf(
            initial?.categoryUuid?.let { uuid -> preferredCategories.firstOrNull { it.uuid == uuid } }
                ?: preferredCategories.firstOrNull()
        )
    }
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "New Budget Item" else "Edit Budget Item",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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
                            val badge = CategoryVisuals.resolveBadgeStyle(category = cat, fallbackType = cat.type)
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

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notes (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )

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
                        Text("Delete Budget Item")
                    }
                }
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
                    onSave(
                        catUuid,
                        trimmedName,
                        amt,
                        description.trim().ifBlank { null },
                        tag.trim().ifBlank { null },
                    )
                },
            ) { Text(if (initial == null) "Add Item" else "Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
