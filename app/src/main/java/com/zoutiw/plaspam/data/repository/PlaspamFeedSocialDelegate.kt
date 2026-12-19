package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.FollowEdgeEntity
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.PurchasedKnowledgeEntity
import com.zoutiw.plaspam.data.local.SavedPostEntity
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class PlaspamUserAffinities(
    val tagWeights: Map<String, Float> = mapOf(
        "ai" to 4.5f,
        "saas" to 4.0f,
        "konesans" to 4.0f,
        "compose" to 3.5f,
        "android" to 3.5f,
        "design" to 3.0f,
        "biznis" to 3.0f
    ),
    val typeWeights: Map<String, Float> = mapOf(
        PostType.KNOWLEDGE.name to 4.0f,
        PostType.VIDEO.name to 3.5f,
        PostType.AUDIO.name to 2.5f,
        PostType.TEXT.name to 1.5f
    ),
    val authorWeights: Map<String, Float> = emptyMap()
)

@OptIn(ExperimentalCoroutinesApi::class)
internal class PlaspamFeedSocialDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val socialRepo: PlaspamRealSocialAndStatusRepository,
    private val onHostFollowingUpdated: (authorId: String, newFollowing: Boolean) -> Unit,
    private val onFollowingCountUpdated: (Int) -> Unit = {}
) {
    val knowledgeDetailsMap = mutableMapOf<String, KnowledgeContent>()
    private val _userAffinities = MutableStateFlow(PlaspamUserAffinities())

    private val postMutationDelegate = PlaspamPostMutationAndCommentsDelegate(
        context = context,
        dao = dao,
        currentUser = currentUser,
        uniqueId = uniqueId,
        socialRepo = socialRepo,
        knowledgeDetailsMap = knowledgeDetailsMap,
        onAdjustAffinities = ::adjustAffinities
    )

    val commentsFlow: StateFlow<Map<String, List<Comment>>> = postMutationDelegate.commentsFlow

    val followingIdsFlow: Flow<Set<String>> = currentUser.flatMapLatest { user ->
        dao.getFollowingEdges(user.id)
            .catch { emit(emptyList()) }
            .map { edges -> edges.map { it.targetUid }.toSet() }
    }

    private var followSyncJob: Job? = null
    private var syncedFollowUid: String? = null

    init {
        coroutineScope.launch {
            currentUser.collectLatest { user ->
                val authUid = socialRepo.authenticatedUid()
                if (!authUid.isNullOrBlank() && user.id == authUid && user.id != "usr_guest") {
                    if (syncedFollowUid != authUid) {
                        syncedFollowUid = authUid
                        followSyncJob?.cancel()
                        followSyncJob = coroutineScope.launch {
                            socialRepo.observeMyFollowingEdges(authUid)
                                .catch { emit(emptyList()) }
                                .collectLatest { cloudEdges ->
                                    runCatching {
                                        val cloudTargetIds = cloudEdges.map { it.targetUid }.toSet()
                                        val existingTargetIds = dao.getFollowingTargetIdsOnce(authUid).toSet()
                                        cloudEdges.forEach { edge ->
                                            dao.insertFollowEdge(edge)
                                            dao.updateAuthorFollowing(edge.targetUid, true)
                                            onHostFollowingUpdated(edge.targetUid, true)
                                        }
                                        (existingTargetIds - cloudTargetIds).forEach { removedTargetId ->
                                            dao.deleteFollowEdge(authUid, removedTargetId)
                                            dao.updateAuthorFollowing(removedTargetId, false)
                                            onHostFollowingUpdated(removedTargetId, false)
                                        }
                                        onFollowingCountUpdated(cloudTargetIds.size)
                                    }
                                }
                        }
                    }
                } else if (user.id == "usr_guest") {
                    followSyncJob?.cancel()
                    followSyncJob = null
                    syncedFollowUid = null
                }
            }
        }
    }

    private val userAndFollowingFlow: Flow<Pair<User, Set<String>>> = currentUser.flatMapLatest { user ->
        dao.getFollowingEdges(user.id)
            .catch { emit(emptyList()) }
            .map { edges ->
                user to edges.map { it.targetUid }.toSet()
            }
    }

    val postsFlow: Flow<List<Post>> = combine(
        dao.getAllPosts().catch { emit(emptyList()) },
        dao.getAllSavedPosts().catch { emit(emptyList()) },
        dao.getAllPurchases().catch { emit(emptyList()) },
        _userAffinities,
        userAndFollowingFlow
    ) { postEntities, savedEntities, purchaseEntities, _, userAndFollowing ->
        val (user, followingIds) = userAndFollowing
        val savedIds = savedEntities.map { it.postId }.toSet()
        val purchasedMap = purchaseEntities.associate { it.knowledgeId to it.watermarkId }

        val rawPosts = postEntities.map { entity ->
            val isSaved = savedIds.contains(entity.id) || entity.isSaved
            val isPurchased = entity.isPurchased || purchasedMap.containsKey(entity.id)
            val knowledge = knowledgeDetailsMap[entity.id]
            val knowledgeWithWatermark = if (isPurchased && knowledge != null) {
                knowledge.copy(buyerWatermarkId = purchasedMap[entity.id] ?: "PLASPAM-LIC-${user.id.takeLast(4)}")
            } else {
                knowledge
            }

            val postType = try { PostType.valueOf(entity.type) } catch (_: Exception) { PostType.TEXT }
            val tagsList = entity.tags.split(",")
                .map { it.trim().removePrefix("#") }
                .filter { it.isNotEmpty() }
                .distinct()

            val resolvedFollowing = if (entity.authorId == user.id) {
                false
            } else {
                followingIds.contains(entity.authorId) || entity.authorIsFollowing
            }

            Post(
                id = entity.id,
                author = User(
                    id = entity.authorId,
                    username = entity.authorUsername,
                    name = entity.authorName,
                    avatarUrl = entity.authorAvatarUrl,
                    bio = "",
                    isFollowing = resolvedFollowing
                ),
                type = postType,
                title = entity.title,
                content = entity.content,
                mediaUrl = entity.mediaUrl,
                thumbnailUrl = entity.thumbnailUrl,
                durationMs = entity.durationMs,
                viewsCount = entity.viewsCount,
                likesCount = entity.likesCount,
                commentsCount = entity.commentsCount,
                isLiked = entity.isLiked,
                isSaved = isSaved,
                timestamp = entity.timestamp,
                priceUsd = entity.priceUsd,
                isPurchased = isPurchased,
                knowledgeDetails = knowledgeWithWatermark,
                tags = tagsList
            )
        }
        rawPosts.sortedByDescending { it.timestamp }
    }

    private fun adjustAffinities(
        tags: List<String>,
        type: String,
        authorId: String,
        tagBoost: Float,
        typeBoost: Float,
        authorBoost: Float
    ) {
        val current = _userAffinities.value
        val newTagWeights = current.tagWeights.toMutableMap()
        tags.forEach { tag ->
            val key = tag.lowercase().trim()
            if (key.isNotEmpty()) {
                val existing = newTagWeights[key] ?: 0f
                newTagWeights[key] = (existing + tagBoost).coerceAtLeast(0f)
            }
        }
        val newTypeWeights = current.typeWeights.toMutableMap()
        newTypeWeights[type] = ((newTypeWeights[type] ?: 0f) + typeBoost).coerceAtLeast(0f)

        val newAuthorWeights = current.authorWeights.toMutableMap()
        newAuthorWeights[authorId] = ((newAuthorWeights[authorId] ?: 0f) + authorBoost).coerceAtLeast(0f)

        _userAffinities.value = PlaspamUserAffinities(
            tagWeights = newTagWeights,
            typeWeights = newTypeWeights,
            authorWeights = newAuthorWeights
        )
    }

    suspend fun recordInteraction(postId: String, boost: Float = 2.5f) {
        val post = dao.getPostById(postId) ?: return
        adjustAffinities(
            tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            type = post.type,
            authorId = post.authorId,
            tagBoost = boost,
            typeBoost = boost * 0.8f,
            authorBoost = boost * 0.6f
        )
    }

    suspend fun toggleLike(postId: String, currentLiked: Boolean, currentCount: Int) {
        val newLiked = !currentLiked
        val newCount = if (newLiked) currentCount + 1 else (currentCount - 1).coerceAtLeast(0)
        dao.updateLikeStatus(postId, newLiked, newCount)

        val post = dao.getPostById(postId)
        if (post != null) {
            val multiplier = if (newLiked) 1.0f else -1.0f
            adjustAffinities(
                tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                type = post.type,
                authorId = post.authorId,
                tagBoost = 4.0f * multiplier,
                typeBoost = 3.0f * multiplier,
                authorBoost = 2.5f * multiplier
            )
            val actor = currentUser.value
            if (newLiked && post.authorId.isNotBlank() && post.authorId != actor.id) {
                val actorLabel = actor.name.ifBlank { "@${actor.username}" }
                socialRepo.sendNotification(
                    recipientUid = post.authorId,
                    sender = actor,
                    title = "Nouvo Like",
                    message = "$actorLabel renmen piblikasyon w lan.",
                    type = NotificationType.LIKE.name,
                    targetId = postId,
                    thumbnailUrl = post.thumbnailUrl.ifBlank { null }
                )
            }
        }
    }

    suspend fun toggleSave(postId: String, currentSaved: Boolean) {
        val newSaved = !currentSaved
        dao.updateSavedStatus(postId, newSaved)
        if (newSaved) {
            dao.savePostBookmark(SavedPostEntity(postId))
        } else {
            dao.removePostBookmark(postId)
        }

        val post = dao.getPostById(postId)
        if (post != null) {
            val multiplier = if (newSaved) 1.0f else -1.0f
            adjustAffinities(
                tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                type = post.type,
                authorId = post.authorId,
                tagBoost = 5.0f * multiplier,
                typeBoost = 4.0f * multiplier,
                authorBoost = 3.0f * multiplier
            )
        }
    }

    suspend fun toggleFollowAuthor(authorId: String, currentFollowing: Boolean) {
        val me = currentUser.value
        if (authorId.isBlank() || authorId == me.id) return
        val newFollowing = !currentFollowing

        if (newFollowing) {
            dao.insertFollowEdge(
                FollowEdgeEntity(
                    edgeId = "${me.id}--$authorId",
                    followerUid = me.id,
                    targetUid = authorId
                )
            )
        } else {
            dao.deleteFollowEdge(me.id, authorId)
        }
        dao.updateAuthorFollowing(authorId, newFollowing)
        onHostFollowingUpdated(authorId, newFollowing)
        onFollowingCountUpdated(dao.getFollowingTargetIdsOnce(me.id).size)

        val multiplier = if (newFollowing) 1.0f else -1.0f
        val current = _userAffinities.value
        val newAuthorWeights = current.authorWeights.toMutableMap()
        newAuthorWeights[authorId] = ((newAuthorWeights[authorId] ?: 0f) + 5.0f * multiplier).coerceAtLeast(0f)
        _userAffinities.value = current.copy(authorWeights = newAuthorWeights)

        socialRepo.toggleFollow(
            currentUser = me,
            targetUid = authorId,
            shouldFollow = newFollowing
        )
    }

    suspend fun purchaseKnowledge(post: Post): Boolean {
        val me = currentUser.value
        val watermark = "PLASPAM-LIC-${me.id.takeLast(4)}-${System.currentTimeMillis() % 10000}"
        dao.recordPurchase(PurchasedKnowledgeEntity(post.id, watermark))
        dao.markPostPurchased(post.id)

        adjustAffinities(
            tags = post.tags,
            type = post.type.name,
            authorId = post.author.id,
            tagBoost = 8.0f,
            typeBoost = 6.0f,
            authorBoost = 5.0f
        )

        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_pur"),
                recipientId = me.id,
                senderId = post.author.id,
                senderName = post.author.name,
                senderAvatarUrl = post.author.avatarUrl,
                title = "Kontni Konesans Debloke!",
                message = "Ou debloke avèk siksè '${post.title}'. Watermark ou se: $watermark.",
                type = NotificationType.PURCHASE.name,
                targetId = post.id,
                thumbnailUrl = post.thumbnailUrl.ifBlank { null },
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
        if (post.author.id.isNotBlank() && post.author.id != me.id) {
            val buyerLabel = me.name.ifBlank { "@${me.username}" }
            socialRepo.sendNotification(
                recipientUid = post.author.id,
                sender = me,
                title = "Nouvo Vant Konesans",
                message = "$buyerLabel achte konesans '${post.title}' ou a!",
                type = NotificationType.PURCHASE.name,
                targetId = post.id,
                thumbnailUrl = post.thumbnailUrl.ifBlank { null }
            )
        }
        return true
    }

    suspend fun addComment(postId: String, text: String, parentCommentId: String? = null) =
        postMutationDelegate.addComment(postId, text, parentCommentId)

    fun likeComment(postId: String, commentId: String) =
        postMutationDelegate.likeComment(postId, commentId)

    fun reactToComment(postId: String, commentId: String, reaction: String) =
        postMutationDelegate.reactToComment(postId, commentId, reaction)

    suspend fun createKnowledgePost(
        title: String,
        content: String,
        priceUsd: Double,
        resourceType: String,
        tags: List<String>,
        mediaUrl: String = ""
    ) = postMutationDelegate.createKnowledgePost(title, content, priceUsd, resourceType, tags, mediaUrl)

    suspend fun createGeneralPost(
        title: String,
        content: String,
        mediaUrl: String,
        type: PostType,
        tags: List<String>,
        priceUsd: Double = 0.0,
        customThumbnailUrl: String = ""
    ): String = postMutationDelegate.createGeneralPost(title, content, mediaUrl, type, tags, priceUsd, customThumbnailUrl)

    suspend fun updatePost(postId: String, title: String, content: String) =
        postMutationDelegate.updatePost(postId, title, content)

    suspend fun updatePostAdvanced(
        postId: String,
        title: String,
        content: String,
        thumbnailUrl: String,
        priceUsd: Double,
        tags: List<String>
    ) = postMutationDelegate.updatePostAdvanced(postId, title, content, thumbnailUrl, priceUsd, tags)

    suspend fun deletePost(postId: String) = postMutationDelegate.deletePost(postId)
}
