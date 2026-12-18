package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.net.Uri
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.StatusEntity
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import com.zoutiw.plaspam.util.LocalAudioLibraryHelper
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

internal class PlaspamStatusPublishingHelper(
    private val context: Context,
    private val dao: PlaspamDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val socialRepo: PlaspamRealSocialAndStatusRepository,
    private val locallyReadNotificationIds: MutableSet<String>,
    private val locallyDeletedStatusIds: MutableSet<String>,
    private val pendingCloudCreateStatusIds: MutableSet<String>,
    private val cancelDetailsIfViewing: (String) -> Unit
) {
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
    ) {
        val statId = uniqueId("stat")
        val persistedMediaUrl = withContext(Dispatchers.IO) {
            var resolved = mediaUrl
            if (!mediaUrl.isNullOrBlank() && !mediaUrl.startsWith("BG_PRESET_")) {
                val cleanMediaUrl = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(mediaUrl)
                val basePart = cleanMediaUrl.substringBefore("#")
                val fragmentPart = if (cleanMediaUrl.contains("#")) "#" + cleanMediaUrl.substringAfter("#") else ""
                if (mediaType.equals("VOICE", ignoreCase = true) || mediaType.equals("AUDIO", ignoreCase = true)) {
                    resolved = LocalAudioLibraryHelper.persistAudioUriToInternalStorage(
                        context = context,
                        rawUri = basePart,
                        prefix = "status_voice_$statId"
                    ) + fragmentPart
                } else if (basePart.startsWith("content://")) {
                    try {
                        val ext = if (mediaType.equals("VIDEO", ignoreCase = true)) "mp4" else "jpg"
                        val destFile = File(context.filesDir, "status_media_$statId.$ext")
                        context.contentResolver.openInputStream(Uri.parse(basePart))?.use { input ->
                            destFile.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (destFile.exists() && destFile.length() > 0L) {
                            resolved = Uri.fromFile(destFile).toString() + fragmentPart
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            resolved
        }

        val persistedAudioUri = withContext(Dispatchers.IO) {
            audioTrackUri
                ?.takeIf { it.isNotBlank() }
                ?.let { rawAudio ->
                    LocalAudioLibraryHelper.persistAudioUriToInternalStorage(
                        context = context,
                        rawUri = rawAudio,
                        prefix = "status_audio_$statId"
                    )
                }
        }

        val author = currentUser.value
        val entity = StatusEntity(
            id = statId,
            authorId = author.id,
            authorName = author.name,
            authorUsername = author.username,
            authorAvatarUrl = author.avatarUrl,
            authorIsVerified = author.isVerified,
            title = title,
            content = content,
            mediaUrl = persistedMediaUrl,
            mediaType = mediaType,
            backgroundGradientIndex = backgroundGradientIndex,
            audioTrackTitle = audioTrackTitle,
            audioTrackUri = persistedAudioUri,
            categoryBadge = categoryBadge,
            privacyAudience = privacyAudience,
            durationHours = durationHours,
            fontStyleIndex = fontStyleIndex,
            textAlignIndex = textAlignIndex,
            giftId = giftId,
            stickerId = stickerId,
            voiceDurationSeconds = voiceDurationSeconds,
            timestamp = System.currentTimeMillis()
        )
        pendingCloudCreateStatusIds.add(statId)
        try {
            dao.insertStatus(entity)
            socialRepo.createStatus(entity, author)
        } finally {
            pendingCloudCreateStatusIds.remove(statId)
        }
    }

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
    ): Result<Unit> {
        val meUid = currentUser.value.id
        val existing = dao.getStatusById(statusId)
            ?: return Result.failure(IllegalStateException("Estati sa a pa egziste ankò."))
        if (existing.authorId != meUid && existing.authorId != socialRepo.authenticatedUid()) {
            return Result.failure(IllegalStateException("Se otè estati a sèlman ki ka modifye li."))
        }
        val cleanContent = content.trim().take(2000)
        if (cleanContent.isBlank()) {
            return Result.failure(IllegalArgumentException("Tèks estati a pa kapab vid."))
        }
        val cleanTitle = title.trim().take(200)
        val cleanBadge = categoryBadge.trim().ifBlank { existing.categoryBadge.ifBlank { "Ide Itil" } }.take(80)
        val cleanAudience = privacyAudience.trim().ifBlank { existing.privacyAudience.ifBlank { "Tout kontak" } }.take(60)
        val safeGradIdx = backgroundGradientIndex.coerceAtLeast(0)
        val safeFontIdx = fontStyleIndex.coerceAtLeast(0)
        val safeAlignIdx = textAlignIndex.coerceAtLeast(0)

        dao.updateStatusContentAndStyle(
            statusId = statusId,
            title = cleanTitle,
            content = cleanContent,
            mediaUrl = mediaUrl,
            backgroundGradientIndex = safeGradIdx,
            categoryBadge = cleanBadge,
            privacyAudience = cleanAudience,
            fontStyleIndex = safeFontIdx,
            textAlignIndex = safeAlignIdx
        )

        val updatedEntity = existing.copy(
            title = cleanTitle,
            content = cleanContent,
            mediaUrl = mediaUrl,
            backgroundGradientIndex = safeGradIdx,
            categoryBadge = cleanBadge,
            privacyAudience = cleanAudience,
            fontStyleIndex = safeFontIdx,
            textAlignIndex = safeAlignIdx
        )
        return socialRepo.updateStatus(updatedEntity)
    }

    suspend fun deleteStatus(statusId: String): Result<Unit> {
        if (statusId.isBlank()) {
            return Result.failure(IllegalArgumentException("ID estati a pa valid."))
        }
        val meUid = currentUser.value.id
        val existing = dao.getStatusById(statusId)
        if (existing != null && existing.authorId != meUid && existing.authorId != socialRepo.authenticatedUid()) {
            return Result.failure(IllegalStateException("Se otè estati a sèlman ki ka efase li."))
        }
        locallyDeletedStatusIds.add(statusId)
        pendingCloudCreateStatusIds.remove(statusId)
        cancelDetailsIfViewing(statusId)
        dao.deleteStatusCascade(statusId)
        val ownerUid = existing?.authorId ?: socialRepo.authenticatedUid() ?: meUid
        return socialRepo.deleteStatus(ownerUid, statusId)
    }

    suspend fun markNotificationRead(id: String) {
        if (id.isBlank()) return
        locallyReadNotificationIds.add(id)
        dao.markNotificationRead(id)
        val uid = socialRepo.authenticatedUid() ?: currentUser.value.id
        if (uid.isNotBlank() && uid != "usr_guest") {
            socialRepo.markNotificationRead(uid, id)
        }
    }

    suspend fun markAllNotificationsRead() {
        val uid = currentUser.value.id
        val authUid = socialRepo.authenticatedUid() ?: uid
        val unreadIds = (dao.getNotificationsForUser(uid).first() + dao.getNotificationsForUser(authUid).first())
            .filter { !it.isRead }
            .map { it.id }
            .distinct()
        locallyReadNotificationIds.addAll(unreadIds)
        if (uid.isNotBlank()) dao.markAllNotificationsReadForUser(uid)
        if (authUid.isNotBlank() && authUid != uid) dao.markAllNotificationsReadForUser(authUid)
        if (authUid.isNotBlank() && authUid != "usr_guest" && unreadIds.isNotEmpty()) {
            socialRepo.markAllNotificationsRead(authUid, unreadIds)
        }
    }

    suspend fun notifyPayoutProcessed(methodDetails: String) {
        val me = currentUser.value
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_payout"),
                recipientId = me.id,
                senderId = me.id,
                senderName = me.name,
                senderAvatarUrl = me.avatarUrl,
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
