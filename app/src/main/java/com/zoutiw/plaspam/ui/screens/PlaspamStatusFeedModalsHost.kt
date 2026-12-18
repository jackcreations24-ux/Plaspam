package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import com.zoutiw.plaspam.ui.theme.PlaspamRose

@Composable
internal fun PlaspamStatusFeedModalsHost(
    statuses: List<StatusItem>,
    readingModeStatusId: String?,
    onCloseReadingMode: () -> Unit,
    isStatusPlayingVoice: (String) -> Boolean,
    onToggleStatusVoicePlay: (String) -> Unit,
    showCommentsForStatusId: String?,
    onDismissComments: () -> Unit,
    commentsMap: Map<String, List<Comment>>,
    onAddComment: (String, String, String?) -> Unit,
    onLikeComment: (String, String) -> Unit,
    onReactComment: (String, String, String) -> Unit,
    onOpenAuthorProfile: ((String) -> Unit)?,
    shareSheetStatus: StatusItem?,
    onDismissShareSheet: () -> Unit,
    onReportStatus: ((String, String) -> Unit)?,
    editingStatus: StatusItem?,
    onDismissEdit: () -> Unit,
    onEditStatus: ((StatusEditPayload) -> Unit)?,
    deletingStatus: StatusItem?,
    onDismissDelete: () -> Unit,
    onConfirmDelete: (String) -> Unit
) {
    val hostContext = LocalContext.current

    readingModeStatusId?.let { activeId ->
        statuses.find { it.id == activeId }?.let { currentReadingStat ->
            PlaspamStatusDetailOverlay(
                status = currentReadingStat,
                isDetailPlaying = isStatusPlayingVoice(currentReadingStat.id),
                onToggleDetailPlay = { onToggleStatusVoicePlay(currentReadingStat.id) },
                onClose = onCloseReadingMode
            )
        }
    }

    showCommentsForStatusId?.let { currentStatusId ->
        PostCommentsBottomSheet(
            postId = currentStatusId,
            comments = commentsMap[currentStatusId] ?: emptyList(),
            onDismissRequest = onDismissComments,
            onAddComment = onAddComment,
            onLikeComment = { commentId -> onLikeComment(currentStatusId, commentId) },
            onReactComment = { commentId, reaction -> onReactComment(currentStatusId, commentId, reaction) },
            onUserClick = onOpenAuthorProfile
        )
    }

    shareSheetStatus?.let { targetStat ->
        val syntheticPost = remember(targetStat) {
            Post(
                id = targetStat.id,
                author = targetStat.author,
                type = PostType.TEXT,
                title = targetStat.title,
                content = targetStat.content,
                mediaUrl = targetStat.mediaUrl ?: "",
                timestamp = targetStat.timestamp
            )
        }
        SharePostBottomSheet(
            post = syntheticPost,
            conversations = emptyList(),
            onSendToChat = { _, _ -> },
            onNavigateToChat = {},
            onReportContent = { reason -> onReportStatus?.invoke(targetStat.id, reason) },
            onDismiss = onDismissShareSheet
        )
    }

    editingStatus?.let { targetStat ->
        StatusEditBottomSheet(
            status = targetStat,
            onDismiss = onDismissEdit,
            onSave = { updatedPayload ->
                onDismissEdit()
                onEditStatus?.invoke(updatedPayload)
                Toast.makeText(hostContext, "Estati mete ajou", Toast.LENGTH_SHORT).show()
            }
        )
    }

    deletingStatus?.let { targetStat ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = {
                Text(
                    text = "Efase estati sa a?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "Estati a ap efase nèt pou ou ak tout lòt moun an tan reyèl.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deleteId = targetStat.id
                        onConfirmDelete(deleteId)
                        Toast.makeText(hostContext, "Estati efase", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PlaspamRose),
                    modifier = Modifier.testTag("status_delete_confirm_btn")
                ) {
                    Text("Efase", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDelete,
                    modifier = Modifier.testTag("status_delete_cancel_btn")
                ) {
                    Text("Anile")
                }
            },
            modifier = Modifier.testTag("status_delete_confirm_dialog")
        )
    }
}
