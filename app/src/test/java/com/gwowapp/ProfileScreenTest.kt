package com.gwowapp

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.gwowapp.data.mock.MockProfileData
import com.gwowapp.data.model.User
import com.gwowapp.ui.screens.ProfileScreen
import com.gwowapp.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleUser = User(
        id = "usr_current_8921",
        username = "jhon_peterson",
        name = "Jhon Peterson",
        avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=600&q=80",
        bio = "Pasyone de fotografi, vwayaj ak teknoloji | Kreye kontni chak jou",
        followersCount = 325,
        followingCount = 48,
        isVerified = true,
        interests = listOf("Fotografi", "Teknoloji", "Vwayaj")
    )

    @Test
    fun profileScreen_rendersHeaderIdentityStatsAndTabsCorrectly() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = emptyList(),
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onUpdateProfile = { _, _, _, _ -> },
                    onLike = {},
                    onComment = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {}
                )
            }
        }

        // 1. Top bar elements
        composeTestRule.onNodeWithTag("profile_back_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_brand_wordmark").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_overflow_menu_btn").assertIsDisplayed()

        // 2. Cover, Avatar, Online indicator
        composeTestRule.onNodeWithTag("profile_cover_image").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_cover_camera_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_avatar_image").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_online_indicator").assertIsDisplayed()

        // 3. Identity & Bio
        composeTestRule.onNodeWithTag("profile_display_name")
            .assertIsDisplayed()
            .assertTextEquals("Jhon Peterson")
        composeTestRule.onNodeWithText("@jhon_peterson").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_verified_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_bio_text").assertIsDisplayed()

        // 4. Strictly ONE "Edit Pwofil" button on screen
        composeTestRule.onAllNodesWithTag("edit_profile_btn").assertCountEquals(1)
        composeTestRule.onAllNodesWithText("Edit Pwofil").assertCountEquals(1)

        // 5. Compact Statistics Panel ("Zanmi", "Gwoup", "Pòs", "Sove")
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_statistics_panel"))
        composeTestRule.onNodeWithTag("profile_statistics_panel").assertIsDisplayed()
        composeTestRule.onNodeWithText("Zanmi").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gwoup").assertIsDisplayed()
        composeTestRule.onNodeWithText("325").assertIsDisplayed()
        composeTestRule.onNodeWithText("48").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.2K").assertIsDisplayed()
        composeTestRule.onNodeWithText("256").assertIsDisplayed()

        // 6. Content Tabs: ONLY Pòs, Medya, Sove (NO Estati tab)
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_tabs_row"))
        composeTestRule.onNodeWithTag("profile_tab_posts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_tab_media").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_tab_saved").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Estati").assertCountEquals(0)
    }

    @Test
    fun profileScreen_tabSwitchingAndEditProfileModalWork() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = emptyList(),
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onUpdateProfile = { _, _, _, _ -> },
                    onLike = {},
                    onComment = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {}
                )
            }
        }

        // Scroll to tabs row
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_tabs_row"))

        // Verify Pòs tab renders native GwowApp PostCard
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("post_card_prof_prev_1_${sampleUser.id}"))
        composeTestRule.onNodeWithTag("post_card_prof_prev_1_${sampleUser.id}").assertIsDisplayed()

        // Scroll back to tabs row and switch to Medya tab (3-column media grid)
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_tabs_row"))
        composeTestRule.onNodeWithTag("profile_tab_media").performClick()
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_grid_tile_prof_prev_1_${sampleUser.id}"))
        composeTestRule.onNodeWithTag("profile_grid_tile_prof_prev_1_${sampleUser.id}").assertIsDisplayed()

        // Switch to Sove tab
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_tabs_row"))
        composeTestRule.onNodeWithTag("profile_tab_saved").performClick()

        // Switch back to Pòs tab
        composeTestRule.onNodeWithTag("profile_tab_posts").performClick()

        // Scroll back to header and open Edit Profile sheet via the single "Edit Pwofil" button
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("edit_profile_btn"))
        composeTestRule.onNodeWithTag("edit_profile_btn").performClick()
        composeTestRule.onNodeWithTag("save_profile_btn").assertIsDisplayed()
    }

    @Test
    fun mockProfileData_formatsCompactCountsAndProvidesPreviewPosts() {
        assertEquals("325", MockProfileData.formatCompactCount(325))
        assertEquals("1.2K", MockProfileData.formatCompactCount(1200))
        assertEquals("2.4K", MockProfileData.formatCompactCount(2400))

        val previewPosts = MockProfileData.getPreviewPostsForUser(sampleUser)
        assertEquals(6, previewPosts.size)
        assertTrue(previewPosts.any { it.isSaved })
    }

    @Test
    fun profileScreen_postsTabUsesCentralizedPostCardWithNativeActions() {
        var likedPostId: String? = null
        var savedPostId: String? = null
        var sharedPostId: String? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = emptyList(),
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onUpdateProfile = { _, _, _, _ -> },
                    onLike = { likedPostId = it.id },
                    onComment = {},
                    onSave = { savedPostId = it.id },
                    onShare = { sharedPostId = it.id },
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {}
                )
            }
        }

        val firstPostId = "prof_prev_1_${sampleUser.id}"

        // Scroll to the first centralized PostCard in the Pòs tab
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("post_card_$firstPostId"))
        composeTestRule.onNodeWithTag("post_card_$firstPostId").assertIsDisplayed()

        // Verify centralized PostCard action bar buttons are displayed and interactive
        composeTestRule.onNodeWithTag("like_btn_$firstPostId").assertIsDisplayed().performClick()
        assertEquals(firstPostId, likedPostId)

        composeTestRule.onNodeWithTag("save_btn_$firstPostId").assertIsDisplayed().performClick()
        assertEquals(firstPostId, savedPostId)

        composeTestRule.onNodeWithTag("share_btn_$firstPostId").assertIsDisplayed().performClick()
        assertEquals(firstPostId, sharedPostId)

        composeTestRule.onNodeWithTag("post_menu_btn_$firstPostId").assertIsDisplayed()
    }

    @Test
    fun sharePostBottomSheet_rendersFullBleedRowsAndHandlesActionsWithoutCrash() {
        val samplePost = MockProfileData.getPreviewPostsForUser(sampleUser).first()
        var dismissed = false
        val sentMessages = mutableListOf<Pair<String, String>>()

        composeTestRule.setContent {
            MyApplicationTheme {
                com.gwowapp.ui.components.SharePostBottomSheet(
                    post = samplePost,
                    conversations = emptyList(),
                    onSendToChat = { convId, text -> sentMessages.add(convId to text) },
                    onNavigateToChat = {},
                    onShareToStatus = { _, _ -> },
                    onDismiss = { dismissed = true }
                )
            }
        }

        // Verify the bottom sheet content, contacts row, and actions row render edge-to-edge with equal full width
        val contentBounds = composeTestRule.onNodeWithTag("share_post_bottom_sheet_content")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val contactsRowBounds = composeTestRule.onNodeWithTag("share_contacts_row")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val actionsRowBounds = composeTestRule.onNodeWithTag("share_actions_row")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot

        assertEquals(contentBounds.left, contactsRowBounds.left, 0.5f)
        assertEquals(contentBounds.right, contactsRowBounds.right, 0.5f)
        assertEquals(contentBounds.left, actionsRowBounds.left, 0.5f)
        assertEquals(contentBounds.right, actionsRowBounds.right, 0.5f)

        // Verify QR Code inline toggle works without nested dialog crash
        composeTestRule.onNodeWithTag("share_qr_code_btn").performClick()
        composeTestRule.onNodeWithTag("share_qr_inline_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_qr_inline_btn").performClick()

        // Verify selecting a contact and sending works without crash
        composeTestRule.onNodeWithTag("share_contact_usr_sarah_102").performClick()
        composeTestRule.onNodeWithTag("send_multi_contacts_btn").assertIsDisplayed().performClick()
        assertEquals(1, sentMessages.size)
        assertTrue(dismissed)
    }
}
