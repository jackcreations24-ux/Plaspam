package com.zoutiw.plaspam

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.CreateStatusBottomSheet
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload
import com.zoutiw.plaspam.ui.screens.PlaspamStatusFeedScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class StatusStudioAuditTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val testUser = User(
        id = "usr_studio_audit",
        username = "studio_user",
        name = "Jean Baptiste",
        avatarUrl = "",
        bio = "Kreyatè Plaspam"
    )

    @Test
    fun createStatusSheet_removesGiftStickerTab_removesFakeAudio_andKeepsAudioAndHashtags() {
        var submittedPayload: StatusSubmissionPayload? = null

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                CreateStatusBottomSheet(
                    currentUser = testUser,
                    onDismiss = {},
                    onPostStatus = { submittedPayload = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        // No fake ambient tracks anywhere in Studio Estati
        val fakeTrackNames = listOf(
            "Odyo Pwofesyonèl",
            "Plaspam Master Vibes",
            "Lo-Fi Focus",
            "Kompa Chill Instrumental",
            "Afrobeats Sunset Mix",
            "Zouk Love Breeze",
            "Jazz Kafe Ayiti",
            "Trap Beats Studio"
        )
        for (fakeName in fakeTrackNames) {
            composeTestRule.onAllNodesWithText(fakeName, substring = true).assertCountEquals(0)
        }

        // Open Atachman panel
        composeTestRule.onNodeWithTag("status_attachment_toggle_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_attachment_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_attachment_tab_audio").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_attachment_tab_tags").assertIsDisplayed()

        // Kado & Sticker is completely removed
        composeTestRule.onAllNodesWithText("Kado", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Sticker", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("status_gift_body").assertCountEquals(0)

        // Real phone audio library section is shown on tab 0
        composeTestRule.onNodeWithTag("status_local_audio_library_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_local_audio_picker_btn").assertIsDisplayed()

        // Switching to tab 1 reveals Hashtag & Mention
        composeTestRule.onNodeWithTag("status_attachment_tab_tags").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("status_smart_hashtag_mention_section").performScrollTo().assertIsDisplayed()

        // Enter text and publish -> default audioTrackTitle & audioTrackUri remain blank/null (no fake track)
        composeTestRule.onNodeWithTag("status_content_input").performScrollTo().performTextInput("Bonjou #Plaspam!")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("status_publish_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals("", submittedPayload?.audioTrackTitle)
        assertNull(submittedPayload?.audioTrackUri)
        assertNull(submittedPayload?.giftId)
        assertNull(submittedPayload?.stickerId)
    }

    @Test
    fun createStatusSheet_photoVideoMode_removesDuplicateImportButton_andPlacesAttachmentAtBottom() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                CreateStatusBottomSheet(
                    currentUser = testUser,
                    onDismiss = {},
                    onPostStatus = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to Foto / Videyo mode
        composeTestRule.onNodeWithTag("status_mode_PHOTO").performClick()
        composeTestRule.waitForIdle()

        // Duplicate 2nd import button ("status_gallery_picker_btn") must not exist
        composeTestRule.onAllNodesWithTag("status_gallery_picker_btn").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Enpòte Foto / Videyo", substring = true).assertCountEquals(0)

        // Bottom Atachman button is positioned below the content input box
        composeTestRule.onNodeWithTag("status_content_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_attachment_toggle_btn").performScrollTo().assertIsDisplayed()

        val inputBounds = composeTestRule.onNodeWithTag("status_content_input").getUnclippedBoundsInRoot()
        val attachBounds = composeTestRule.onNodeWithTag("status_attachment_toggle_btn").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected bottom Atachman button (${attachBounds.top}) below content input (${inputBounds.bottom})",
            attachBounds.top >= inputBounds.bottom
        )
    }

    @Test
    fun createStatusSheet_voiceStudioMode_offersRecordAndChooseAudioActions() {
        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                CreateStatusBottomSheet(
                    currentUser = testUser,
                    onDismiss = {},
                    onPostStatus = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to Vwa Studio mode
        composeTestRule.onNodeWithTag("status_mode_VOICE").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_voice_record_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_voice_pick_audio_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_voice_saf_audio_btn").performScrollTo().assertIsDisplayed()

        // Tapping "Chwazi Odyo" opens the local audio library panel on the audio tab
        composeTestRule.onNodeWithTag("status_voice_pick_audio_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_attachment_panel").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("status_local_audio_library_section").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun statusFeed_hidesMusicTickerWhenAudioTrackBlank() {
        val noAudioStatus = StatusItem(
            id = "stat_no_audio",
            author = testUser,
            title = "Estati San Mizik",
            content = "Sa se yon estati tèks nòmal",
            audioTrackTitle = "",
            audioTrackUri = null
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                PlaspamStatusFeedScreen(
                    statuses = listOf(noAudioStatus),
                    initialStatusId = noAudioStatus.id,
                    onDismiss = {},
                    onLikeStatus = {},
                    onShareStatus = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // When audioTrackTitle is blank, the ticker row must NOT appear
        composeTestRule.onAllNodesWithTag("status_audio_ticker").assertCountEquals(0)
    }

    @Test
    fun statusFeed_showsMusicTickerWhenAudioTrackPresent() {
        val withAudioStatus = StatusItem(
            id = "stat_with_audio",
            author = testUser,
            title = "Estati Ak Mizik",
            content = "Sa gen yon vrè mizik telefòn",
            audioTrackTitle = "Konpa Lakay.mp3",
            audioTrackUri = "content://media/external/audio/media/999"
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                PlaspamStatusFeedScreen(
                    statuses = listOf(withAudioStatus),
                    initialStatusId = withAudioStatus.id,
                    onDismiss = {},
                    onLikeStatus = {},
                    onShareStatus = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("status_audio_ticker").assertIsDisplayed()
        composeTestRule.onNodeWithText("Konpa Lakay.mp3").assertIsDisplayed()
    }
}
