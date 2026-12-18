package com.zoutiw.plaspam.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.StateFlow

/**
 * Robust, lightweight, persistent local store for chat message text and voice drafts,
 * backgrounds, markers, mute preferences, and conversation metadata.
 * Backed by Android SharedPreferences with focused internal delegates.
 */
object ChatDraftLocalStore {
    val draftsFlow: StateFlow<Map<String, String>>
        get() = ChatDraftStoreDelegate.draftsFlow

    val voiceDraftsFlow: StateFlow<Map<String, VoiceDraftData>>
        get() = ChatDraftStoreDelegate.voiceDraftsFlow

    val chatBackgroundsFlow: StateFlow<Map<String, String>>
        get() = ChatDraftStoreDelegate.chatBackgroundsFlow

    val muteConfigsFlow: StateFlow<Map<String, ConversationMuteConfig>>
        get() = ChatNotificationMuteStoreDelegate.muteConfigsFlow

    val contactCustomInfoFlow: StateFlow<Map<String, ContactCustomInfo>>
        get() = ChatConversationMetaStoreDelegate.contactCustomInfoFlow

    val deletedConversationIdsFlow: StateFlow<Set<String>>
        get() = ChatConversationMetaStoreDelegate.deletedConversationIdsFlow

    val pinnedConversationIdsFlow: StateFlow<Set<String>>
        get() = ChatConversationMetaStoreDelegate.pinnedConversationIdsFlow

    val archivedConversationIdsFlow: StateFlow<Set<String>>
        get() = ChatConversationMetaStoreDelegate.archivedConversationIdsFlow

    // Text & voice drafts + chat backgrounds
    fun getDraft(context: Context, conversationId: String): String =
        ChatDraftStoreDelegate.getDraft(context, conversationId)

    fun saveDraft(context: Context, conversationId: String, text: String) =
        ChatDraftStoreDelegate.saveDraft(context, conversationId, text)

    fun clearDraft(context: Context, conversationId: String) =
        ChatDraftStoreDelegate.clearDraft(context, conversationId)

    fun hasDraft(context: Context, conversationId: String): Boolean =
        ChatDraftStoreDelegate.hasDraft(context, conversationId)

    fun getAllDrafts(context: Context): Map<String, String> =
        ChatDraftStoreDelegate.getAllDrafts(context)

    fun getVoiceDraft(context: Context, conversationId: String): VoiceDraftData? =
        ChatDraftStoreDelegate.getVoiceDraft(context, conversationId)

    fun saveVoiceDraft(context: Context, conversationId: String, draft: VoiceDraftData) =
        ChatDraftStoreDelegate.saveVoiceDraft(context, conversationId, draft)

    fun clearVoiceDraft(context: Context, conversationId: String, deleteFile: Boolean = true) =
        ChatDraftStoreDelegate.clearVoiceDraft(context, conversationId, deleteFile)

    fun hasVoiceDraft(context: Context, conversationId: String): Boolean =
        ChatDraftStoreDelegate.hasVoiceDraft(context, conversationId)

    fun getChatBackground(context: Context, conversationId: String): String =
        ChatDraftStoreDelegate.getChatBackground(context, conversationId)

    fun saveChatBackground(
        context: Context,
        conversationId: String,
        bgSpec: String,
        applyToAllChats: Boolean = false
    ) = ChatDraftStoreDelegate.saveChatBackground(context, conversationId, bgSpec, applyToAllChats)

    fun resetChatBackground(context: Context, conversationId: String) =
        ChatDraftStoreDelegate.resetChatBackground(context, conversationId)

    fun getChatBackgroundDoodlesEnabled(context: Context, conversationId: String): Boolean =
        ChatDraftStoreDelegate.getChatBackgroundDoodlesEnabled(context, conversationId)

    fun setChatBackgroundDoodlesEnabled(context: Context, conversationId: String, enabled: Boolean) =
        ChatDraftStoreDelegate.setChatBackgroundDoodlesEnabled(context, conversationId, enabled)

    fun persistGalleryImageAsChatBackground(
        context: Context,
        conversationId: String,
        sourceUri: Uri
    ): String = ChatDraftStoreDelegate.persistGalleryImageAsChatBackground(context, conversationId, sourceUri)

    // Favorite, locked, deleted messages & reactions
    fun getFavoriteMessageIds(context: Context, conversationId: String): Set<String> =
        ChatMessageMarkersStoreDelegate.getFavoriteMessageIds(context, conversationId)

    fun toggleFavoriteMessage(context: Context, conversationId: String, messageId: String): Boolean =
        ChatMessageMarkersStoreDelegate.toggleFavoriteMessage(context, conversationId, messageId)

    fun toggleFavoriteMessages(context: Context, conversationId: String, messageIds: Collection<String>): Boolean =
        ChatMessageMarkersStoreDelegate.toggleFavoriteMessages(context, conversationId, messageIds)

    fun getLockedMessageIds(context: Context, conversationId: String): Set<String> =
        ChatMessageMarkersStoreDelegate.getLockedMessageIds(context, conversationId)

