package com.zoutiw.plaspam.data.local

import android.content.Context
import android.util.Log
import java.io.File

/**
 * Performs idempotent Plaspam stale temporary cache cleanup on startup,
 * keeping authentic Plaspam user data and preferences intact.
 */
object PlaspamCacheCleaner {

    private const val TAG = "PlaspamCacheCleaner"
    private const val CLEANER_STATE_PREFS = "plaspam_cache_state"
    private const val KEY_CLEAN_EPOCH = "plaspam_clean_cache_epoch"
    private const val CURRENT_CLEAN_EPOCH = 3

    private val STALE_CACHE_SUBDIRS = listOf(
        "image_cache",
        "coil_cache",
        "plaspam_image_cache",
        "video_thumbs",
        "okhttp_cache",
        "temp_media",
        "lottie_network_cache"
    )

    data class CleanupSummary(
        val clearedStaleCacheDirsCount: Int = 0
    )

    /**
     * Runs stale temporary cache cleanup once per [CURRENT_CLEAN_EPOCH].
     * Always safe to invoke early in [android.app.Application.onCreate].
     */
    @Synchronized
    fun cleanStaleCachesIfNeeded(context: Context): CleanupSummary {
        val appContext = context.applicationContext ?: context
        val statePrefs = runCatching {
            appContext.getSharedPreferences(CLEANER_STATE_PREFS, Context.MODE_PRIVATE)
        }.getOrNull()

        val completedEpoch = statePrefs?.getInt(KEY_CLEAN_EPOCH, 0) ?: 0
        if (completedEpoch >= CURRENT_CLEAN_EPOCH) {
            return CleanupSummary()
        }

        val summary = forceCleanStaleCaches(appContext)
        runCatching {
            statePrefs?.edit()?.putInt(KEY_CLEAN_EPOCH, CURRENT_CLEAN_EPOCH)?.apply()
        }
        return summary
    }

    /**
     * Immediately clears stale/temporary Plaspam cache directories and `.tmp` files
     * while preserving all authentic `plaspam_*` user data and preferences.
     */
    @Synchronized
    fun forceCleanStaleCaches(context: Context): CleanupSummary {
        val appContext = context.applicationContext ?: context
        val clearedCaches = clearStaleCaches(appContext)
        Log.i(TAG, "Plaspam stale cache cleanup complete: cacheDirs=$clearedCaches")
        return CleanupSummary(clearedStaleCacheDirsCount = clearedCaches)
    }

    private fun clearStaleCaches(appContext: Context): Int {
        var clearedCount = 0
        val cacheRoots = listOfNotNull(
            runCatching { appContext.cacheDir }.getOrNull(),
            runCatching { appContext.externalCacheDir }.getOrNull()
        ).distinctBy { it.absolutePath }

        for (root in cacheRoots) {
            for (subDirName in STALE_CACHE_SUBDIRS) {
                runCatching {
                    val target = File(root, subDirName)
                    if (target.exists() && target.deleteRecursively()) {
                        clearedCount++
                    }
                }
            }
            runCatching {
                root.listFiles()?.forEach { entry ->
                    if (entry.isFile && entry.name.endsWith(".tmp")) {
                        if (entry.delete()) {
                            clearedCount++
                        }
                    }
                }
            }
        }
        return clearedCount
    }
}
