package com.zoutiw.plaspam.data.local

import androidx.compose.runtime.mutableStateMapOf
import com.zoutiw.plaspam.data.model.Conversation

/**
 * Tracks locally read conversation state with timestamps and structured phone contacts for Plaspam Messaging.
 */
object PlaspamChatStateStore {

    data class PhoneContact(
        val id: String,
        val name: String,
        val phoneNumber: String,
        val initialLetter: String = name.take(1).uppercase()
    )

    val readConversationState = mutableStateMapOf<String, Boolean>()
    val readConversationTimestamps = mutableStateMapOf<String, Long>()

    fun markConversationRead(conversationId: String, readAtMs: Long = System.currentTimeMillis()) {
        if (conversationId.isNotBlank()) {
            readConversationState[conversationId] = true
            val existing = readConversationTimestamps[conversationId] ?: 0L
            if (readAtMs > existing) {
                readConversationTimestamps[conversationId] = readAtMs
            }
        }
    }

    fun getReadTimestamp(conversationId: String): Long =
        readConversationTimestamps[conversationId] ?: 0L

    fun clearReadConversationsForTesting() {
        readConversationState.clear()
        readConversationTimestamps.clear()
    }

    fun applyReadState(provided: List<Conversation>): List<Conversation> {
        if (readConversationState.isEmpty()) return provided
        return provided.map { conv ->
            val markedRead = readConversationState[conv.id] == true
            val readAtMs = readConversationTimestamps[conv.id] ?: 0L
            if (markedRead && conv.unreadCount > 0 && (readAtMs == 0L || conv.lastTimestamp <= readAtMs)) {
                conv.copy(unreadCount = 0)
            } else {
                conv
            }
        }
    }
}
