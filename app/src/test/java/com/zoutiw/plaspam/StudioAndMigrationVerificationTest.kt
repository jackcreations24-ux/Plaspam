package com.zoutiw.plaspam

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.components.ProfileStudioBoard
import com.zoutiw.plaspam.ui.screens.ProfileStudioBoardScreen
import com.zoutiw.plaspam.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class StudioAndMigrationVerificationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val realCreator = User(
        id = "uid_creator_real_1",
        username = "kreyate_reyel",
        name = "Kreyatè Reyèl",
        avatarUrl = "",
        bio = "Kont reyèl"
    )

    @Test
    fun studioBoardScreen_startsAtZeroAndContainsZeroFakeData() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileStudioBoardScreen(
                    currentUser = realCreator,
                    userPosts = emptyList(),
                    onBack = {},
                    onEditPost = { _, _, _, _ -> },
                    onDeletePost = {},
                    onToggleVisibility = {},
                    onOpenPayoutSetup = {},
                    savedPaymentMethod = "",
                    liveSessions = emptyList()
                )
            }
        }

        // Analytics tab starts strictly at zero with no fake charts or inflated percentages
        composeTestRule.onNodeWithTag("studio_stat_views_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Okenn pòs poko pibliye").assertIsDisplayed()
        composeTestRule.onNodeWithText("To 0.0% (reyèl)").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Kiltirèl Ayiti", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("38.5h", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("24.8K", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("94.2%", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("+14.2%", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("8.4%", substring = true).assertCountEquals(0)

        // Switch to Monetization tab -> must show $0.00, 0 💎, 0 Tranzaksyon, and zero fake sponsors/history
        composeTestRule.onNodeWithTag("studio_tab_monetization").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("0 Tranzaksyon").assertIsDisplayed()
        composeTestRule.onNodeWithText("Okenn tranzaksyon peman poko anrejistre.").assertIsDisplayed()
        composeTestRule.onNodeWithText("$0.00 USD (0 💎)").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("1,425.80", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("250.00", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("PayPal (Konfime)", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("3 kontra sponsor", substring = true).assertCountEquals(0)
    }

    @Test
    fun profileStudioBoard_reflectsRealLiveEarningsAndZeroWhenEmpty() {
        val realLiveSession = LiveRoomSession(
            id = "live_real_1",
            postId = "post_real_1",
            host = realCreator,
            title = "Live Reyèl",
            viewerCount = 20,
            peakViewerCount = 25,
            likesCount = 10,
            totalDiamondsEarned = 40
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileStudioBoard(
                    currentUser = realCreator,
                    userPosts = emptyList(),
                    liveSessions = listOf(realLiveSession),
                    onEditPost = {},
                    onDeletePost = {},
                    onToggleVisibility = {},
                    onOpenPayouts = {}
                )
            }
        }

        // Open Monetization tab and confirm exact 40 💎 = $5.00 USD computation (no $1,425.80 fake balance)
        composeTestRule.onNodeWithTag("studio_tab_monetization").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("40 💎").assertCountEquals(2)
        composeTestRule.onAllNodesWithText("40 💎")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("$5.00 USD (40 💎)").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("1,425.80", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("12,450", substring = true).assertCountEquals(0)
    }

    @Test
    fun legacyMigration_preservesAuthenticUserAndUsernameOwnershipWhilePurgingDemoEntries() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Clear target & legacy stores cleanly before test
        listOf(
            "plaspam_verified_identity_prefs",
            "plaspam_update_safe_session_store",
            "plaspam_app_settings",
            "gwow_verified_identity_prefs",
            "gwow_update_safe_session_store",
            "gwow_app_settings"
        ).forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
        }

        // Populate legacy gwow_* prefs with BOTH authentic data and legacy demo data
        context.getSharedPreferences("gwow_verified_identity_prefs", Context.MODE_PRIVATE).edit()
            .putString("active_phone_uid", "uid_real_777")
            .putString("user_uid_real_777_phone", "+50934123456")
            .putString("user_uid_real_777_username", "otantik_user")
            .putString("user_uid_real_777_displayName", "Itilizatè Otantik")
            .putBoolean("user_uid_real_777_onboarding", true)
            .putString("uname_owner_otantik_user", "uid_real_777")
            // Legacy other user ownership & demo entries
            .putString("uname_owner_dezyem_non", "uid_real_888")
            .putString("user_mock_sarah_displayName", "Fake Sarah")
            .putString("uname_owner_demo_fake", "usr_sarah_102")
            .putString("user_usr_guest_username", "guest")
            .commit()

        context.getSharedPreferences("gwow_app_settings", Context.MODE_PRIVATE).edit()
            .putString("pref_payout_method_uid_real_777", "MonCash (+50934123456)")
            .putString("pref_custom_cover_usr_marcus_205", "https://images.unsplash.com/photo-demo")
            .commit()

        val manager = SessionPersistenceManager(context)
        val snapshot = manager.reconcileAndLoadSnapshot()

        // Authentic session is preserved
        assertNotNull(snapshot)
        assertEquals("uid_real_777", snapshot?.uid)
        assertEquals("otantik_user", snapshot?.username)

        // Authentic multi-account username ownership survived in plaspam_verified_identity_prefs
        val migratedIdentityPrefs = context.getSharedPreferences("plaspam_verified_identity_prefs", Context.MODE_PRIVATE)
        assertEquals("uid_real_777", migratedIdentityPrefs.getString("uname_owner_otantik_user", null))
        assertEquals("uid_real_888", migratedIdentityPrefs.getString("uname_owner_dezyem_non", null))

        // Demo/fake records were filtered out and never migrated
        assertNull(migratedIdentityPrefs.getString("user_mock_sarah_displayName", null))
        assertNull(migratedIdentityPrefs.getString("uname_owner_demo_fake", null))
        assertNull(migratedIdentityPrefs.getString("user_usr_guest_username", null))

        // Legacy gwow_verified_identity_prefs was cleared after migration
        assertTrue(context.getSharedPreferences("gwow_verified_identity_prefs", Context.MODE_PRIVATE).all.isEmpty())

        // Authentic payout preference migrated to plaspam_app_settings while demo cover URL was excluded
        val settingsManager = SettingsManager(context)
        assertEquals("MonCash (+50934123456)", settingsManager.getPayoutMethod("uid_real_777"))
        assertFalse(
            context.getSharedPreferences("plaspam_app_settings", Context.MODE_PRIVATE)
                .contains("pref_custom_cover_usr_marcus_205")
        )
    }
}
