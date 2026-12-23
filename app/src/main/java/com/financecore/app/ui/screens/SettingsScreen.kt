package com.financecore.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.ui.FinanceUiState
import com.financecore.app.ui.components.EmptyStateCard
import com.financecore.app.ui.components.LeadingIconBadge
import com.financecore.app.ui.components.LoadingStateView
import com.financecore.app.ui.components.SectionHeader
import com.financecore.app.ui.components.SegmentedToggle
import com.financecore.app.ui.components.StatusPill
import com.financecore.app.ui.theme.financeColors
import com.financecore.app.ui.util.CategoryVisuals

private val CATEGORY_ICON_PRESETS = listOf(
    "fa-solid fa-utensils",
    "fa-solid fa-mug-hot",
    "fa-solid fa-cart-shopping",
    "fa-solid fa-bag-shopping",
    "fa-solid fa-car",
    "fa-solid fa-bus",
    "fa-solid fa-gas-pump",
    "fa-solid fa-plane",
    "fa-solid fa-house",
    "fa-solid fa-bolt",
    "fa-solid fa-wifi",
    "fa-solid fa-mobile",
    "fa-solid fa-heart-pulse",
    "fa-solid fa-dumbbell",
    "fa-solid fa-wallet",
    "fa-solid fa-hand-holding-dollar",
    "fa-solid fa-piggy-bank",
    "fa-solid fa-credit-card",
    "fa-solid fa-briefcase",
    "fa-solid fa-laptop",
    "fa-solid fa-graduation-cap",
    "fa-solid fa-gamepad",
    "fa-solid fa-gift",
    "fa-solid fa-tag",
)

private val CATEGORY_COLOR_PRESETS = listOf(
    "#0F766E",
    "#1D4ED8",
    "#4F46E5",
    "#7C3AED",
    "#DB2777",
    "#DC2626",
    "#D97706",
    "#16A34A",
    "#0891B2",
    "#475569",
)

