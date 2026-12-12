package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PostEntity
import com.zoutiw.plaspam.data.local.PurchasedKnowledgeEntity
import com.zoutiw.plaspam.data.local.SavedPostEntity
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.KnowledgeModule
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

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
    val authorWeights: Map<String, Float> = mapOf(
        "usr_marcus_205" to 3.5f,
        "usr_sarah_102" to 3.0f
    )
)

internal class PlaspamFeedSocialDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val onHostFollowingUpdated: (authorId: String, newFollowing: Boolean) -> Unit
) {
    private val _commentsFlow = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
    val commentsFlow: StateFlow<Map<String, List<Comment>>> = _commentsFlow.asStateFlow()

    val knowledgeDetailsMap = mutableMapOf<String, KnowledgeContent>()
    private val _userAffinities = MutableStateFlow(PlaspamUserAffinities())

    val postsFlow: Flow<List<Post>> = combine(
        dao.getAllPosts(),
        dao.getAllSavedPosts(),
        dao.getAllPurchases(),
        _userAffinities,
        currentUser
    ) { postEntities, savedEntities, purchaseEntities, _, user ->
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
                .map { tag ->
                    when {
                        tag.equals("Gwow", ignoreCase = true) -> "Plaspam"
                        tag.equals("GwowStudio", ignoreCase = true) -> "PlaspamStudio"
                        tag.equals("GwowLive", ignoreCase = true) -> "PlaspamLive"
                        tag.equals("KominoteGwow", ignoreCase = true) -> "KominotePlaspam"
                        else -> tag
                    }
                }
                .distinct()

            Post(
                id = entity.id,
                author = User(
                    id = entity.authorId,
                    username = entity.authorUsername,
                    name = entity.authorName,
                    avatarUrl = entity.authorAvatarUrl,
                    bio = "",
                    isFollowing = entity.authorIsFollowing
                ),
                type = postType,
                title = entity.title,
                content = entity.content,
                mediaUrl = entity.mediaUrl,
                thumbnailUrl = entity.thumbnailUrl,
                durationMs = when {
                    entity.id == "p_video_1" || entity.mediaUrl.contains("BigBuckBunny", ignoreCase = true) -> 15000L
                    entity.id == "p_video_2" || entity.mediaUrl.contains("ElephantsDream", ignoreCase = true) -> 18000L
                    entity.id == "p_video_3" || entity.mediaUrl.contains("ForBiggerBlazes", ignoreCase = true) -> 12000L
                    else -> entity.durationMs
                },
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

    fun seedComments(comments: Map<String, List<Comment>>) {
        _commentsFlow.value = comments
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
        }

        if (newLiked) {
            dao.insertNotification(
                NotificationEntity(
                    id = uniqueId("notif_like"),
                    title = "Nouvo Like",
                    message = "Ou renmen kontni sa a sou Gwow.",
                    type = NotificationType.LIKE.name,
                    targetId = postId,
                    timestamp = System.currentTimeMillis(),
                    isRead = false
                )
            )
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
        val newFollowing = !currentFollowing
        dao.updateAuthorFollowing(authorId, newFollowing)
        onHostFollowingUpdated(authorId, newFollowing)

        val multiplier = if (newFollowing) 1.0f else -1.0f
        val current = _userAffinities.value
        val newAuthorWeights = current.authorWeights.toMutableMap()
        newAuthorWeights[authorId] = ((newAuthorWeights[authorId] ?: 0f) + 5.0f * multiplier).coerceAtLeast(0f)
        _userAffinities.value = current.copy(authorWeights = newAuthorWeights)
    }

    suspend fun purchaseKnowledge(post: Post): Boolean {
        val watermark = "GWOW-LIC-${currentUser.value.id.takeLast(4)}-${System.currentTimeMillis() % 10000}"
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
                title = "Kontni Konesans Debloke!",
                message = "Ou debloke avèk siksè '${post.title}'. Watermark ou se: $watermark.",
                type = NotificationType.PURCHASE.name,
                targetId = post.id,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
        return true
    }

    suspend fun addComment(postId: String, text: String, parentCommentId: String? = null) {
        if (text.isBlank()) return
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        val newComment = Comment(
            id = uniqueId("c"),
            postId = postId,
            author = currentUser.value,
            text = text.trim(),
            timestamp = System.currentTimeMillis(),
            likesCount = 0,
            parentCommentId = parentCommentId
        )
        val nextList = if (parentCommentId != null) {
            addReplyRecursive(currentList, parentCommentId, newComment)
        } else {
            listOf(newComment) + currentList
        }
        _commentsFlow.value = _commentsFlow.value.toMutableMap().apply { put(postId, nextList) }

        val post = dao.getPostById(postId)
        if (post != null) {
            dao.incrementCommentsCount(postId)
            adjustAffinities(
                tags = post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                type = post.type,
                authorId = post.authorId,
                tagBoost = 3.0f,
                typeBoost = 2.0f,
                authorBoost = 2.0f
            )
            dao.insertNotification(
                NotificationEntity(
                    id = uniqueId("notif_comment"),
                    title = "Nouvo Kòmantè sou Kontni",
                    message = "Nouvo kòmantè sou piblikasyon w lan: \"${text.take(30)}\"",
                    type = NotificationType.COMMENT.name,
                    targetId = postId,
                    timestamp = System.currentTimeMillis(),
                    isRead = false
                )
            )
        }
    }

    private fun addReplyRecursive(comments: List<Comment>, parentId: String, newReply: Comment): List<Comment> {
        return comments.map { comment ->
            if (comment.id == parentId) {
                comment.copy(replies = comment.replies + newReply)
            } else {
                comment.copy(replies = addReplyRecursive(comment.replies, parentId, newReply))
            }
        }
    }

    fun likeComment(postId: String, commentId: String) {
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        _commentsFlow.value = _commentsFlow.value.toMutableMap().apply {
            put(postId, updateCommentLikeRecursive(currentList, commentId))
        }
    }

    private fun updateCommentLikeRecursive(comments: List<Comment>, commentId: String): List<Comment> {
        return comments.map { comment ->
            if (comment.id == commentId) {
                val newIsLiked = !comment.isLiked
                val newReactions = comment.reactions.toMutableMap()
                if (newIsLiked) {
                    newReactions["❤️"] = (newReactions["❤️"] ?: 0) + 1
                } else {
                    newReactions["❤️"] = maxOf(0, (newReactions["❤️"] ?: 1) - 1)
                }
                comment.copy(
                    isLiked = newIsLiked,
                    userReaction = if (newIsLiked) "❤️" else if (comment.userReaction == "❤️") null else comment.userReaction,
                    latestReaction = if (newIsLiked) "❤️" else newReactions.filter { it.value > 0 }.keys.lastOrNull(),
                    reactions = newReactions,
                    likesCount = if (newIsLiked) comment.likesCount + 1 else maxOf(0, comment.likesCount - 1)
                )
            } else {
                comment.copy(replies = updateCommentLikeRecursive(comment.replies, commentId))
            }
        }
    }

    fun reactToComment(postId: String, commentId: String, reaction: String) {
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        _commentsFlow.value = _commentsFlow.value.toMutableMap().apply {
            put(postId, updateCommentReactionRecursive(currentList, commentId, reaction))
        }
    }

    private fun updateCommentReactionRecursive(comments: List<Comment>, commentId: String, reaction: String): List<Comment> {
        return comments.map { comment ->
            if (comment.id == commentId) {
                val currentReactions = comment.reactions.toMutableMap()
                val currentUserReaction = comment.userReaction
                if (currentUserReaction == reaction) {
                    currentReactions[reaction] = maxOf(0, (currentReactions[reaction] ?: 1) - 1)
                    val remainingLatest = currentReactions.filter { it.value > 0 }.keys.lastOrNull()
                    comment.copy(
                        reactions = currentReactions,
                        userReaction = null,
                        latestReaction = remainingLatest,
                        likesCount = maxOf(0, comment.likesCount - 1),
                        isLiked = false
                    )
                } else {
                    if (currentUserReaction != null) {
                        currentReactions[currentUserReaction] = maxOf(0, (currentReactions[currentUserReaction] ?: 1) - 1)
                    }
                    currentReactions[reaction] = (currentReactions[reaction] ?: 0) + 1
                    comment.copy(
                        reactions = currentReactions,
                        userReaction = reaction,
                        latestReaction = reaction,
                        isLiked = reaction == "❤️",
                        likesCount = comment.likesCount + if (currentUserReaction == null) 1 else 0
                    )
                }
            } else {
                comment.copy(replies = updateCommentReactionRecursive(comment.replies, commentId, reaction))
            }
        }
    }

    suspend fun createKnowledgePost(
        title: String,
        content: String,
        priceUsd: Double,
        resourceType: String,
        tags: List<String>,
        mediaUrl: String = ""
    ) {
        val id = uniqueId("p_know")
        knowledgeDetailsMap[id] = KnowledgeContent(
            id = id,
            title = title,
            summary = content.take(150),
            fullGuide = content,
            resourceType = resourceType,
            modules = listOf(
                KnowledgeModule("Modil 1: Prensip kle", "15 min", content.take(300)),
                KnowledgeModule("Modil 2: Aplikasyon pratik", "25 min", "Estrateji ak zouti rekòmande")
            )
        )
        dao.insertPost(
            PostEntity(
                id = id,
                authorId = currentUser.value.id,
                authorName = currentUser.value.name,
                authorUsername = currentUser.value.username,
                authorAvatarUrl = currentUser.value.avatarUrl,
                authorIsFollowing = false,
                type = PostType.KNOWLEDGE.name,
                title = title,
                content = content,
                mediaUrl = mediaUrl.ifBlank { "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=800&q=80" },
                thumbnailUrl = mediaUrl.ifBlank { "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?auto=format&fit=crop&w=800&q=80" },
                durationMs = 0L,
                viewsCount = 1,
                likesCount = 0,
                commentsCount = 0,
                isLiked = false,
                isSaved = false,
                timestamp = System.currentTimeMillis(),
                priceUsd = priceUsd,
                isPurchased = true,
                tags = tags.joinToString(",")
            )
        )
    }

    private fun resolveVideoDurationAndThumbnail(
        postId: String,
        rawMediaUrl: String,
        customThumbnailUrl: String = ""
    ): Pair<Long, String> {
        val strippedMediaUrl = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(rawMediaUrl)
        val cleanUriStr = strippedMediaUrl.substringBefore("#")
        var trimmedDurationMs = 0L
        if (strippedMediaUrl.contains("#t=")) {
            val fragment = strippedMediaUrl.substringAfter("#t=").substringBefore("&")
            val parts = fragment.split(",")
            if (parts.size >= 2) {
                val startVal = parts[0].toDoubleOrNull() ?: 0.0
                val endVal = parts[1].toDoubleOrNull() ?: 0.0
                if (endVal > startVal) {
                    val diff = endVal - startVal
                    trimmedDurationMs = if (endVal > 1000.0) diff.toLong() else (diff * 1000.0).toLong()
                }
            }
        }

        var metadataDurationMs = 0L
        if (cleanUriStr.isNotBlank()) {
            var retriever: android.media.MediaMetadataRetriever? = null
            try {
                val uri = android.net.Uri.parse(cleanUriStr)
                retriever = android.media.MediaMetadataRetriever()
                when {
                    cleanUriStr.startsWith("file://") -> {
                        val path = uri.path
                        if (!path.isNullOrBlank() && java.io.File(path).exists()) {
                            retriever.setDataSource(path)
                        } else {
                            retriever.setDataSource(context, uri)
                        }
                    }
                    cleanUriStr.startsWith("content://") || cleanUriStr.startsWith("android.resource://") ->
                        retriever.setDataSource(context, uri)
                    cleanUriStr.startsWith("http://") || cleanUriStr.startsWith("https://") ->
                        retriever.setDataSource(cleanUriStr, HashMap())
                    else -> retriever.setDataSource(context, uri)
                }
                metadataDurationMs = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } catch (_: Exception) {
            } finally {
                runCatching { retriever?.release() }
            }
        }

        val finalDurationMs = when {
            trimmedDurationMs > 0L && metadataDurationMs > 0L -> minOf(trimmedDurationMs, metadataDurationMs)
            trimmedDurationMs > 0L -> trimmedDurationMs
            metadataDurationMs > 0L -> metadataDurationMs
            else -> 10_000L
        }

        val finalThumb = VideoThumbnailGenerator.resolveOrGenerateVideoThumbnailUri(
            context = context,
            rawVideoUrl = rawMediaUrl,
            customThumbnailUrl = customThumbnailUrl,
            postId = postId
        )
        return finalDurationMs to finalThumb
    }

    suspend fun createGeneralPost(
        title: String,
        content: String,
        mediaUrl: String,
        type: PostType,
        tags: List<String>,
        priceUsd: Double = 0.0,
        customThumbnailUrl: String = ""
    ): String {
        val id = uniqueId("p_gen")
        val embeddedCustomThumb = customThumbnailUrl.ifBlank {
            VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(mediaUrl)
        }
        val cleanMediaUrl = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(mediaUrl)
        var persistedMediaUrl = cleanMediaUrl
        val basePart = cleanMediaUrl.substringBefore("#")
        val fragmentPart = if (cleanMediaUrl.contains("#")) "#" + cleanMediaUrl.substringAfter("#") else ""
        if (basePart.startsWith("content://")) {
            try {
                val ext = when (type) {
                    PostType.VIDEO -> "mp4"
                    PostType.AUDIO -> "m4a"
                    else -> "jpg"
                }
                val destFile = java.io.File(context.filesDir, "post_media_$id.$ext")
                context.contentResolver.openInputStream(android.net.Uri.parse(basePart))?.use { input ->
                    destFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    persistedMediaUrl = android.net.Uri.fromFile(destFile).toString() + fragmentPart
                }
            } catch (_: Exception) {
            }
        }

        var persistedCustomThumb = embeddedCustomThumb
        if (embeddedCustomThumb.startsWith("content://")) {
            try {
                val destThumbFile = java.io.File(context.filesDir, "post_cover_$id.jpg")
                context.contentResolver.openInputStream(android.net.Uri.parse(embeddedCustomThumb))?.use { input ->
                    destThumbFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (destThumbFile.exists() && destThumbFile.length() > 0L) {
                    persistedCustomThumb = android.net.Uri.fromFile(destThumbFile).toString()
                }
            } catch (_: Exception) {
            }
        }

        val (resolvedDurationMs, resolvedVideoThumb) = when (type) {
            PostType.VIDEO -> resolveVideoDurationAndThumbnail(id, persistedMediaUrl, persistedCustomThumb)
            PostType.AUDIO -> 180_000L to persistedCustomThumb
            else -> 0L to ""
        }

        val effectiveThumbnail = when (type) {
            PostType.VIDEO -> resolvedVideoThumb
            PostType.AUDIO -> persistedCustomThumb
            PostType.IMAGE -> persistedMediaUrl.substringBefore("#")
            else -> ""
        }
        dao.insertPost(
            PostEntity(
                id = id,
                authorId = currentUser.value.id,
                authorName = currentUser.value.name,
                authorUsername = currentUser.value.username,
                authorAvatarUrl = currentUser.value.avatarUrl,
                authorIsFollowing = false,
                type = type.name,
                title = title,
                content = content,
                mediaUrl = persistedMediaUrl,
                thumbnailUrl = effectiveThumbnail,
                durationMs = resolvedDurationMs,
                viewsCount = 1,
                likesCount = 0,
                commentsCount = 0,
                isLiked = false,
                isSaved = false,
                timestamp = System.currentTimeMillis(),
                priceUsd = priceUsd,
                isPurchased = true,
                tags = tags.joinToString(",")
            )
        )
        return id
    }

    suspend fun updatePost(postId: String, title: String, content: String) {
        dao.updatePostContent(postId, title, content)
    }

    suspend fun updatePostAdvanced(
        postId: String,
        title: String,
        content: String,
        thumbnailUrl: String,
        priceUsd: Double,
        tags: List<String>
    ) {
        dao.updatePostFull(postId, title, content, thumbnailUrl, priceUsd, tags.joinToString(","))
    }

    suspend fun deletePost(postId: String) {
        dao.deletePostById(postId)
        dao.removePostBookmark(postId)
    }
}
