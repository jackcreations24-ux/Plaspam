package com.zoutiw.plaspam

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.CreatePostBottomSheet
import com.zoutiw.plaspam.ui.components.PostReactionStore
import com.zoutiw.plaspam.ui.components.SonicAudioAnnouncementStore
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import com.zoutiw.plaspam.ui.screens.FeedScreen
import com.zoutiw.plaspam.ui.screens.PlaspamStatusFeedScreen
import com.zoutiw.plaspam.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class FeedScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        PostReactionStore.clearAllForTesting()
        SonicAudioAnnouncementStore.resetForTesting()
        com.zoutiw.plaspam.data.local.PlaspamChatStateStore.clearReadConversationsForTesting()
    }

    private val sampleAuthor = User(
        id = "author_1",
        name = "Jean-Claude B.",
        username = "jeanclaudeb",
        avatarUrl = "https://cdn.plaspam.app/avatars/jean_claude.jpg",
        bio = "Dev Expert"
    )

    @Test
    fun feedScreen_monetizedPostsAppearInKonesansMasterclassCarouselWithPrices() {
        val monetizedPost = Post(
            id = "post_monetized_1",
            author = sampleAuthor,
            type = PostType.KNOWLEDGE,
            title = "Masterclass AI & Web3",
            content = "Aprann bati aplikasyon desantralize ak AI modèn.",
            mediaUrl = "https://cdn.plaspam.app/media/masterclass_ai.jpg",
            thumbnailUrl = "https://cdn.plaspam.app/media/masterclass_ai.jpg",
            priceUsd = 24.99,
            isPurchased = false,
            knowledgeDetails = KnowledgeContent(
                id = "post_monetized_1",
                title = "Masterclass AI & Web3",
                summary = "Aprann bati aplikasyon desantralize ak AI modèn.",
                fullGuide = "Gid konplè...",
                resourceType = "Masterclass & Kòd",
                modules = emptyList()
            )
        )

        val regularFeedPost = Post(
            id = "post_regular_1",
            author = sampleAuthor,
            type = PostType.IMAGE,
            title = "Bèl jounen nan vil Okap",
            content = "Foto sa a pran bò lanmè a jodi a.",
            mediaUrl = "https://cdn.plaspam.app/media/okap_beach.jpg",
            thumbnailUrl = "https://cdn.plaspam.app/media/okap_beach.jpg",
            priceUsd = 0.0
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                FeedScreen(
                    posts = listOf(monetizedPost, regularFeedPost),
                    commentsMap = emptyMap(),
                    onLike = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    onOpenAuthorProfile = {},
                    onAddComment = { _, _, _ -> }
                )
            }
        }

        // 1. Verify top carousel header "Konesans & Masterclass" is displayed
        composeTestRule.onNodeWithText("Konesans & Masterclass").assertIsDisplayed()

        // 2. Verify monetized post card in carousel with price tag ($24.99)
        composeTestRule.onNodeWithTag("featured_knowledge_${monetizedPost.id}").assertIsDisplayed()
        composeTestRule.onNodeWithText("$24.99").assertIsDisplayed()

        // 3. Verify regular post card is displayed in main community feed
        composeTestRule.onNodeWithTag("post_card_${regularFeedPost.id}").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bèl jounen nan vil Okap").assertIsDisplayed()
    }

    @Test
    fun postCard_startsWithNoPreRecordedReactionsAndShowsReactionOnlyWhenUserReacts() {
        var likeToggleCalls = 0
        var postState by mutableStateOf(
            Post(
                id = "post_react_test_1",
                author = sampleAuthor,
                type = PostType.TEXT,
                title = "Animasyon & Motion Design nan Jetpack Compose",
                content = "Gade kijan pou kreye tranzisyon mikwo-entèaktif.",
                likesCount = 0,
                commentsCount = 42,
                isLiked = false,
                priceUsd = 0.0
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                FeedScreen(
                    posts = listOf(postState),
                    commentsMap = emptyMap(),
                    onLike = { p ->
                        likeToggleCalls++
                        val newLiked = !p.isLiked
                        val newCount = if (newLiked) p.likesCount + 1 else (p.likesCount - 1).coerceAtLeast(0)
                        postState = p.copy(isLiked = newLiked, likesCount = newCount)
                    },
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    onOpenAuthorProfile = {},
                    onAddComment = { _, _, _ -> }
                )
            }
        }

        // Initially unliked with 0 reactions: NO pre-recorded reaction icons or count should appear
        composeTestRule.onNodeWithTag("post_engagement_reactions_post_react_test_1").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_reaction_count_post_react_test_1").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_reaction_overlay_post_react_test_1").assertDoesNotExist()

        // 1. Long-press on the reaction button opens the emoji picker overlay WITHOUT triggering normal Like
        composeTestRule.onNodeWithTag("like_btn_post_react_test_1").performTouchInput {
            longClick()
        }
        composeTestRule.waitForIdle()

        assertEquals(0, likeToggleCalls)
        assertFalse(postState.isLiked)
        composeTestRule.onNodeWithTag("post_reaction_overlay_post_react_test_1").assertIsDisplayed()

        // 2. Tap the expand (+) button to reveal the wider collection of emojis
        composeTestRule.onNodeWithTag("expand_post_reactions_btn_post_react_test_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("post_expanded_emoji_grid_post_react_test_1").assertIsDisplayed()

        // 3. Select a reaction ("Dife" / fire) from the picker overlay
        composeTestRule.onNodeWithTag("post_quick_reaction_entertainment_blazing_hype_fire_002_post_react_test_1")
            .performClick()
        composeTestRule.waitForIdle()

        // Overlay dismisses, reaction summary now appears with count "1", and button label shows "Dife"
        composeTestRule.onNodeWithTag("post_reaction_overlay_post_react_test_1").assertDoesNotExist()
        assertTrue(postState.isLiked)
        assertEquals(1, likeToggleCalls)
        composeTestRule.onNodeWithTag("post_engagement_reactions_post_react_test_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_reaction_count_post_react_test_1").assertTextEquals("1")
        composeTestRule.onNodeWithTag("like_icon_post_react_test_1", useUnmergedTree = true).assertIsDisplayed()

        // 4. Normal tap on the reaction button removes the reaction and hides the reaction summary again
        composeTestRule.onNodeWithTag("like_btn_post_react_test_1").performClick()
        composeTestRule.waitForIdle()

        assertFalse(postState.isLiked)
        assertEquals(2, likeToggleCalls)
        composeTestRule.onNodeWithTag("post_engagement_reactions_post_react_test_1").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_reaction_count_post_react_test_1").assertDoesNotExist()
        composeTestRule.onNodeWithTag("like_icon_post_react_test_1", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun futuristicAudioCapsule_andDeveloperAnnouncementConsole_workCorrectly() {
        var lastSeekTargetMs = -1L
        val audioPost = Post(
            id = "p_audio_futuristic_1",
            author = sampleAuthor,
            type = PostType.AUDIO,
            title = "Estrateji Negosyasyon & Kreye Sous Revni Dijital",
            content = "Sesyon odyo 20 minit pou aprann kijan pou monetise konpetans dijital ou.",
            mediaUrl = "https://cdn.plaspam.app/audio/podcast_session_2.mp3",
            durationMs = 400_000L,
            likesCount = 0,
            commentsCount = 22,
            isLiked = false,
            priceUsd = 0.0
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                FeedScreen(
                    posts = listOf(audioPost),
                    commentsMap = emptyMap(),
                    onLike = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    onOpenAuthorProfile = {},
                    onAddComment = { _, _, _ -> },
                    onSeekVideoTo = { _, targetMs -> lastSeekTargetMs = targetMs }
                )
            }
        }

        // 1. Verify Futuristic Audio Capsule and Developer "Nouvo Fonksyon" badge are displayed
        composeTestRule.onNodeWithTag("sonic_audio_capsule_p_audio_futuristic_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_futuristic_badge_p_audio_futuristic_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_dev_announcement_btn_p_audio_futuristic_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_waveform_scrubber_p_audio_futuristic_1").assertIsDisplayed()

        // 2. Verify Speed Cycler (1.0x -> 1.25x) and Spatial 3D toggle
        composeTestRule.onNodeWithText("1.0x").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_speed_btn_p_audio_futuristic_1").performClick()
        composeTestRule.onNodeWithText("1.25x").assertIsDisplayed()

        composeTestRule.onNodeWithText("Spatial 3D").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_spatial_btn_p_audio_futuristic_1").performClick()
        composeTestRule.onNodeWithText("Estereyo").assertIsDisplayed()

        // 3. Verify Smart Chapter chip ("Pwen Kle" at 35% of 400,000ms = 140,000ms) seeks accurately
        composeTestRule.onNodeWithTag("audio_chapter_chip_1_p_audio_futuristic_1").performClick()
        assertEquals(140_000L, lastSeekTargetMs)

        // 4. Open Developer Announcement Console dialog
        composeTestRule.onNodeWithTag("audio_dev_announcement_btn_p_audio_futuristic_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("audio_dev_announcement_dialog_p_audio_futuristic_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nouvo Fonksyon: Kapsil Odyo Fitiris (Sonic AI 2.0)").assertIsDisplayed()

        // 5. Click "Aktive Anons & Teste Kapsil Odyo a" to launch playback and close dialog
        composeTestRule.onNodeWithTag("audio_dev_test_launch_btn_p_audio_futuristic_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("audio_dev_announcement_dialog_p_audio_futuristic_1").assertDoesNotExist()
    }

    @Test
    fun feedScreen_whenIsLoading_displaysShimmerSkeletonLoaders_andTransitionsToContent() {
        var loadingState by mutableStateOf(true)
        val regularFeedPost = Post(
            id = "post_skeleton_test_1",
            author = sampleAuthor,
            type = PostType.IMAGE,
            title = "Plaspam 3D Glassmorphism UI",
            content = "Tès sou chajman shimmer skeleton nan feed la.",
            mediaUrl = "https://cdn.plaspam.app/media/glassmorphism_ui.jpg",
            thumbnailUrl = "https://cdn.plaspam.app/media/glassmorphism_ui.jpg",
            priceUsd = 0.0
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                FeedScreen(
                    posts = listOf(regularFeedPost),
                    commentsMap = emptyMap(),
                    isLoading = loadingState,
                    onLike = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, _ -> },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    onOpenAuthorProfile = {},
                    onAddComment = { _, _, _ -> }
                )
            }
        }

        // 1. While isLoading is true, shimmer skeleton loaders are displayed
        composeTestRule.onNodeWithTag("skeleton_knowledge_carousel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skeleton_knowledge_card_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skeleton_post_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_card_${regularFeedPost.id}").assertDoesNotExist()

        // 2. When loading finishes, skeleton loaders disappear and real feed content appears
        loadingState = false
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("skeleton_knowledge_carousel").assertDoesNotExist()
        composeTestRule.onNodeWithTag("skeleton_post_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_card_${regularFeedPost.id}").assertIsDisplayed()
    }

    @Test
    fun createAudioPost_withBannerCover_displaysCoverInComposerAndPublishesCorrectly() {
        val sampleBannerUrl = "https://cdn.plaspam.app/media/audio_banner.jpg"
        var publishedType: PostType? = null
        var publishedMediaUrl = ""
        var publishedTitle = ""
        var showComposer by mutableStateOf(true)

        composeTestRule.setContent {
            MyApplicationTheme {
                if (showComposer) {
                    CreatePostBottomSheet(
                        initialType = PostType.TEXT,
                        initialCustomThumbnailUrl = sampleBannerUrl,
                        currentUser = sampleAuthor,
                        onDismiss = { showComposer = false },
                        onPublishPost = { title, _, _, _, _, mediaUrl, type ->
                            publishedTitle = title
                            publishedMediaUrl = mediaUrl
                            publishedType = type
                            showComposer = false
                        }
                    )
                } else {
                    val createdAudioPost = Post(
                        id = "p_audio_banner_1",
                        author = sampleAuthor,
                        type = PostType.AUDIO,
                        title = publishedTitle.ifBlank { "Pòdkas Kreyatè" },
                        content = "Kapsil odyo ak kouvèti banyè",
                        mediaUrl = publishedMediaUrl,
                        thumbnailUrl = VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(publishedMediaUrl),
                        durationMs = 180_000L
                    )
                    FeedScreen(
                        posts = listOf(createdAudioPost),
                        commentsMap = emptyMap(),
                        onLike = {},
                        onSave = {},
                        onShare = {},
                        onFollowAuthor = { _, _ -> },
                        onOpenWatchMode = {},
                        onOpenKnowledge = {},
                        onOpenAuthorProfile = {},
                        onAddComment = { _, _, _ -> }
                    )
                }
            }
        }

        // 1. Click the Audio Post tool button in the composer action bar
        composeTestRule.onNodeWithTag("post_tool_audio_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // 2. Verify the Audio Post & Banner Cover Studio card is displayed in Step 1
        composeTestRule.onNodeWithTag("post_audio_banner_composer_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_audio_cover_banner_preview").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_audio_track_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_audio_file_picker_btn").assertIsDisplayed()

        // 3. Proceed to Step 2 (Publication Settings)
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.waitForIdle()

        // 4. Verify Step 2 displays the Audio Banner Cover section and accepts a title
        composeTestRule.onNodeWithTag("step2_audio_cover_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("step2_audio_cover_banner_preview").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_title_input").performTextInput("Kapsil Odyo Plaspam Studio")
        composeTestRule.waitForIdle()

        // 5. Publish the audio post
        composeTestRule.onNodeWithTag("publish_final_header_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(PostType.AUDIO, publishedType)
        assertEquals(
            sampleBannerUrl,
            VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(publishedMediaUrl)
        )

        // 6. Verify the published Audio Post in the Feed renders the Banner Cover image at the top of the capsule
        composeTestRule.onNodeWithTag("sonic_audio_capsule_p_audio_banner_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_capsule_cover_banner_p_audio_banner_1").assertIsDisplayed()
    }

    @Test
    fun plaspamStatusFeed_displaysLoadingSpinnerWhileMediaIsLoading() {
        var isLoadingMedia by mutableStateOf(true)
        val statusItem = StatusItem(
            id = "stat_spinner_test_1",
            author = sampleAuthor,
            title = "Estati Medya",
            content = "Deskripsyon anba agoch nan feed estati a",
            mediaUrl = "https://cdn.plaspam.app/media/status_media.jpg",
            mediaType = "IMAGE",
            timestamp = System.currentTimeMillis()
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                PlaspamStatusFeedScreen(
                    statuses = listOf(statusItem),
                    initialStatusId = statusItem.id,
                    onDismiss = {},
                    onLikeStatus = {},
                    onShareStatus = {},
                    isMediaLoadingOverride = isLoadingMedia
                )
            }
        }

        // 1. While media is loading, the loading spinner indicator is displayed
        composeTestRule.onNodeWithTag("status_media_loading_spinner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_media_loading_spinner_stat_spinner_test_1").assertIsDisplayed()

        // 2. When media finishes loading, the loading spinner indicator disappears
        isLoadingMedia = false
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_media_loading_spinner").assertDoesNotExist()
    }

    @Test
    fun plaspamStatusFeed_userdataNoCategory_weToutInline_truncates100Chars_andSupportsLongPressReactions() {
        val longDescription = "Sa a se yon deskripsyon estati ki depase san karaktè pou nou ka verifye ti bouton twa pwen pou li plis nan feed estati a byen pwòp."
        assertTrue(longDescription.length > 100)

        val statusItem = StatusItem(
            id = "stat_ui_test_1",
            author = sampleAuthor,
            title = "Estati Tès",
            content = longDescription,
            mediaUrl = "https://cdn.plaspam.app/media/status_test_photo.jpg",
            mediaType = "IMAGE",
            categoryBadge = "Ide Itil",
            privacyAudience = "Tout kontak",
            durationHours = 24,
            timestamp = System.currentTimeMillis()
        )

        var reportedStatusId: String? = null
        var reportedReason: String? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                PlaspamStatusFeedScreen(
                    statuses = listOf(statusItem),
                    initialStatusId = statusItem.id,
                    onDismiss = {},
                    onLikeStatus = {},
                    onShareStatus = {},
                    isMediaLoadingOverride = false,
                    onReportStatus = { id, reason ->
                        reportedStatusId = id
                        reportedReason = reason
                    }
                )
            }
        }

        // 1. Userdata header does NOT include 'Ide Itil' / category
        composeTestRule.onNodeWithTag("status_header_userdata")
            .assertIsDisplayed()
            .assertTextEquals("@${sampleAuthor.username} • Tout kontak")

        // 2. Compact "Wè tout" button (without icon) is displayed next to the 24h badge
        composeTestRule.onNodeWithTag("status_we_tout_btn")
            .assertIsDisplayed()
            .assertTextEquals("Wè tout")

        // 3. Description > 100 chars is truncated at 100 chars and shows "..." button to read more
        composeTestRule.onNodeWithTag("status_bottom_description_text")
            .assertIsDisplayed()
            .assertTextEquals(longDescription.take(100).trimEnd())
        composeTestRule.onNodeWithTag("status_description_more_btn")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        // After clicking "...", the full description is displayed and "..." button disappears
        composeTestRule.onNodeWithTag("status_bottom_description_text")
            .assertIsDisplayed()
            .assertTextEquals(longDescription)
        composeTestRule.onNodeWithTag("status_description_more_btn")
            .assertDoesNotExist()

        // 4. Normal click on Like button increments the Like counter without changing or duplicating the 3D reaction
        composeTestRule.onNodeWithTag("status_likes_count")
            .assertIsDisplayed()
            .assertTextEquals("0")
        composeTestRule.onNodeWithTag("status_like_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("status_likes_count")
            .assertIsDisplayed()
            .assertTextEquals("1")

        // Without a real reaction stored yet, the reactor badge must NOT invent fake reactor defaults
        composeTestRule.onNodeWithTag("status_last_reactor_box").assertDoesNotExist()
        composeTestRule.onNodeWithTag("status_selected_reaction_emoji", useUnmergedTree = true).assertDoesNotExist()
        composeTestRule.onNodeWithTag("status_reaction_lottie_animation", useUnmergedTree = true).assertDoesNotExist()

        // 5. Long-press on the Like button opens the floating 3D reaction picker without overflowing or hiding "Wè tout"
        composeTestRule.onNodeWithTag("status_like_btn").performTouchInput {
            longClick()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_reaction_picker").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_reaction_overlay_stat_ui_test_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_we_tout_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag(
            "post_quick_reaction_entertainment_blazing_hype_fire_002_stat_ui_test_1"
        ).performClick()
        composeTestRule.waitForIdle()

        // Verify the bottom-left 3D emoji on the reactor avatar updates to real 3D Dife accompanied by the transparent Lottie animation
        composeTestRule.onNodeWithTag("status_last_reactor_box").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_last_reactor_avatar", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_last_reactor_emoji_badge", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag(
            "status_last_reactor_3d_emoji_entertainment_blazing_hype_fire_002",
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_reaction_lottie_animation", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_selected_reaction_emoji", useUnmergedTree = true).assertDoesNotExist()

        // 6. Clicking Share button opens the Share Bottom Sheet with the "Rapòte" option
        composeTestRule.onNodeWithTag("status_share_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("share_post_bottom_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("share_report_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("share_report_inline_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("submit_report_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals("stat_ui_test_1", reportedStatusId)
        assertEquals("Kontni ki pa apwopriye", reportedReason)

        // 7. Clicking "Wè tout" opens the clean Detay Estati screen with the "Detay Estati" indicator, full-width banner, and plain description
        composeTestRule.onNodeWithTag("status_we_tout_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_detail_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_detail_badge", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Detay Estati").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_detail_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_detail_description")
            .assertIsDisplayed()
            .assertTextEquals(longDescription)
    }

    @Test
    fun chatsScreen_removesHeaderUnreadBadge_removesPriveTab_andRendersCleanAvatarsWithoutOnlineBadge() {
        val testConversations = listOf(
            com.zoutiw.plaspam.data.model.Conversation(
                id = "conv_marie_love",
                participant = com.zoutiw.plaspam.data.model.User("mock_marie_love", "marielove", "Marie Love", "", ""),
                lastMessage = "M ap travay sou pwojè Plaspam lan 🚀",
                unreadCount = 3,
                isPinned = true,
                isOnline = true
            ),
            com.zoutiw.plaspam.data.model.Conversation(
                id = "conv_team_plaspam",
                participant = com.zoutiw.plaspam.data.model.User("mock_team_plaspam", "team.plaspam", "Team Plaspam", "", ""),
                lastMessage = "Team update",
                unreadCount = 5,
                isGroup = true
            )
        )
        composeTestRule.setContent {
            MyApplicationTheme {
                com.zoutiw.plaspam.ui.screens.ConversationListView(
                    conversations = testConversations,
                    statuses = emptyList(),
                    currentUser = sampleAuthor,
                    onSelectConversation = {},
                    onPostStatus = { _, _ -> }
                )
            }
        }

        // 1. Header title "Chats" is displayed cleanly without a counter badge beside it
        composeTestRule.onNodeWithTag("chats_header_title")
            .assertIsDisplayed()
            .assertTextEquals("Chats")

        // 2. Filter tabs display "Tout", "Ki pa li", "Gwoup", "Epingle", and "Prive" is removed
        composeTestRule.onNodeWithTag("chat_filter_chip_Tout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_filter_chip_Ki pa li").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_filter_chip_Gwoup").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_filter_chip_Epingle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_filter_chip_Prive").assertDoesNotExist()
        composeTestRule.onNodeWithText("Prive").assertDoesNotExist()

        // 3. Conversation list items display clean avatars and initial unread badges
        composeTestRule.onNodeWithTag("conversation_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("conv_avatar_conv_marie_love", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_filter_chip_badge_Ki pa li", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("8")
        composeTestRule.onNodeWithTag("conv_unread_badge_conv_marie_love", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("3")
        composeTestRule.onNodeWithTag("conv_unread_badge_conv_team_plaspam", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("5")

        // 4. Reading Marie Love's messages clears her unread badge (3) and updates the "Ki pa li" counter badge from 8 to 5
        composeTestRule.onNodeWithTag("conv_item_conv_marie_love").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("conv_unread_badge_conv_marie_love", useUnmergedTree = true)
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag("chat_filter_chip_badge_Ki pa li", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("5")

        // 5. Reading Team Plaspam's messages clears its unread badge (5) and leaves zero unread items
        composeTestRule.onNodeWithTag("conv_item_conv_team_plaspam").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("conv_unread_badge_conv_team_plaspam", useUnmergedTree = true)
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag("chat_filter_chip_badge_Ki pa li", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun feedPost_displaysInlineFollowBesidePiblikAndTogglesRealState() {
        val currentUser = User(
            id = "me_user",
            username = "mwenmenm",
            name = "Mwen Menm",
            avatarUrl = "",
            bio = ""
        )
        val otherPost = Post(
            id = "post_inline_follow_1",
            author = sampleAuthor.copy(isFollowing = false),
            type = PostType.TEXT,
            title = "Konsèy Pwodwi",
            content = "Pataje konesans reyèl sou Plaspam!"
        )
        val ownPost = Post(
            id = "post_own_no_follow",
            author = currentUser,
            type = PostType.TEXT,
            title = "Pòs Pa M",
            content = "Pwòp pòs mwen pa dwe montre Follow."
        )

        var isFollowingState by mutableStateOf(false)

        composeTestRule.setContent {
            MyApplicationTheme {
                FeedScreen(
                    posts = listOf(
                        otherPost.copy(author = sampleAuthor.copy(isFollowing = isFollowingState)),
                        ownPost
                    ),
                    commentsMap = emptyMap(),
                    onLike = {},
                    onSave = {},
                    onShare = {},
                    onFollowAuthor = { _, currentlyFollowing ->
                        isFollowingState = !currentlyFollowing
                    },
                    onOpenWatchMode = {},
                    onOpenKnowledge = {},
                    onOpenAuthorProfile = {},
                    onAddComment = { _, _, _ -> },
                    currentUser = currentUser
                )
            }
        }

        // Inline Follow appears beside Piblik on other users' posts, hidden on own posts
        composeTestRule.onNodeWithTag("post_follow_inline_post_inline_follow_1", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Follow")
            .performClick()
        composeTestRule.waitForIdle()

        assertTrue(isFollowingState)
        composeTestRule.onNodeWithTag("post_follow_inline_post_inline_follow_1", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals("Unfollow")

        composeTestRule.onNodeWithTag("post_follow_inline_post_own_no_follow", useUnmergedTree = true)
            .assertDoesNotExist()
    }
}

