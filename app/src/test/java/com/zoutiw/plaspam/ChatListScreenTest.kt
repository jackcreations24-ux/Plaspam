package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.mock.MockChatData
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatListScreenTest {

    @Before
    fun setUp() {
        MockChatData.clearReadConversationsForTesting()
    }

    @Test
    fun testCleanChatStateHasZeroFakeData() {
        assertTrue(MockChatData.sampleUsers.isEmpty())
        assertTrue(MockChatData.sampleConversations.isEmpty())
        assertTrue(MockChatData.sampleStatuses.isEmpty())
        assertTrue(MockChatData.samplePhoneContacts.isEmpty())
    }
}
