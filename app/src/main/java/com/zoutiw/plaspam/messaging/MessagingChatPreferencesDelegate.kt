package com.zoutiw.plaspam.messaging

import android.content.Context
import android.net.Uri
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.local.VoiceDraftData
import com.zoutiw.plaspam.data.model.Conversation
import kotlinx.coroutines.flow.StateFlow

data class ChatDetailLocalSnapshot(
    val chatBackgroundSpec: String = "preset:default",
    val doodlesEnabled: Boolean = true,
    val contactCustomInfo: ContactCustomInfo = ContactCustomInfo(),
    val muteConfig: ConversationMuteConfig = ConversationMuteConfig(),
    val phoneNotifSyncState: PhoneNotificationSyncState = PhoneNotificationSyncState(),
    val favoriteMessageIds: Set<String> = emptySet(),
    val lockedMessageIds: Set<String> = emptySet(),
    val deletedMessageIds: Set<String> = emptySet(),
    val messageReactions: Map<String, String> = emptyMap(),
    val draftText: String = "",
    val voiceDraft: VoiceDraftData? = null
)

/**
 * Isolates all local chat draft, mute/notification, wallpaper, and message marker persistence
 * from UI composables so MessagingViewModel remains the single source of truth.
 */
class MessagingChatPreferencesDelegate(private val appContext: Context) {

    val draftsFlow: StateFlow<Map<String, String>>
        get() = ChatDraftLocalStore.draftsFlow

    val voiceDraftsFlow: StateFlow<Map<String, VoiceDraftData>>
        get() = ChatDraftLocalStore.voiceDraftsFlow

    val chatBackgroundsFlow: StateFlow<Map<String, String>>
        get() = ChatDraftLocalStore.chatBackgroundsFlow

    val muteConfigsFlow: StateFlow<Map<String, ConversationMuteConfig>>
        get() = ChatDraftLocalStore.muteConfigsFlow

    val contactCustomInfoFlow: StateFlow<Map<String, ContactCustomInfo>>
        get() = ChatDraftLocalStore.contactCustomInfoFlow

    val deletedConversationIdsFlow: StateFlow<Set<String>>
        get() = ChatDraftLocalStore.deletedConversationIdsFlow

    val pinnedConversationIdsFlow: StateFlow<Set<String>>
        get() = ChatDraftLocalStore.pinnedConversationIdsFlow

    val archivedConversationIdsFlow: StateFlow<Set<String>>
        get() = ChatDraftLocalStore.archivedConversationIdsFlow

    val readConversationStateSize: Int
        get() = PlaspamChatStateStore.readConversationState.size

    fun warmConversationMeta() {
        ChatDraftLocalStore.getDeletedConversationIds(appContext)
        ChatDraftLocalStore.getPinnedConversationIds(appContext)
        ChatDraftLocalStore.getArchivedConversationIds(appContext)
    }

    fun applyReadState(conversations: List<Conversation>): List<Conversation> =
        PlaspamChatStateStore.applyReadState(conversations)

    fun markConversationRead(conversationId: String) {
        PlaspamChatStateStore.markConversationRead(conversationId)
    }

    fun restoreDeletedConversation(conversationId: String) {
        ChatDraftLocalStore.restoreDeletedConversation(appContext, conversationId)
    }

    fun getConversationPinnedAtMs(conversationId: String): Long =
        ChatDraftLocalStore.getConversationPinnedAtMs(appContext, conversationId)

    fun getConversationMuteConfig(conversationId: String, defaultMuted: Boolean): ConversationMuteConfig =
        ChatDraftLocalStore.getConversationMuteConfig(appContext, conversationId, defaultMuted)

    fun getPhoneNotificationSyncState(
        conversationId: String,
        conversationTitle: String,
        defaultMuted: Boolean = false
    ): PhoneNotificationSyncState = ChatDraftLocalStore.getPhoneNotificationSyncState(
        context = appContext,
        conversationId = conversationId,
        conversationTitle = conversationTitle,
        defaultMuted = defaultMuted
    )

