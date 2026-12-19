package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal class PlaspamStatusCloudSyncHelper(
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val socialRepo: PlaspamRealSocialAndStatusRepository,
    private val locallyReadNotificationIds: MutableSet<String>,
    private val locallyDeletedStatusIds: MutableSet<String>,
    private val pendingCloudCreateStatusIds: MutableSet<String>
) {
    private var cloudSyncJob: Job? = null
    private var syncedUid: String? = null
    private var statusDetailsSyncJob: Job? = null
    private var syncedDetailStatusId: String? = null

    fun startObservingSession() {
        coroutineScope.launch {
            currentUser.collectLatest { user ->
                val authUid = socialRepo.authenticatedUid()
                if (!authUid.isNullOrBlank() && user.id == authUid && user.id != "usr_guest") {
                    if (syncedUid != authUid) {
                        syncedUid = authUid
                        cloudSyncJob?.cancel()
                        cloudSyncJob = coroutineScope.launch {
                            launch { observeSharedStatuses(authUid) }
                            launch { observeNotifications(authUid) }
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

    private suspend fun observeSharedStatuses(authUid: String) {
        socialRepo.observeSharedStatusesWithSyncState(authUid).collectLatest { batch ->
            runCatching {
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
                    } else {
                        cloud
                    }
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
    }

    private suspend fun observeNotifications(authUid: String) {
        socialRepo.observeMyNotifications(authUid).collectLatest { cloudNotifs ->
            runCatching {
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

    fun syncStatusDetails(ownerUid: String, statusId: String) {
        if (ownerUid.isBlank() || statusId.isBlank()) return
        if (syncedDetailStatusId == statusId && statusDetailsSyncJob?.isActive == true) return
        syncedDetailStatusId = statusId
        statusDetailsSyncJob?.cancel()
        statusDetailsSyncJob = coroutineScope.launch {
            launch {
                socialRepo.observeStatusReactions(ownerUid, statusId).collectLatest { reactions ->
                    if (reactions.isNotEmpty()) runCatching { dao.insertStatusReactions(reactions) }
                }
            }
            launch {
                socialRepo.observeStatusComments(ownerUid, statusId).collectLatest { comments ->
                    if (comments.isNotEmpty()) {
                        runCatching {
                            dao.insertStatusComments(comments)
                            dao.updateStatusCommentsCount(statusId, comments.size)
                        }
                    }
                }
            }
        }
    }

    fun cancelDetailsIfViewing(statusId: String) {
        if (syncedDetailStatusId == statusId) {
            statusDetailsSyncJob?.cancel()
            syncedDetailStatusId = null
        }
    }
}
