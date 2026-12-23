package com.financecore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.financecore.app.ui.FinanceViewModel
import com.financecore.app.ui.screens.BudgetsScreen
import com.financecore.app.ui.screens.DashboardScreen
import com.financecore.app.ui.screens.SyncScreen
import com.financecore.app.ui.screens.TransactionsScreen
import com.financecore.app.ui.screens.WishlistsScreen
import com.financecore.app.ui.theme.FinanceCoreTheme
import kotlinx.coroutines.flow.collectLatest

private enum class AppTab(
    val label: String,
    val title: String,
    val icon: ImageVector,
) {
    Dashboard("Home", "Finance Core", Icons.Rounded.Dashboard),
    Transactions("Ledger", "Transactions", Icons.Rounded.ReceiptLong),
    Budgets("Budgets", "Budgets & Categories", Icons.Rounded.AccountBalanceWallet),
    Wishlists("Wishlist", "Wishlist Goals", Icons.Rounded.Bookmark),
    Sync("Sync", "LAN Sync", Icons.Rounded.Sync),
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as FinanceCoreApp

        setContent {
            FinanceCoreTheme {
                val vm: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory(app.container))
                val state by vm.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                var selectedTab by remember { mutableStateOf(AppTab.Dashboard) }

                LaunchedEffect(Unit) {
                    vm.events.collectLatest { message ->
                        snackbarHostState.showSnackbar(message)
                    }
                }

                val isPaired = !state.syncPrefs.authToken.isNullOrBlank()
                val subtitleText = when {
                    state.isSyncing -> "Syncing with LAN server..."
                    state.pendingSyncCount > 0 -> "${state.pendingSyncCount} offline change${if (state.pendingSyncCount == 1) "" else "s"} pending"
                    isPaired -> "Paired • ${state.syncPrefs.userName ?: state.syncPrefs.userEmail ?: "Connected"}"
                    else -> "Offline mode"
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.finance_core_logo),
                                        contentDescription = "Finance Core logo",
                                        modifier = Modifier.size(32.dp),
                                    )
                                    Column {
                                        Text(
                                            text = selectedTab.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = subtitleText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (state.pendingSyncCount > 0) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = {
                                        if (isPaired) {
                                            vm.syncNow()
                                        } else {
                                            selectedTab = AppTab.Sync
                                        }
                                    },
                                    enabled = !state.isSyncing,
                                ) {
                                    if (state.isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        BadgedBox(
                                            badge = {
                                                if (state.pendingSyncCount > 0) {
                                                    Badge {
                                                        Text(
                                                            if (state.pendingSyncCount > 99) "99+" else state.pendingSyncCount.toString()
                                                        )
                                                    }
                                                }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Sync,
                                                contentDescription = if (isPaired) "Sync Now" else "Open Sync Settings",
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            AppTab.values().forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        if (tab == AppTab.Sync && state.pendingSyncCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(
                                                            if (state.pendingSyncCount > 99) "99+" else state.pendingSyncCount.toString()
                                                        )
                                                    }
                                                },
                                            ) {
                                                Icon(tab.icon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        when (selectedTab) {
                            AppTab.Dashboard -> DashboardScreen(
                                state = state,
                                onOpenLedger = { selectedTab = AppTab.Transactions },
                                onOpenBudgets = { selectedTab = AppTab.Budgets },
                                onOpenSync = { selectedTab = AppTab.Sync },
                                onSyncNow = vm::syncNow,
                            )
                            AppTab.Transactions -> TransactionsScreen(
                                state = state,
                                onSaveTransaction = vm::saveTransaction,
                                onDeleteTransaction = vm::deleteTransaction,
                            )
                            AppTab.Budgets -> BudgetsScreen(
                                state = state,
                                onSaveCategory = vm::saveCategory,
                                onDeleteCategory = vm::deleteCategory,
                                onSaveBudget = vm::saveBudget,
                                onDeleteBudget = vm::deleteBudget,
                                onSaveBudgetItem = vm::saveBudgetItem,
                                onDeleteBudgetItem = vm::deleteBudgetItem,
                            )
                            AppTab.Wishlists -> WishlistsScreen(
                                state = state,
                                onSaveWishlist = vm::saveWishlist,
                                onAddSavings = vm::addWishlistSavings,
                                onCompleteWishlist = vm::completeWishlist,
                                onDeleteWishlist = vm::deleteWishlist,
                            )
                            AppTab.Sync -> SyncScreen(
                                state = state,
                                onTestPing = vm::testLanPing,
                                onLogin = vm::loginToServer,
                                onLogout = vm::logoutServer,
                                onSyncNow = vm::syncNow,
                            )
                        }
                    }
                }
            }
        }
    }
}
