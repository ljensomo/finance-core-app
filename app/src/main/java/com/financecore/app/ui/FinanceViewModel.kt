package com.financecore.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.financecore.app.data.local.entity.BudgetEntity
import com.financecore.app.data.local.entity.BudgetItemEntity
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.data.local.entity.SubCategoryEntity
import com.financecore.app.data.local.entity.TransactionEntity
import com.financecore.app.data.local.entity.WishlistCategoryEntity
import com.financecore.app.data.local.entity.WishlistEntity
import com.financecore.app.data.local.entity.WishlistGroupEntity
import com.financecore.app.data.remote.dto.LoginRequestDto
import com.financecore.app.data.sync.SyncPrefsState
import com.financecore.app.data.sync.SyncResult
import com.financecore.app.di.AppContainer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FinanceUiState(
    val isLoading: Boolean = true,
    val categories: List<CategoryEntity> = emptyList(),
    val subCategories: List<SubCategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val budgetItems: List<BudgetItemEntity> = emptyList(),
    val wishlists: List<WishlistEntity> = emptyList(),
    val wishlistGroups: List<WishlistGroupEntity> = emptyList(),
    val wishlistCategories: List<WishlistCategoryEntity> = emptyList(),
    val pendingSyncCount: Int = 0,
    val syncPrefs: SyncPrefsState = SyncPrefsState(),
    val isSyncing: Boolean = false,
)

class FinanceViewModel(private val container: AppContainer) : ViewModel() {

