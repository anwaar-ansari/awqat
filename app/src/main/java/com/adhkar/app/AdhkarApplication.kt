package com.adhkar.app

import android.app.Application
import kotlinx.coroutines.launch

class AdhkarApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.applicationScope.launch { container.seedLoader.ensureSeeded() }
    }
}
