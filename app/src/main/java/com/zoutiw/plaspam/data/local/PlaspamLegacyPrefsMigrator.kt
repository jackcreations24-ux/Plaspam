package com.zoutiw.plaspam.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Performs an idempotent one-time migration of authentic user preferences from legacy `gwow_*`
 * SharedPreferences files into `plaspam_*` stores, filtering out any fictional/demo keys.
 */
object PlaspamLegacyPrefsMigrator {

    private const val FLAG_MIGRATED = "migrated_from_gwow_v1"

    private val DEMO_KEY_SUBSTRINGS = listOf(
        "usr_guest",
        "mock_",
        "gwow_user",
        "conv_gwow_secure",
        "usr_marcus_205",
        "usr_sarah_102",
        "live_room_sarah_102"
    )

    private fun isDemoOrFakeKey(key: String, value: Any?): Boolean {
        val lowerKey = key.lowercase()
        if (DEMO_KEY_SUBSTRINGS.any { lowerKey.contains(it) }) return true
        val strVal = (value as? String)?.lowercase().orEmpty()
        if (DEMO_KEY_SUBSTRINGS.any { strVal.contains(it) }) return true
        if (strVal.contains("unsplash.com") || strVal.contains("commondatastorage.googleapis.com") || strVal.contains("soundhelix.com")) {
            return true
        }
        return false
    }

    @Synchronized
    fun migrateIfNeeded(
        context: Context,
        legacyPrefsName: String,
        targetPrefs: SharedPreferences,
        skipDemoEntries: Boolean = true
    ) {
        if (targetPrefs.getBoolean(FLAG_MIGRATED, false)) return
        val appContext = context.applicationContext ?: context
        runCatching {
            val legacyPrefs = appContext.getSharedPreferences(legacyPrefsName, Context.MODE_PRIVATE)
            val allEntries = legacyPrefs.all
            val targetEditor = targetPrefs.edit()
            if (allEntries.isNotEmpty()) {
                for ((key, value) in allEntries) {
                    if (key == FLAG_MIGRATED || value == null) continue
                    if (skipDemoEntries && isDemoOrFakeKey(key, value)) continue
                    if (targetPrefs.contains(key)) continue
                    when (value) {
                        is String -> targetEditor.putString(key, value)
                        is Boolean -> targetEditor.putBoolean(key, value)
                        is Int -> targetEditor.putInt(key, value)
                        is Long -> targetEditor.putLong(key, value)
                        is Float -> targetEditor.putFloat(key, value)
                        is Set<*> -> {
                            @Suppress("UNCHECKED_CAST")
                            val stringSet = (value as? Set<String>)
                            if (stringSet != null) {
                                targetEditor.putStringSet(key, stringSet)
                            }
                        }
                    }
                }
                legacyPrefs.edit().clear().apply()
            }
            targetEditor.putBoolean(FLAG_MIGRATED, true).apply()
        }
    }
}
