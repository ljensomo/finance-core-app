package com.financecore.app

import android.app.Application
import com.financecore.app.di.AppContainer

class FinanceCoreApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
