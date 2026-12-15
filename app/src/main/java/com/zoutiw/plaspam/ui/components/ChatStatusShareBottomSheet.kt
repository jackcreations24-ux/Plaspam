package com.zoutiw.plaspam.ui.components


import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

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
        containerColor = PlaspamGlassTokens.PrimaryBackground,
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
            // Header Row: Chevron Left (Back) + Title "Pataje"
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

            // Media Preview Box with video playback support
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .clickable {
                        if (mediaType == "VIDEO" && exoPlayer != null) {
                            if (isVideoPlaying) {
                                exoPlayer.pause()
                                isVideoPlaying = false
                            } else {
                                exoPlayer.play()
                                isVideoPlaying = true
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (mediaType == "VIDEO" && exoPlayer != null) {
                    AndroidView(
                        factory = { ctx ->
                            val playerView = try {
                                android.view.LayoutInflater.from(ctx)
                                    .inflate(com.zoutiw.plaspam.R.layout.plaspam_texture_player_view, null) as PlayerView
                            } catch (_: Exception) {
                                PlayerView(ctx)
                            }
                            playerView.apply {
                                player = exoPlayer
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                setBackgroundColor(android.graphics.Color.BLACK)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = mediaUri,
                        contentDescription = "Pèspektiv medya",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (mediaType == "VIDEO") {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            .clickable {
                                if (exoPlayer != null) {
                                    if (isVideoPlaying) {
                                        exoPlayer.pause()
                                        isVideoPlaying = false
                                    } else {
                                        exoPlayer.play()
                                        isVideoPlaying = true
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isVideoPlaying) "Poz" else "Jwe",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Status Option appearing as a contact on top of "Pataje ak kontak"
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

            // Contact Selection Header & Select All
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

            // Contact List with Checkboxes (up to 15)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(contacts, key = { it.id }) { contact ->
                    val isChecked = selectedIds.contains(contact.id)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isChecked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isChecked) {
                                    selectedIds.remove(contact.id)
                                    selectAll = false
                                } else {
                                    if (selectedIds.size >= 15) {
                                        Toast.makeText(context, "Ou ka chwazi jiska 15 kontak sèlman", Toast.LENGTH_SHORT).show()
                                    } else {
                                        selectedIds.add(contact.id)
                                        if (selectedIds.size == contacts.size.coerceAtMost(15)) {
                                            selectAll = true
                                        }
                                    }
                                }
                            }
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
                                    model = contact.avatarUrl,
                                    contentDescription = contact.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                )
                                Column {
                                    Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = contact.bio ?: "@${contact.username}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Checkbox(
                                checked = isChecked,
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
                }
            }

            // Message Input Block at the Bottom (Without Send Button, executes on Send/Done keyboard action)
            val inputCapsuleShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(inputCapsuleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF131D31)
                                )
                            } else {
                                listOf(
                                    Color(0xFFF1F5F9).copy(alpha = 0.90f),
                                    Color.White.copy(alpha = 0.96f)
                                )
                            }
                        ),
                        shape = inputCapsuleShape
                    )
                    .border(
                        width = 1.dp,
                        color = PlaspamGlassTokens.CoolBorder,
                        shape = inputCapsuleShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BasicTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("status_share_caption_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = { executeShare() }
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (caption.isEmpty()) {
                                    Text(
                                        text = "Ajoute yon kòmantè oswa tit...",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    IconButton(
                        onClick = executeShare,
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .testTag("status_share_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Voye",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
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
