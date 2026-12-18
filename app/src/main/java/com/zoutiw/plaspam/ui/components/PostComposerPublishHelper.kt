package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository

internal fun executeCreatePostPublish(
    context: Context,
    currentUser: User?,
    emojiRepository: EmojiRepository,
    isLiveModeActive: Boolean,
    liveTopicTag: String,
    isPortraitVideo: Boolean,
    isTitleRequired: Boolean,
    postTitle: String,
    contentText: String,
    attachedMediaUrl: String,
    attachedMediaType: String,
    customVideoThumbnailUrl: String,
    activePresetId: String,
    hasColoredBg: Boolean,
    currentBgIndex: Int,
    currentFontIndex: Int,
    currentFontStyle: FontStyle,
    currentTextAlign: TextAlign,
    audienceLevel: String,
    postToStatus: Boolean,
    onPublishPost: (
        title: String,
        content: String,
        price: Double,
        category: String,
        tags: List<String>,
        mediaUrl: String,
        type: PostType
    ) -> Unit,
    onStartLiveBroadcast: ((title: String, description: String, topicTag: String) -> Unit)?,
    onDismiss: () -> Unit
) {
    if (isLiveModeActive) {
        if (liveTopicTag.isBlank()) {
            Toast.makeText(context, "⚠️ Chwazi yon kategori pou Live la!", Toast.LENGTH_LONG).show()
        } else {
            val finalTitle = postTitle.trim().ifBlank {
                contentText.take(60).ifBlank { "${currentUser?.name ?: "Itilizatè Plaspam"} • Live $liveTopicTag" }
            }
            val normalizedTitle = normalizeInline3DEmojisForStorage(finalTitle, emojiRepository)
            val normalizedContent = normalizeInline3DEmojisForStorage(contentText, emojiRepository)
            if (onStartLiveBroadcast != null) {
                onStartLiveBroadcast(
                    normalizedTitle,
                    normalizedContent.ifBlank { "Sesyon an dirèk sou Plaspam nan kategori $liveTopicTag!" },
                    liveTopicTag
                )
                onDismiss()
            } else {
                onPublishPost(
                    normalizedTitle,
                    normalizedContent,
                    0.0,
                    liveTopicTag,
                    listOf("Plaspam", liveTopicTag.replace(" ", "")),
                    "",
                    PostType.LIVE
                )
                onDismiss()
            }
        }
    } else if (isPortraitVideo) {
        val finalTitle = postTitle.trim().ifBlank { contentText.take(50).ifBlank { "Videyo Estati Plaspam" } }
        val normalizedTitle = normalizeInline3DEmojisForStorage(finalTitle, emojiRepository)
        val normalizedContent = normalizeInline3DEmojisForStorage(contentText, emojiRepository)
        val finalPortraitVideoUrl = if (customVideoThumbnailUrl.isNotBlank()) {
            VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(attachedMediaUrl, customVideoThumbnailUrl)
        } else attachedMediaUrl
        val statusAlignIndex = when (currentTextAlign) {
            TextAlign.Start -> 1
            TextAlign.End -> 2
            else -> 0
        }
        PlaspamRepository.getInstance(context).postUsefulIdeaAsync(
            title = normalizedTitle,
            content = normalizedContent,
            mediaUrl = finalPortraitVideoUrl,
            mediaType = "VIDEO",
            backgroundGradientIndex = currentBgIndex,
            categoryBadge = "Videyo Estati",
            privacyAudience = audienceLevel,
            fontStyleIndex = currentFontIndex,
            textAlignIndex = statusAlignIndex
        )
        Toast.makeText(context, "📱 Videyo pòtrè a pibliye sou Estati w otomatikman!", Toast.LENGTH_SHORT).show()
        onDismiss()
    } else if (isTitleRequired && postTitle.trim().isBlank()) {
        Toast.makeText(context, "⚠️ Tanpri mete yon tit pou foto oswa videyo w la!", Toast.LENGTH_LONG).show()
    } else {
        val finalType = when {
            attachedMediaType == "AUDIO" -> PostType.AUDIO
            attachedMediaType == "VIDEO" -> PostType.VIDEO
            attachedMediaUrl.isNotBlank() -> PostType.IMAGE
            else -> PostType.TEXT
        }
        val finalTitle = when {
            postTitle.isNotBlank() -> postTitle.trim()
            finalType == PostType.TEXT -> ""
            contentText.isNotBlank() -> contentText.take(50)
            else -> "Piblikasyon Plaspam"
        }
        val finalCategory = when {
            finalType == PostType.AUDIO -> "Pòdkas & Odyo"
            hasColoredBg -> "Ti Panse Enstriktif"
            else -> "Piblikasyon Jeneral"
        }
        val baseMediaUrl = if (finalType == PostType.AUDIO) {
            attachedMediaUrl.ifBlank { "file:///android_asset/videos/sample_audio_1.m4a" }
        } else {
            attachedMediaUrl.ifBlank {
                encodeStudioTextPostMediaUrl(
                    presetId = activePresetId,
                    fontIndex = currentFontIndex,
                    isItalic = (currentFontStyle == FontStyle.Italic),
                    textAlign = currentTextAlign
                )
            }
        }
        val finalMediaUrl = if ((finalType == PostType.VIDEO || finalType == PostType.AUDIO) && customVideoThumbnailUrl.isNotBlank()) {
            VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(baseMediaUrl, customVideoThumbnailUrl)
        } else baseMediaUrl

        val normalizedTitle = normalizeInline3DEmojisForStorage(finalTitle, emojiRepository)
        val normalizedContent = normalizeInline3DEmojisForStorage(contentText, emojiRepository)

        onPublishPost(
            normalizedTitle,
            normalizedContent,
            0.0,
            finalCategory,
            listOf("Plaspam", finalCategory.replace(" ", "")),
            finalMediaUrl,
            finalType
        )

        if (postToStatus) {
            val statusAlignIndex = when (currentTextAlign) {
                TextAlign.Start -> 1
                TextAlign.End -> 2
                else -> 0
            }
            val statusTitle = normalizedTitle.ifBlank {
                if (hasColoredBg) "Ti Panse Enstriktif" else normalizedContent.take(50).ifBlank { "Ide Itil" }
            }
            PlaspamRepository.getInstance(context).postUsefulIdeaAsync(
                title = statusTitle,
                content = normalizedContent,
                mediaUrl = finalMediaUrl.ifBlank { null },
                mediaType = finalType.name,
                backgroundGradientIndex = currentBgIndex,
                categoryBadge = finalCategory,
                privacyAudience = audienceLevel,
                fontStyleIndex = currentFontIndex,
                textAlignIndex = statusAlignIndex
            )
        }

        val statusMsg = if (postToStatus) " ak Estati w" else ""
        Toast.makeText(context, "Piblikasyon afiche avèk siksè sou Plaspam$statusMsg!", Toast.LENGTH_SHORT).show()
        onDismiss()
    }
}
