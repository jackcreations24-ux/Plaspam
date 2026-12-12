package com.zoutiw.plaspam.data.mock

import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User

/**
 * Clean data provider for Plaspam Chat List, Contacts, and Statuses.
 * Returns empty lists by default to ensure new users start with clean state and zero fake data.
 */
object MockChatData {

    val sampleUsers = emptyList<User>()

    data class PhoneContact(
        val id: String,
        val name: String,
        val phoneNumber: String,
        val initialLetter: String = name.take(1).uppercase()
    )

    val samplePhoneContacts = emptyList<PhoneContact>()

    val sampleConversations = emptyList<Conversation>()

    val sampleStatuses = emptyList<StatusItem>()

    val readConversationState = androidx.compose.runtime.mutableStateMapOf<String, Boolean>()

    fun markConversationRead(conversationId: String) {
        readConversationState[conversationId] = true
    }

    fun clearReadConversationsForTesting() {
        readConversationState.clear()
    }

    fun getEffectiveConversations(provided: List<Conversation>): List<Conversation> {
        val merged = provided
        if (readConversationState.isEmpty()) return merged
        return merged.map { conv ->
            if (readConversationState[conv.id] == true && conv.unreadCount > 0) {
                conv.copy(unreadCount = 0)
            } else {
                conv
            }
        }
    }

    fun getEffectiveStatuses(provided: List<StatusItem>): List<StatusItem> {
        return provided
    }
}