@Composable
fun SettingsScreen(
    state: FinanceUiState,
    initialOpenCategories: Boolean = false,
    onSaveCategory: (
        uuid: String?,
        type: Int,
        name: String,
        color: String?,
        icon: String?,
        description: String?,
    ) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onTestPing: (String) -> Unit,
    onLogin: (url: String, email: String, password: String) -> Unit,
    onLogout: () -> Unit,
    onSyncNow: () -> Unit,
) {
    if (state.isLoading) {
        LoadingStateView()
        return
    }

    var showingCategories by remember(initialOpenCategories) { mutableStateOf(initialOpenCategories) }

    if (showingCategories) {
        BackHandler { showingCategories = false }
        CategoryManagementView(
            categories = state.categories,
            onBack = { showingCategories = false },
            onSaveCategory = onSaveCategory,
            onDeleteCategory = onDeleteCategory,
        )
        return
    }

    var serverUrl by remember(state.syncPrefs.serverBaseUrl) { mutableStateOf(state.syncPrefs.serverBaseUrl) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val isPaired = !state.syncPrefs.authToken.isNullOrBlank()
    val incomeCatCount = state.categories.count { it.type == 1 }
    val expenseCatCount = state.categories.count { it.type == 2 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(title = "Configuration")

        // Category Management Entry Card
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showingCategories = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LeadingIconBadge(
                    icon = Icons.Rounded.Category,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Category Management",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "$incomeCatCount income • $expenseCatCount expense categories",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Manage Categories",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(2.dp))
        SectionHeader(title = "LAN Sync & Pairing")

        // 1. Primary Sync Action & Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LeadingIconBadge(
                            icon = if (isPaired) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            containerColor = if (isPaired) {
                                MaterialTheme.financeColors.incomeContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (isPaired) {
                                MaterialTheme.financeColors.income
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Column {
                            Text(
                                text = "Sync Queue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${state.pendingSyncCount} pending offline change${if (state.pendingSyncCount == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    StatusPill(
                        label = if (isPaired) "Paired" else "Offline",
                        containerColor = if (isPaired) {
                            MaterialTheme.financeColors.incomeContainer
                        } else {
                            MaterialTheme.financeColors.warningContainer
                        },
                        contentColor = if (isPaired) {
                            MaterialTheme.financeColors.income
                        } else {
                            MaterialTheme.financeColors.warning
                        },
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsMetaRow("Last synced", state.syncPrefs.lastSyncAt ?: "Never")
                    SettingsMetaRow("Last pull", state.syncPrefs.lastPulledAt ?: "Never")
                    state.syncPrefs.lastSyncSummary?.let { summary ->
                        SettingsMetaRow("Last result", summary)
                    }
                }

                Button(
                    onClick = onSyncNow,
                    enabled = !state.isSyncing && isPaired,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Syncing...", fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPaired) "Sync Now" else "Pair Device to Sync",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // 2. Laravel LAN Server Card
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LeadingIconBadge(
                        icon = Icons.Rounded.Dns,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "1. Laravel Server",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Local LAN or emulator host address",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Server Base URL") },
                    placeholder = { Text("http://10.0.2.2:8000") },
                    supportingText = {
                        Text("Emulator: http://10.0.2.2:8000 • Phone: http://<PC-IP>:8000")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                FilledTonalButton(
                    onClick = { onTestPing(serverUrl) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiFind,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Test Connection", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 3. Account Pairing Card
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LeadingIconBadge(
                        icon = Icons.Rounded.Person,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Column {
                        Text(
                            text = "2. Account Pairing",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isPaired) "Connected to your Finance Core account" else "Sign in once to pair this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (!isPaired) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Button(
                        onClick = { onLogin(serverUrl, email, password) },
                        enabled = serverUrl.isNotBlank() && email.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Pair Device", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = state.syncPrefs.userName?.takeIf { it.isNotBlank() } ?: "Paired User",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        state.syncPrefs.userEmail?.takeIf { it.isNotBlank() }?.let { userEmail ->
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LinkOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Unpair Device (Keep Offline Data)")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryManagementView(
    categories: List<CategoryEntity>,
    onBack: () -> Unit,
    onSaveCategory: (
        uuid: String?,
        type: Int,
        name: String,
        color: String?,
        icon: String?,
        description: String?,
    ) -> Unit,
    onDeleteCategory: (String) -> Unit,
) {
    var filterType by remember { mutableStateOf<Int?>(null) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryEntity?>(null) }

    val filtered = categories.filter { filterType == null || it.type == filterType }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to Settings")
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Category Management",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${categories.size} total • changes sync offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filterType == null,
                    onClick = { filterType = null },
                    label = { Text("All (${categories.size})") },
                )
                FilterChip(
                    selected = filterType == 2,
                    onClick = { filterType = 2 },
                    label = { Text("Expense (${categories.count { it.type == 2 }})") },
                )
                FilterChip(
                    selected = filterType == 1,
                    onClick = { filterType = 1 },
                    label = { Text("Income (${categories.count { it.type == 1 }})") },
                )
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Category,
                        title = "No categories yet",
                        subtitle = "Add income or expense categories with custom icons and colors.",
                        actionLabel = "Add Category",
                        onAction = { showCreateDialog = true },
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.uuid }) { cat ->
                        SettingsCategoryRowCard(
                            category = cat,
                            onEditClick = { editingCategory = cat },
                            onDeleteClick = { pendingDelete = cat },
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showCreateDialog = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("Add Category", fontWeight = FontWeight.SemiBold) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }

    if (showCreateDialog) {
        CategoryEditorDialog(
            initial = null,
            defaultType = filterType ?: 2,
            onDismiss = { showCreateDialog = false },
            onSave = { type, name, color, icon, description ->
                onSaveCategory(null, type, name, color, icon, description)
                showCreateDialog = false
            },
        )
    }

    editingCategory?.let { existing ->
        CategoryEditorDialog(
            initial = existing,
            defaultType = existing.type,
            onDismiss = { editingCategory = null },
            onSave = { type, name, color, icon, description ->
                onSaveCategory(existing.uuid, type, name, color, icon, description)
                editingCategory = null
            },
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete category?") },
            text = {
                Text("Remove \"${target.name}\"? Existing transactions stay in your ledger as Uncategorized and this change queues for sync.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(target.uuid)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsCategoryRowCard(
    category: CategoryEntity,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val isIncome = category.type == 1
    val accent = if (isIncome) MaterialTheme.financeColors.income else MaterialTheme.financeColors.expense
    val container = if (isIncome) MaterialTheme.financeColors.incomeContainer else MaterialTheme.financeColors.expenseContainer
    val badgeStyle = CategoryVisuals.resolveBadgeStyle(category = category, fallbackType = category.type)

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick),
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
                    text = category.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusPill(
                        label = if (isIncome) "Income" else "Expense",
                        containerColor = container,
                        contentColor = accent,
                    )
                    category.description?.takeIf { it.isNotBlank() }?.let { desc ->
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            IconButton(onClick = onEditClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit Category",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryEditorDialog(
    initial: CategoryEntity?,
    defaultType: Int,
    onDismiss: () -> Unit,
    onSave: (type: Int, name: String, color: String?, icon: String?, description: String?) -> Unit,
) {
    var type by remember(initial) { mutableStateOf(initial?.type ?: defaultType) }
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var selectedColor by remember(initial) {
        mutableStateOf(initial?.color ?: if ((initial?.type ?: defaultType) == 1) "#0F766E" else "#DC2626")
    }
    var selectedIcon by remember(initial) {
        mutableStateOf(initial?.icon ?: "fa-solid fa-tag")
    }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var showNameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "New Category" else "Edit Category",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SegmentedToggle(
                    options = listOf("Expense", "Income"),
                    selectedIndex = if (type == 2) 0 else 1,
                    onSelect = { idx -> type = if (idx == 0) 2 else 1 },
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showNameError = false
                    },
                    label = { Text("Category Name") },
                    singleLine = true,
                    isError = showNameError,
                    supportingText = if (showNameError) ({ Text("Name must be 1–100 characters") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CATEGORY_COLOR_PRESETS.forEach { hex ->
                            val swatchColor = CategoryVisuals.parseHexColor(hex) ?: Color.Gray
                            val isSelected = selectedColor.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedColor = hex },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Icon",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val activeColor = CategoryVisuals.parseHexColor(selectedColor) ?: MaterialTheme.colorScheme.primary
                        CATEGORY_ICON_PRESETS.forEach { faIcon ->
                            val previewEntity = CategoryEntity(
                                uuid = "",
                                type = type,
                                name = "",
                                icon = faIcon,
                                updatedAt = "",
                            )
                            val vec = CategoryVisuals.resolveIcon(previewEntity)
                            val isSelected = selectedIcon == faIcon
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) activeColor.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(1.5.dp, activeColor, RoundedCornerShape(10.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedIcon = faIcon },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = vec,
                                    contentDescription = null,
                                    tint = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty() || trimmed.length > 100) {
                        showNameError = true
                        return@Button
                    }
                    onSave(
                        type,
                        trimmed,
                        selectedColor,
                        selectedIcon,
                        description.trim().ifBlank { null },
                    )
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun SettingsMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
