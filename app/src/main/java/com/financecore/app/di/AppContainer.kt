package com.financecore.app.di

import android.content.Context
import com.financecore.app.data.local.FinanceDatabase
import com.financecore.app.data.remote.SyncApiClient
import com.financecore.app.data.repository.BudgetRepository
import com.financecore.app.data.repository.CategoryRepository
import com.financecore.app.data.repository.TransactionRepository
import com.financecore.app.data.repository.WishlistRepository
import com.financecore.app.data.sync.SyncGuard
import com.financecore.app.data.sync.SyncManager
import com.financecore.app.data.sync.SyncOutboxWriter
import com.financecore.app.data.sync.SyncPreferences

class AppContainer(context: Context) {
    val database: FinanceDatabase = FinanceDatabase.build(context)
    val syncGuard: SyncGuard = SyncGuard()
    val syncPreferences: SyncPreferences = SyncPreferences(context)
    val syncApiClient: SyncApiClient = SyncApiClient()

    private val outboxWriter: SyncOutboxWriter = SyncOutboxWriter(
        outboxDao = database.syncOutboxDao(),
        syncGuard = syncGuard,
    )

    val categoryRepository: CategoryRepository = CategoryRepository(database, outboxWriter)
    val budgetRepository: BudgetRepository = BudgetRepository(database, outboxWriter)
    val transactionRepository: TransactionRepository = TransactionRepository(database, outboxWriter)
    val wishlistRepository: WishlistRepository = WishlistRepository(database, outboxWriter)

    val syncManager: SyncManager = SyncManager(
        database = database,
        syncGuard = syncGuard,
        preferences = syncPreferences,
        apiClient = syncApiClient,
    )
}
