package com.zoutiw.plaspam.ui.screens

import android.content.Context
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.encodeForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix
import com.zoutiw.plaspam.util.ChatMessagePreviewFormatter

internal val MessagingSubScreenSaver: Saver<MessagingSubScreen, String> = Saver(
    save = { screen ->
        when (screen) {
            MessagingSubScreen.Conversations -> "conversations"
            MessagingSubScreen.Contacts -> "contacts"
            MessagingSubScreen.AddContact -> "add_contact"
            MessagingSubScreen.GroupSelectMembers -> "group_select"
            is MessagingSubScreen.GroupFinalize -> "group_finalize:" + screen.selectedIds.joinToString(",")
        }
    },
    restore = { saved ->
        when {
            saved == "contacts" -> MessagingSubScreen.Contacts
            saved == "add_contact" -> MessagingSubScreen.AddContact
            saved == "group_select" -> MessagingSubScreen.GroupSelectMembers
            saved.startsWith("group_finalize:") -> {
                val ids = saved.removePrefix("group_finalize:")
                    .split(",")
                    .filter { it.isNotBlank() }
                    .toSet()
                MessagingSubScreen.GroupFinalize(ids)
            }
            else -> MessagingSubScreen.Conversations
        }
    }
)

internal fun openOrCreateChatForUserHelper(
    context: Context,
    user: User,
    allUnfilteredConversations: List<Conversation>,
    createdConversations: SnapshotStateList<Conversation>,
    onEnsureConversation: ((User) -> Conversation)?,
    onSelectConversation: (String) -> Unit
) {
    val matching = allUnfilteredConversations.find {
        !it.isGroup && (
            it.participant.id == user.id ||
                it.id == "conv_${user.id}" ||
                (user.name.isNotBlank() && it.participant.name.equals(user.name.trim(), ignoreCase = true))
            )
    }
    if (matching != null) {
        ChatDraftLocalStore.restoreDeletedConversation(context = context, conversationId = matching.id)
        onEnsureConversation?.invoke(matching.participant)
        onSelectConversation(matching.id)
    } else {
        val ensuredConv = onEnsureConversation?.invoke(user) ?: Conversation(
            id = if (user.id.startsWith("conv_")) user.id else "conv_${user.id}",
            participant = user,
            lastMessage = "Kòmanse yon konvèsasyon ak ${user.name}",
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isOnline = true,
            isVerified = user.isVerified,
            formattedTime = "kounye a"
        )
        ChatDraftLocalStore.restoreDeletedConversation(context = context, conversationId = ensuredConv.id)
        if (createdConversations.none { it.id == ensuredConv.id }) {
            createdConversations.add(0, ensuredConv)
        }
        onSelectConversation(ensuredConv.id)
    }
}

internal fun forwardMessageToUsersHelper(
    context: Context,
    currentUser: User,
    activeConversationId: String?,
    allUnfilteredConversations: List<Conversation>,
    createdConversations: SnapshotStateList<Conversation>,
    targetUsers: List<User>,
    sourceMsg: Message,
    sourceBgSpec: String,
    openSingleTarget: Boolean,
    onSendMessage: (conversationId: String, text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onSelectConversation: (String) -> Unit
) {
    val (existingFwd, afterFwd) = extractForwardedMessagePrefix(sourceMsg.text)
    val (_, afterQuote) = extractQuotedReplyPrefix(afterFwd)
    val (_, cleanBody) = extractReplyMediaPrefix(afterQuote)
    val effectiveBgSpec = existingFwd?.bgSpec?.takeIf { it.isNotBlank() } ?: sourceBgSpec
    val originalSenderName = existingFwd?.originalSenderName?.takeIf { it.isNotBlank() }
        ?: if (sourceMsg.isOutgoing) {
            currentUser.name
        } else {
            allUnfilteredConversations.find { it.id == activeConversationId }?.participant?.name ?: "Manm Plaspam"
        }

    val forwardedPayloadText = encodeForwardedMessagePrefix(
        bgSpec = effectiveBgSpec,
        originalSenderName = originalSenderName,
        text = cleanBody
    )

    var lastTargetConvId: String? = null
    targetUsers.forEach { user ->
        val existingConv = allUnfilteredConversations.find { !it.isGroup && it.participant.id == user.id }
        val targetConvId = if (existingConv != null) {
            existingConv.id
        } else {
            val newConvId = "conv_${user.id}"
            val newConv = Conversation(
                id = newConvId,
                participant = user,
                lastMessage = ChatMessagePreviewFormatter.formatConversationLastMessagePreview(
                    rawText = cleanBody,
                    mediaType = sourceMsg.mediaType
                ),
                lastTimestamp = System.currentTimeMillis(),
                unreadCount = 0,
                isOnline = true,
                isVerified = user.isVerified,
                formattedTime = "kounye a"
            )
            createdConversations.add(0, newConv)
            newConvId
        }
        ChatDraftLocalStore.restoreDeletedConversation(context = context, conversationId = targetConvId)
        lastTargetConvId = targetConvId
        onSendMessage(targetConvId, forwardedPayloadText, sourceMsg.mediaUrl, sourceMsg.mediaType, true)
    }
    val targetConvToOpen = lastTargetConvId
    if (openSingleTarget && targetUsers.size == 1 && targetConvToOpen != null) {
        onSelectConversation(targetConvToOpen)
    }
}