    private val isSyncing = MutableStateFlow(false)
    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<FinanceUiState> = combine(
        container.categoryRepository.observeCategories(),
        container.categoryRepository.observeSubCategories(),
        container.transactionRepository.observeTransactions(),
        container.budgetRepository.observeBudgets(),
        container.budgetRepository.observeAllBudgetItems(),
        container.wishlistRepository.observeWishlists(),
        container.wishlistRepository.observeGroups(),
        container.wishlistRepository.observeWishlistCategories(),
        container.database.syncOutboxDao().observePendingCount(),
        container.syncPreferences.state,
        isSyncing,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        FinanceUiState(
            isLoading = false,
            categories = values[0] as List<CategoryEntity>,
            subCategories = values[1] as List<SubCategoryEntity>,
            transactions = values[2] as List<TransactionEntity>,
            budgets = values[3] as List<BudgetEntity>,
            budgetItems = values[4] as List<BudgetItemEntity>,
            wishlists = values[5] as List<WishlistEntity>,
            wishlistGroups = values[6] as List<WishlistGroupEntity>,
            wishlistCategories = values[7] as List<WishlistCategoryEntity>,
            pendingSyncCount = values[8] as Int,
            syncPrefs = values[9] as SyncPrefsState,
            isSyncing = values[10] as Boolean,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FinanceUiState(),
    )

    fun saveCategory(
        uuid: String?,
        type: Int,
        name: String,
        color: String?,
        icon: String? = null,
        description: String? = null,
    ) = launchSafe {
        container.categoryRepository.saveCategory(
            uuid = uuid,
            type = type,
            name = name,
            color = color,
            icon = icon,
            description = description,
        )
        _events.emit("Category saved offline.")
    }

    fun deleteCategory(uuid: String) = launchSafe {
        container.categoryRepository.deleteCategory(uuid)
        _events.emit("Category deleted offline.")
    }

    fun saveTransaction(
        uuid: String?,
        type: Int,
        amount: Double,
        date: String,
        description: String?,
        categoryUuid: String?,
        budgetUuid: String?,
        budgetItemUuid: String?,
    ) = launchSafe {
        container.transactionRepository.saveTransaction(
            uuid = uuid,
            type = type,
            amount = amount,
            date = date,
            description = description,
            categoryUuid = categoryUuid,
            budgetUuid = budgetUuid,
            budgetItemUuid = budgetItemUuid,
        )
        _events.emit("Transaction saved offline.")
    }

    fun deleteTransaction(uuid: String) = launchSafe {
        container.transactionRepository.deleteTransaction(uuid)
        _events.emit("Transaction deleted offline.")
    }

    fun saveBudget(uuid: String?, name: String, startDate: String, endDate: String, status: Int) = launchSafe {
        container.budgetRepository.saveBudget(uuid, name, startDate, endDate, status)
        _events.emit("Budget saved offline.")
    }

    fun deleteBudget(uuid: String) = launchSafe {
        container.budgetRepository.deleteBudget(uuid)
        _events.emit("Budget deleted offline.")
    }

    fun saveBudgetItem(
        uuid: String?,
        budgetUuid: String,
        categoryUuid: String,
        itemName: String,
        amount: Double,
        description: String? = null,
        tag: String?,
    ) = launchSafe {
        container.budgetRepository.saveBudgetItem(
            uuid = uuid,
            budgetUuid = budgetUuid,
            categoryUuid = categoryUuid,
            itemName = itemName,
            amount = amount,
            description = description,
            tag = tag,
        )
        _events.emit("Budget item saved offline.")
    }

    fun deleteBudgetItem(uuid: String) = launchSafe {
        container.budgetRepository.deleteBudgetItem(uuid)
        _events.emit("Budget item deleted offline.")
    }

    fun saveWishlist(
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
    ) = launchSafe {
        container.wishlistRepository.saveWishlist(
            uuid = uuid,
            type = type,
            item = item,
            categoryId = categoryId,
            priority = priority,
            status = status,
            estimatedCost = estimatedCost,
            savedAmount = savedAmount,
            actualCost = actualCost,
            targetDate = targetDate,
            endDate = endDate,
            notes = notes,
            wishlistGroupUuid = groupUuid,
        )
        _events.emit("Wishlist saved offline.")
    }

    fun addWishlistSavings(wishlistUuid: String, amount: Double, remarks: String?) = launchSafe {
        container.wishlistRepository.addSavings(wishlistUuid, amount, remarks)
        _events.emit("Savings added offline.")
    }

    fun completeWishlist(wishlistUuid: String, actualCost: Double, categoryUuid: String?, budgetUuid: String?) = launchSafe {
        container.wishlistRepository.completeWishlist(
            wishlistUuid = wishlistUuid,
            actualCost = actualCost,
            categoryUuid = categoryUuid,
            budgetUuid = budgetUuid,
        )
        _events.emit("Wishlist completed & recorded offline.")
    }

    fun deleteWishlist(uuid: String) = launchSafe {
        container.wishlistRepository.deleteWishlist(uuid)
        _events.emit("Wishlist deleted offline.")
    }

    fun saveWishlistGroup(name: String, budgetUuid: String?, categoryUuid: String?) = launchSafe {
        container.wishlistRepository.saveGroup(
            name = name,
            budgetUuid = budgetUuid,
            categoryUuid = categoryUuid,
        )
        _events.emit("Wishlist group created offline.")
    }

    fun updateServerUrl(url: String) = launchSafe {
        container.syncPreferences.setServerBaseUrl(url)
        _events.emit("LAN server URL updated.")
    }

    fun testLanPing(url: String) = launchSafe {
        container.syncPreferences.setServerBaseUrl(url)
        val ping = container.syncApiClient.ping(url.trim().trimEnd('/'))
        _events.emit("Connected to ${ping.app ?: "Laravel"} (${ping.serverTime})")
    }

    fun loginToServer(url: String, email: String, password: String) = launchSafe {
        val cleanUrl = url.trim().trimEnd('/')
        container.syncPreferences.setServerBaseUrl(cleanUrl)
        val deviceId = container.syncPreferences.getOrCreateDeviceId()
        val response = container.syncApiClient.login(
            baseUrl = cleanUrl,
            body = LoginRequestDto(
                email = email.trim(),
                password = password,
                deviceId = deviceId,
                deviceName = android.os.Build.MODEL,
            )
        )
        container.syncPreferences.saveAuthSession(
            token = response.token,
            name = response.user.name,
            email = response.user.email,
        )
        _events.emit("Paired as ${response.user.name}. Tap Sync Now to sync.")
    }

    fun logoutServer() = launchSafe {
        container.syncPreferences.clearAuthSession()
        _events.emit("Unpaired from LAN server. Local offline data kept.")
    }

    fun syncNow() {
        if (isSyncing.value) return
        viewModelScope.launch {
            isSyncing.value = true
            try {
                when (val result = container.syncManager.syncNow()) {
                    is SyncResult.Success -> _events.emit(
                        "Synced: +${result.pushedCount} pushed, ${result.pulledCount} pulled" +
                            (if (result.conflictCount > 0) ", ${result.conflictCount} conflicts (server wins)" else "") +
                            (if (result.errorCount > 0) ", ${result.errorCount} errors" else "")
                    )
                    is SyncResult.Failure -> _events.emit("Sync failed: ${result.message}")
                }
            } finally {
                isSyncing.value = false
            }
        }
    }

    private fun launchSafe(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (ex: Exception) {
                _events.emit(ex.message ?: "Operation failed.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinanceViewModel(container) as T
        }
    }
}
