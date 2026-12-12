package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.MessageEntity
import com.zoutiw.plaspam.data.mock.MockChatData
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal class PlaspamMessagingDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String
) {
    private val _conversationsFlow = MutableStateFlow<List<Conversation>>(emptyList())
    val conversationsFlow: StateFlow<List<Conversation>> = _conversationsFlow.asStateFlow()

    fun seedConversations(conversations: List<Conversation>) {
        _conversationsFlow.value = conversations
    }

    fun getMessages(conversationId: String): Flow<List<Message>> {
        return dao.getMessagesForConversation(conversationId).map { entities ->
            entities.map { entity ->
                Message(
                    id = entity.id,
                    conversationId = entity.conversationId,
                    senderId = entity.senderId,
                    text = entity.text,
                    mediaUrl = entity.mediaUrl,
                    mediaType = entity.mediaType,
                    timestamp = entity.timestamp,
                    status = try { MessageStatus.valueOf(entity.status) } catch (_: Exception) { MessageStatus.SENT },
                    isOutgoing = entity.isOutgoing
                )
            }
        }
    }

    suspend fun sendMessage(
        conversationId: String,
        text: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        isOutgoing: Boolean = true
    ) {
        val msgId = uniqueId("msg")
        val initialMsg = MessageEntity(
            id = msgId,
            conversationId = conversationId,
            senderId = if (isOutgoing) currentUser.value.id else "usr_partner_$conversationId",
            text = text,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            timestamp = System.currentTimeMillis(),
            status = if (isOutgoing) MessageStatus.SENDING.name else MessageStatus.READ.name,
            isOutgoing = isOutgoing
        )
        dao.insertMessage(initialMsg)

        val previewType = when (mediaType) {
            "IMAGE" -> MessagePreviewType.PHOTO
            "VIDEO" -> MessagePreviewType.VIDEO
            "DOCUMENT" -> MessagePreviewType.DOCUMENT
            "AUDIO" -> MessagePreviewType.VOICE
            "LOCATION" -> MessagePreviewType.LOCATION
            "CONTACT" -> MessagePreviewType.CONTACT
            else -> MessagePreviewType.TEXT
        }
        val strippedReplyText = if (text.startsWith("[reply_media:") && text.contains("]")) {
            text.substringAfter("]")
        } else {
            text
        }
        val cleanPreviewText = when (mediaType) {
            "DOCUMENT" -> strippedReplyText.substringBefore("|")
            "LOCATION" -> "📍 " + strippedReplyText.substringBefore("|")
            "CONTACT" -> "👤 " + strippedReplyText.substringBefore("|")
            else -> strippedReplyText
        }

        if (isOutgoing) {
            updateConversationLastMessage(
                conversationId = conversationId,
                lastMessage = cleanPreviewText,
                status = MessageStatus.SENDING,
                isOutgoing = true,
                messageType = previewType
            )
            val isOnline = isPartnerOnline(conversationId)
            coroutineScope.launch {
                delay(300)
                dao.updateMessageStatus(msgId, MessageStatus.SENT.name)
                updateConversationStatus(conversationId, MessageStatus.SENT)

                if (isOnline) {
                    delay(500)
                    dao.updateMessageStatus(msgId, MessageStatus.DELIVERED.name)
                    updateConversationStatus(conversationId, MessageStatus.DELIVERED)

                    delay(2200)
                    if (isPartnerOnline(conversationId)) {
                        dao.updateMessageStatus(msgId, MessageStatus.READ.name)
                        updateConversationStatus(conversationId, MessageStatus.READ)
                        ChatDraftLocalStore.recordRecipientReadTimestamp(context, conversationId)
                    }
                }
            }
        } else {
            dao.updateOutgoingMessagesStatusForConversation(conversationId, MessageStatus.READ.name)
            updateConversationLastMessage(
                conversationId = conversationId,
                lastMessage = cleanPreviewText,
                status = MessageStatus.READ,
                isOutgoing = false,
                messageType = previewType
            )
        }
    }

    fun isPartnerOnline(conversationId: String): Boolean {
        val inMemory = _conversationsFlow.value.find { it.id == conversationId }?.isOnline
        return ChatDraftLocalStore.getConversationOnlineStatus(
            context = context,
            conversationId = conversationId,
            defaultOnline = inMemory ?: false
        )
    }

    suspend fun setPartnerOnlineStatus(conversationId: String, isOnline: Boolean) {
        ChatDraftLocalStore.setConversationOnlineStatus(context, conversationId, isOnline)
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.id == conversationId) conv.copy(isOnline = isOnline) else conv
        }
        if (isOnline) {
            dao.updateOutgoingMessageStatusByCurrent(conversationId, MessageStatus.SENT.name, MessageStatus.DELIVERED.name)
            val currentConv = _conversationsFlow.value.find { it.id == conversationId }
            if (currentConv != null && currentConv.isLastMessageOutgoing && currentConv.lastMessageStatus == MessageStatus.SENT) {
                updateConversationStatus(conversationId, MessageStatus.DELIVERED)
            }
        }
    }

    suspend fun markConversationReadByRecipient(conversationId: String) {
        ChatDraftLocalStore.recordRecipientReadTimestamp(context, conversationId)
        dao.updateOutgoingMessagesStatusForConversation(conversationId, MessageStatus.READ.name)
        updateConversationStatus(conversationId, MessageStatus.READ)
    }

    suspend fun markConversationAsRead(conversationId: String) {
        MockChatData.markConversationRead(conversationId)
        dao.markAllConversationMessagesStatus(conversationId, MessageStatus.READ.name)
        val currentList = MockChatData.getEffectiveConversations(_conversationsFlow.value)
        _conversationsFlow.value = currentList.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    unreadCount = 0,
                    lastMessageStatus = if (conv.isLastMessageOutgoing) MessageStatus.READ else conv.lastMessageStatus
                )
            } else {
                conv
            }
        }
    }

    fun ensureDirectConversation(user: User, initialLastMessage: String = ""): Conversation {
        val currentList = MockChatData.getEffectiveConversations(_conversationsFlow.value)
        val cleanName = user.name.trim()
        val existing = currentList.find { conv ->
            !conv.isGroup && (
                conv.participant.id == user.id ||
                    conv.id == "conv_${user.id}" ||
                    (cleanName.isNotBlank() && conv.participant.name.equals(cleanName, ignoreCase = true))
                )
        }
        if (existing != null) {
            val updatedParticipant = if (user.avatarUrl.isNotBlank() && existing.participant.avatarUrl.isBlank()) {
                existing.participant.copy(avatarUrl = user.avatarUrl)
            } else {
                existing.participant
            }
            val resolved = if (updatedParticipant != existing.participant) {
                existing.copy(participant = updatedParticipant)
            } else {
                existing
            }
            if (resolved != existing || _conversationsFlow.value.none { it.id == resolved.id }) {
                val baseList = _conversationsFlow.value.ifEmpty { currentList }
                _conversationsFlow.value = listOf(resolved) + baseList.filterNot { it.id == resolved.id }
            }
            return resolved
        }

        val newConvId = if (user.id.startsWith("conv_")) user.id else "conv_${user.id}"
        val newConv = Conversation(
            id = newConvId,
            participant = user,
            lastMessage = initialLastMessage.ifBlank { "Kòmanse yon konvèsasyon ak ${user.name}" },
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isOnline = true,
            isVerified = user.isVerified,
            formattedTime = "kounye a"
        )
        val baseList = _conversationsFlow.value.ifEmpty { currentList }
        _conversationsFlow.value = listOf(newConv) + baseList.filterNot { it.id == newConv.id }
        return newConv
    }

    private fun updateConversationLastMessage(
        conversationId: String,
        lastMessage: String,
        status: MessageStatus,
        isOutgoing: Boolean,
        messageType: MessagePreviewType = MessagePreviewType.TEXT
    ) {
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    lastMessage = lastMessage,
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    lastMessageStatus = status,
                    isLastMessageOutgoing = isOutgoing,
                    formattedTime = "kounye a",
                    messageType = messageType
                )
            } else {
                conv
            }
        }
    }

    private fun updateConversationStatus(conversationId: String, status: MessageStatus) {
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.id == conversationId && conv.isLastMessageOutgoing) {
                conv.copy(lastMessageStatus = status)
            } else {
                conv
            }
        }
    }

    suspend fun retryMessage(messageId: String, conversationId: String = "") {
        dao.updateMessageStatus(messageId, MessageStatus.SENDING.name)
        delay(300)
        dao.updateMessageStatus(messageId, MessageStatus.SENT.name)
        val isOnline = if (conversationId.isNotBlank()) isPartnerOnline(conversationId) else true
        if (isOnline) {
            delay(500)
            dao.updateMessageStatus(messageId, MessageStatus.DELIVERED.name)
            delay(1800)
            dao.updateMessageStatus(messageId, MessageStatus.READ.name)
        }
    }

    fun getChatBackground(conversationId: String): String =
        ChatDraftLocalStore.getChatBackground(context, conversationId)

    fun saveChatBackground(conversationId: String, bgSpec: String, applyToAllChats: Boolean = false) {
        ChatDraftLocalStore.saveChatBackground(
            context = context,
            conversationId = conversationId,
            bgSpec = bgSpec,
            applyToAllChats = applyToAllChats
        )
    }

    fun resetChatBackground(conversationId: String) {
        ChatDraftLocalStore.resetChatBackground(context, conversationId)
    }

    fun getChatBackgroundDoodlesEnabled(conversationId: String): Boolean =
        ChatDraftLocalStore.getChatBackgroundDoodlesEnabled(context, conversationId)

    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) {
        ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(context, conversationId, enabled)
    }
}
