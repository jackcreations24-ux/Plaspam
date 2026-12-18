package com.zoutiw.plaspam.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatStatusShareBottomSheet(
    mediaUri: Uri,
    mediaType: String,
    currentUser: User,
    contacts: List<User>,
    onDismiss: () -> Unit,
    onShareToStatus: (selectedUserIds: List<String>, shareToStatus: Boolean, caption: String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var caption by remember { mutableStateOf("") }
    var shareToMyStatus by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var selectAll by remember { mutableStateOf(false) }

    val exoPlayer = remember(mediaUri, mediaType) {
        if (mediaType == "VIDEO") {
            try {
                RecordedVideoBundleHelper.createZeroLatencyExoPlayer(context).apply {
                    setMediaItem(MediaItem.fromUri(mediaUri))
                    prepare()
                    playWhenReady = false
                }
            } catch (_: Exception) {
                null
            }
        } else null
    }

    var isVideoPlaying by remember { mutableStateOf(false) }

    DisposableEffect(exoPlayer) {
        onDispose {
            try {
                exoPlayer?.release()
            } catch (_: Exception) {}
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var isProcessingShare by remember { mutableStateOf(false) }

    val executeShare: () -> Unit = {
        keyboardController?.hide()
        isProcessingShare = true
        coroutineScope.launch {
            delay(1000)
            isProcessingShare = false
            onShareToStatus(selectedIds.toList(), shareToMyStatus, caption)
        }
    }

    val isDark = LocalIsDarkTheme.current
    ModalBottomSheet(
        onDismissRequest = { if (!isProcessingShare) onDismiss() },
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        modifier = Modifier.testTag("chat_status_share_sheet")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Soti",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Pataje",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }

                ChatStatusShareMediaPreview(
                    mediaUri = mediaUri,
                    mediaType = mediaType,
                    exoPlayer = exoPlayer,
                    isVideoPlaying = isVideoPlaying,
                    onToggleVideoPlay = {
                        if (mediaType == "VIDEO" && exoPlayer != null) {
                            if (isVideoPlaying) {
                                exoPlayer.pause()
                                isVideoPlaying = false
                            } else {
                                exoPlayer.play()
                                isVideoPlaying = true
                            }
                        }
                    }
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (shareToMyStatus) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { shareToMyStatus = !shareToMyStatus }
                        .testTag("status_share_option_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            AsyncImage(
                                model = currentUser.avatarUrl,
                                contentDescription = "Estati mwen",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    text = "Estati mwen",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Pataje sou estati w la pou 24è",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Checkbox(
                            checked = shareToMyStatus,
                            onCheckedChange = { shareToMyStatus = it }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pataje ak kontak (${selectedIds.size}/15 max)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = {
                            if (selectAll) {
                                selectAll = false
                                selectedIds.clear()
                            } else {
                                selectAll = true
                                selectedIds.clear()
                                val max15 = contacts.take(15).map { it.id }
                                selectedIds.addAll(max15)
                                if (contacts.size > 15) {
                                    Toast.makeText(context, "Maksimum 15 kontak chwazi", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    ) {
                        Text(if (selectAll) "Efase tout" else "Koche tout (max 15)")
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(contacts, key = { it.id }) { contact ->
                        val isChecked = selectedIds.contains(contact.id)
                        ChatStatusShareContactRow(
                            contact = contact,
                            isChecked = isChecked,
                            onToggleChecked = {
                                if (isChecked) {
                                    selectedIds.remove(contact.id)
                                    selectAll = false
                                } else if (selectedIds.size >= 15) {
                                    Toast.makeText(context, "Ou ka chwazi jiska 15 kontak sèlman", Toast.LENGTH_SHORT).show()
                                } else {
                                    selectedIds.add(contact.id)
                                    if (selectedIds.size == contacts.size.coerceAtMost(15)) {
                                        selectAll = true
                                    }
                                }
                            },
                            onCheckedChange = { checked ->
                                if (checked) {
                                    if (selectedIds.size >= 15) {
                                        Toast.makeText(context, "Ou ka chwazi jiska 15 kontak sèlman", Toast.LENGTH_SHORT).show()
                                    } else {
                                        selectedIds.add(contact.id)
                                    }
                                } else {
                                    selectedIds.remove(contact.id)
                                    selectAll = false
                                }
                            }
                        )
                    }
                }

                ChatStatusShareCaptionDock(
                    caption = caption,
                    onCaptionChange = { caption = it },
                    isDark = isDark,
                    onSend = executeShare
                )
            }

            if (isProcessingShare) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .testTag("status_share_loading_overlay"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = if (mediaType == "VIDEO") "Ap trete epi prepare videyo a pou pataje..." else "Ap prepare medya a...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
