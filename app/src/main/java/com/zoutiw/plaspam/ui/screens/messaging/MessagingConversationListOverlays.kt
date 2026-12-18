package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatCameraGalleryOverlay
import com.zoutiw.plaspam.ui.components.ChatStatusShareBottomSheet
import com.zoutiw.plaspam.ui.components.CreateStatusBottomSheet
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload

@Composable
internal fun ConversationListOverlays(
    context: Context,
    currentUser: User,
    effectiveStatuses: List<StatusItem>,
    archivedConversations: List<Conversation>,
    plaspamContacts: List<User>,
    commentsMap: Map<String, List<Comment>>,
    selectedConversationIds: Set<String>,
    isViewingArchived: Boolean,
    showDeleteScopeDialog: Boolean,
    viewingStatusId: String?,
    showCreateStatusSheet: Boolean,
    showInChatCameraOverlay: Boolean,
    pendingStatusShareUri: Uri?,
    pendingStatusShareMediaType: String,
    onOpenStatus: ((String) -> Unit)?,
    onPostStatus: (title: String, content: String) -> Unit,
    onPostStatusRich: ((StatusSubmissionPayload) -> Unit)?,
    onAddComment: (String, String, String?) -> Unit,
    onLikeComment: (String, String) -> Unit,
    onReactComment: (String, String, String) -> Unit,
    onDeleteConversationsForMe: (Set<String>) -> Unit,
    onDeleteAndResetConversationsForEveryone: (Set<String>) -> Unit,
    onEditStatus: ((StatusEditPayload) -> Unit)?,
    onDeleteStatus: ((String) -> Unit)?,
    onDismissDeleteDialog: () -> Unit,
    onClearSelection: () -> Unit,
    onExitArchivedIfNeeded: (Int) -> Unit,
    onDismissStatusViewer: () -> Unit,
    onMarkStatusViewed: (String) -> Unit,
    onPrependLocalStatus: (StatusItem) -> Unit,
    onUpdateLocalStatus: (StatusEditPayload) -> Unit,
    onRemoveLocalStatus: (String) -> Unit,
    onDismissCreateStatusSheet: () -> Unit,
    onDismissCameraOverlay: () -> Unit,
    onCaptureCameraMedia: (Uri, String) -> Unit,
    onDismissPendingStatusShare: () -> Unit
) {
    if (showDeleteScopeDialog && selectedConversationIds.isNotEmpty()) {
        val targetIds = selectedConversationIds
        DeleteConversationsScopeDialog(
            selectedCount = targetIds.size,
            onDismiss = onDismissDeleteDialog,
            onDeleteForMe = {
                onDismissDeleteDialog()
                onClearSelection()
                onDeleteConversationsForMe(targetIds)
                if (isViewingArchived && archivedConversations.size <= targetIds.size) {
                    onExitArchivedIfNeeded(targetIds.size)
                }
                Toast.makeText(
                    context,
                    if (targetIds.size <= 1) "Konvèsasyon efase pou tèt ou sèlman" else "${targetIds.size} konvèsasyon efase pou tèt ou",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDeleteForEveryone = {
                onDismissDeleteDialog()
                onClearSelection()
                onDeleteAndResetConversationsForEveryone(targetIds)
                if (isViewingArchived && archivedConversations.size <= targetIds.size) {
                    onExitArchivedIfNeeded(targetIds.size)
                }
                Toast.makeText(
                    context,
                    if (targetIds.size <= 1) "Konvèsasyon efase epi reset pou tout moun" else "${targetIds.size} konvèsasyon efase epi reset pou tout moun",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (onOpenStatus == null && viewingStatusId != null) {
        PlaspamStatusFeedScreen(
            statuses = effectiveStatuses,
            initialStatusId = viewingStatusId,
            onDismiss = onDismissStatusViewer,
            onLikeStatus = { _ -> },
            onShareStatus = { _ -> },
            onMarkStatusViewed = onMarkStatusViewed,
            commentsMap = commentsMap,
            onAddComment = onAddComment,
            onLikeComment = onLikeComment,
            onReactComment = onReactComment,
            currentUser = currentUser,
            onEditStatus = { payload ->
                onUpdateLocalStatus(payload)
                onEditStatus?.invoke(payload)
            },
            onDeleteStatus = { statusId ->
                onRemoveLocalStatus(statusId)
                onDeleteStatus?.invoke(statusId)
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showCreateStatusSheet) {
        CreateStatusBottomSheet(
            currentUser = currentUser,
            onDismiss = onDismissCreateStatusSheet,
            onPostStatus = { payload ->
                if (onPostStatusRich != null) {
                    onPostStatusRich(payload)
                } else {
                    val richLocalStatus = StatusItem(
                        id = "stat_${System.currentTimeMillis()}",
                        author = currentUser,
                        title = payload.title,
                        content = payload.content,
                        timestamp = System.currentTimeMillis(),
                        mediaUrl = payload.mediaUrl,
                        mediaType = payload.mediaType,
                        backgroundGradientIndex = payload.backgroundGradientIndex,
                        audioTrackTitle = payload.audioTrackTitle,
                        audioTrackUri = payload.audioTrackUri,
                        categoryBadge = payload.categoryBadge,
                        privacyAudience = payload.privacyAudience,
                        durationHours = payload.durationHours,
                        fontStyleIndex = payload.fontStyleIndex,
                        textAlignIndex = payload.textAlignIndex,
                        giftId = payload.giftId,
                        stickerId = payload.stickerId,
                        voiceDurationSeconds = payload.voiceDurationSeconds
                    )
                    onPrependLocalStatus(richLocalStatus)
                    onPostStatus(payload.title, payload.content)
                }
                onDismissCreateStatusSheet()
            }
        )
    }

    if (showInChatCameraOverlay) {
        ChatCameraGalleryOverlay(
            onDismiss = onDismissCameraOverlay,
            onImageSelected = { selectedOrCapturedUri ->
                onCaptureCameraMedia(selectedOrCapturedUri, "IMAGE")
            },
            onVideoCaptured = { videoUri, _ ->
                onCaptureCameraMedia(videoUri, "VIDEO")
            }
        )
    }

    if (pendingStatusShareUri != null) {
        ChatStatusShareBottomSheet(
            mediaUri = pendingStatusShareUri,
            mediaType = pendingStatusShareMediaType,
            currentUser = currentUser,
            contacts = plaspamContacts,
            onDismiss = onDismissPendingStatusShare,
            onShareToStatus = { selectedUserIds, shareToStatus, caption ->
                onDismissPendingStatusShare()
                val statusContent = caption.ifBlank {
                    if (pendingStatusShareMediaType == "VIDEO") "Videyo estati" else "Foto estati"
                }
                if (shareToStatus) {
                    val richLocalStatus = StatusItem(
                        id = "stat_${System.currentTimeMillis()}",
                        author = currentUser,
                        title = "Pataje Estati",
                        content = statusContent,
                        timestamp = System.currentTimeMillis(),
                        mediaUrl = pendingStatusShareUri.toString(),
                        mediaType = pendingStatusShareMediaType,
                        privacyAudience = if (selectedUserIds.isEmpty()) "Tout kontak" else "${selectedUserIds.size} kontak chwazi"
                    )
                    onPrependLocalStatus(richLocalStatus)
                    if (onPostStatusRich != null) {
                        onPostStatusRich(
                            StatusSubmissionPayload(
                                content = statusContent,
                                mediaUrl = pendingStatusShareUri.toString(),
                                mediaType = pendingStatusShareMediaType,
                                privacyAudience = if (selectedUserIds.isEmpty()) "Tout kontak" else "${selectedUserIds.size} kontak chwazi"
                            )
                        )
                    } else {
                        onPostStatus("Estati", statusContent)
                    }
                }
                if (selectedUserIds.isNotEmpty() || shareToStatus) {
                    Toast.makeText(context, "Pataje avèk siksè!", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
