package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.mock.MockChatData
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatListScreenTest {

    @Before
    fun setUp() {
        MockChatData.clearReadConversationsForTesting()
    }

    @Test
    fun testMockChatDataContainsRequiredContacts() {
        val sampleConversations = MockChatData.sampleConversations
        val names = sampleConversations.map { it.participant.name }

        assertTrue(names.contains("Marie Love"))
        assertTrue(names.contains("Jhon Peterson"))
        assertTrue(names.contains("Sophie Martin"))
        assertTrue(names.contains("Team Plaspam"))
        assertTrue(names.contains("Komite Devlopman"))
        assertTrue(names.contains("David Tech"))
        assertTrue(names.contains("Anita Charles"))
        assertTrue(names.contains("Support Plaspam"))
        assertTrue(names.contains("Christian"))
    }

    @Test
    fun testMockChatDataMessagePreviews() {
        val sampleConversations = MockChatData.sampleConversations

        val marie = sampleConversations.find { it.participant.name == "Marie Love" }
        assertNotNull(marie)
        assertEquals("M ap travay sou pwojè Plaspam lan 🚀", marie?.lastMessage)
        assertEquals(2, marie?.unreadCount)
        assertTrue(marie?.isPinned == true)
        assertTrue(marie?.isOnline == true)

        val jhon = sampleConversations.find { it.participant.name == "Jhon Peterson" }
        assertNotNull(jhon)
        assertEquals(MessagePreviewType.PHOTO, jhon?.messageType)

        val sophie = sampleConversations.find { it.participant.name == "Sophie Martin" }
        assertNotNull(sophie)
        assertEquals(MessageStatus.READ, sophie?.lastMessageStatus)
        assertTrue(sophie?.isLastMessageOutgoing == true)

        val team = sampleConversations.find { it.participant.name == "Team Plaspam" }
        assertNotNull(team)
        assertTrue(team?.isGroup == true)
        assertEquals(5, team?.unreadCount)

        val komite = sampleConversations.find { it.participant.name == "Komite Devlopman" }
        assertNotNull(komite)
        assertEquals(MessagePreviewType.DOCUMENT, komite?.messageType)
        assertEquals("Plan_Plaspam.pdf", komite?.mediaAttachmentName)
        assertTrue(komite?.isMuted == true)

        val christian = sampleConversations.find { it.participant.name == "Christian" }
        assertNotNull(christian)
        assertEquals(MessagePreviewType.VOICE, christian?.messageType)
    }

    @Test
    fun testEffectiveConversationsFallback() {
        val emptyList = emptyList<Conversation>()
        val effective = MockChatData.getEffectiveConversations(emptyList)
        assertFalse(effective.isEmpty())
        assertEquals(MockChatData.sampleConversations.size, effective.size)

        val customUser = User(id = "custom_1", username = "custom", name = "Custom User", avatarUrl = "", bio = "")
        val customConv = Conversation(
            id = "custom_conv",
            participant = customUser,
            lastMessage = "Hello",
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 1
        )
        val enriched = MockChatData.getEffectiveConversations(listOf(customConv))
        assertTrue(enriched.any { it.id == "custom_conv" })
        assertTrue(enriched.size > 1)
    }

    @Test
    fun testCategoryFilteringLogic() {
        val conversations = MockChatData.sampleConversations

        // UNREAD
        val unreadList = conversations.filter { it.unreadCount > 0 }
        assertTrue(unreadList.isNotEmpty())
        assertTrue(unreadList.all { it.unreadCount > 0 })

        // GROUPS
        val groupsList = conversations.filter { it.isGroup }
        assertTrue(groupsList.isNotEmpty())
        assertTrue(groupsList.all { it.isGroup })
        val groupNames = groupsList.map { it.participant.name }
        assertTrue(groupNames.contains("Team Plaspam"))
        assertTrue(groupNames.contains("Komite Devlopman"))

        // PINNED
        val pinnedList = conversations.filter { it.isPinned }
        assertTrue(pinnedList.isNotEmpty())
        assertTrue(pinnedList.all { it.isPinned })
        val pinnedNames = pinnedList.map { it.participant.name }
        assertTrue(pinnedNames.contains("Marie Love"))
        assertTrue(pinnedNames.contains("Team Plaspam"))

        // PRIVATE
        val privateList = conversations.filter { !it.isGroup }
        assertTrue(privateList.isNotEmpty())
        assertTrue(privateList.all { !it.isGroup })
    }

    @Test
    fun testSearchFilteringLogic() {
        val conversations = MockChatData.sampleConversations

        val searchDavid = conversations.filter {
            it.participant.name.contains("David", ignoreCase = true) ||
            it.lastMessage.contains("David", ignoreCase = true)
        }
        assertEquals(2, searchDavid.size) // David Tech & Team Plaspam ("David: Nouvo fonksyon an pare!")

        val searchPdf = conversations.filter {
            it.lastMessage.contains(".pdf", ignoreCase = true)
        }
        assertEquals(1, searchPdf.size)
        assertEquals("Komite Devlopman", searchPdf.first().participant.name)
    }

    @Test
    fun testTotalUnreadCountCalculation() {
        val conversations = MockChatData.sampleConversations
        val totalUnread = conversations.sumOf { it.unreadCount }
        assertEquals(8, totalUnread) // Marie Love (2) + Team Plaspam (5) + David Tech (1) = 8
    }
}
