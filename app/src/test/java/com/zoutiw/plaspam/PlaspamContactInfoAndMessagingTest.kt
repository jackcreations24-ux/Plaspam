package com.zoutiw.plaspam

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.components.ChatContactInfoModalSheet
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.screens.PersonalAutoReplyScreen
import com.zoutiw.plaspam.ui.screens.SettingsScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class PlaspamContactInfoAndMessagingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun contactInfoSheet_withoutCover_showsDefaultChatCover_exactWePwofil_andPencilOnlyEdit() {
        val contact = User(
            id = "usr_contact_nocover",
            username = "nadia_ht",
            name = "Nadia Pierre",
            avatarUrl = "",
            coverUrl = "",
            bio = "Kreyatè Plaspam"
        )
        val conv = Conversation(
            id = "conv_usr_contact_nocover",
            participant = contact,
            lastMessage = "Bonjou!",
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isOnline = true
        )
        var profileOpenedId: String? = null
        var followToggledId: String? = null

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = true) {
                ChatContactInfoModalSheet(
                    conversation = conv,
                    contactCustomInfo = ContactCustomInfo(),
                    muteConfig = ConversationMuteConfig(),
                    phoneSyncState = PhoneNotificationSyncState(channelId = "plaspam_chat_test"),
                    visibleMessages = emptyList(),
                    favoriteMessageIds = emptySet(),
                    lockedMessageIds = emptySet(),
                    bgPreset = resolveChatBackgroundPreset("default", isDarkTheme = true),
                    onDismiss = {},
                    onOpenFullProfile = { profileOpenedId = it.id },
                    onStartChat = {},
                    onStartAudioCall = {},
                    onStartVideoCall = {},
                    onOpenSearchInChat = {},
                    onOpenMuteModal = {},
                    onOpenQrCodeScreen = {},
                    onOpenChangeBackground = {},
                    onSaveNicknameAndNote = { _, _ -> },
                    onToggleBlockContact = {},
                    onShareContactToChatOrExternal = { _, _, _ -> },
                    onOpenMediaViewer = { _, _ -> },
                    onJumpToMessage = {},
                    onRequestClearMessages = {},
                    onRequestDeleteConversation = {},
                    onFollowToggle = { u, _ -> followToggledId = u.id }
                )
            }
        }

        // Default chat-style cover rendered when coverUrl is blank
        composeTestRule.onNodeWithTag("chat_contact_info_cover").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_contact_info_default_cover").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("chat_contact_info_cover_image").assertCountEquals(0)

        // Exact "Wè pwofil" button label (never "Wè Pwofil Konplè")
        composeTestRule.onNodeWithText("Wè pwofil").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Wè Pwofil Konplè").assertCountEquals(0)
        composeTestRule.onNodeWithTag("chat_contact_info_view_profile_btn").performClick()
        assertEquals("usr_contact_nocover", profileOpenedId)

        // Follow button dispatches real callback
        composeTestRule.onNodeWithTag("chat_contact_info_follow_btn").performClick()
        assertEquals("usr_contact_nocover", followToggledId)

        // Pencil icon only in "Ti non & Nòt pèsonèl" — NO "Modifye" pill button text
        composeTestRule.onAllNodesWithText("Modifye").assertCountEquals(0)
        composeTestRule.onNodeWithTag("chat_contact_info_edit_nickname_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        // Clicking pencil icon reveals the nickname & personal note editor inputs
        composeTestRule.onNodeWithTag("chat_contact_info_nickname_input")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_contact_info_note_input")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun contactInfoSheet_withCoverUrl_rendersSyncedCoverImage() {
        val contact = User(
            id = "usr_contact_withcover",
            username = "marc_design",
            name = "Marc Antoine",
            avatarUrl = "https://example.com/avatar.jpg",
            coverUrl = "https://example.com/cover.jpg",
            bio = "Dizaynè Plaspam"
        )
        val conv = Conversation(
            id = "conv_usr_contact_withcover",
            participant = contact,
            lastMessage = "Alo!",
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isOnline = true
        )

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                ChatContactInfoModalSheet(
                    conversation = conv,
                    contactCustomInfo = ContactCustomInfo(),
                    muteConfig = ConversationMuteConfig(),
                    phoneSyncState = PhoneNotificationSyncState(channelId = "plaspam_chat_test"),
                    visibleMessages = emptyList(),
                    favoriteMessageIds = emptySet(),
                    lockedMessageIds = emptySet(),
                    bgPreset = resolveChatBackgroundPreset("default", isDarkTheme = false),
                    onDismiss = {},
                    onOpenFullProfile = {},
                    onStartChat = {},
                    onStartAudioCall = {},
                    onStartVideoCall = {},
                    onOpenSearchInChat = {},
                    onOpenMuteModal = {},
                    onOpenQrCodeScreen = {},
                    onOpenChangeBackground = {},
                    onSaveNicknameAndNote = { _, _ -> },
                    onToggleBlockContact = {},
                    onShareContactToChatOrExternal = { _, _, _ -> },
                    onOpenMediaViewer = { _, _ -> },
                    onJumpToMessage = {},
                    onRequestClearMessages = {},
                    onRequestDeleteConversation = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("chat_contact_info_cover").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_contact_info_cover_image").assertIsDisplayed()
    }

    @Test
    fun personalAutoReplyScreen_defaultsOff_togglesOnAndSavesCustomMessage() {
        var savedEnabled = false
        var savedMessage = ""

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                PersonalAutoReplyScreen(
                    config = PersonalAutoReplyConfig(enabled = false, message = ""),
                    onSave = { enabled, message ->
                        savedEnabled = enabled
                        savedMessage = message
                        Result.success(PersonalAutoReplyConfig(enabled = enabled, message = message))
                    },
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("personal_auto_reply_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("personal_auto_reply_switch").performClick()
        composeTestRule.onNodeWithTag("personal_auto_reply_message_input")
            .performScrollTo()
            .performTextReplacement("Mwen okipe kounye a, m ap reponn ou talè.")
        composeTestRule.onNodeWithTag("personal_auto_reply_save_btn")
            .performScrollTo()
            .performClick()

        composeTestRule.waitForIdle()
        assertTrue(savedEnabled)
        assertEquals("Mwen okipe kounye a, m ap reponn ou talè.", savedMessage)
    }

    @Test
    fun settingsScreen_showsParametMesajriAndOpensPersonalAutoReply() {
        var openedAutoReply = false

        composeTestRule.setContent {
            PlaspamTheme(darkTheme = false) {
                SettingsScreen(
                    settings = AppSettings(),
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onTextScaleChange = {},
                    onPrivateProfileToggle = {},
                    onDataSaverToggle = {},
                    onVideoQualityChange = {},
                    onAutoplayWifiToggle = {},
                    onMuteByDefaultToggle = {},
                    onBackgroundAudioToggle = {},
                    onSoundEffectsToggle = {},
                    onAudioNormalizationToggle = {},
                    isBiometricEnabled = false,
                    onToggleBiometric = {},
                    onLockSession = {},
                    onLogout = {},
                    personalAutoReplyEnabled = false,
                    personalAutoReplyMessage = "",
                    onOpenPersonalAutoReply = { openedAutoReply = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("setting_personal_auto_reply_item")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertTrue(openedAutoReply)
    }

    @Test
    fun repository_sendMessage_doesNotInjectFakeAutoReplyOrFakeReadReceipt() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PlaspamRepository.getInstance(context)
        val partner = User(
            id = "usr_real_peer_99",
            username = "peer_real",
            name = "Jean Peer",
            avatarUrl = "",
            bio = "Manm Plaspam"
        )
        val conv = repo.ensureDirectConversation(partner)
        val beforeMessages = repo.getMessages(conv.id).first()

        repo.sendMessage(
            conversationId = conv.id,
            text = "Sak pase frè m?",
            mediaUrl = null,
            mediaType = null,
            isOutgoing = true
        )

        delay(450)
        val afterMessages = repo.getMessages(conv.id).first()
        val addedMessages = afterMessages.filter { msg -> beforeMessages.none { it.id == msg.id } }

        // Exactly 1 outgoing message added — zero fake incoming auto-replies!
        assertEquals(1, addedMessages.size)
        assertTrue(addedMessages.first().isOutgoing)
        assertEquals("Sak pase frè m?", addedMessages.first().text)
        // Must NOT auto-fake READ receipt without actual recipient reading it
        assertFalse(addedMessages.first().status == MessageStatus.READ)
    }
}
