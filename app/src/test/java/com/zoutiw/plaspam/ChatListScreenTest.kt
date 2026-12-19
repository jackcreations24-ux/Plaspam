package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.User
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatListScreenTest {

    @Before
    fun setUp() {
        PlaspamChatStateStore.clearReadConversationsForTesting()
    }

    @After
    fun tearDown() {
        PlaspamChatStateStore.clearReadConversationsForTesting()
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun testPlaspamChatStateStoreTracksAndClearsReadState() {
        assertTrue(PlaspamChatStateStore.readConversationState.isEmpty())

        val conv = Conversation(
            id = "conv_real_1",
            participant = User("u1", "manm1", "Manm 1", "", ""),
            lastMessage = "Bonjou",
            unreadCount = 3
        )
        PlaspamChatStateStore.markConversationRead("conv_real_1")
        val updated = PlaspamChatStateStore.applyReadState(listOf(conv))
        assertEquals(0, updated.first().unreadCount)

        PlaspamChatStateStore.clearReadConversationsForTesting()
        assertTrue(PlaspamChatStateStore.readConversationState.isEmpty())
    }
}
