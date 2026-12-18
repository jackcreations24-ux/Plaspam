package com.zoutiw.plaspam

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.data.local.PlaspamCacheCleaner
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.theme.GlassStyle
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaspamCacheCleanerAndCrashSafetyTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun cacheCleaner_clearsStaleCachesWhilePreservingPlaspamStores() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Reset clean epoch so full clean runs deterministically
        context.getSharedPreferences("plaspam_cache_state", Context.MODE_PRIVATE).edit().clear().commit()

        // 1. Seed authentic Plaspam SharedPreferences
        context.getSharedPreferences("plaspam_app_settings", Context.MODE_PRIVATE).edit()
            .putString("keep_me", "plaspam_only").commit()

        // 2. Seed stale cache dirs, temporary .tmp file, and an authentic Plaspam file
        val staleCoilDir = File(context.cacheDir, "plaspam_image_cache").apply {
            mkdirs()
            File(this, "stale.bin").writeText("stale")
        }
        val staleTempFile = File(context.cacheDir, "stale_upload_part.tmp").apply {
            writeText("temp_bytes")
        }
        val authenticPlaspamFile = File(context.filesDir, "plaspam_keep_marker.txt").apply {
            writeText("authentic")
        }

        // 3. Seed authentic Plaspam notification channel
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel("plaspam_chat_conv_123_active", "Plaspam Chat", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        // Run cleaner
        val summary = PlaspamCacheCleaner.cleanStaleCachesIfNeeded(context)

        // Verify stale cache directories and .tmp files were cleared
        assertFalse(staleCoilDir.exists())
        assertFalse(staleTempFile.exists())
        assertTrue(summary.clearedStaleCacheDirsCount >= 2)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val remainingIds = nm.notificationChannels.map { it.id }
            assertTrue(remainingIds.contains("plaspam_chat_conv_123_active"))
        }

        // Verify authentic Plaspam data was preserved untouched
        assertEquals(
            "plaspam_only",
            context.getSharedPreferences("plaspam_app_settings", Context.MODE_PRIVATE).getString("keep_me", null)
        )
        assertTrue(authenticPlaspamFile.exists())
        authenticPlaspamFile.delete()
    }

    @Test
    fun glassStyleOrbAndPill_zeroSizeRenderDoesNotCrash() {
        composeTestRule.setContent {
            PlaspamTheme {
                Box(modifier = Modifier.size(0.dp).then(GlassStyle.orb()))
                Box(modifier = Modifier.size(0.dp).then(GlassStyle.pill()))
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun plaspamRepository_recoversCleanlyFromCorruptedDatabaseFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("plaspam_database.db")
        dbFile.parentFile?.mkdirs()
        dbFile.writeText("NOT_A_VALID_SQLITE_FILE_CORRUPTED_BYTES")

        val repo = PlaspamRepository(context)
        try {
            assertNotNull(repo.currentUser.value)
            assertNotNull(repo.statusesFlow.value)
            assertNotNull(repo.conversationsFlow.value)
        } finally {
            repo.close()
        }
    }
}
