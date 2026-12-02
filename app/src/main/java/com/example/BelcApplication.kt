package com.example

import android.app.Application
import com.example.data.BelcRepository
import com.example.data.local.BelcDatabase
import com.example.data.local.UserPreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: BelcDatabase = BelcDatabase.getInstance(application)
    val preferencesStore: UserPreferencesStore = UserPreferencesStore(application)
    val repository: BelcRepository = BelcRepository(database, preferencesStore)
}

class BelcApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.repository.ensureReferenceDataSeeded()
        }
    }
}