    fun toggleLockMessage(context: Context, conversationId: String, messageId: String): Boolean =
        ChatMessageMarkersStoreDelegate.toggleLockMessage(context, conversationId, messageId)

    fun toggleLockMessages(context: Context, conversationId: String, messageIds: Collection<String>): Boolean =
        ChatMessageMarkersStoreDelegate.toggleLockMessages(context, conversationId, messageIds)

    fun getDeletedMessageIds(context: Context, conversationId: String): Set<String> =
        ChatMessageMarkersStoreDelegate.getDeletedMessageIds(context, conversationId)

    fun markMessageDeleted(context: Context, conversationId: String, messageId: String) =
        ChatMessageMarkersStoreDelegate.markMessageDeleted(context, conversationId, messageId)

    fun markMessagesDeleted(context: Context, conversationId: String, messageIds: Collection<String>) =
        ChatMessageMarkersStoreDelegate.markMessagesDeleted(context, conversationId, messageIds)

    fun clearAllConversationMessages(
        context: Context,
        conversationId: String,
        allMessageIds: Collection<String>,
        keepLockedMessages: Boolean = false
    ): Set<String> = ChatMessageMarkersStoreDelegate.clearAllConversationMessages(
        context, conversationId, allMessageIds, keepLockedMessages
    )

    fun getMessageReactions(context: Context, conversationId: String): Map<String, String> =
        ChatMessageMarkersStoreDelegate.getMessageReactions(context, conversationId)

    fun toggleMessageReaction(
        context: Context,
        conversationId: String,
        messageId: String,
        emoji: String
    ): String? = ChatMessageMarkersStoreDelegate.toggleMessageReaction(context, conversationId, messageId, emoji)

    fun applyReactionToMessages(
        context: Context,
        conversationId: String,
        messageIds: Collection<String>,
        emoji: String
    ): Map<String, String> = ChatMessageMarkersStoreDelegate.applyReactionToMessages(
        context, conversationId, messageIds, emoji
    )

    // Mute notifications & phone settings sync
    fun getChannelIdForConversation(
        conversationId: String,
        config: ConversationMuteConfig? = null
    ): String = ChatNotificationMuteStoreDelegate.getChannelIdForConversation(conversationId, config)

    fun getConversationMuteConfig(
        context: Context,
        conversationId: String,
        defaultMuted: Boolean = false
    ): ConversationMuteConfig = ChatNotificationMuteStoreDelegate.getConversationMuteConfig(
        context, conversationId, defaultMuted
    )

    fun setConversationMuteConfig(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        config: ConversationMuteConfig
    ): ConversationMuteConfig = ChatNotificationMuteStoreDelegate.setConversationMuteConfig(
        context, conversationId, conversationTitle, config
    )

    fun muteConversationForDuration(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        durationCode: String,
        showSilentVisualNotification: Boolean = true,
        vibrateEnabled: Boolean = false
    ): ConversationMuteConfig = ChatNotificationMuteStoreDelegate.muteConversationForDuration(
        context, conversationId, conversationTitle, durationCode, showSilentVisualNotification, vibrateEnabled
    )

    fun unmuteConversation(
        context: Context,
        conversationId: String,
        conversationTitle: String
    ): ConversationMuteConfig = ChatNotificationMuteStoreDelegate.unmuteConversation(
        context, conversationId, conversationTitle
    )

    fun syncConversationMuteWithPhoneSettings(
        context: Context,
        conversationId: String,
        conversationTitle: String = "Konvèsasyon Plaspam",
        defaultMuted: Boolean = false
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> =
        ChatAndroidNotificationBridge.syncConversationMuteWithPhoneSettings(
            context, conversationId, conversationTitle, defaultMuted
        )

    fun getPhoneNotificationSyncState(
        context: Context,
        conversationId: String,
        conversationTitle: String = "Konvèsasyon Plaspam",
        defaultMuted: Boolean = false
    ): PhoneNotificationSyncState = ChatAndroidNotificationBridge.getPhoneNotificationSyncState(
        context, conversationId, conversationTitle, defaultMuted
    )

    fun openSystemNotificationSettingsForConversation(
        context: Context,
        conversationId: String,
        conversationTitle: String
    ) = ChatAndroidNotificationBridge.openSystemNotificationSettingsForConversation(
        context, conversationId, conversationTitle
    )

    fun dispatchIncomingChatNotificationIfAllowed(
        context: Context,
        conversationId: String,
        senderName: String,
        messagePreview: String
    ): Boolean = ChatAndroidNotificationBridge.dispatchIncomingChatNotificationIfAllowed(
        context, conversationId, senderName, messagePreview
    )

    fun setConversationMutedInstant(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        muted: Boolean
    ): ConversationMuteConfig = ChatNotificationMuteStoreDelegate.setConversationMutedInstant(
        context, conversationId, conversationTitle, muted
    )

    // Contact customization, deletion, presence, pin, archive & watermark
    fun getContactCustomInfo(context: Context, conversationId: String): ContactCustomInfo =
        ChatConversationMetaStoreDelegate.getContactCustomInfo(context, conversationId)

    fun saveContactNicknameAndNote(
        context: Context,
        conversationId: String,
        customNickname: String,
        personalNote: String
    ): ContactCustomInfo = ChatConversationMetaStoreDelegate.saveContactNicknameAndNote(
        context, conversationId, customNickname, personalNote
    )

    fun setContactBlocked(
        context: Context,
        conversationId: String,
        blocked: Boolean
    ): ContactCustomInfo = ChatConversationMetaStoreDelegate.setContactBlocked(context, conversationId, blocked)

    fun toggleBlockContact(
        context: Context,
        conversationId: String
    ): ContactCustomInfo = ChatConversationMetaStoreDelegate.toggleBlockContact(context, conversationId)

    fun getDeletedConversationIds(context: Context): Set<String> =
        ChatConversationMetaStoreDelegate.getDeletedConversationIds(context)

    fun isConversationDeleted(context: Context, conversationId: String): Boolean =
        ChatConversationMetaStoreDelegate.isConversationDeleted(context, conversationId)

    fun deleteEntireConversation(
        context: Context,
        conversationId: String,
        allMessageIds: Collection<String> = emptyList(),
        resetCustomBackground: Boolean = false
    ): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        clearDraft(context, key)
        clearVoiceDraft(context, key, deleteFile = true)
        clearAllConversationMessages(
            context = context,
            conversationId = key,
            allMessageIds = allMessageIds,
            keepLockedMessages = false
        )
        if (resetCustomBackground) {
            resetChatBackground(context, key)
        }
        return ChatConversationMetaStoreDelegate.markConversationDeletedFlag(context, key)
    }

