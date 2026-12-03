package com.nutricore.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.memory.MemoryCache
import com.nutricore.app.data.local.NutriCoreDatabase
import com.nutricore.app.data.local.UserPreferencesStore
import com.nutricore.app.data.repository.NutriCoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NutriCoreContainer(application: Application) {
    val database: NutriCoreDatabase = NutriCoreDatabase.getInstance(application)
    val preferencesStore: UserPreferencesStore = UserPreferencesStore(application)
    val repository: NutriCoreRepository = NutriCoreRepository(
        context = application,
        db = database,
        prefs = preferencesStore
    )
}

class NutriCoreApp : Application(), ImageLoaderFactory {
    lateinit var container: NutriCoreContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = NutriCoreContainer(this)
        appScope.launch {
            container.repository.ensureSeeded()
        }
    }

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(0.28)
                .build()
        }
        .diskCache(null) // All images are already fast local APK assets
        .allowHardware(true)
        .allowRgb565(true)
        .crossfade(false) // Instant zero-jank rendering during fast scrolling & tab switches
        .build()
}
