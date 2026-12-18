package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.MessageEntity
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.CloudConversationDoc
import com.zoutiw.plaspam.data.remote.CloudConversationPrefDoc
import com.zoutiw.plaspam.data.remote.CloudConversationsSnapshot
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.util.ChatMessagePreviewFormatter
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal class PlaspamMessagingSyncHelper(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val realMessagingRepo: PlaspamRealMessagingRepository,
    private val settingsManager: SettingsManager,
    private val conversationsFlow: MutableStateFlow<List<Conversation>>,
    private val publicProfileCache: ConcurrentHashMap<String, CloudPublicProfile>,
    private val partnerProfileJobs: ConcurrentHashMap<String, Job>,
    private val cloudConversationsById: ConcurrentHashMap<String, CloudConversationDoc>,
    private val activeMessageListenerJobs: ConcurrentHashMap<String, Job>,
    private val latestCloudPrefs: MutableStateFlow<Map<String, CloudConversationPrefDoc>>,
    private val knownCloudDmIds: MutableSet<String>,
    private val notifiedIncomingMessageIds: MutableSet<String>,
    private val sessionStartMs: Long,
    private val getActiveOpenConversationId: () -> String?,
    private val onMarkConversationAsRead: suspend (String) -> Unit
) {
    suspend fun purgeLocalConversationAfterBilateralReset(conversationId: String) {
        if (conversationId.isBlank()) return
        activeMessageListenerJobs.remove(conversationId)?.cancel()
        cloudConversationsById.remove(conversationId)
        knownCloudDmIds.remove(conversationId)
        runCatching { dao.deleteMessagesForConversation(conversationId) }
        ChatDraftLocalStore.purgeConversationStateCompletely(context, conversationId)
        PlaspamChatStateStore.readConversationState.remove(conversationId)
        PlaspamChatStateStore.readConversationTimestamps.remove(conversationId)
        conversationsFlow.value = conversationsFlow.value.filterNot { it.id == conversationId }
    }

    fun ensurePartnerProfileObserver(partnerUid: String) {
        if (partnerUid.isBlank() || partnerProfileJobs[partnerUid]?.isActive == true) return
        partnerProfileJobs[partnerUid] = coroutineScope.launch {
            realMessagingRepo.observePublicProfile(partnerUid).collectLatest { profile ->
                if (profile != null) {
                    publicProfileCache[partnerUid] = profile
                    applyProfileSnapshotToConversations(profile)
                }
            }
        }
    }

    fun applyProfileSnapshotToConversations(profile: CloudPublicProfile) {
        val uid = profile.uid.ifBlank { profile.id }
        if (uid.isBlank()) return
        conversationsFlow.value = conversationsFlow.value.map { conv ->
            if (conv.participant.id == uid) {
                conv.copy(
                    isOnline = profile.isOnline,
                    lastActiveAtMs = profile.lastActiveAt,
                    isVerified = profile.isVerified,
                    participant = conv.participant.copy(
                        name = profile.displayName.ifBlank { conv.participant.name },
                        username = profile.username.removePrefix("@").ifBlank { conv.participant.username },
                        avatarUrl = profile.avatarUrl.ifBlank { conv.participant.avatarUrl },
                        coverUrl = profile.coverUrl,
                        bio = profile.bio.ifBlank { conv.participant.bio },
                        followersCount = profile.followersCount.toInt().coerceAtLeast(0),
                        followingCount = profile.followingCount.toInt().coerceAtLeast(0),
                        isVerified = profile.isVerified,
                        isOnline = profile.isOnline,
                        lastActiveAtMs = profile.lastActiveAt
                    )
                )
            } else {
                conv
            }
        }
    }

    suspend fun mergeCloudConversations(
        myUid: String,
        cloudSnap: CloudConversationsSnapshot,
        prefsMap: Map<String, CloudConversationPrefDoc>,
        followingIds: Set<String>
    ) {
        val cloudConvs = cloudSnap.conversations
        val nowMs = System.currentTimeMillis()
        val hiddenCloudIds = mutableSetOf<String>()
        val localPinnedIds = ChatDraftLocalStore.getPinnedConversationIds(context)
        val localArchivedIds = ChatDraftLocalStore.getArchivedConversationIds(context)
        val localDeletedIds = ChatDraftLocalStore.getDeletedConversationIds(context)

        val mappedCloud = cloudConvs.mapNotNull { doc ->
            val convId = doc.conversationId.ifBlank { doc.id }
            val partnerUid = doc.participantIds.firstOrNull { it != myUid } ?: return@mapNotNull null

            val pref = prefsMap[convId]
            val lastMsgMs = doc.lastMessageAt?.toDate()?.time
                ?: doc.updatedAt?.toDate()?.time
                ?: System.currentTimeMillis()
            val clearedBeforeMs = maxOf(
                pref?.clearedBeforeMs ?: 0L,
                ChatDraftLocalStore.getClearedBeforeMs(context, convId)
            )
            val isHidden = (pref?.hiddenFromList == true) || (convId in localDeletedIds)
            if (isHidden) {
                if (clearedBeforeMs > 0L && lastMsgMs > clearedBeforeMs + 1000L && doc.lastMessage.isNotBlank()) {
                    ChatDraftLocalStore.restoreDeletedConversation(context, convId)
                    coroutineScope.launch {
                        realMessagingRepo.upsertConversationPref(
                            conversationId = convId,
                            pinned = pref?.pinned ?: false,
                            pinnedAtMs = pref?.pinnedAtMs ?: 0L,
                            archived = pref?.archived ?: false,
                            archivedAtMs = pref?.archivedAtMs ?: 0L,
                            muted = pref?.muted ?: false,
                            clearedBeforeMs = clearedBeforeMs,
                            hiddenFromList = false
                        )
                    }
                } else {
                    hiddenCloudIds.add(convId)
                    return@mapNotNull null
                }
            }

            ensurePartnerProfileObserver(partnerUid)

            val cachedProfile = publicProfileCache[partnerUid]
                ?: realMessagingRepo.fetchPublicProfile(partnerUid)?.also {
                    publicProfileCache[partnerUid] = it
                }

            val existingLocal = conversationsFlow.value.find {
                it.id == convId || it.participant.id == partnerUid
            }

            val partnerAvatar = cachedProfile?.avatarUrl?.ifBlank { null }
                ?: doc.participantAvatars[partnerUid]?.ifBlank { null }
                ?: existingLocal?.participant?.avatarUrl.orEmpty()
            val partnerCover = cachedProfile?.coverUrl?.ifBlank { null }
                ?: doc.participantCovers[partnerUid]?.ifBlank { null }
                ?: existingLocal?.participant?.coverUrl.orEmpty()
            val partnerName = cachedProfile?.displayName?.ifBlank { null }
                ?: doc.participantNames[partnerUid]?.ifBlank { null }
                ?: existingLocal?.participant?.name?.ifBlank { null }
                ?: "Kontak Plaspam"
            val partnerUsername = cachedProfile?.username?.ifBlank { null }
                ?: doc.participantUsernames[partnerUid]?.ifBlank { null }
                ?: existingLocal?.participant?.username?.ifBlank { null }
                ?: "itilizate"
            val partnerOnline = cachedProfile?.isOnline ?: existingLocal?.isOnline ?: false
            val partnerLastActiveMs = cachedProfile?.lastActiveAt ?: existingLocal?.lastActiveAtMs ?: 0L

            val partnerUser = User(
                id = partnerUid,
                username = partnerUsername.removePrefix("@"),
                name = partnerName,
                avatarUrl = partnerAvatar,
                bio = cachedProfile?.bio ?: existingLocal?.participant?.bio.orEmpty(),
                followersCount = cachedProfile?.followersCount?.toInt() ?: existingLocal?.participant?.followersCount ?: 0,
                followingCount = cachedProfile?.followingCount?.toInt() ?: existingLocal?.participant?.followingCount ?: 0,
                isFollowing = followingIds.contains(partnerUid),
                isVerified = cachedProfile?.isVerified ?: existingLocal?.participant?.isVerified ?: false,
                coverUrl = partnerCover,
                isOnline = partnerOnline,
                lastActiveAtMs = partnerLastActiveMs
            )

            val isLastOutgoing = doc.lastSenderId == myUid
            val partnerReadMs = doc.readTimestamps[partnerUid] ?: 0L
            val partnerDeliveredMs = doc.deliveredTimestamps[partnerUid] ?: 0L
            val myReadMs = maxOf(
                doc.readTimestamps[myUid] ?: 0L,
                PlaspamChatStateStore.getReadTimestamp(convId),
                clearedBeforeMs
            )

            if (partnerDeliveredMs > 0L) {
                dao.markOutgoingMessagesDeliveredUpTo(convId, partnerDeliveredMs)
            }
            if (partnerReadMs > 0L) {
                dao.markOutgoingMessagesReadUpTo(convId, partnerReadMs)
            }

            val genuineStatus = when {
                !isLastOutgoing -> MessageStatus.READ
                partnerReadMs >= lastMsgMs && partnerReadMs > 0L -> MessageStatus.READ
                partnerDeliveredMs >= lastMsgMs && partnerDeliveredMs > 0L -> MessageStatus.DELIVERED
                else -> MessageStatus.SENT
            }

            val partnerTypingTs = doc.typingTimestamps[partnerUid] ?: 0L
            val isPartnerTyping = partnerTypingTs > 0L && (nowMs - partnerTypingTs) in 0L..7_000L

            if (!isLastOutgoing && doc.lastSenderId.isNotBlank()) {
                coroutineScope.launch {
                    realMessagingRepo.markConversationDelivered(convId, myUid)
                    if (getActiveOpenConversationId() == convId) {
                        realMessagingRepo.markConversationRead(convId, myUid)
                    }
                }
                ensureCloudMessageListener(convId)
            }

            val unreadCount = if (getActiveOpenConversationId() == convId) {
                0
            } else {
                val roomUnread = dao.getIncomingMessagesAfter(convId, myReadMs).size
                if (roomUnread > 0) {
                    roomUnread
                } else if (!isLastOutgoing && myReadMs < lastMsgMs && doc.lastMessage.isNotBlank()) {
                    1
                } else {
                    0
                }
            }

            val isPinnedEffective = pref?.pinned ?: (convId in localPinnedIds)
            val pinnedAtEffective = pref?.pinnedAtMs?.takeIf { it > 0L }
                ?: ChatDraftLocalStore.getConversationPinnedAtMs(context, convId)
            val isArchivedEffective = pref?.archived ?: (convId in localArchivedIds)
            val isMutedEffective = pref?.muted
                ?: ChatDraftLocalStore.getConversationMuteConfig(context, convId, existingLocal?.isMuted ?: false).isCurrentlyActive()

            val effectivePreview = if (clearedBeforeMs > 0L && lastMsgMs <= clearedBeforeMs) {
                ""
            } else {
                ChatMessagePreviewFormatter.formatConversationLastMessagePreview(
                    rawText = doc.lastMessage,
                    mediaType = doc.lastMessageType
                )
            }

            Conversation(
                id = convId,
                participant = partnerUser,
                lastMessage = effectivePreview,
                lastTimestamp = lastMsgMs,
                unreadCount = unreadCount,
                isOnline = partnerOnline,
                isPinned = isPinnedEffective,
                isMuted = isMutedEffective,
                isArchived = isArchivedEffective,
                pinnedAtMs = if (isPinnedEffective) pinnedAtEffective else 0L,
                isGroup = false,
                isVerified = partnerUser.isVerified,
                messageType = PlaspamRealMessagingRepository.previewTypeFromWire(doc.lastMessageType),
                lastMessageStatus = genuineStatus,
                isLastMessageOutgoing = isLastOutgoing,
                formattedTime = existingLocal?.formattedTime,
                isTyping = isPartnerTyping,
                lastActiveAtMs = partnerLastActiveMs
            )
        }

        val cloudIds = mappedCloud.map { it.id }.toSet() + hiddenCloudIds
        val cloudPartnerIds = mappedCloud.map { it.participant.id }.toSet()
        val localOnly = conversationsFlow.value.filterNot { local ->
            local.id in cloudIds ||
                local.participant.id in cloudPartnerIds ||
                local.id in localDeletedIds ||
                prefsMap[local.id]?.hiddenFromList == true ||
                (!cloudSnap.isFromCache && realMessagingRepo.isDeterministicDmId(local.id) && local.id in knownCloudDmIds)
        }.map { local ->
            val pref = prefsMap[local.id]
            val pinned = pref?.pinned ?: (local.id in localPinnedIds)
            val pinnedAt = pref?.pinnedAtMs?.takeIf { it > 0L }
                ?: ChatDraftLocalStore.getConversationPinnedAtMs(context, local.id)
            val archived = pref?.archived ?: (local.id in localArchivedIds)
            val muted = pref?.muted
                ?: ChatDraftLocalStore.getConversationMuteConfig(context, local.id, local.isMuted).isCurrentlyActive()
            local.copy(
                isPinned = pinned,
                pinnedAtMs = if (pinned) pinnedAt else 0L,
                isArchived = archived,
                isMuted = muted,
                participant = local.participant.copy(
                    isFollowing = followingIds.contains(local.participant.id)
                )
            )
        }
        val merged = (mappedCloud + localOnly).sortedWith(
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { if (it.isPinned) it.pinnedAtMs else 0L }
                .thenByDescending { it.lastTimestamp }
        )
        conversationsFlow.value = PlaspamChatStateStore.applyReadState(merged)
    }

    fun ensureCloudMessageListener(conversationId: String) {
        val myUid = realMessagingRepo.authenticatedUid() ?: return
        if (!realMessagingRepo.isDeterministicDmId(conversationId)) return
        if (activeMessageListenerJobs[conversationId]?.isActive == true) return

        activeMessageListenerJobs[conversationId] = coroutineScope.launch {
            realMessagingRepo.observeMessagesWithMeta(conversationId).collectLatest { msgSnap ->
                val cloudMessages = msgSnap.messages
                if (!msgSnap.isFromCache && cloudMessages.isEmpty()) {
                    runCatching { dao.deleteMessagesForConversation(conversationId) }
                    return@collectLatest
                }

                val convDoc = cloudConversationsById[conversationId]
                val partnerUid = convDoc?.participantIds?.firstOrNull { it != myUid }
                    ?: realMessagingRepo.extractPartnerUidFromDmId(conversationId, myUid)
                val partnerReadMs = if (partnerUid != null) convDoc?.readTimestamps?.get(partnerUid) ?: 0L else 0L
                val partnerDeliveredMs = if (partnerUid != null) convDoc?.deliveredTimestamps?.get(partnerUid) ?: 0L else 0L
                val clearedBeforeMs = maxOf(
                    latestCloudPrefs.value[conversationId]?.clearedBeforeMs ?: 0L,
                    ChatDraftLocalStore.getClearedBeforeMs(context, conversationId)
                )
                if (clearedBeforeMs > 0L) {
                    runCatching { dao.deleteMessagesBefore(conversationId, clearedBeforeMs) }
                }

                val isConversationBlocked = ChatDraftLocalStore.getContactCustomInfo(context, conversationId).isBlocked
                var newIncomingCount = 0

                cloudMessages.forEach { msg ->
                    val msgId = msg.messageId.ifBlank { msg.id }
                    if (msgId.isBlank()) return@forEach
                    val tsMs = msg.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                    if (clearedBeforeMs > 0L && tsMs <= clearedBeforeMs) {
                        return@forEach
                    }
                    val isOutgoing = msg.senderId == myUid
                    val realStatus = when {
                        !isOutgoing -> MessageStatus.READ
                        partnerReadMs >= tsMs && partnerReadMs > 0L -> MessageStatus.READ
                        partnerDeliveredMs >= tsMs && partnerDeliveredMs > 0L -> MessageStatus.DELIVERED
                        else -> MessageStatus.SENT
                    }

                    val existingMsg = dao.getMessageById(msgId)
                    val isFreshIncoming = !isOutgoing &&
                        existingMsg == null &&
                        tsMs >= sessionStartMs - 2_000L &&
                        notifiedIncomingMessageIds.add(msgId)

                    dao.insertMessage(
                        MessageEntity(
                            id = msgId,
                            conversationId = conversationId,
                            senderId = msg.senderId,
                            text = msg.text,
                            mediaUrl = msg.mediaUrl.ifBlank { null },
                            mediaType = PlaspamRealMessagingRepository.roomMediaTypeFromWire(msg.mediaType),
                            timestamp = tsMs,
                            status = realStatus.name,
                            isOutgoing = isOutgoing
                        )
                    )

                    if (isFreshIncoming && !isConversationBlocked) {
                        if (getActiveOpenConversationId() == conversationId) {
                            onMarkConversationAsRead(conversationId)
                        } else {
                            newIncomingCount++
                            val senderProfile = partnerUid?.let { publicProfileCache[it] }
                            val senderName = senderProfile?.displayName?.ifBlank { null }
                                ?: convDoc?.participantNames?.get(msg.senderId)?.ifBlank { null }
                                ?: "Kontak Plaspam"
                            val senderAvatar = senderProfile?.avatarUrl?.ifBlank { null }
                                ?: convDoc?.participantAvatars?.get(msg.senderId).orEmpty()
                            val previewText = ChatMessagePreviewFormatter.formatConversationLastMessagePreview(
                                rawText = msg.text,
                                mediaType = msg.mediaType
                            )

                            ChatDraftLocalStore.dispatchIncomingChatNotificationIfAllowed(
                                context = context,
                                conversationId = conversationId,
                                senderName = senderName,
                                messagePreview = previewText
                            )

                            dao.insertNotification(
                                NotificationEntity(
                                    id = "notif_msg_$msgId",
                                    recipientId = myUid,
                                    senderId = msg.senderId,
                                    senderName = senderName,
                                    senderAvatarUrl = senderAvatar,
                                    title = "Nouvo mesaj soti nan $senderName",
                                    message = previewText,
                                    type = NotificationType.MESSAGE.name,
                                    targetId = conversationId,
                                    thumbnailUrl = senderAvatar.ifBlank { null },
                                    timestamp = tsMs,
                                    isRead = false
                                )
                            )
                        }
                    }
                }

                if (partnerDeliveredMs > 0L) {
                    dao.markOutgoingMessagesDeliveredUpTo(conversationId, partnerDeliveredMs)
                }
                if (partnerReadMs > 0L) {
                    dao.markOutgoingMessagesReadUpTo(conversationId, partnerReadMs)
                }

                if (newIncomingCount > 0 && getActiveOpenConversationId() != conversationId) {
                    val myReadMs = maxOf(
                        convDoc?.readTimestamps?.get(myUid) ?: 0L,
                        PlaspamChatStateStore.getReadTimestamp(conversationId)
                    )
                    val totalUnread = dao.getIncomingMessagesAfter(conversationId, myReadMs).size
                    if (totalUnread > 0) {
                        conversationsFlow.value = conversationsFlow.value.map { conv ->
                            if (conv.id == conversationId) conv.copy(unreadCount = totalUnread) else conv
                        }
                    }
                }

                val latestIncoming = cloudMessages.lastOrNull { it.senderId != myUid }
                val autoReplyConfig = settingsManager.personalAutoReply.value
                if (latestIncoming != null && autoReplyConfig.enabled && autoReplyConfig.message.isNotBlank() && convDoc != null) {
                    realMessagingRepo.maybeDispatchPersonalAutoReply(
                        conversation = convDoc,
                        latestIncomingMessage = latestIncoming,
                        currentUser = currentUser.value,
                        config = autoReplyConfig
                    )
                }
            }
        }
    }
}
