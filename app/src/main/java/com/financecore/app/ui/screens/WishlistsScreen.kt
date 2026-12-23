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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.repository.WishlistRepository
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
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistsScreen(
    state: FinanceUiState,
    onSaveWishlist: (
        uuid: String?,
        type: Int,
        item: String,
        categoryId: Int,
        priority: Int,
        status: Int,
        estimatedCost: Double,
        savedAmount: Double,
        actualCost: Double?,
        targetDate: String?,
        endDate: String?,
        notes: String?,
        groupUuid: String?,
    ) -> Unit,
    onAddSavings: (wishlistUuid: String, amount: Double, remarks: String?) -> Unit,
    onCompleteWishlist: (wishlistUuid: String, actualCost: Double, categoryUuid: String?, budgetUuid: String?) -> Unit,
    onDeleteWishlist: (String) -> Unit,
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    var statusFilter by remember { mutableStateOf<Int?>(null) } // null = All, 1 = Active, 2 = Done
    var showAddDialog by remember { mutableStateOf(false) }
    var savingsTarget by remember { mutableStateOf<WishlistEntity?>(null) }
    var completeTarget by remember { mutableStateOf<WishlistEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<WishlistEntity?>(null) }

    val categoryMap = state.wishlistCategories.associateBy { it.id }
    val activeWishlists = state.wishlists.filter { it.status != WishlistRepository.STATUS_DONE }
    val doneWishlists = state.wishlists.filter { it.status == WishlistRepository.STATUS_DONE }

    val visibleWishlists = when (statusFilter) {
        1 -> activeWishlists
        2 -> doneWishlists
        else -> state.wishlists
    }

    val totalSaved = activeWishlists.sumOf { it.savedAmount }
    val totalEstimated = activeWishlists.sumOf { it.estimatedCost }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.wishlists.isNotEmpty()) {
                item {
                    WishlistSummaryCard(
                        totalSaved = totalSaved,
                        totalEstimated = totalEstimated,
                        activeCount = activeWishlists.size,
                        doneCount = doneWishlists.size,
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("All (${state.wishlists.size})") },
                        )
                        FilterChip(
                            selected = statusFilter == 1,
                            onClick = { statusFilter = 1 },
                            label = { Text("Active (${activeWishlists.size})") },
                        )
                        FilterChip(
                            selected = statusFilter == 2,
                            onClick = { statusFilter = 2 },
                            label = { Text("Done (${doneWishlists.size})") },
                        )
                    }
                }
            }

            if (visibleWishlists.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Bookmark,
                        title = if (state.wishlists.isEmpty()) "No wishlist goals yet" else "No goals in this filter",
                        subtitle = "Track purchases or travel plans and save toward them incrementally.",
                        actionLabel = "Add Goal",
                        onAction = { showAddDialog = true },
                    )
                }
            } else {
                items(visibleWishlists, key = { it.uuid }) { wishlist ->
                    val catName = categoryMap[wishlist.category]?.name ?: "Wishlist"
                    WishlistGoalCard(
                        wishlist = wishlist,
                        categoryName = catName,
                        onAddSavingsClick = { savingsTarget = wishlist },
                        onCompleteClick = { completeTarget = wishlist },
                        onDeleteClick = { deleteTarget = wishlist },
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("Add Goal", fontWeight = FontWeight.SemiBold) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }

    if (showAddDialog) {
        AddWishlistDialog(
            state = state,
            onDismiss = { showAddDialog = false },
            onSave = { type, item, catId, est, saved ->
                onSaveWishlist(
                    null,
                    type,
                    item,
                    catId,
                    WishlistRepository.PRIORITY_MEDIUM,
                    WishlistRepository.STATUS_SAVING,
                    est,
                    saved,
                    null,
                    null,
                    null,
                    null,
                    null,
                )
                showAddDialog = false
            },
        )
    }

    savingsTarget?.let { target ->
        AddSavingsDialog(
            target = target,
            onDismiss = { savingsTarget = null },
            onAdd = { amt, remarks ->
                onAddSavings(target.uuid, amt, remarks)
                savingsTarget = null
            },
        )
    }

    completeTarget?.let { target ->
        CompleteWishlistDialog(
            target = target,
            onDismiss = { completeTarget = null },
            onComplete = { actual ->
                onCompleteWishlist(target.uuid, actual, null, null)
                completeTarget = null
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete wishlist goal?") },
            text = { Text("Remove \"${target.item}\" (${CurrencyFormatter.format(target.estimatedCost)})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWishlist(target.uuid)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun WishlistSummaryCard(
    totalSaved: Double,
    totalEstimated: Double,
    activeCount: Int,
    doneCount: Int,
) {
    val ratio = if (totalEstimated > 0.0) (totalSaved / totalEstimated).toFloat().coerceIn(0f, 1f) else 0f
    val percent = (ratio * 100f).roundToInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Active Goal Savings",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusPill(
                    label = "$activeCount active • $doneCount done",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                CurrencyText(
                    text = CurrencyFormatter.format(totalSaved),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Start,
                )
                Text(
                    text = "of ${CurrencyFormatter.format(totalEstimated)} ($percent%)",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = ratio,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )
        }
    }
}

@Composable
private fun WishlistGoalCard(
    wishlist: WishlistEntity,
    categoryName: String,
    onAddSavingsClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val isDone = wishlist.status == WishlistRepository.STATUS_DONE
    val isReady = wishlist.status == WishlistRepository.STATUS_READY
    val isTravel = wishlist.type == WishlistRepository.TYPE_TRAVEL

    val statusLabel = when (wishlist.status) {
        WishlistRepository.STATUS_READY -> "Ready"
        WishlistRepository.STATUS_DONE -> "Done"
        else -> "Saving"
    }
    val statusBg = when {
        isDone -> MaterialTheme.financeColors.incomeContainer
        isReady -> MaterialTheme.financeColors.infoContainer
        else -> MaterialTheme.financeColors.warningContainer
    }
    val statusFg = when {
        isDone -> MaterialTheme.financeColors.income
        isReady -> MaterialTheme.financeColors.info
        else -> MaterialTheme.financeColors.warning
    }

    val ratio = if (wishlist.estimatedCost > 0.0) (wishlist.savedAmount / wishlist.estimatedCost).toFloat() else 0f
    val clampedProgress = if (isDone) 1f else ratio.coerceIn(0f, 1f)
    val percent = if (isDone) 100 else (ratio * 100f).roundToInt().coerceAtMost(999)
    val remaining = max(0.0, wishlist.estimatedCost - wishlist.savedAmount)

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LeadingIconBadge(
                    icon = if (isTravel) Icons.Rounded.Flight else Icons.Rounded.ShoppingBag,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wishlist.item,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$categoryName • ${if (isTravel) "Travel" else "Purchase"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    label = statusLabel,
                    containerColor = statusBg,
                    contentColor = statusFg,
                )
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete goal",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = clampedProgress,
                color = if (isDone) MaterialTheme.financeColors.income else MaterialTheme.colorScheme.primary,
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
                        text = "Saved ($percent%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(wishlist.savedAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Start,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Target",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(wishlist.estimatedCost),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isDone) "Actual Cost" else "To Go",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CurrencyText(
                        text = CurrencyFormatter.format(
                            if (isDone) (wishlist.actualCost ?: wishlist.estimatedCost) else remaining
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone) MaterialTheme.financeColors.income else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                    )
                }
            }

            if (!isDone) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = onAddSavingsClick,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Add Savings")
                    }
                    OutlinedButton(
                        onClick = onCompleteClick,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Mark Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun AddWishlistDialog(
    state: FinanceUiState,
    onDismiss: () -> Unit,
    onSave: (type: Int, item: String, categoryId: Int, estimated: Double, saved: Double) -> Unit,
) {
    var type by remember { mutableStateOf(WishlistRepository.TYPE_PURCHASE) }
    var item by remember { mutableStateOf("") }
    var estimated by remember { mutableStateOf("") }
    var initialSaved by remember { mutableStateOf("0") }
    var showNameError by remember { mutableStateOf(false) }
    var showEstError by remember { mutableStateOf(false) }

    val defaultCatId = state.wishlistCategories.firstOrNull { it.type == type }?.id ?: 1

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Wishlist Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SegmentedToggle(
                    options = listOf("Purchase", "Travel"),
                    selectedIndex = if (type == WishlistRepository.TYPE_PURCHASE) 0 else 1,
                    onSelect = { idx ->
                        type = if (idx == 0) WishlistRepository.TYPE_PURCHASE else WishlistRepository.TYPE_TRAVEL
                    },
                )
                OutlinedTextField(
                    value = item,
                    onValueChange = {
                        item = it
                        showNameError = false
                    },
                    label = { Text(if (type == WishlistRepository.TYPE_TRAVEL) "Destination" else "Item Name") },
                    singleLine = true,
                    isError = showNameError,
                    supportingText = if (showNameError) ({ Text("Please enter a name") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                AmountOutlinedTextField(
                    value = estimated,
                    onValueChange = {
                        estimated = it
                        showEstError = false
                    },
                    label = "Estimated Cost",
                    isError = showEstError,
                    errorText = "Enter an estimated cost greater than 0",
                )
                AmountOutlinedTextField(
                    value = initialSaved,
                    onValueChange = { initialSaved = it },
                    label = "Initial Saved (optional)",
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = item.trim()
                    val est = CurrencyFormatter.parseInput(estimated)
                    val saved = CurrencyFormatter.parseInput(initialSaved) ?: 0.0
                    if (trimmed.isBlank()) showNameError = true
                    if (est == null || est <= 0.0) showEstError = true
                    if (trimmed.isBlank() || est == null || est <= 0.0) return@Button
                    onSave(type, trimmed, defaultCatId, est, saved.coerceAtLeast(0.0))
                },
            ) { Text("Save Goal") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AddSavingsDialog(
    target: WishlistEntity,
    onDismiss: () -> Unit,
    onAdd: (amount: Double, remarks: String?) -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Savings", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${target.item} • Saved ${CurrencyFormatter.format(target.savedAmount)} of ${CurrencyFormatter.format(target.estimatedCost)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AmountOutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        showError = false
                    },
                    label = "Savings Amount",
                    isError = showError,
                    errorText = "Enter a valid amount greater than 0",
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = CurrencyFormatter.parseInput(amount)
                    if (amt == null || amt <= 0.0) {
                        showError = true
                        return@Button
                    }
                    onAdd(amt, remarks.trim().ifBlank { null })
                },
            ) { Text("Add Savings") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun CompleteWishlistDialog(
    target: WishlistEntity,
    onDismiss: () -> Unit,
    onComplete: (actualCost: Double) -> Unit,
) {
    var actualCost by remember { mutableStateOf(CurrencyFormatter.formatEditable(target.estimatedCost)) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark Done & Log Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Complete \"${target.item}\" and record the purchase as an expense transaction.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AmountOutlinedTextField(
                    value = actualCost,
                    onValueChange = {
                        actualCost = it
                        showError = false
                    },
                    label = "Actual Cost",
                    isError = showError,
                    errorText = "Enter a valid cost greater than 0",
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = CurrencyFormatter.parseInput(actualCost)
                    if (amt == null || amt <= 0.0) {
                        showError = true
                        return@Button
                    }
                    onComplete(amt)
                },
            ) { Text("Complete") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
