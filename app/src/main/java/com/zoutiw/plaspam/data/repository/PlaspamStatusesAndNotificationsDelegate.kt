package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.StatusCommentEntity
import com.zoutiw.plaspam.data.local.StatusReactionEntity
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.NotificationItem
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import java.util.Collections
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
internal class PlaspamStatusesAndNotificationsDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val socialRepo: PlaspamRealSocialAndStatusRepository
) {
    private val viewedStatusIdsThisSession = Collections.synchronizedSet(mutableSetOf<String>())
    private val locallyReadNotificationIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val locallyDeletedStatusIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val pendingCloudCreateStatusIds = Collections.synchronizedSet(mutableSetOf<String>())
    private var cloudSyncJob: Job? = null
    private var syncedUid: String? = null
    private var statusDetailsSyncJob: Job? = null
    private var syncedDetailStatusId: String? = null

    private val publishingHelper = PlaspamStatusPublishingHelper(
        context = context,
        dao = dao,
        currentUser = currentUser,
        uniqueId = uniqueId,
        socialRepo = socialRepo,
        locallyReadNotificationIds = locallyReadNotificationIds,
        locallyDeletedStatusIds = locallyDeletedStatusIds,
        pendingCloudCreateStatusIds = pendingCloudCreateStatusIds,
        cancelDetailsIfViewing = { statusId ->
            if (syncedDetailStatusId == statusId) {
                statusDetailsSyncJob?.cancel()
                syncedDetailStatusId = null
            }
        }
    )

    init {
        coroutineScope.launch {
            currentUser.collectLatest { user ->
                val authUid = socialRepo.authenticatedUid()
                if (!authUid.isNullOrBlank() && user.id == authUid && user.id != "usr_guest") {
                    if (syncedUid != authUid) {
                        syncedUid = authUid
                        cloudSyncJob?.cancel()
                        cloudSyncJob = coroutineScope.launch {
                            launch {
                                socialRepo.observeSharedStatusesWithSyncState(authUid).collectLatest { batch ->
                                    val cloudStatuses = batch.statuses.filter { !locallyDeletedStatusIds.contains(it.id) }
                                    val cloudIds = cloudStatuses.map { it.id }.toSet()
                                    pendingCloudCreateStatusIds.removeAll(cloudIds)

                                    val reconciled = cloudStatuses.map { cloud ->
                                        val existing = dao.getStatusById(cloud.id)
                                        if (existing != null) {
                                            cloud.copy(
                                                mediaUrl = existing.mediaUrl?.takeIf { it.startsWith("file://") } ?: cloud.mediaUrl,
                                                audioTrackUri = existing.audioTrackUri?.takeIf { it.startsWith("file://") } ?: cloud.audioTrackUri,
                                                viewsCount = maxOf(existing.viewsCount, cloud.viewsCount)
                                            )
                                        } else cloud
                                    }
                                    if (reconciled.isNotEmpty()) dao.insertStatuses(reconciled)
                                    if (batch.isAuthoritative) {
                                        val localStatuses = dao.getAllStatusesOnce()
                                        localStatuses.forEach { local ->
                                            if (!cloudIds.contains(local.id) &&
                                                !pendingCloudCreateStatusIds.contains(local.id)
                                            ) {
                                                dao.deleteStatusCascade(local.id)
                                            }
                                        }
                                    }
                                }
                            }
                            launch {
                                socialRepo.observeMyNotifications(authUid).collectLatest { cloudNotifs ->
                                    val needsCloudSync = mutableListOf<String>()
                                    val reconciled = cloudNotifs.map { notif ->
                                        val existing = dao.getNotificationById(notif.id)
                                        val isLocallyRead = (existing?.isRead == true) || locallyReadNotificationIds.contains(notif.id)
                                        if (notif.isRead) {
                                            locallyReadNotificationIds.remove(notif.id)
                                        } else if (isLocallyRead) {
                                            needsCloudSync.add(notif.id)
                                        }
                                        notif.copy(isRead = notif.isRead || isLocallyRead)
                                    }
                                    if (reconciled.isNotEmpty()) dao.insertNotifications(reconciled)
                                    if (needsCloudSync.isNotEmpty()) {
                                        coroutineScope.launch {
                                            socialRepo.markAllNotificationsRead(authUid, needsCloudSync)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (user.id == "usr_guest") {
                    cloudSyncJob?.cancel()
                    cloudSyncJob = null
                    statusDetailsSyncJob?.cancel()
                    statusDetailsSyncJob = null
                    syncedUid = null
                    syncedDetailStatusId = null
                    locallyReadNotificationIds.clear()
                    locallyDeletedStatusIds.clear()
                    pendingCloudCreateStatusIds.clear()
                }
            }
        }
    }

    private val userAndFollowingFlow = currentUser.flatMapLatest { user ->
        dao.getFollowingEdges(user.id)
            .catch { emit(emptyList()) }
            .map { edges -> user to edges.map { it.targetUid }.toSet() }
    }

    val statusesFlow: StateFlow<List<StatusItem>> = combine(
        dao.getAllStatuses().catch { emit(emptyList()) },
        dao.getAllStatusReactions().catch { emit(emptyList()) },
        userAndFollowingFlow
    ) { entities, allReactions, (me, followingIds) ->
        val reactionsByStatus = allReactions.groupBy { it.statusId }
        entities.map { entity ->
            val statusReactions = reactionsByStatus[entity.id].orEmpty()
            val myReaction = statusReactions.find { it.reactorUid == me.id }
            val resolvedFollowing = if (entity.authorId == me.id) false else followingIds.contains(entity.authorId)
            StatusItem(
                id = entity.id,
                author = User(
                    id = entity.authorId,
                    username = entity.authorUsername,
                    name = entity.authorName,
                    avatarUrl = entity.authorAvatarUrl,
                    bio = "",
                    isFollowing = resolvedFollowing,
                    isVerified = entity.authorIsVerified
                ),
                title = entity.title,
                content = entity.content,
                timestamp = entity.timestamp,
                viewsCount = entity.viewsCount,
                likesCount = entity.likesCount,
                commentsCount = entity.commentsCount,
                isLikedByMe = myReaction?.isLiked ?: false,
                myReactionId = myReaction?.reactionId,
                reactionsCount = entity.reactionsCount,
                latestReactorName = entity.latestReactorName,
                latestReactorAvatarUrl = entity.latestReactorAvatarUrl,
                latestReactionId = entity.latestReactionId,
                mediaUrl = entity.mediaUrl,
                mediaType = entity.mediaType,
                backgroundGradientIndex = entity.backgroundGradientIndex,
                audioTrackTitle = entity.audioTrackTitle,
                audioTrackUri = entity.audioTrackUri,
                categoryBadge = entity.categoryBadge,
                privacyAudience = entity.privacyAudience,
                durationHours = entity.durationHours,
                fontStyleIndex = entity.fontStyleIndex,
                textAlignIndex = entity.textAlignIndex,
                giftId = entity.giftId,
                stickerId = entity.stickerId,
                voiceDurationSeconds = entity.voiceDurationSeconds
            )
        }
    }.stateIn(coroutineScope, SharingStarted.Eagerly, emptyList())

    val statusCommentsFlow: StateFlow<Map<String, List<Comment>>> = combine(
        dao.getAllStatusComments().catch { emit(emptyList()) },
        currentUser
    ) { entities, _ ->
        entities.groupBy { it.statusId }.mapValues { (statusId, statusComments) ->
            val domainComments = statusComments.map { entity ->
                Comment(
                    id = entity.id,
                    postId = statusId,
                    author = User(
                        id = entity.authorId,
                        username = entity.authorUsername.ifBlank { "itilizate" },
                        name = entity.authorName.ifBlank { "Itilizatè Plaspam" },
                        avatarUrl = entity.authorAvatarUrl,
                        bio = ""
                    ),
                    text = entity.text,
                    timestamp = entity.timestamp,
                    likesCount = 0,
                    parentCommentId = entity.parentCommentId
                )
            }
            val repliesByParent = domainComments
                .mapNotNull { comment ->
                    val parentId = comment.parentCommentId?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    parentId to comment
                }
                .groupBy({ it.first }, { it.second })

            fun attachReplies(comment: Comment): Comment {
                val children = repliesByParent[comment.id].orEmpty().map { attachReplies(it) }
                return if (children.isEmpty()) comment else comment.copy(replies = children)
            }

            domainComments
                .filter { it.parentCommentId.isNullOrBlank() }
                .sortedByDescending { it.timestamp }
                .map { attachReplies(it) }
        }
    }.catch { emit(emptyMap()) }.stateIn(coroutineScope, SharingStarted.Eagerly, emptyMap())

    val notificationsFlow: Flow<List<NotificationItem>> = currentUser.flatMapLatest { user ->
        dao.getNotificationsForUser(user.id).catch { emit(emptyList()) }
    }.map { entities ->
        entities.map { entity ->
            NotificationItem(
                id = entity.id,
                recipientId = entity.recipientId,
                senderId = entity.senderId,
                senderName = entity.senderName,
                senderAvatarUrl = entity.senderAvatarUrl,
                title = entity.title,
                message = entity.message,
                type = try { NotificationType.valueOf(entity.type) } catch (_: Exception) { NotificationType.MESSAGE },
                targetId = entity.targetId,
                thumbnailUrl = entity.thumbnailUrl,
                timestamp = entity.timestamp,
                isRead = entity.isRead
            )
        }
    }

    fun syncStatusDetails(ownerUid: String, statusId: String) {
        if (ownerUid.isBlank() || statusId.isBlank()) return
        if (syncedDetailStatusId == statusId && statusDetailsSyncJob?.isActive == true) return
        syncedDetailStatusId = statusId
        statusDetailsSyncJob?.cancel()
        statusDetailsSyncJob = coroutineScope.launch {
            launch {
                socialRepo.observeStatusReactions(ownerUid, statusId).collectLatest { reactions ->
                    if (reactions.isNotEmpty()) dao.insertStatusReactions(reactions)
                }
            }
            launch {
                socialRepo.observeStatusComments(ownerUid, statusId).collectLatest { comments ->
                    if (comments.isNotEmpty()) {
                        dao.insertStatusComments(comments)
                        dao.updateStatusCommentsCount(statusId, comments.size)
                    }
                }
            }
        }
    }

    suspend fun markStatusViewed(statusId: String) {
        if (statusId.isBlank() || !viewedStatusIdsThisSession.add(statusId)) return
        val status = dao.getStatusById(statusId) ?: return
        if (status.authorId == currentUser.value.id) return
        dao.incrementStatusViewsCount(statusId)
        socialRepo.incrementStatusViews(status.authorId, statusId, status.viewsCount + 1)
    }

    suspend fun toggleStatusLike(statusId: String) {
        val me = currentUser.value
        val status = dao.getStatusById(statusId) ?: return
        val existing = dao.getStatusReactionByUser(statusId, me.id)
        val newIsLiked = !(existing?.isLiked ?: false)
        val updated = StatusReactionEntity(
            reactionKey = "${statusId}--${me.id}",
            statusId = statusId,
            reactorUid = me.id,
            reactorName = me.name.ifBlank { me.username },
            reactorAvatarUrl = me.avatarUrl,
            reactionId = existing?.reactionId,
            isLiked = newIsLiked,
            updatedAt = System.currentTimeMillis()
        )
        val newLikesCount = (status.likesCount + if (newIsLiked) 1 else -1).coerceAtLeast(0)
        dao.applyStatusReactionUpdate(
            reaction = updated,
            statusId = statusId,
            likesCount = newLikesCount,
            reactionsCount = status.reactionsCount,
            latestReactorName = status.latestReactorName,
            latestReactorAvatarUrl = status.latestReactorAvatarUrl,
            latestReactionId = status.latestReactionId
        )
        socialRepo.syncStatusReactionAndAggregate(
            ownerUid = status.authorId,
            statusId = statusId,
            currentUser = me,
            myReaction = updated,
            totalLikes = newLikesCount,
            totalReactions = status.reactionsCount,
            latestReactorName = status.latestReactorName,
            latestReactorAvatarUrl = status.latestReactorAvatarUrl,
            latestReactionId = status.latestReactionId,
            latestReactorUid = null
        )
    }

    suspend fun reactToStatus(statusId: String, reactionId: String) {
        val me = currentUser.value
        val status = dao.getStatusById(statusId) ?: return
        val existing = dao.getStatusReactionByUser(statusId, me.id)
        val newReactionId = if (existing?.reactionId == reactionId) null else reactionId
        val delta = when {
            existing?.reactionId.isNullOrBlank() && !newReactionId.isNullOrBlank() -> 1
            !existing?.reactionId.isNullOrBlank() && newReactionId.isNullOrBlank() -> -1
            else -> 0
        }
        val newReactionsCount = (status.reactionsCount + delta).coerceAtLeast(0)

        val updated = StatusReactionEntity(
            reactionKey = "${statusId}--${me.id}",
            statusId = statusId,
            reactorUid = me.id,
            reactorName = me.name.ifBlank { me.username },
            reactorAvatarUrl = me.avatarUrl,
            reactionId = newReactionId,
            isLiked = existing?.isLiked ?: false,
            updatedAt = System.currentTimeMillis()
        )
        val remainingLatest = if (newReactionId == null) {
            dao.getReactionsForStatusOnce(statusId)
                .filter { it.reactorUid != me.id && !it.reactionId.isNullOrBlank() }
                .maxByOrNull { it.updatedAt }
        } else null
        val latestName = if (newReactionId != null) updated.reactorName else remainingLatest?.reactorName
        val latestAvatar = if (newReactionId != null) updated.reactorAvatarUrl else remainingLatest?.reactorAvatarUrl
        val latestRid = newReactionId ?: remainingLatest?.reactionId
        val latestUid = if (newReactionId != null) me.id else remainingLatest?.reactorUid

        dao.applyStatusReactionUpdate(
            reaction = updated,
            statusId = statusId,
            likesCount = status.likesCount,
            reactionsCount = newReactionsCount,
            latestReactorName = latestName,
            latestReactorAvatarUrl = latestAvatar,
            latestReactionId = latestRid
        )
        socialRepo.syncStatusReactionAndAggregate(
            ownerUid = status.authorId,
            statusId = statusId,
            currentUser = me,
            myReaction = updated,
            totalLikes = status.likesCount,
            totalReactions = newReactionsCount,
            latestReactorName = latestName,
            latestReactorAvatarUrl = latestAvatar,
            latestReactionId = latestRid,
            latestReactorUid = latestUid
        )
    }

    suspend fun addStatusComment(statusId: String, text: String, parentCommentId: String? = null) {
        if (text.isBlank()) return
        val me = currentUser.value
        val status = dao.getStatusById(statusId) ?: return
        val commentEntity = StatusCommentEntity(
            id = uniqueId("sc"),
            statusId = statusId,
            authorId = me.id,
            authorName = me.name.ifBlank { me.username },
            authorUsername = me.username,
            authorAvatarUrl = me.avatarUrl,
            text = text.trim(),
            parentCommentId = parentCommentId,
            timestamp = System.currentTimeMillis()
        )
        dao.insertStatusComment(commentEntity)
        val newCommentsCount = maxOf(status.commentsCount + 1, dao.getCommentsForStatusOnce(statusId).size)
        dao.updateStatusCommentsCount(statusId, newCommentsCount)
        socialRepo.addStatusComment(
            ownerUid = status.authorId,
            statusId = statusId,
            comment = commentEntity,
            author = me,
            totalCommentsCount = newCommentsCount
        )
    }

    fun postUsefulIdeaAsync(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "",
        audioTrackUri: String? = null,
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) {
        coroutineScope.launch {
            postUsefulIdea(
                title, content, mediaUrl, mediaType, backgroundGradientIndex,
                audioTrackTitle, audioTrackUri, categoryBadge, privacyAudience,
                durationHours, fontStyleIndex, textAlignIndex, giftId, stickerId, voiceDurationSeconds
            )
        }
    }

    suspend fun postUsefulIdea(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "",
        audioTrackUri: String? = null,
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) = publishingHelper.postUsefulIdea(
        title, content, mediaUrl, mediaType, backgroundGradientIndex,
        audioTrackTitle, audioTrackUri, categoryBadge, privacyAudience,
        durationHours, fontStyleIndex, textAlignIndex, giftId, stickerId, voiceDurationSeconds
    )

    suspend fun updateStatus(
        statusId: String,
        title: String,
        content: String,
        mediaUrl: String?,
        backgroundGradientIndex: Int,
        categoryBadge: String,
        privacyAudience: String,
        fontStyleIndex: Int,
        textAlignIndex: Int
    ): Result<Unit> = publishingHelper.updateStatus(
        statusId, title, content, mediaUrl, backgroundGradientIndex,
        categoryBadge, privacyAudience, fontStyleIndex, textAlignIndex
    )

    suspend fun deleteStatus(statusId: String): Result<Unit> = publishingHelper.deleteStatus(statusId)

    suspend fun markNotificationRead(id: String) = publishingHelper.markNotificationRead(id)

    suspend fun markAllNotificationsRead() = publishingHelper.markAllNotificationsRead()

    suspend fun notifyPayoutProcessed(methodDetails: String) = publishingHelper.notifyPayoutProcessed(methodDetails)
}
