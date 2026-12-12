package com.zoutiw.plaspam

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.data.mock.MockProfileData
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.screens.ProfileScreen
import com.zoutiw.plaspam.ui.theme.MyApplicationTheme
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

    private fun buildSampleUserPosts(user: User = sampleUser): List<Post> = listOf(
        Post(
            id = "prof_prev_1_${user.id}",
            author = user,
            type = PostType.IMAGE,
            title = "Bèl solèy kouche nan Okap",
            content = "Fotografi pran an dirèk.",
            mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800",
            thumbnailUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800",
            likesCount = 12,
            isSaved = false
        ),
        Post(
            id = "prof_prev_2_${user.id}",
            author = user,
            type = PostType.TEXT,
            title = "Konsèy Teknoloji",
            content = "Plaspam clean ak reyèl.",
            likesCount = 5,
            isSaved = true
        )
    )

    @Test
    fun profileScreen_rendersHeaderIdentityStatsAndTabsCorrectly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settingsManager = SettingsManager(context).apply {
            setCustomLocation(sampleUser.id, "Pòtoprens, Ayiti")
            setCustomProfession(sampleUser.id, "Fotograf & Kreyatè")
        }
        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = buildSampleUserPosts(),
                    settingsManager = settingsManager,
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onOpenSettings = {},
                    onOpenPrivacySettings = {},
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
        composeTestRule.onNodeWithTag("profile_avatar_camera_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_activity_status_badge").assertIsDisplayed()

        // 3. Identity & Bio
        composeTestRule.onNodeWithTag("profile_display_name")
            .assertIsDisplayed()
            .assertTextEquals("Jhon Peterson")
        composeTestRule.onNodeWithText("@jhon_peterson").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_verified_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_bio_text").assertIsDisplayed()

        // 4. Strictly ONE "Pwofil" edit button on screen and NO gift button in author block
        composeTestRule.onAllNodesWithTag("edit_profile_btn").assertCountEquals(1)
        composeTestRule.onAllNodesWithText("Pwofil").assertCountEquals(1)
        composeTestRule.onAllNodesWithTag("profile_virtual_gift_support_btn").assertCountEquals(0)

        // 4b. Address & Profession placed horizontally side-by-side cleanly below the Avatar
        val avatarBounds = composeTestRule.onNodeWithTag("profile_avatar_image").fetchSemanticsNode().boundsInRoot
        val locationBounds = composeTestRule.onNodeWithTag("profile_location_text").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val professionBounds = composeTestRule.onNodeWithTag("profile_profession_text").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        composeTestRule.onNodeWithTag("profile_location_profession_row").assertIsDisplayed()
        assertTrue(locationBounds.top >= avatarBounds.bottom)
        assertTrue(professionBounds.top >= avatarBounds.bottom)
        assertTrue(locationBounds.right < professionBounds.left)

        // 5. Compact Statistics Panel ("Zanmi", "Gwoup", "Pòs", "Sove")
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_statistics_panel"))
        composeTestRule.onNodeWithTag("profile_statistics_panel").assertIsDisplayed()
        composeTestRule.onNodeWithText("Zanmi").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gwoup").assertIsDisplayed()
        composeTestRule.onNodeWithText("325").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("1").assertIsDisplayed()

        // 6. Content Tabs: ONLY Pòs, Medya, Sove (NO Estati tab)
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_tabs_row"))
        composeTestRule.onNodeWithTag("profile_tab_posts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_tab_media").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_tab_saved").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Estati").assertCountEquals(0)

        // 7. Owner role menu items ARE visible for the profile owner in the 3-dots menu
        composeTestRule.onNodeWithTag("profile_overflow_menu_btn").performClick()
        composeTestRule.onNodeWithTag("profile_overflow_blocked_users_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_privacy_settings_menu_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_lock_session_menu_item").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_logout_menu_item").assertIsDisplayed()
    }

    @Test
    fun profileScreen_tabSwitchingAndEditProfileModalWork() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileScreen(
                    user = sampleUser,
                    allPosts = buildSampleUserPosts(),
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

        // Verify Pòs tab renders native Plaspam PostCard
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

        // Scroll back to header and open Edit Profile sheet via the single "Pwofil" button
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("edit_profile_btn"))
        composeTestRule.onNodeWithTag("edit_profile_btn").performClick()
        composeTestRule.onNodeWithTag("save_profile_btn").assertIsDisplayed()

        // Verify "Chwazi nan..." subtitle is removed inside Edit Profile
        composeTestRule.onAllNodesWithText("Chwazi nan", substring = true).assertCountEquals(0)

        // Open Profile Photo Setup sheet from Edit Profile and verify "Chwazi nan..." and Plaspam avatars strip are removed
        composeTestRule.onNodeWithTag("edit_profile_change_photo_row").performClick()
        composeTestRule.onNodeWithTag("profile_photo_setup_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("photo_sheet_gallery_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("photo_sheet_camera_btn").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Chwazi nan", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Chwazi yon Avata Plaspam").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("edge_to_edge_avatars_row").assertCountEquals(0)
    }

    @Test
    fun mockProfileData_formatsCompactCountsAndProvidesZeroFakePreviewPosts() {
        assertEquals("325", MockProfileData.formatCompactCount(325))
        assertEquals("1.2K", MockProfileData.formatCompactCount(1200))
        assertEquals("2.4K", MockProfileData.formatCompactCount(2400))

        val previewPosts = MockProfileData.getPreviewPostsForUser(sampleUser)
        assertTrue(previewPosts.isEmpty())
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
                    allPosts = buildSampleUserPosts(),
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
        val samplePost = buildSampleUserPosts().first()
        val realContacts = listOf(
            Conversation(
                id = "usr_sarah_102",
                participant = User(
                    id = "usr_sarah_102",
                    username = "sarah.tech",
                    name = "Sarah Jean-Louis",
                    avatarUrl = "",
                    bio = "Android Architect"
                ),
                lastMessage = "Bonjou"
            )
        )
        var dismissed = false
        val sentMessages = mutableListOf<Pair<String, String>>()

        composeTestRule.setContent {
            MyApplicationTheme {
                com.zoutiw.plaspam.ui.components.SharePostBottomSheet(
                    post = samplePost,
                    conversations = realContacts,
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

    @Test
    fun visitingOtherProfile_hidesExternalBlockAndReportButtons_andKeepsThemInOverflowMenu() {
        val otherCreator = User(
            id = "usr_sarah_102",
            username = "sarah.tech",
            name = "Sarah Jean-Louis",
            avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
            bio = "Kreyatè teknoloji ak AI",
            followersCount = 1200,
            followingCount = 150,
            isVerified = true
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ProfileScreen(
                    user = otherCreator,
                    currentUser = sampleUser,
                    isOwnProfile = false,
                    allPosts = emptyList(),
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    onOpenSettings = {},
                    onOpenPrivacySettings = {},
                    userEmail = "owner@plaspam.com",
                    userPhone = "+50937000000",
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

        // Visitor sees Follow CTA, while owner-only UI controls and private contact chips are hidden
        composeTestRule.onNodeWithTag("follow_creator_btn").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("profile_virtual_gift_support_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_action_block_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_action_report_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("edit_profile_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_cover_camera_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_avatar_camera_badge").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_open_studio_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_quick_privacy_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_visible_email_chip").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_visible_phone_chip").assertCountEquals(0)

        // Visitor sees Pòs and Medya tabs only; Sove tab is strictly owner-only
        composeTestRule.onNodeWithTag("profile_lazy_column")
            .performScrollToNode(hasTestTag("profile_tabs_row"))
        composeTestRule.onNodeWithTag("profile_tab_posts").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_tab_media").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("profile_tab_saved").assertCountEquals(0)

        // Visitor overflow menu exposes ONLY Report & Block target user — NO Settings, Privacy, Blocked list, Lock Session, or Logout
        composeTestRule.onNodeWithTag("profile_overflow_menu_btn").performClick()
        composeTestRule.onNodeWithTag("profile_overflow_report_user").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_overflow_block_user").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("profile_privacy_settings_menu_item").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("settings_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_overflow_blocked_users_list").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_lock_session_menu_item").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("profile_logout_menu_item").assertCountEquals(0)
    }
}
