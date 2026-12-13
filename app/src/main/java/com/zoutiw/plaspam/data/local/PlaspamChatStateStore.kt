package com.zoutiw.plaspam.data.local

import androidx.compose.runtime.mutableStateMapOf
import com.zoutiw.plaspam.data.model.Conversation

/**
 * Tracks locally read conversation state and structured phone contacts for Plaspam Messaging.
 */
object PlaspamChatStateStore {

    data class PhoneContact(
        val id: String,
        val name: String,
        val phoneNumber: String,
        val initialLetter: String = name.take(1).uppercase()
    )

    val readConversationState = mutableStateMapOf<String, Boolean>()

    fun markConversationRead(conversationId: String) {
        if (conversationId.isNotBlank()) {
            readConversationState[conversationId] = true
        }
    }

    fun clearReadConversationsForTesting() {
        readConversationState.clear()
    }

    fun applyReadState(provided: List<Conversation>): List<Conversation> {
        if (readConversationState.isEmpty()) return provided
        return provided.map { conv ->
            if (readConversationState[conv.id] == true && conv.unreadCount > 0) {
                conv.copy(unreadCount = 0)
            } else {
                conv
            }
        }
    }
}
