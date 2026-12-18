package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.MessageEntity
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.CloudConversationPrefDoc
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.util.ChatMessagePreviewFormatter
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class PlaspamMessagingSendDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val realMessagingRepo: PlaspamRealMessagingRepository,
    private val conversationsFlow: MutableStateFlow<List<Conversation>>,
    private val publicProfileCache: ConcurrentHashMap<String, CloudPublicProfile>,
    private val latestCloudPrefs: MutableStateFlow<Map<String, CloudConversationPrefDoc>>,
    private val syncHelper: PlaspamMessagingSyncHelper,
    private val preferencesHelper: PlaspamMessagingPreferencesHelper
) {
    suspend fun sendMessage(
        conversationId: String,
        text: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        isOutgoing: Boolean = true
    ) {
        val myUid = realMessagingRepo.authenticatedUid()
        val existingConv = conversationsFlow.value.find { it.id == conversationId }
        val resolvedRecipient = resolveRealRecipientIfNeeded(existingConv?.participant, conversationId, myUid)

        val effectiveConvId = if (
            isOutgoing &&
            !myUid.isNullOrBlank() &&
            resolvedRecipient != null &&
            resolvedRecipient.id != myUid &&
            !resolvedRecipient.id.startsWith("contact_") &&
            !resolvedRecipient.id.startsWith("usr_guest")
        ) {
            if (realMessagingRepo.isDeterministicDmId(conversationId)) conversationId
            else realMessagingRepo.deterministicDmConversationId(myUid, resolvedRecipient.id)
        } else {
            conversationId
        }

        if (ChatDraftLocalStore.isConversationDeleted(context, effectiveConvId) ||
            latestCloudPrefs.value[effectiveConvId]?.hiddenFromList == true
        ) {
            ChatDraftLocalStore.restoreDeletedConversation(context, effectiveConvId)
            preferencesHelper.syncPrefToCloudAsync(effectiveConvId)
        }

        val previewType = when (mediaType) {
            "IMAGE" -> MessagePreviewType.PHOTO
            "VIDEO" -> MessagePreviewType.VIDEO
            "DOCUMENT" -> MessagePreviewType.DOCUMENT
            "AUDIO" -> MessagePreviewType.VOICE
            "LOCATION" -> MessagePreviewType.LOCATION
            "CONTACT" -> MessagePreviewType.CONTACT
            else -> MessagePreviewType.TEXT
        }
        val cleanPreviewText = ChatMessagePreviewFormatter.formatConversationLastMessagePreview(
            rawText = text,
            mediaType = mediaType
        )

        val tempMsgId = uniqueId("msg")
        val nowMs = System.currentTimeMillis()
        val senderId = if (isOutgoing) currentUser.value.id else (resolvedRecipient?.id ?: "usr_partner_$effectiveConvId")
        val initialStatus = if (isOutgoing) MessageStatus.SENDING else MessageStatus.READ

        dao.insertMessage(
            MessageEntity(
                id = tempMsgId,
                conversationId = effectiveConvId,
                senderId = senderId,
                text = text,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                timestamp = nowMs,
                status = initialStatus.name,
                isOutgoing = isOutgoing
            )
        )
        updateConversationLastMessage(
            conversationId = conversationId,
            newConversationId = effectiveConvId,
            lastMessage = cleanPreviewText,
            status = initialStatus,
            isOutgoing = isOutgoing,
            messageType = previewType
        )

        if (!isOutgoing) return

        val validMyUid = myUid?.takeIf { it.isNotBlank() }
        val validRecipient = resolvedRecipient?.takeIf {
            validMyUid != null &&
                it.id != validMyUid &&
                !it.id.startsWith("contact_") &&
                !it.id.startsWith("usr_guest")
        }

        if (validMyUid != null && validRecipient != null) {
            val sendResult = realMessagingRepo.sendRealMessage(
                conversationId = effectiveConvId,
                sender = currentUser.value,
                recipient = validRecipient,
                text = text,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                isAutoReply = false
            )
            if (sendResult.isSuccess) {
                val cloudId = sendResult.getOrNull()
                if (!cloudId.isNullOrBlank() && cloudId != tempMsgId) {
                    dao.deleteMessageById(tempMsgId)
                    dao.insertMessage(
                        MessageEntity(
                            id = cloudId,
                            conversationId = effectiveConvId,
                            senderId = senderId,
                            text = text,
                            mediaUrl = mediaUrl,
                            mediaType = mediaType,
                            timestamp = nowMs,
                            status = MessageStatus.SENT.name,
                            isOutgoing = true
                        )
                    )
                } else {
                    dao.updateMessageStatus(tempMsgId, MessageStatus.SENT.name)
                }
                updateConversationStatus(effectiveConvId, MessageStatus.SENT)
                syncHelper.ensureCloudMessageListener(effectiveConvId)
                realMessagingRepo.setTypingTimestamp(effectiveConvId, validMyUid, false)
            } else {
                dao.updateMessageStatus(tempMsgId, MessageStatus.FAILED.name)
                updateConversationStatus(effectiveConvId, MessageStatus.FAILED)
            }
        } else {
            dao.updateMessageStatus(tempMsgId, MessageStatus.SENT.name)
            updateConversationStatus(effectiveConvId, MessageStatus.SENT)
        }
    }

    suspend fun retryMessage(messageId: String, conversationId: String = "") {
        val msg = dao.getMessageById(messageId)
        val effectiveConvId = conversationId.ifBlank { msg?.conversationId.orEmpty() }
        dao.updateMessageStatus(messageId, MessageStatus.SENDING.name)
        if (effectiveConvId.isNotBlank()) updateConversationStatus(effectiveConvId, MessageStatus.SENDING)

        val myUid = realMessagingRepo.authenticatedUid()
        val existingConv = conversationsFlow.value.find { it.id == effectiveConvId }
        val resolvedRecipient = if (effectiveConvId.isNotBlank()) {
            resolveRealRecipientIfNeeded(existingConv?.participant, effectiveConvId, myUid)
        } else null

        val validMyUid = myUid?.takeIf { it.isNotBlank() }
        val validRecipient = resolvedRecipient?.takeIf {
            validMyUid != null && it.id != validMyUid && !it.id.startsWith("contact_") && !it.id.startsWith("usr_guest")
        }

        if (msg != null && validMyUid != null && validRecipient != null) {
            val sendResult = realMessagingRepo.sendRealMessage(
                conversationId = effectiveConvId,
                sender = currentUser.value,
                recipient = validRecipient,
                text = msg.text,
                mediaUrl = msg.mediaUrl,
                mediaType = msg.mediaType,
                isAutoReply = false
            )
            if (sendResult.isSuccess) {
                val cloudId = sendResult.getOrNull()
                if (!cloudId.isNullOrBlank() && cloudId != messageId) {
                    dao.deleteMessageById(messageId)
                    dao.insertMessage(msg.copy(id = cloudId, status = MessageStatus.SENT.name))
                } else {
                    dao.updateMessageStatus(messageId, MessageStatus.SENT.name)
                }
                if (effectiveConvId.isNotBlank()) {
                    updateConversationStatus(effectiveConvId, MessageStatus.SENT)
                    syncHelper.ensureCloudMessageListener(effectiveConvId)
                }
            } else {
                dao.updateMessageStatus(messageId, MessageStatus.FAILED.name)
                if (effectiveConvId.isNotBlank()) updateConversationStatus(effectiveConvId, MessageStatus.FAILED)
            }
        } else {
            dao.updateMessageStatus(messageId, MessageStatus.SENT.name)
            if (effectiveConvId.isNotBlank()) updateConversationStatus(effectiveConvId, MessageStatus.SENT)
        }
    }

    private suspend fun resolveRealRecipientIfNeeded(
        participant: User?,
        conversationId: String,
        myUid: String?
    ): User? {
        if (myUid.isNullOrBlank()) return participant
        if (participant == null) {
            val partnerUid = realMessagingRepo.extractPartnerUidFromDmId(conversationId, myUid) ?: return null
            val profile = publicProfileCache[partnerUid]
                ?: realMessagingRepo.fetchPublicProfile(partnerUid)?.also { publicProfileCache[partnerUid] = it }
            return profile?.toUser() ?: User(
                id = partnerUid,
                username = "itilizate",
                name = "Kontak Plaspam",
                avatarUrl = "",
                bio = ""
            )
        }
        val looksLocalOnly = participant.id.startsWith("contact_") ||
            participant.id.startsWith("saved_") ||
            participant.id.startsWith("local_")
        if (looksLocalOnly && participant.username.isNotBlank()) {
            val resolved = realMessagingRepo.resolveUserByUsername(participant.username)
            if (resolved != null && resolved.id != myUid) return resolved
        }
        return participant
    }

    private fun updateConversationLastMessage(
        conversationId: String,
        newConversationId: String = conversationId,
        lastMessage: String,
        status: MessageStatus,
        isOutgoing: Boolean,
        messageType: MessagePreviewType = MessagePreviewType.TEXT
    ) {
        conversationsFlow.value = conversationsFlow.value.map { conv ->
            if (conv.id == conversationId || conv.id == newConversationId) {
                conv.copy(
                    id = newConversationId,
                    lastMessage = lastMessage,
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    lastMessageStatus = status,
                    isLastMessageOutgoing = isOutgoing,
                    formattedTime = "kounye a",
                    messageType = messageType
                )
            } else conv
        }
    }

    private fun updateConversationStatus(conversationId: String, status: MessageStatus) {
        conversationsFlow.value = conversationsFlow.value.map { conv ->
            if (conv.id == conversationId && conv.isLastMessageOutgoing) conv.copy(lastMessageStatus = status) else conv
        }
    }
}
