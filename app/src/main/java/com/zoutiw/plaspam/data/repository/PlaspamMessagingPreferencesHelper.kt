package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.remote.CloudConversationPrefDoc
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal class PlaspamMessagingPreferencesHelper(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val realMessagingRepo: PlaspamRealMessagingRepository,
    private val conversationsFlow: MutableStateFlow<List<Conversation>>,
    private val latestCloudPrefs: MutableStateFlow<Map<String, CloudConversationPrefDoc>>,
    private val onPurgeLocalConversation: suspend (String) -> Unit
) {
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

    fun syncPrefToCloudAsync(conversationId: String) {
        val myUid = realMessagingRepo.authenticatedUid() ?: return
        if (conversationId.isBlank()) return
        val existingPref = latestCloudPrefs.value[conversationId]
        val pinned = conversationId in ChatDraftLocalStore.getPinnedConversationIds(context)
        val pinnedAtMs = if (pinned) {
            ChatDraftLocalStore.getConversationPinnedAtMs(context, conversationId)
                .takeIf { it > 0L } ?: System.currentTimeMillis()
        } else 0L
        val archived = conversationId in ChatDraftLocalStore.getArchivedConversationIds(context)
        val archivedAtMs = if (archived) {
            ChatDraftLocalStore.getConversationArchivedAtMs(context, conversationId)
                .takeIf { it > 0L } ?: System.currentTimeMillis()
        } else 0L
        val muted = ChatDraftLocalStore.getConversationMuteConfig(context, conversationId).isCurrentlyActive()
        val clearedBeforeMs = maxOf(
            existingPref?.clearedBeforeMs ?: 0L,
            ChatDraftLocalStore.getClearedBeforeMs(context, conversationId)
        )
        val hiddenFromList = ChatDraftLocalStore.isConversationDeleted(context, conversationId)

        val updatedDoc = CloudConversationPrefDoc(
            id = conversationId,
            ownerUid = myUid,
            conversationId = conversationId,
            pinned = pinned,
            pinnedAtMs = pinnedAtMs,
            archived = archived,
            archivedAtMs = archivedAtMs,
            muted = muted,
            clearedBeforeMs = clearedBeforeMs,
            hiddenFromList = hiddenFromList
        )
        latestCloudPrefs.value = latestCloudPrefs.value + (conversationId to updatedDoc)

        coroutineScope.launch {
            realMessagingRepo.upsertConversationPref(
                conversationId = conversationId,
                pinned = pinned,
                pinnedAtMs = pinnedAtMs,
                archived = archived,
                archivedAtMs = archivedAtMs,
                muted = muted,
                clearedBeforeMs = clearedBeforeMs,
                hiddenFromList = hiddenFromList
            )
        }
    }

    fun setConversationsPinned(conversationIds: Collection<String>, pinned: Boolean) {
        val validIds = conversationIds.filter { it.isNotBlank() }.toSet()
        if (validIds.isEmpty()) return
        val nowMs = System.currentTimeMillis()
        validIds.forEach { convId ->
            ChatDraftLocalStore.setConversationPinned(context, convId, pinned, if (pinned) nowMs else 0L)
            syncPrefToCloudAsync(convId)
        }
        conversationsFlow.value = conversationsFlow.value.map { conv ->
            if (conv.id in validIds) {
                conv.copy(isPinned = pinned, pinnedAtMs = if (pinned) nowMs else 0L)
            } else conv
        }.sortedWith(
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { if (it.isPinned) it.pinnedAtMs else 0L }
                .thenByDescending { it.lastTimestamp }
        )
    }

    fun setConversationsArchived(conversationIds: Collection<String>, archived: Boolean) {
        val validIds = conversationIds.filter { it.isNotBlank() }.toSet()
        if (validIds.isEmpty()) return
        val nowMs = System.currentTimeMillis()
        validIds.forEach { convId ->
            ChatDraftLocalStore.setConversationArchived(context, convId, archived, if (archived) nowMs else 0L)
            if (archived) {
                ChatDraftLocalStore.setConversationPinned(context, convId, false, 0L)
            }
            syncPrefToCloudAsync(convId)
        }
        conversationsFlow.value = conversationsFlow.value.map { conv ->
            if (conv.id in validIds) {
                conv.copy(
                    isArchived = archived,
                    isPinned = if (archived) false else conv.isPinned,
                    pinnedAtMs = if (archived) 0L else conv.pinnedAtMs
                )
            } else conv
        }
    }

    fun setConversationsMuted(conversationIds: Collection<String>, muted: Boolean) {
        val validIds = conversationIds.filter { it.isNotBlank() }.toSet()
        if (validIds.isEmpty()) return
        val titlesById = conversationsFlow.value.associate { it.id to it.participant.name }
        validIds.forEach { convId ->
            ChatDraftLocalStore.setConversationMutedInstant(
                context = context,
                conversationId = convId,
                conversationTitle = titlesById[convId] ?: "Konvèsasyon Plaspam",
                muted = muted
            )
            syncPrefToCloudAsync(convId)
        }
        conversationsFlow.value = conversationsFlow.value.map { conv ->
            if (conv.id in validIds) conv.copy(isMuted = muted) else conv
        }
    }

    /**
     * Scope 1: "Efase pou tèt mwen sèlman"
     * Hides and clears the conversation ONLY for the current user without modifying the partner's thread.
     */
    suspend fun deleteConversationsForMe(conversationIds: Collection<String>) {
        val validIds = conversationIds.filter { it.isNotBlank() }.toSet()
        if (validIds.isEmpty()) return
        val nowMs = System.currentTimeMillis()
        validIds.forEach { convId ->
            ChatDraftLocalStore.setClearedBeforeMs(context, convId, nowMs)
            ChatDraftLocalStore.setConversationPinned(context, convId, false, 0L)
            ChatDraftLocalStore.setConversationArchived(context, convId, false, 0L)
            ChatDraftLocalStore.deleteEntireConversation(
                context = context,
                conversationId = convId,
                resetCustomBackground = false
            )
            runCatching { dao.deleteMessagesForConversation(convId) }
            syncPrefToCloudAsync(convId)
        }
        conversationsFlow.value = conversationsFlow.value.filterNot { it.id in validIds }
    }

    /**
     * Scope 2: "Efase epi reset pou tout moun"
     * Permanently deletes all cloud messages and the conversation document in Firestore AND purges
     * local storage so BOTH the current user and the other participant experience a complete reset.
     */
    suspend fun deleteAndResetConversationsForEveryone(conversationIds: Collection<String>) {
        val validIds = conversationIds.filter { it.isNotBlank() }.toSet()
        if (validIds.isEmpty()) return
        validIds.forEach { convId ->
            if (realMessagingRepo.isDeterministicDmId(convId)) {
                realMessagingRepo.deleteAndResetConversationForEveryone(convId)
            } else {
                realMessagingRepo.deleteConversationPref(convId)
            }
            onPurgeLocalConversation(convId)
            latestCloudPrefs.value = latestCloudPrefs.value - convId
        }
    }
}
