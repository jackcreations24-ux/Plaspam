package com.zoutiw.plaspam

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPresets
import com.zoutiw.plaspam.ui.components.OledMidnightGlassChatPreset
import com.zoutiw.plaspam.ui.components.toHarmonyPalette
import com.zoutiw.plaspam.ui.screens.ChatDetailView
import com.zoutiw.plaspam.ui.screens.ConversationRowItem
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import com.zoutiw.plaspam.util.ChatMessagePreviewFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class PlaspamReplyAndChatUxTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val partner = User(
        id = "usr_partner_ux",
        username = "marc_design",
        name = "Marc Antoine",
        avatarUrl = "",
        bio = "Dizaynè Plaspam"
    )

    private fun linearizeChannel(channel: Float): Double {
        val c = channel.toDouble().coerceIn(0.0, 1.0)
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun relativeLuminance(color: Color): Double {
        return 0.2126 * linearizeChannel(color.red) +
            0.7152 * linearizeChannel(color.green) +
            0.0722 * linearizeChannel(color.blue)
    }

    private fun compositeOver(fg: Color, bg: Color): Color {
        val a = fg.alpha.coerceIn(0f, 1f)
        val inv = 1f - a
        return Color(
            red = fg.red * a + bg.red * inv,
            green = fg.green * a + bg.green * inv,
            blue = fg.blue * a + bg.blue * inv,
            alpha = 1f
        )
    }

    private fun wcagContrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    @Test
    fun formatter_cleansReplyQuoteAndMediaPrefixesForConversationPreview() {
        val imageReply = "[reply_quote:msg_123|Marc Antoine|📷 Foto][reply_media:IMAGE|https://cdn.plaspam.app/img1.jpg]Sa a bèl anpil!"
        assertEquals(
            "Repons: Sa a bèl anpil!",
            ChatMessagePreviewFormatter.formatConversationLastMessagePreview(imageReply)
        )

        val emptyBodyImageReply = "[reply_quote:msg_124|Marc Antoine|📷 Foto][reply_media:IMAGE|https://cdn.plaspam.app/img1.jpg]"
        assertEquals(
            "Repons: 📷 Foto",
            ChatMessagePreviewFormatter.formatConversationLastMessagePreview(emptyBodyImageReply)
        )

        val videoReply3D = "[fwd_meta:preset:default|Marc][reply_quote:msg_125|Marc|🎥 Videyo][reply_media:VIDEO|https://cdn.plaspam.app/vid.mp4][3d:fire] Brillant!"
        assertEquals(
            "Repons: Brillant!",
            ChatMessagePreviewFormatter.formatConversationLastMessagePreview(videoReply3D)
        )

        val truncatedReply = "[reply_quote:msg_999|Marc Antoine|..."
        assertEquals(
            "Repons",
            ChatMessagePreviewFormatter.formatConversationLastMessagePreview(truncatedReply)
        )
    }

    @Test
    fun conversationRow_legacyRawReplyQuote_rendersCleanReponsWithoutInternalTag() {
        val conv = Conversation(
            id = "conv_legacy_reply_1",
            participant = partner,
            lastMessage = "[reply_quote:msg_55|Marc Antoine|📷 Foto][reply_media:IMAGE|https://example.com/p.jpg]Mwen wè foto a!",
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 1,
            messageType = MessagePreviewType.TEXT,
            isOnline = true
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ConversationRowItem(
                    conversation = conv,
                    onClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Repons: Mwen wè foto a!").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("[reply_quote:", substring = true).assertCountEquals(0)
    }

    @Test
    fun longPressReplyOnImageBubble_showsThumbnailBannerAndSendsSyncedReplyBubble() {
        val imageUrl = "https://cdn.plaspam.app/test-photo.jpg"
        val conv = Conversation(
            id = "conv_longpress_img_reply",
            participant = partner,
            lastMessage = "📷 Foto",
            lastTimestamp = System.currentTimeMillis(),
            isOnline = true
        )
        val messages = mutableStateListOf(
            Message(
                id = "msg_img_target",
                conversationId = conv.id,
                senderId = partner.id,
                text = "📷 Foto",
                mediaUrl = imageUrl,
                mediaType = "IMAGE",
                isOutgoing = false,
                status = MessageStatus.DELIVERED
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ChatDetailView(
                    conversation = conv,
                    messages = messages,
                    onBack = {},
                    onSendMessage = { text, mediaUrl, mediaType, isOutgoing ->
                        messages.add(
                            Message(
                                id = "msg_sent_${messages.size}",
                                conversationId = conv.id,
                                senderId = "me",
                                text = text,
                                mediaUrl = mediaUrl,
                                mediaType = mediaType,
                                isOutgoing = isOutgoing,
                                status = MessageStatus.SENT
                            )
                        )
                    },
                    onRetryMessage = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_media_bubble_msg_img_target")
            .performTouchInput { longClick() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_action_reply_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Reply banner + image thumbnail must appear without "Ou menm" or "📷 Foto"
        composeTestRule.onNodeWithTag("chat_reply_composer_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_reply_banner_media_thumb").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("📷 Foto", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Ou menm", substring = true).assertCountEquals(0)

        // Type reply & send
        composeTestRule.onNodeWithTag("chat_text_input").performTextInput("Bèl foto frè m!")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("chat_send_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(2, messages.size)
        val sentMsg = messages.last()
        assertTrue(
            "Expected synced [reply_quote:...] & [reply_media:IMAGE|...] prefix, got: ${sentMsg.text}",
            sentMsg.text.startsWith("[reply_quote:msg_img_target|") &&
                sentMsg.text.contains("[reply_media:IMAGE|$imageUrl]Bèl foto frè m!")
        )

        // Reply bubble shows thumbnail preview & quoted header, while banner disappears
        composeTestRule.onNodeWithTag("reply_media_preview_${sentMsg.id}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_quoted_reply_header_${sentMsg.id}").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bèl foto frè m!").assertIsDisplayed()
    }

    @Test
    fun swipeLeftQuickReply_worksOnBothIncomingAndOutgoingMessageBubbles() {
        val conv = Conversation(
            id = "conv_swipe_left_test",
            participant = partner,
            lastMessage = "Bonjou",
            lastTimestamp = System.currentTimeMillis(),
            isOnline = true
        )
        val messages = listOf(
            Message(
                id = "msg_swipe_in",
                conversationId = conv.id,
                senderId = partner.id,
                text = "Mesaj k ap antre pou swip",
                isOutgoing = false,
                status = MessageStatus.DELIVERED
            ),
            Message(
                id = "msg_swipe_out",
                conversationId = conv.id,
                senderId = "me",
                text = "Mesaj k ap soti pou swip",
                isOutgoing = true,
                status = MessageStatus.SENT
            )
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ChatDetailView(
                    conversation = conv,
                    messages = messages,
                    onBack = {},
                    onSendMessage = { _, _, _, _ -> },
                    onRetryMessage = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Swipe left on incoming message bubble
        composeTestRule.onNodeWithTag("chat_message_bubble_msg_swipe_in")
            .performTouchInput {
                swipeLeft(startX = width * 0.85f, endX = width * 0.25f, durationMillis = 180)
            }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_reply_composer_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reponn ${partner.name}").assertIsDisplayed()

        // Dismiss banner before testing outgoing swipe
        composeTestRule.onNodeWithTag("chat_reply_banner_cancel_btn").performClick()
        composeTestRule.waitForIdle()

        // 2. Swipe left on outgoing message bubble
        composeTestRule.onNodeWithTag("chat_message_bubble_msg_swipe_out")
            .performTouchInput {
                swipeLeft(startX = width * 0.85f, endX = width * 0.25f, durationMillis = 180)
            }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_reply_composer_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reponn").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Ou menm", substring = true).assertCountEquals(0)
    }

    @Test
    fun chatHeaderCallButtonsCompactWithSpacing_andComposerIconsHarmonizeWithThemes() {
        // 1. Verify harmony icon contrast across OLED, dark presets, and Klasik light preset
        val presetsToCheck = listOf(
            OledMidnightGlassChatPreset to true,
            ChatBackgroundPresets.first { it.id == "royal_gold" } to true,
            ChatBackgroundPresets.first { it.id == "midnight_blue" } to true,
            ChatBackgroundPresets.first { it.id == "emerald_forest" } to true,
            ChatBackgroundPresets.first { it.id == "default" } to false
        )
        for ((preset, isDark) in presetsToCheck) {
            val harmony = preset.toHarmonyPalette(isDarkTheme = isDark)
            val inputBgBase = compositeOver(harmony.composerInputBgColors.first(), Color(if (isDark) 0xFF000000 else 0xFFFFFFFF))
            val orbBg = compositeOver(harmony.composerOrbFillColors.first(), inputBgBase)
            assertTrue(
                "${preset.id} composerIconTint contrast too low (${wcagContrastRatio(harmony.composerIconTint, orbBg)})",
                wcagContrastRatio(harmony.composerIconTint, orbBg) >= 3.5
            )
            assertTrue(
                "${preset.id} composerSecondaryIconTint contrast too low (${wcagContrastRatio(harmony.composerSecondaryIconTint, orbBg)})",
                wcagContrastRatio(harmony.composerSecondaryIconTint, orbBg) >= 4.0
            )
            assertTrue(
                "${preset.id} composerGiftIconTint contrast too low (${wcagContrastRatio(harmony.composerGiftIconTint, orbBg)})",
                wcagContrastRatio(harmony.composerGiftIconTint, orbBg) >= 3.5
            )
        }

        // 2. Render ChatDetailView and verify Video/Voice Call button compact bounds & spacing + composer icons
        val context = ApplicationProvider.getApplicationContext<Context>()
        ChatDraftLocalStore.saveChatBackground(context, "conv_header_spacing", "preset:default")

        val conv = Conversation(
            id = "conv_header_spacing",
            participant = partner,
            lastMessage = "Alo!",
            lastTimestamp = System.currentTimeMillis(),
            isOnline = true
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ChatDetailView(
                    conversation = conv,
                    messages = emptyList(),
                    onBack = {},
                    onSendMessage = { _, _, _, _ -> },
                    onRetryMessage = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        val backBounds = composeTestRule.onNodeWithTag("chat_back_btn").getUnclippedBoundsInRoot()
        val videoBounds = composeTestRule.onNodeWithTag("chat_video_call_btn").getUnclippedBoundsInRoot()
        val voiceBounds = composeTestRule.onNodeWithTag("chat_voice_call_btn").getUnclippedBoundsInRoot()

        val backWidth = backBounds.right - backBounds.left
        val videoWidth = videoBounds.right - videoBounds.left
        val voiceWidth = voiceBounds.right - voiceBounds.left
        val gapBetweenCallButtons = voiceBounds.left - videoBounds.right

        assertTrue("Video call button should be smaller than back orb ($videoWidth vs $backWidth)", videoWidth < backWidth)
        assertTrue("Voice call button should be smaller than back orb ($voiceWidth vs $backWidth)", voiceWidth < backWidth)
        assertTrue("Expected >= 8dp spacing between video & voice call buttons, was $gapBetweenCallButtons", gapBetweenCallButtons >= 8.dp)
        assertFalse(videoBounds.right > voiceBounds.left)

        composeTestRule.onNodeWithTag("chat_attachment_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_virtual_gift_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_emoji_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_camera_button").assertIsDisplayed()
    }
}
