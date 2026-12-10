package com.zoutiw.plaspam

import android.app.Application
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.google.firebase.FirebaseApp

/**
 * Custom Application class for Plaspam.
 * Initializes Firebase safely once at process creation and configures a bounded
 * Coil ImageLoader to prevent OutOfMemoryError crashes during feed and chat scrolling.
 */
class PlaspamApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }.onFailure { t ->
            Log.w("PlaspamApplication", "FirebaseApp initialization skipped or failed", t)
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("plaspam_image_cache"))
                    .maxSizeBytes(50L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }
}
