package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.NotificationItem
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal class PlaspamStatusesAndNotificationsDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String
) {
    private val _statusesFlow = MutableStateFlow<List<StatusItem>>(emptyList())
    val statusesFlow: StateFlow<List<StatusItem>> = _statusesFlow.asStateFlow()

    val notificationsFlow: Flow<List<NotificationItem>> = currentUser.flatMapLatest { user ->
        dao.getNotificationsForUser(user.id)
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

    fun postUsefulIdeaAsync(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "Odyo Pwofesyonèl - Plaspam Studio Vibes",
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
                title = title,
                content = content,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                backgroundGradientIndex = backgroundGradientIndex,
                audioTrackTitle = audioTrackTitle,
                categoryBadge = categoryBadge,
                privacyAudience = privacyAudience,
                durationHours = durationHours,
                fontStyleIndex = fontStyleIndex,
                textAlignIndex = textAlignIndex,
                giftId = giftId,
                stickerId = stickerId,
                voiceDurationSeconds = voiceDurationSeconds
            )
        }
    }

    suspend fun postUsefulIdea(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "Odyo Pwofesyonèl - Plaspam Studio Vibes",
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) {
        val statId = uniqueId("stat")
        var persistedMediaUrl = mediaUrl
        if (!mediaUrl.isNullOrBlank() && !mediaUrl.startsWith("BG_PRESET_")) {
            val cleanMediaUrl = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(mediaUrl)
            val basePart = cleanMediaUrl.substringBefore("#")
            val fragmentPart = if (cleanMediaUrl.contains("#")) "#" + cleanMediaUrl.substringAfter("#") else ""
            if (basePart.startsWith("content://")) {
                try {
                    val ext = if (mediaType.equals("VIDEO", ignoreCase = true)) "mp4" else "jpg"
                    val destFile = java.io.File(context.filesDir, "status_media_$statId.$ext")
                    context.contentResolver.openInputStream(android.net.Uri.parse(basePart))?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (destFile.exists() && destFile.length() > 0L) {
                        persistedMediaUrl = android.net.Uri.fromFile(destFile).toString() + fragmentPart
                    }
                } catch (_: Exception) {
                }
            }
        }

        val newStatus = StatusItem(
            id = statId,
            author = currentUser.value,
            title = title,
            content = content,
            timestamp = System.currentTimeMillis(),
            mediaUrl = persistedMediaUrl,
            mediaType = mediaType,
            backgroundGradientIndex = backgroundGradientIndex,
            audioTrackTitle = audioTrackTitle,
            categoryBadge = categoryBadge,
            privacyAudience = privacyAudience,
            durationHours = durationHours,
            fontStyleIndex = fontStyleIndex,
            textAlignIndex = textAlignIndex,
            giftId = giftId,
            stickerId = stickerId,
            voiceDurationSeconds = voiceDurationSeconds
        )
        _statusesFlow.value = listOf(newStatus) + _statusesFlow.value
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun notifyPayoutProcessed(methodDetails: String) {
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_payout"),
                title = "Vèsman Pwosese Ak Siksè",
                message = "Demann vèsman lajan w lan nan $methodDetails trete ak siksè. Lajan an nan wout!",
                type = NotificationType.PURCHASE.name,
                targetId = "payout_success",
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
    }
}