    fun restoreDeletedConversation(context: Context, conversationId: String): Set<String> =
        ChatConversationMetaStoreDelegate.restoreDeletedConversation(context, conversationId)

    fun getConversationOnlineStatus(context: Context, conversationId: String, defaultOnline: Boolean = true): Boolean =
        ChatConversationMetaStoreDelegate.getConversationOnlineStatus(context, conversationId, defaultOnline)

    fun setConversationOnlineStatus(context: Context, conversationId: String, isOnline: Boolean) =
        ChatConversationMetaStoreDelegate.setConversationOnlineStatus(context, conversationId, isOnline)

    fun recordRecipientReadTimestamp(context: Context, conversationId: String, timestamp: Long = System.currentTimeMillis()) =
        ChatConversationMetaStoreDelegate.recordRecipientReadTimestamp(context, conversationId, timestamp)

    fun getRecipientReadTimestamp(context: Context, conversationId: String): Long =
        ChatConversationMetaStoreDelegate.getRecipientReadTimestamp(context, conversationId)

    fun getPinnedConversationIds(context: Context): Set<String> =
        ChatConversationMetaStoreDelegate.getPinnedConversationIds(context)

    fun getConversationPinnedAtMs(context: Context, conversationId: String): Long =
        ChatConversationMetaStoreDelegate.getConversationPinnedAtMs(context, conversationId)

    fun setConversationPinned(
        context: Context,
        conversationId: String,
        pinned: Boolean,
        pinnedAtMs: Long = if (pinned) System.currentTimeMillis() else 0L
    ): Set<String> = ChatConversationMetaStoreDelegate.setConversationPinned(
        context, conversationId, pinned, pinnedAtMs
    )

    fun getArchivedConversationIds(context: Context): Set<String> =
        ChatConversationMetaStoreDelegate.getArchivedConversationIds(context)

    fun getConversationArchivedAtMs(context: Context, conversationId: String): Long =
        ChatConversationMetaStoreDelegate.getConversationArchivedAtMs(context, conversationId)

    fun setConversationArchived(
        context: Context,
        conversationId: String,
        archived: Boolean,
        archivedAtMs: Long = if (archived) System.currentTimeMillis() else 0L
    ): Set<String> = ChatConversationMetaStoreDelegate.setConversationArchived(
        context, conversationId, archived, archivedAtMs
    )

    fun getClearedBeforeMs(context: Context, conversationId: String): Long =
        ChatConversationMetaStoreDelegate.getClearedBeforeMs(context, conversationId)

    fun setClearedBeforeMs(context: Context, conversationId: String, timestampMs: Long) =
        ChatConversationMetaStoreDelegate.setClearedBeforeMs(context, conversationId, timestampMs)

    fun purgeConversationStateCompletely(context: Context, conversationId: String) {
        val key = conversationId.ifBlank { return }
        clearDraft(context, key)
        clearVoiceDraft(context, key, deleteFile = true)
        ChatMessageMarkersStoreDelegate.purgeMarkersForConversation(context, key)
        ChatNotificationMuteStoreDelegate.purgeMuteConfig(context, key)
        ChatConversationMetaStoreDelegate.clearRecipientReadTimestamp(context, key)
        setConversationPinned(context, key, false)
        setConversationArchived(context, key, false)
        setClearedBeforeMs(context, key, 0L)
        restoreDeletedConversation(context, key)
    }
}
