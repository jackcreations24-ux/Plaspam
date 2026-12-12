package com.zoutiw.plaspam

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.ui.screens.MessageBubble
import com.zoutiw.plaspam.ui.screens.MessagingScreen
import com.zoutiw.plaspam.ui.screens.encodeContactAttachmentPayload
import com.zoutiw.plaspam.ui.theme.GwowTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SharedContactChatTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun messageBubble_displaysProfileAvatarWhenConfigured_andFallbackWhenMissing() {
        val profileAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200"
        val knownUsers = listOf(
            User(
                id = "user_marie",
                username = "marielove",
                name = "Marie Love",
                avatarUrl = profileAvatar,
                bio = "Designer"
            )
        )
        val msgWithProfileAvatar = Message(
            id = "msg_contact_with_avatar",
            conversationId = "conv_sarah",
            senderId = "usr_sarah_102",
            text = "Marie Love|+509 34 56 7890",
            mediaUrl = "tel:+509 34 56 7890",
            mediaType = "CONTACT",
            status = MessageStatus.READ,
            isOutgoing = false
        )
        val msgWithoutAvatar = Message(
            id = "msg_contact_no_avatar",
            conversationId = "conv_sarah",
            senderId = "usr_sarah_102",
            text = "Jean-Marc Desrosiers|+509 37 12 3456",
            mediaUrl = "tel:+509 37 12 3456",
            mediaType = "CONTACT",
            status = MessageStatus.READ,
            isOutgoing = false
        )

        var clickedContact: Triple<String, String, String?>? = null

        composeTestRule.setContent {
            GwowTheme {
                Column {
                    MessageBubble(
                        message = msgWithProfileAvatar,
                        onRetry = {},
                        onOpenMedia = { _, _ -> },
                        onOpenContactChat = { name, phone, avatar ->
                            clickedContact = Triple(name, phone, avatar)
                        },
                        knownUsers = knownUsers
                    )
                    MessageBubble(
                        message = msgWithoutAvatar,
                        onRetry = {},
                        onOpenMedia = { _, _ -> },
                        onOpenContactChat = { name, phone, avatar ->
                            clickedContact = Triple(name, phone, avatar)
                        },
                        knownUsers = knownUsers
                    )
                }
            }
        }

        // Configured profile avatar renders AsyncImage inside contact card
        composeTestRule.onNodeWithTag("contact_avatar_image_msg_contact_with_avatar", useUnmergedTree = true)
            .assertIsDisplayed()
        // Contact without configured avatar shows container fallback without avatar image node
        composeTestRule.onNodeWithTag("contact_avatar_container_msg_contact_no_avatar", useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("contact_avatar_image_msg_contact_no_avatar", useUnmergedTree = true)
            .assertCountEquals(0)

        // Clicking Mesaj passes name, phone, and resolved profile avatar
        composeTestRule.onNodeWithTag("contact_message_button_msg_contact_with_avatar").performClick()
        assertEquals(
            Triple("Marie Love", "+509 34 56 7890", profileAvatar),
            clickedContact
        )
    }

    @Test
    fun clickingMesajOnSharedContact_opensExistingConversation_andStartsNewChatWithAvatar() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PlaspamRepository(context)
        try {
            val sarah = User(
                id = "sarah",
                username = "sarah.tech",
                name = "Sarah Jean-Louis",
                avatarUrl = "",
                bio = "Android Architect",
                isVerified = true
            )
            val marie = User(
                id = "marie_love",
                username = "marielove",
                name = "Marie Love",
                avatarUrl = "",
                bio = "Designer"
            )
            val existingMarieConv = repository.ensureDirectConversation(marie)
            val existingSarahConv = repository.ensureDirectConversation(sarah)
            assertEquals("conv_marie_love", existingMarieConv.id)
            assertEquals("conv_sarah", existingSarahConv.id)
            val currentUser = repository.currentUser.value
            val customContactAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200"

            val sharedExistingContactMsg = Message(
                id = "msg_share_marie",
                conversationId = existingSarahConv.id,
                senderId = existingSarahConv.participant.id,
                text = "Marie Love|+509 34 11 2233",
                mediaUrl = "tel:+509 34 11 2233",
                mediaType = "CONTACT",
                status = MessageStatus.READ,
                isOutgoing = false
            )
            val sharedNewContactMsg = Message(
                id = "msg_share_new_contact",
                conversationId = existingSarahConv.id,
                senderId = existingSarahConv.participant.id,
                text = encodeContactAttachmentPayload(
                    name = "Kervens Auguste",
                    phone = "+509 39 88 7766",
                    avatarUrl = customContactAvatar
                ),
                mediaUrl = "tel:+509 39 88 7766",
                mediaType = "CONTACT",
                status = MessageStatus.READ,
                isOutgoing = false
            )

            var activeConvIdState by mutableStateOf<String?>("conv_sarah")

            composeTestRule.setContent {
                val convs by repository.conversationsFlow.collectAsState()
                val messagesForActive = remember(activeConvIdState) {
                    when (activeConvIdState) {
                        "conv_sarah" -> listOf(sharedExistingContactMsg, sharedNewContactMsg)
                        else -> emptyList()
                    }
                }
                GwowTheme {
                    MessagingScreen(
                        conversations = convs,
                        statuses = emptyList(),
                        activeConversationId = activeConvIdState,
                        messages = messagesForActive,
                        currentUser = currentUser,
                        onSelectConversation = { activeConvIdState = it },
                        onEnsureConversation = { user -> repository.ensureDirectConversation(user) },
                        onBackToList = { activeConvIdState = null },
                        onSendMessage = { _, _, _, _, _ -> },
                        onRetryMessage = {},
                        onPostStatus = { _, _ -> }
                    )
                }
            }

            // 1. Click "Mesaj" on shared Marie Love contact -> opens existing conv_marie_love
            composeTestRule.onNodeWithTag("contact_message_button_msg_share_marie").performClick()
            composeTestRule.waitForIdle()
            assertEquals("conv_marie_love", activeConvIdState)
            composeTestRule.onNodeWithText("Marie Love").assertIsDisplayed()

            // Reset back to Sarah's chat where the unfamiliar contact was shared
            activeConvIdState = "conv_sarah"
            composeTestRule.waitForIdle()

            // 2. Click "Mesaj" on shared new contact Kervens Auguste -> creates new conversation with avatar & opens it
            composeTestRule.onNodeWithTag("contact_message_button_msg_share_new_contact").performClick()
            composeTestRule.waitForIdle()
            assertEquals("conv_contact_50939887766", activeConvIdState)
            composeTestRule.onNodeWithText("Kervens Auguste").assertIsDisplayed()

            val createdConv = repository.conversationsFlow.value.find { it.id == "conv_contact_50939887766" }
            assertNotNull(createdConv)
            assertEquals("Kervens Auguste", createdConv?.participant?.name)
            assertEquals(customContactAvatar, createdConv?.participant?.avatarUrl)

            // 3. Calling ensureDirectConversation again does not create duplicate entries
            val countBefore = repository.conversationsFlow.value.count { it.id == "conv_contact_50939887766" }
            repository.ensureDirectConversation(createdConv!!.participant)
            val countAfter = repository.conversationsFlow.value.count { it.id == "conv_contact_50939887766" }
            assertEquals(1, countBefore)
            assertEquals(1, countAfter)
        } finally {
            repository.close()
            runCatching {
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
            }
        }
    }
}
