package com.zoutiw.plaspam

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.CreatePostBottomSheet
import com.zoutiw.plaspam.ui.theme.MyApplicationTheme
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.ui.components.VideoLaboratoryTrimmer
import com.zoutiw.plaspam.ui.components.detectVideoOrientation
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
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class PublicationStudioTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testUser = User(
        id = "user_test_1",
        name = "Kreyatè Plaspam",
        username = "kreyate.plaspam",
        avatarUrl = "https://cdn.plaspam.app/avatars/kreyate.jpg",
        bio = "Kreyatè kontni Plaspam",
        followersCount = 120,
        followingCount = 45
    )

    @Test
    fun publicationStudio_rendersFullBleedTextareaWithoutUserDataBlockAndWithEmbeddedButtons() {
        var publishedTitle: String? = null
        var publishedContent: String? = null
        var publishedType: PostType? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.TEXT,
                    onPublishPost = { title, content, _, _, _, _, type ->
                        publishedTitle = title
                        publishedContent = content
                        publishedType = type
                    },
                    onDismiss = {}
                )
            }
        }

        // 1. Verify Header and Single Full-bleed Textarea
        composeTestRule.onNodeWithText("Studio Piblikasyon").assertIsDisplayed()
        composeTestRule.onNodeWithTag("composer_single_textarea").assertIsDisplayed()

        // 2. Verify User Data Block is completely removed from Step 1 composer
        assertEquals(0, composeTestRule.onAllNodesWithText("Kreyatè Plaspam").fetchSemanticsNodes().size)

        // 3. Verify Embedded Main Action Bar: Clean [Text Toggle], [GO LIVE (Badge SVG)], and [Galeri]
        composeTestRule.onNodeWithTag("post_tool_text_toggle_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_tool_live_btn").assertIsDisplayed()
        composeTestRule.onNodeWithText("GO LIVE").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_tool_gallery_btn").assertIsDisplayed()

        // Verify quick emojis bar and emoji button are removed from default view for cleaner UI
        composeTestRule.onNodeWithTag("post_quick_emojis_bar").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_tool_emoji_btn").assertDoesNotExist()

        // 4. Initially, text customization is closed
        composeTestRule.onNodeWithTag("post_text_customization_bar").assertDoesNotExist()

        // 5. Tapping Text button reveals text customization with font, align, color orb, and emoji toggle
        composeTestRule.onNodeWithTag("post_tool_text_toggle_btn").performClick()
        composeTestRule.onNodeWithTag("post_text_customization_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_tool_font_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_tool_align_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_tool_color_orb").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_tool_emoji_btn").assertIsDisplayed()

        // Live and Gallery buttons are now hidden per user request
        composeTestRule.onNodeWithTag("post_tool_live_btn").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_tool_gallery_btn").assertDoesNotExist()

        // 6. Test single-tap cyclers (Font, Alignment, Color Orb)
        composeTestRule.onNodeWithTag("post_tool_font_btn").performClick()
        composeTestRule.onNodeWithTag("post_tool_align_btn").performClick()
        composeTestRule.onNodeWithTag("post_tool_color_orb").performClick()

        // 7. Enter Text in Full-bleed Textarea
        val note = "Pwojè sa a montre kijan senplisite ak bon konsepsyon ka transfòme eksperyans itilizatè a."
        composeTestRule.onNodeWithTag("composer_single_textarea").performTextInput(note)

        // 8. Click 'Kontinye' -> Advances to Step 2 Settings
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.onNodeWithText("Anviwònman Piblikasyon").assertIsDisplayed()
        composeTestRule.onNodeWithText("Piblik (Tout Moun)").assertIsDisplayed()

        // 9. Verify Post Title input field, Emoji button, and removal of quick emoji bar & preview box
        composeTestRule.onNodeWithTag("post_title_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_title_emoji_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_title_quick_emojis").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_title_3d_preview").assertDoesNotExist()
        composeTestRule.onNodeWithText("Kreyatè Plaspam").assertIsDisplayed()

        // 10. For text-only post, title is optional, so publish button is already enabled
        composeTestRule.onNodeWithTag("publish_final_header_btn").assertIsEnabled()
        composeTestRule.onNodeWithTag("publish_final_header_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(note, publishedContent)
        assertEquals(PostType.TEXT, publishedType)
        assertNotNull(publishedTitle)
    }

    @Test
    fun publicationStudio_emojiSystemInsertsEmojisIntoContentAndTitle() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.TEXT,
                    onPublishPost = { _, _, _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }

        // 1. Quick emojis bar is removed from textarea
        composeTestRule.onNodeWithTag("post_quick_emojis_bar").assertDoesNotExist()

        // 2. Open text customization bar to access the emoji button
        composeTestRule.onNodeWithTag("post_tool_text_toggle_btn").performClick()
        composeTestRule.onNodeWithTag("post_tool_emoji_btn").assertIsDisplayed()

        // 3. Toggle full composer emoji picker from text menu
        composeTestRule.onNodeWithTag("post_tool_emoji_btn").performClick()
        composeTestRule.onNodeWithTag("post_composer_emoji_picker").assertIsDisplayed()

        // 4. Enter content text so post can continue to Step 2
        composeTestRule.onNodeWithTag("composer_single_textarea").performTextInput("Mesaj enspiran ak emoji!")

        // 5. Advance to Step 2
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.onNodeWithText("Anviwònman Piblikasyon").assertIsDisplayed()

        // 6. Verify title 3D emoji controls: quick emojis bar and preview box are removed, emoji button toggles 3D picker
        composeTestRule.onNodeWithTag("post_title_emoji_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_title_quick_emojis").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_title_3d_preview").assertDoesNotExist()
        composeTestRule.onNodeWithTag("post_title_emoji_btn").performClick()
        composeTestRule.onNodeWithTag("post_title_emoji_picker").assertIsDisplayed()
    }

    @Test
    fun publicationStudio_mediaPostRequiresTitleInSettings() {
        var publishedTitle: String? = null
        var publishedType: PostType? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.IMAGE,
                    initialMediaUrl = "https://cdn.plaspam.app/media/sample_photo.jpg",
                    onPublishPost = { title, _, _, _, _, _, type ->
                        publishedTitle = title
                        publishedType = type
                    },
                    onDismiss = {}
                )
            }
        }

        // 1. Advance to Step 2 Settings
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.onNodeWithText("Anviwònman Piblikasyon").assertIsDisplayed()

        // 2. Verify title input field is displayed
        composeTestRule.onNodeWithTag("post_title_input").assertIsDisplayed()

        // 3. Since title is required for photo/video, publish button is disabled when title is blank
        composeTestRule.onNodeWithTag("publish_final_header_btn").assertIsNotEnabled()
        composeTestRule.onNodeWithText("⚠️ Tit obligatwa pou pibliye foto oswa videyo").assertIsDisplayed()

        // 4. Enter title in post_title_input
        composeTestRule.onNodeWithTag("post_title_input").performTextInput("Bèl Kreyativite Ayisyen")

        // 5. Button is now enabled
        composeTestRule.onNodeWithTag("publish_final_header_btn").assertIsEnabled()
        composeTestRule.onNodeWithTag("publish_final_header_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals("Bèl Kreyativite Ayisyen", publishedTitle)
        assertEquals(PostType.IMAGE, publishedType)
    }

    @Test
    fun publicationStudio_mediaPreviewThumbnail48dpWithEditBadgeOpensImageLaboratory() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.IMAGE,
                    initialMediaUrl = "https://cdn.plaspam.app/media/sample_photo.jpg",
                    onPublishPost = { _, _, _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }

        // 1. Verify 48.dp Media Preview Thumbnail is displayed on lower left above gallery button
        composeTestRule.onNodeWithTag("post_media_preview_48dp").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_media_edit_badge_btn").assertIsDisplayed()

        // 2. Click the edit badge -> opens ChatImageLaboratory for this image
        composeTestRule.onNodeWithTag("post_media_edit_badge_btn").performClick()
        composeTestRule.waitForIdle()

        // 3. Verify general Image Laboratory is displayed
        composeTestRule.onNodeWithTag("chat_image_laboratory_root").assertIsDisplayed()
    }

    @Test
    fun publicationStudio_videoPostOpensVideoCutLaboratoryWithMax3m50s() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.VIDEO,
                    initialMediaUrl = "https://cdn.plaspam.app/media/sample_video.mp4",
                    onPublishPost = { _, _, _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }

        // 1. Verify 48.dp video preview thumbnail with edit badge is displayed
        composeTestRule.onNodeWithTag("post_media_preview_48dp").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_media_edit_badge_btn").assertIsDisplayed()

        // 2. Click edit badge -> launches modern CapCut style Video Laboratory Trimmer
        composeTestRule.onNodeWithTag("post_media_edit_badge_btn").performClick()
        composeTestRule.waitForIdle()

        // 3. Verify Video Trimmer Laboratory is displayed
        composeTestRule.onNodeWithTag("video_laboratory_root").assertIsDisplayed()
        composeTestRule.onNodeWithText("Koupe Videyo (Cut)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("video_trimmer_timeline").assertIsDisplayed()
        composeTestRule.onNodeWithTag("video_trimmer_play_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("video_trimmer_duration_label").assertIsDisplayed()

        // 4. Click 'Aplike' -> saves cut and returns seamlessly to Studio Piblikasyon in background
        composeTestRule.onNodeWithTag("video_trimmer_apply_btn").performClick()
        composeTestRule.waitForIdle()

        // 5. Verify Studio Piblikasyon is active and visible
        composeTestRule.onNodeWithText("Studio Piblikasyon").assertIsDisplayed()
    }

    @Test
    fun publicationStudio_liveModeEnablesTopicSelectionAndBroadcast() {
        var broadcastTopic: String? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.TEXT,
                    onPublishPost = { _, _, _, category, _, _, _ ->
                        broadcastTopic = category
                    },
                    onStartLiveBroadcast = { _, _, topic ->
                        broadcastTopic = topic
                    },
                    onDismiss = {}
                )
            }
        }

        // 1. Toggle GO LIVE button in the center
        composeTestRule.onNodeWithTag("post_tool_live_btn").performClick()
        composeTestRule.onNodeWithText("🎯 Sijè Live la :").assertIsDisplayed()
        composeTestRule.onNodeWithText("Biznis & Finans").assertIsDisplayed()

        // 2. Select topic and type live title
        composeTestRule.onNodeWithText("Biznis & Finans").performClick()
        composeTestRule.onNodeWithTag("composer_single_textarea").performTextInput("Finans pèsonèl ak envestisman!")

        // 3. Click 'Kontinye' -> advances to Step 2
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.onNodeWithText("Anviwònman Piblikasyon").assertIsDisplayed()

        // 4. Click 'Difize'
        composeTestRule.onNodeWithTag("publish_final_header_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals("Biznis & Finans", broadcastTopic)
    }

    @Test
    fun publicationStudio_mediaAttachedLocksBackgroundToCleanGlassAndHidesColorOrb() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.IMAGE,
                    initialMediaUrl = "https://cdn.plaspam.app/media/sample_photo.jpg",
                    onPublishPost = { _, _, _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }

        // 1. Verify 48.dp media preview is displayed
        composeTestRule.onNodeWithTag("post_media_preview_48dp").assertIsDisplayed()

        // 2. Open text customization bar
        composeTestRule.onNodeWithTag("post_tool_text_toggle_btn").performClick()
        composeTestRule.onNodeWithTag("post_text_customization_bar").assertIsDisplayed()

        // 3. Color orb must be hidden because media is attached
        composeTestRule.onNodeWithTag("post_tool_color_orb").assertDoesNotExist()

        // 4. Remove attached media via remove badge
        composeTestRule.onNodeWithTag("post_media_remove_btn").performClick()
        composeTestRule.waitForIdle()

        // 5. With media removed, color orb is now visible and usable
        composeTestRule.onNodeWithTag("post_tool_color_orb").assertIsDisplayed()
    }

    @Test
    fun publicationStudio_dismissInvokesCallbackCleanly() {
        var isDismissed = false
        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.TEXT,
                    onPublishPost = { _, _, _, _, _, _, _ -> },
                    onDismiss = { isDismissed = true }
                )
            }
        }

        // Click close icon button
        composeTestRule.onNodeWithContentDescription("Fèmen").performClick()
        assertEquals(true, isDismissed)
    }

    @Test
    fun detectVideoOrientation_detectsPortraitAndLandscapeCorrectly() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Fallback test keywords
        assertTrue(detectVideoOrientation(context, "file:///videos/my_vertical_story.mp4"))
        assertTrue(detectVideoOrientation(context, "https://example.com/portrait_clip.mp4"))
        assertTrue(detectVideoOrientation(context, "content://media/external/video/reel_916"))
        assertFalse(detectVideoOrientation(context, "https://cdn.plaspam.app/videos/landscape_clip.mp4"))
    }

    @Test
    fun videoLaboratoryTrimmer_removesMax3m50sAndIncludesToutLonge() {
        composeTestRule.setContent {
            MyApplicationTheme {
                VideoLaboratoryTrimmer(
                    videoUri = Uri.parse("file:///videos/test.mp4"),
                    onDismiss = {},
                    onApplyTrim = { _, _, _ -> }
                )
            }
        }

        // Verify "Max 3m 50s" and the removed preset buttons do NOT exist anywhere in the trimmer UI
        assertEquals(0, composeTestRule.onAllNodesWithText("Max 3m 50s").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("Tout Longè").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("⏱️ 1 minit").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("📱 30s Estati").fetchSemanticsNodes().size)

        // Verify the full-length video filmstrip preview channel is displayed
        composeTestRule.onNodeWithTag("video_trimmer_timeline").assertIsDisplayed()
        composeTestRule.onNodeWithTag("video_trimmer_filmstrip_row", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun publicationStudio_videoPreview48dpDisplaysVideoThumbnailAndSupportsCustomImportedThumbnail() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var publishedMediaUrl: String? = null
        var publishedType: PostType? = null
        val customCoverUri = "file:///storage/emulated/0/Pictures/custom_video_cover_2026.jpg"

        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.VIDEO,
                    initialMediaUrl = "https://cdn.plaspam.app/media/sample_video.mp4",
                    initialCustomThumbnailUrl = customCoverUri,
                    onPublishPost = { _, _, _, _, _, mediaUrl, type ->
                        publishedMediaUrl = mediaUrl
                        publishedType = type
                    },
                    onDismiss = {}
                )
            }
        }

        // 1. Verify 48.dp video preview renders SmartVideoThumbnailImage (post_video_thumbnail_48dp)
        composeTestRule.onNodeWithTag("post_media_preview_48dp").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_video_thumbnail_48dp", useUnmergedTree = true).assertIsDisplayed()

        // 2. Verify System 2 Custom Thumbnail button and reset button are displayed in Step 1
        composeTestRule.onNodeWithTag("post_custom_thumbnail_btn").assertIsDisplayed()
        composeTestRule.onNodeWithText("Minyati pèsonalize ✓").assertIsDisplayed()
        composeTestRule.onNodeWithTag("post_custom_thumbnail_reset_btn").assertIsDisplayed()

        // 3. Advance to Step 2 ("Anviwònman Piblikasyon")
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.onNodeWithText("Anviwònman Piblikasyon").assertIsDisplayed()

        // 4. Verify Step 2 40.dp preview and dedicated Custom Video Thumbnail Section
        composeTestRule.onNodeWithTag("step2_media_preview_40dp").assertIsDisplayed()
        composeTestRule.onNodeWithTag("step2_video_thumbnail_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("step2_video_thumbnail_preview").assertIsDisplayed()
        composeTestRule.onNodeWithText("Minyati pèsonalize enpòte").assertIsDisplayed()
        composeTestRule.onNodeWithTag("step2_custom_thumbnail_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("step2_custom_thumbnail_reset_btn").assertIsDisplayed()

        // 5. Enter required video title and publish
        composeTestRule.onNodeWithTag("post_title_input").performTextInput("Videyo ak Minyati Pèsonalize")
        composeTestRule.onNodeWithTag("publish_final_header_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(PostType.VIDEO, publishedType)
        assertNotNull(publishedMediaUrl)
        // Verify System 2 custom thumbnail is preserved and resolved properly
        val parsedCustom = com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(publishedMediaUrl!!)
        assertEquals(customCoverUri, parsedCustom)
        val resolvedCustom = com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator.resolveOrGenerateVideoThumbnailUri(
            context = context,
            rawVideoUrl = publishedMediaUrl!!,
            postId = "test_custom_post"
        )
        assertEquals(customCoverUri, resolvedCustom)

        // Verify System 1 automatic thumbnail generation when no custom thumbnail is provided
        val autoGeneratedUri = com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator.resolveOrGenerateVideoThumbnailUri(
            context = context,
            rawVideoUrl = "file:///storage/emulated/0/Movies/sample_auto_video.mp4#t=1,9",
            customThumbnailUrl = "",
            postId = "test_auto_post"
        )
        assertTrue(autoGeneratedUri.startsWith("file://"))
        assertTrue(autoGeneratedUri.endsWith("auto_thumb_test_auto_post.jpg"))
    }

    @Test
    fun publicationStudio_feedVideoTrimmerSelectsSegmentAndBuildsMedia3ClippingConfiguration() {
        var publishedMediaUrl: String? = null
        var publishedType: PostType? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                CreatePostBottomSheet(
                    currentUser = testUser,
                    initialType = PostType.VIDEO,
                    initialMediaUrl = "https://cdn.plaspam.app/media/sample_video.mp4",
                    onPublishPost = { _, _, _, _, _, mediaUrl, type ->
                        publishedMediaUrl = mediaUrl
                        publishedType = type
                    },
                    onDismiss = {}
                )
            }
        }

        // 1. Verify Step 1 video trim quick-launch chip is displayed
        composeTestRule.onNodeWithTag("post_video_trim_chip_btn").assertIsDisplayed()

        // 2. Advance to Step 2 ("Anviwònman Piblikasyon")
        composeTestRule.onNodeWithTag("composer_kontinye_btn").performClick()
        composeTestRule.onNodeWithText("Anviwònman Piblikasyon").assertIsDisplayed()

        // 3. Verify inline FeedVideoTrimmerCard and its Media3 ExoPlayer preview & controls are displayed
        composeTestRule.onNodeWithTag("feed_video_trimmer_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_player_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_play_pause_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_mute_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_timeline").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_range_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_duration_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("feed_video_trimmer_range_badge").assertIsDisplayed()

        // 4. Select 5s segment preset in the inline trimmer
        composeTestRule.onNodeWithTag("feed_video_trimmer_preset_5s").performClick()
        composeTestRule.waitForIdle()

        // Verify duration badge updates to 00:05 and range badge shows 00:00 - 00:05
        composeTestRule.onNodeWithText("Dire: 00:05").assertIsDisplayed()
        composeTestRule.onNodeWithText("00:00 - 00:05").assertIsDisplayed()

        // 5. Enter title and publish to feed
        composeTestRule.onNodeWithTag("post_title_input").performTextInput("Segman Videyo Koupe 5s")
        composeTestRule.onNodeWithTag("publish_final_header_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(PostType.VIDEO, publishedType)
        assertNotNull(publishedMediaUrl)
        assertTrue(publishedMediaUrl!!.contains("#t=0,5"))

        // 6. Verify Media3 ClippingConfiguration is built accurately from the trimmed URI
        val clippedMediaItem = com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.buildClippedMediaItem(
            rawUriStr = publishedMediaUrl!!,
            resolvedPlayableUriStr = "file:///android_asset/videos/sample_video_1.mp4"
        )
        assertEquals(0L, clippedMediaItem.clippingConfiguration.startPositionMs)
        assertEquals(5_000L, clippedMediaItem.clippingConfiguration.endPositionMs)
    }
}