    fun loadChatDetailSnapshot(
        conversationId: String,
        partnerDisplayName: String,
        defaultMuted: Boolean
    ): ChatDetailLocalSnapshot {
        val muteCfg = ChatDraftLocalStore.getConversationMuteConfig(
            context = appContext,
            conversationId = conversationId,
            defaultMuted = defaultMuted
        )
        val phoneSync = ChatDraftLocalStore.getPhoneNotificationSyncState(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = partnerDisplayName,
            defaultMuted = defaultMuted
        )
        return ChatDetailLocalSnapshot(
            chatBackgroundSpec = ChatDraftLocalStore.getChatBackground(appContext, conversationId),
            doodlesEnabled = ChatDraftLocalStore.getChatBackgroundDoodlesEnabled(appContext, conversationId),
            contactCustomInfo = ChatDraftLocalStore.getContactCustomInfo(appContext, conversationId),
            muteConfig = muteCfg,
            phoneNotifSyncState = phoneSync,
            favoriteMessageIds = ChatDraftLocalStore.getFavoriteMessageIds(appContext, conversationId),
            lockedMessageIds = ChatDraftLocalStore.getLockedMessageIds(appContext, conversationId),
            deletedMessageIds = ChatDraftLocalStore.getDeletedMessageIds(appContext, conversationId),
            messageReactions = ChatDraftLocalStore.getMessageReactions(appContext, conversationId),
            draftText = ChatDraftLocalStore.getDraft(appContext, conversationId),
            voiceDraft = ChatDraftLocalStore.getVoiceDraft(appContext, conversationId)
        )
    }

    fun syncConversationMuteWithPhone(
        conversationId: String,
        conversationTitle: String,
        defaultMuted: Boolean
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> =
        ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = conversationTitle,
            defaultMuted = defaultMuted
        )

