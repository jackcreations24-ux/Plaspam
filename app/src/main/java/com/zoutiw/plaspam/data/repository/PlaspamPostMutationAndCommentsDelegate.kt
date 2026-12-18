package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.PostEntity
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.KnowledgeModule
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class PlaspamPostMutationAndCommentsDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val socialRepo: PlaspamRealSocialAndStatusRepository,
    private val knowledgeDetailsMap: MutableMap<String, KnowledgeContent>,
    private val onAdjustAffinities: (
        tags: List<String>,
        type: String,
        authorId: String,
        tagBoost: Float,
        typeBoost: Float,
        authorBoost: Float
    ) -> Unit
) {
    private val _commentsFlow = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
    val commentsFlow: StateFlow<Map<String, List<Comment>>> = _commentsFlow.asStateFlow()

    suspend fun addComment(postId: String, text: String, parentCommentId: String? = null) {
        if (text.isBlank()) return
        val me = currentUser.value
        val currentList = _commentsFlow.value[postId] ?: emptyList()
        val newComment = Comment(
            id = uniqueId("c"),
            postId = postId,
            author = me,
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
            onAdjustAffinities(
                post.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                post.type,
                post.authorId,
                3.0f,
                2.0f,
                2.0f
            )
            if (post.authorId.isNotBlank() && post.authorId != me.id) {
                val actorLabel = me.name.ifBlank { "@${me.username}" }
                socialRepo.sendNotification(
                    recipientUid = post.authorId,
                    sender = me,
                    title = "Nouvo Kòmantè sou Kontni",
                    message = "$actorLabel kòmante: \"${text.trim().take(40)}\"",
                    type = NotificationType.COMMENT.name,
                    targetId = postId,
                    thumbnailUrl = post.thumbnailUrl.ifBlank { null }
                )
            }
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
                mediaUrl = mediaUrl,
                thumbnailUrl = mediaUrl,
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
