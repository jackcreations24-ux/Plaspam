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
    fun sessionPersistence_preservesAuthenticPlaspamSessionAndSettings() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        listOf(
            "plaspam_cache_state",
            "plaspam_verified_identity_prefs",
            "plaspam_update_safe_session_store",
            "plaspam_app_settings"
        ).forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
        }

        // Authentic Plaspam payout settings stored must remain intact across session reconciliation
        context.getSharedPreferences("plaspam_app_settings", Context.MODE_PRIVATE).edit()
            .putString("pref_payout_method_uid_plaspam_1", "NatCash (+50937000000)")
            .commit()

        val manager = SessionPersistenceManager(context)
        val snapshot = manager.reconcileAndLoadSnapshot()

        // No unauthenticated session should be synthesized when stores are empty
        assertNull(snapshot)

        // Authentic Plaspam settings survived untouched
        val settingsManager = SettingsManager(context)
        assertEquals("NatCash (+50937000000)", settingsManager.getPayoutMethod("uid_plaspam_1"))
        assertEquals("", settingsManager.getPayoutMethod("uid_unknown_user"))
    }
}
