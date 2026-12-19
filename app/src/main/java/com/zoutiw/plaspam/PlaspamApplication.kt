package com.zoutiw.plaspam

import android.app.Application
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Custom Application class for Plaspam.
 * Initializes Firebase safely once at process creation, enables Firestore persistent disk cache
 * for offline-first resilient auto-sync, schedules non-blocking stale cache cleanup on IO,
 * and configures a bounded Coil ImageLoader.
 */
class PlaspamApplication : Application(), ImageLoaderFactory {

    private val initErrorHandler = kotlinx.coroutines.CoroutineExceptionHandler { _, throwable ->
        Log.w("PlaspamApplication", "Uncaught background init error", throwable)
    }
    private val appInitScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + initErrorHandler)
    private val firebaseInitialized = AtomicBoolean(false)

    override fun onCreate() {
        super.onCreate()
        ensureFirebaseInitialized()
        appInitScope.launch {
            runCatching {
                com.zoutiw.plaspam.data.local.PlaspamCacheCleaner.cleanStaleCachesIfNeeded(this@PlaspamApplication)
            }.onFailure { t ->
                Log.w("PlaspamApplication", "Stale cache cleanup skipped", t)
            }
        }
    }

    fun ensureFirebaseInitialized() {
        if (!firebaseInitialized.compareAndSet(false, true)) return
        runCatching {
            val app = FirebaseApp.getApps(this).firstOrNull()
                ?: FirebaseApp.initializeApp(this)
            if (app != null) {
                val dbId = runCatching { getString(R.string.firestore_database_id) }.getOrDefault("(default)")
                val firestore = FirebaseFirestore.getInstance(app, dbId)
                val offlineFirstSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                            .build()
                    )
                    .build()
                runCatching {
                    firestore.firestoreSettings = offlineFirstSettings
                }
            }
        }.onFailure { t ->
            firebaseInitialized.set(false)
            Log.w("PlaspamApplication", "FirebaseApp / Firestore offline persistence initialization skipped", t)
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(coil.intercept.Interceptor { chain ->
                    val raw = chain.request.data
                    val resolvedData = when (raw) {
                        is String -> com.zoutiw.plaspam.util.PlaspamImageModelResolver.resolve(raw) ?: raw
                        is android.net.Uri -> com.zoutiw.plaspam.util.PlaspamImageModelResolver.resolve(raw.toString()) ?: raw
                        else -> raw
                    }
                    val nextRequest = if (resolvedData !== raw) {
                        chain.request.newBuilder().data(resolvedData).build()
                    } else {
                        chain.request
                    }
                    chain.proceed(nextRequest)
                })
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("plaspam_coil_v4_cache"))
                    .maxSizeBytes(50L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }
}