    fun muteConversationForDuration(
        conversationId: String,
        conversationTitle: String,
        durationCode: String,
        showSilentVisualNotification: Boolean,
        vibrateEnabled: Boolean
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> {
        val updated = ChatDraftLocalStore.muteConversationForDuration(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = conversationTitle,
            durationCode = durationCode,
            showSilentVisualNotification = showSilentVisualNotification,
            vibrateEnabled = vibrateEnabled
        )
        val syncedPhone = ChatDraftLocalStore.getPhoneNotificationSyncState(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = conversationTitle
        )
        return updated to syncedPhone
    }

    fun unmuteConversation(
        conversationId: String,
        conversationTitle: String
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> {
        val updated = ChatDraftLocalStore.unmuteConversation(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = conversationTitle
        )
        val syncedPhone = ChatDraftLocalStore.getPhoneNotificationSyncState(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = conversationTitle
        )
        return updated to syncedPhone
    }

    fun openSystemNotificationSettings(conversationId: String, conversationTitle: String) {
        ChatDraftLocalStore.openSystemNotificationSettingsForConversation(
            context = appContext,
            conversationId = conversationId,
            conversationTitle = conversationTitle
        )
    }

    fun toggleFavoriteMessages(
        conversationId: String,
        messageIds: Collection<String>
    ): Pair<Boolean, Set<String>> {
        val nowFav = ChatDraftLocalStore.toggleFavoriteMessages(appContext, conversationId, messageIds)
        val updatedSet = ChatDraftLocalStore.getFavoriteMessageIds(appContext, conversationId)
        return nowFav to updatedSet
    }

    fun toggleLockMessages(
        conversationId: String,
        messageIds: Collection<String>
    ): Pair<Boolean, Set<String>> {
        val nowLocked = ChatDraftLocalStore.toggleLockMessages(appContext, conversationId, messageIds)
        val updatedSet = ChatDraftLocalStore.getLockedMessageIds(appContext, conversationId)
        return nowLocked to updatedSet
    }

    fun markMessagesDeleted(conversationId: String, messageIds: Collection<String>): Set<String> {
        ChatDraftLocalStore.markMessagesDeleted(appContext, conversationId, messageIds)
        return ChatDraftLocalStore.getDeletedMessageIds(appContext, conversationId)
    }

    fun markMessageDeleted(conversationId: String, messageId: String): Set<String> {
        ChatDraftLocalStore.markMessageDeleted(appContext, conversationId, messageId)
        return ChatDraftLocalStore.getDeletedMessageIds(appContext, conversationId)
    }

    fun clearAllConversationMessages(
        conversationId: String,
        allMessageIds: Collection<String>,
        keepLockedMessages: Boolean
    ): Set<String> = ChatDraftLocalStore.clearAllConversationMessages(
        context = appContext,
        conversationId = conversationId,
        allMessageIds = allMessageIds,
        keepLockedMessages = keepLockedMessages
    )

    fun deleteEntireConversation(
        conversationId: String,
        allMessageIds: Collection<String>,
        resetCustomBackground: Boolean
    ): Set<String> = ChatDraftLocalStore.deleteEntireConversation(
        context = appContext,
        conversationId = conversationId,
        allMessageIds = allMessageIds,
        resetCustomBackground = resetCustomBackground
    )

    fun toggleMessageReaction(conversationId: String, messageId: String, emoji: String): Map<String, String> {
        ChatDraftLocalStore.toggleMessageReaction(appContext, conversationId, messageId, emoji)
        return ChatDraftLocalStore.getMessageReactions(appContext, conversationId)
    }

    fun applyReactionToMessages(
        conversationId: String,
        messageIds: Collection<String>,
        emoji: String
    ): Map<String, String> = ChatDraftLocalStore.applyReactionToMessages(
        context = appContext,
        conversationId = conversationId,
        messageIds = messageIds,
        emoji = emoji
    )

    fun getDraft(conversationId: String): String = ChatDraftLocalStore.getDraft(appContext, conversationId)

    fun saveDraft(conversationId: String, text: String) = ChatDraftLocalStore.saveDraft(appContext, conversationId, text)

    fun clearDraft(conversationId: String) = ChatDraftLocalStore.clearDraft(appContext, conversationId)

    fun getVoiceDraft(conversationId: String): VoiceDraftData? =
        ChatDraftLocalStore.getVoiceDraft(appContext, conversationId)

    fun saveVoiceDraft(conversationId: String, draft: VoiceDraftData) =
        ChatDraftLocalStore.saveVoiceDraft(appContext, conversationId, draft)

    fun clearVoiceDraft(conversationId: String, deleteFile: Boolean = true) =
        ChatDraftLocalStore.clearVoiceDraft(appContext, conversationId, deleteFile)

    fun saveChatBackground(conversationId: String, bgSpec: String, applyToAllChats: Boolean = false) =
        ChatDraftLocalStore.saveChatBackground(appContext, conversationId, bgSpec, applyToAllChats)

    fun resetChatBackground(conversationId: String) = ChatDraftLocalStore.resetChatBackground(appContext, conversationId)

    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) =
        ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(appContext, conversationId, enabled)

    fun persistGalleryImageAsChatBackground(conversationId: String, sourceUri: Uri): String =
        ChatDraftLocalStore.persistGalleryImageAsChatBackground(appContext, conversationId, sourceUri)

    fun getContactCustomInfo(conversationId: String): ContactCustomInfo =
        ChatDraftLocalStore.getContactCustomInfo(appContext, conversationId)

    fun saveContactNicknameAndNote(
        conversationId: String,
        customNickname: String,
        personalNote: String
    ): ContactCustomInfo = ChatDraftLocalStore.saveContactNicknameAndNote(
        appContext, conversationId, customNickname, personalNote
    )

    fun setContactBlocked(conversationId: String, blocked: Boolean): ContactCustomInfo =
        ChatDraftLocalStore.setContactBlocked(appContext, conversationId, blocked)

    fun toggleBlockContact(conversationId: String): ContactCustomInfo =
        ChatDraftLocalStore.toggleBlockContact(appContext, conversationId)
}
