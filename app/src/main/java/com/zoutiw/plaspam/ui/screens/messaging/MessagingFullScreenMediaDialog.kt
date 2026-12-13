package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiPicker
import com.zoutiw.plaspam.ui.components.HoldVoiceRecordingInlineBar
import com.zoutiw.plaspam.ui.components.Inline3DEmojiInputField
import com.zoutiw.plaspam.ui.components.LockedVoiceRecorderStudioDock
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.VoiceSwipeUpLockPill
import com.zoutiw.plaspam.ui.components.WhatsAppAttachmentPanel
import com.zoutiw.plaspam.ui.components.WhatsAppLocationShareDialog
import com.zoutiw.plaspam.ui.components.deleteLastGraphemeOr3DEmoji
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import com.zoutiw.plaspam.ui.components.formatFileSize
import com.zoutiw.plaspam.ui.components.getDocumentMetadata
import com.zoutiw.plaspam.ui.components.insertInline3DEmojiInText
import com.zoutiw.plaspam.ui.components.normalizeInline3DEmojisForStorage
import com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * Unified Full-Screen Media Gallery Viewer for all Conversation Media (Photos & Videos):
 * - Left/Right swipe (`HorizontalPager`) across all photos and videos in the conversation
 * - Header without X or Shuffle buttons, featuring Favorite button (`media_viewer_favorite_btn`) and
 *   3-dot vertical menu (`media_viewer_more_menu_btn`) with options:
 *   "Edit", "All media", "Share", "Save", "Set as...", "View in galery", "Delete"
 * - Uses the system's well-configured 3D Glassmorphism Message Composer Dock at the bottom,
 *   attaching a 48.dp media preview on top of the sent message when replying to a specific photo or video.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullScreenMediaDialog(
    mediaUrl: String,
    mediaType: String,
    conversationImageUrls: List<String> = emptyList(),
    conversationMediaItems: List<ConversationMediaGalleryItem> = emptyList(),
    activeConvId: String = "media_gallery_draft",
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit = {},
    onSendReplyPayload: ((textWithReplyMeta: String, attachmentUrl: String?, attachmentType: String?) -> Unit)? = null,
    onEditMedia: (url: String, type: String) -> Unit = { _, _ -> },
    onDeleteMedia: (url: String, messageId: String) -> Unit = { _, _ -> },
    onOpenCameraFromViewer: () -> Unit = {},
    onOpenContactPicker: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val initialMediaList = remember(conversationMediaItems, conversationImageUrls, mediaUrl, mediaType) {
        val baseList = if (conversationMediaItems.isNotEmpty()) {
            conversationMediaItems
        } else {
            val urls = conversationImageUrls.filter { it.isNotBlank() }.distinct()
            if (urls.isEmpty()) {
                listOf(ConversationMediaGalleryItem(url = mediaUrl, type = mediaType))
            } else {
                urls.map { url ->
                    val inferredType = if (url == mediaUrl) {
                        mediaType
                    } else if (url.endsWith(".mp4", ignoreCase = true) || url.contains("video", ignoreCase = true)) {
                        "VIDEO"
                    } else {
                        "IMAGE"
                    }
                    ConversationMediaGalleryItem(url = url, type = inferredType)
                }
            }
        }
        if (baseList.none { it.url == mediaUrl }) {
            baseList + ConversationMediaGalleryItem(url = mediaUrl, type = mediaType)
        } else {
            baseList
        }
    }

    var displayedMediaItems by remember(initialMediaList) {
        mutableStateOf(initialMediaList)
    }

    val initialPageIndex = remember(initialMediaList, mediaUrl) {
        initialMediaList.indexOfFirst { it.url == mediaUrl }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialPageIndex,
        pageCount = { displayedMediaItems.size.coerceAtLeast(1) }
    )

    val currentMediaItem = displayedMediaItems.getOrElse(
        pagerState.currentPage.coerceIn(0, (displayedMediaItems.size - 1).coerceAtLeast(0))
    ) {
        ConversationMediaGalleryItem(url = mediaUrl, type = mediaType)
    }

    val favoriteMediaUrls = remember { mutableStateMapOf<String, Boolean>() }
    val isCurrentFavorited = favoriteMediaUrls[currentMediaItem.url] == true
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showAllMediaGrid by remember { mutableStateOf(false) }
    var showSetAsDialog by remember { mutableStateOf(false) }

    var inputText by remember(currentMediaItem.url) { mutableStateOf("") }
    var attachmentPanelOpen by remember { mutableStateOf(false) }
    var emojiSheetOpen by remember { mutableStateOf(false) }
    var pendingAttachment by remember { mutableStateOf<PendingChatAttachment?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    val voiceSession = remember { ChatVoiceRecorderSession(context) }

    DisposableEffect(Unit) {
        onDispose {
            voiceSession.releaseAll()
        }
    }

    LaunchedEffect(voiceSession.phase) {
        var tick = 0
        while (
            voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
            voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING
        ) {
            delay(75L)
            tick++
            voiceSession.tickRecordingStep(75L, tick)
        }
    }

    LaunchedEffect(voiceSession.isPreviewPlaying) {
        while (voiceSession.isPreviewPlaying) {
            delay(80L)
            voiceSession.updatePreviewProgressTick()
        }
    }

    var pendingVoiceLockMode by remember { mutableStateOf<Boolean?>(null) }
    var hasPromptedAudio by remember { mutableStateOf(false) }
    var hasPromptedLocation by remember { mutableStateOf(false) }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val lockMode = pendingVoiceLockMode
        pendingVoiceLockMode = null
        if (granted) {
            if (voiceSession.isActive) {
                voiceSession.startHardwareMicCaptureIfPermitted()
            } else if (lockMode != null) {
                voiceSession.startRecording(initialLocked = true)
            }
        } else {
            if (voiceSession.isActive) {
                voiceSession.cancelRecording()
            }
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.RECORD_AUDIO,
                hasPromptedBefore = hasPromptedAudio
            )
            hasPromptedAudio = true
            Toast.makeText(
                context,
                if (permanentlyDenied) {
                    "Otorizasyon mikwo bloke. Ouvè Paramèt telefòn nan pou aktive l."
                } else {
                    "Otorizasyon mikwo refize. Ou dwe aksepte l pou anrejistre nòt vwa."
                },
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showLocationDialog = true
        } else {
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.ACCESS_COARSE_LOCATION,
                hasPromptedBefore = hasPromptedLocation
            )
            hasPromptedLocation = true
            Toast.makeText(
                context,
                if (permanentlyDenied) {
                    "Otorizasyon lokalizasyon bloke. Ouvè Paramèt telefòn nan pou aktive l."
                } else {
                    "Otorizasyon lokalizasyon refize. Ou dwe aksepte l pou pataje pozisyon ou."
                },
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, mime) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            pendingAttachment = PendingChatAttachment.Document(
                uri = uri,
                name = name,
                formattedSize = formattedSize,
                mimeType = mime
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onEditMedia(uri.toString(), "IMAGE")
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onEditMedia(uri.toString(), "VIDEO")
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            pendingAttachment = PendingChatAttachment.Audio(
                uri = uri,
                name = name,
                formattedSize = formattedSize
            )
        }
    }

    val dispatchReplyWithMediaPreview: (rawMessageText: String, attachmentUrl: String?, attachmentType: String?) -> Unit =
        { rawMessageText, attachmentUrl, attachmentType ->
            val taggedReplyText = encodeReplyMediaPrefix(
                mediaType = currentMediaItem.type,
                mediaUrl = currentMediaItem.url,
                text = rawMessageText
            )
            if (onSendReplyPayload != null) {
                onSendReplyPayload(taggedReplyText, attachmentUrl, attachmentType)
            } else {
                onSendMessage(taggedReplyText)
                onDismiss()
            }
        }

    val sendRecordedVoiceNoteNow: () -> Unit = {
        val recorded = voiceSession.finishAndBuildResult()
        val viewOnceTag = if (recorded.isViewOnce) " [1_FWA]" else ""
        dispatchReplyWithMediaPreview(
            "🎤 Nòt vwa (${recorded.formattedDuration})$viewOnceTag",
            recorded.audioUriString,
            "AUDIO"
        )
    }

    BackHandler {
        when {
            showSetAsDialog -> showSetAsDialog = false
            showAllMediaGrid -> showAllMediaGrid = false
            showHeaderMenu -> showHeaderMenu = false
            attachmentPanelOpen -> attachmentPanelOpen = false
            emojiSheetOpen -> emojiSheetOpen = false
            voiceSession.phase != VoiceRecorderPhase.IDLE -> voiceSession.cancelRecording()
            else -> onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .imePadding()
            .testTag("fullscreen_media_dialog_root"),
        contentAlignment = Alignment.Center
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(attachmentPanelOpen, emojiSheetOpen, showHeaderMenu) {
                    if (attachmentPanelOpen || emojiSheetOpen || showHeaderMenu) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            attachmentPanelOpen = false
                            emojiSheetOpen = false
                            showHeaderMenu = false
                        }
                    }
                }
                .testTag("conversation_image_pager")
        ) { page ->
            val item = displayedMediaItems.getOrElse(page) {
                ConversationMediaGalleryItem(url = mediaUrl, type = mediaType)
            }
            if (item.type.equals("VIDEO", ignoreCase = true)) {
                FullScreenVideoPagerItem(
                    mediaUrl = item.url,
                    isCurrentPage = page == pagerState.currentPage,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("conversation_pager_video_$page")
                )
            } else {
                AsyncImage(
                    model = item.url,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("conversation_pager_image_$page")
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("media_viewer_top_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    .testTag("media_viewer_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retounen",
                    tint = Color.White
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val nextFav = !isCurrentFavorited
                        favoriteMediaUrls[currentMediaItem.url] = nextFav
                        Toast.makeText(
                            context,
                            if (nextFav) "Ajoute nan favori" else "Retire nan favori",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                        .testTag("media_viewer_favorite_btn")
                ) {
                    Icon(
                        imageVector = if (isCurrentFavorited) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Favori",
                        tint = if (isCurrentFavorited) Color(0xFFFBBF24) else Color.White
                    )
                }

                Box {
                    IconButton(
                        onClick = { showHeaderMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                            .testTag("media_viewer_more_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu opsyon",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = showHeaderMenu,
                        onDismissRequest = { showHeaderMenu = false },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = Color(0xFF1E293B),
                        tonalElevation = 6.dp,
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .widthIn(min = 190.dp)
                            .testTag("media_viewer_dropdown_menu")
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                onEditMedia(currentMediaItem.url, currentMediaItem.type)
                            },
                            modifier = Modifier.testTag("media_viewer_menu_edit")
                        )

                        DropdownMenuItem(
                            text = { Text("All media", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                showAllMediaGrid = true
                            },
                            modifier = Modifier.testTag("media_viewer_menu_all_media")
                        )

                        DropdownMenuItem(
                            text = { Text("Share", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                try {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                        putExtra(Intent.EXTRA_TEXT, currentMediaItem.url)
                                        putExtra(Intent.EXTRA_STREAM, Uri.parse(currentMediaItem.url.substringBefore("#")))
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Pataje medya...", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("media_viewer_menu_share")
                        )

                        DropdownMenuItem(
                            text = { Text("Save", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                coroutineScope.launch(Dispatchers.IO) {
                                    try {
                                        val savedDir = File(context.filesDir, "saved_gallery_media").apply { mkdirs() }
                                        val ext = if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "mp4" else "jpg"
                                        val metaFile = File(savedDir, "saved_${System.currentTimeMillis()}.$ext.txt")
                                        metaFile.writeText(currentMediaItem.url)
                                    } catch (_: Exception) {}
                                }
                                Toast.makeText(context, "Medya anrejistre nan galeri aparèy la", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("media_viewer_menu_save")
                        )

                        DropdownMenuItem(
                            text = { Text("Set as...", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                showSetAsDialog = true
                            },
                            modifier = Modifier.testTag("media_viewer_menu_set_as")
                        )

                        DropdownMenuItem(
                            text = { Text("View in galery", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                showHeaderMenu = false
                                try {
                                    val cleanUri = Uri.parse(currentMediaItem.url.substringBefore("#"))
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(
                                            cleanUri,
                                            if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                        )
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(viewIntent)
                                } catch (_: Exception) {
                                    showAllMediaGrid = true
                                }
                            },
                            modifier = Modifier.testTag("media_viewer_menu_view_in_gallery")
                        )

                        DropdownMenuItem(
                            text = { Text("Delete", color = Color(0xFFF87171), fontSize = 14.sp, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                showHeaderMenu = false
                                val targetToDelete = currentMediaItem
                                onDeleteMedia(targetToDelete.url, targetToDelete.messageId)
                                val remaining = displayedMediaItems.filterNot { it.url == targetToDelete.url }
                                if (remaining.isEmpty()) {
                                    onDismiss()
                                } else {
                                    displayedMediaItems = remaining
                                }
                                Toast.makeText(context, "Medya efase", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("media_viewer_menu_delete")
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("media_viewer_system_composer_dock")
        ) {
            AnimatedVisibility(
                visible = pendingAttachment != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val currentPending = pendingAttachment
                if (currentPending != null) {
                    ChatPreSendAttachmentPreviewCard(
                        attachment = currentPending,
                        onCancel = { pendingAttachment = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("media_viewer_attachment_preview_card")
                    )
                }
            }

            AnimatedVisibility(
                visible = voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 10.dp, bottom = 4.dp)
            ) {
                VoiceSwipeUpLockPill(
                    dragOffsetY = voiceSession.dragOffsetY,
                    onTapLock = { voiceSession.lockRecordingHandsFree() }
                )
            }

            val composerDockShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .shadow(
                        elevation = 9.dp,
                        shape = composerDockShape,
                        ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                        spotColor = PlaspamGlassTokens.SoftIndigoShadow
                    )
                    .clip(composerDockShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.94f),
                                PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.90f)
                            )
                        ),
                        shape = composerDockShape
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                PlaspamGlassTokens.CoolBorder,
                                Color(0xFFC7D2FE).copy(alpha = 0.65f)
                            )
                        ),
                        shape = composerDockShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(12.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.6f),
                                    Color(0xFFEEF2FF).copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.6f)
                                )
                            )
                        )
                )

                if (
                    voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING ||
                    voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED
                ) {
                    LockedVoiceRecorderStudioDock(
                        session = voiceSession,
                        onCancel = {
                            voiceSession.cancelRecording()
                            ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
                        },
                        onSend = { sendRecordedVoiceNoteNow() }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                            HoldVoiceRecordingInlineBar(
                                elapsedMillis = voiceSession.elapsedMillis,
                                waveformAmplitudes = voiceSession.waveformAmplitudes,
                                dragOffsetX = voiceSession.dragOffsetX,
                                onCancelClick = {
                                    voiceSession.cancelRecording()
                                    ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
                                },
                                onPauseClick = { voiceSession.pauseRecording() },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .plaspam3DGlassOrb(elevation = 4.dp, isActive = attachmentPanelOpen)
                                    .clickable {
                                        keyboardController?.hide()
                                        emojiSheetOpen = false
                                        attachmentPanelOpen = !attachmentPanelOpen
                                    }
                                    .testTag("media_viewer_attach_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Atachman",
                                    tint = if (attachmentPanelOpen) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            val inputCapsuleShape = RoundedCornerShape(20.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 36.dp, max = 120.dp)
                                    .clip(inputCapsuleShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                                                Color.White.copy(alpha = 0.96f)
                                            )
                                        ),
                                        shape = inputCapsuleShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                PlaspamGlassTokens.CoolBorder.copy(alpha = 0.9f),
                                                Color.White
                                            )
                                        ),
                                        shape = inputCapsuleShape
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                                                if (attachmentPanelOpen || emojiSheetOpen) {
                                                    awaitEachGesture {
                                                        awaitFirstDown(requireUnconsumed = false)
                                                        attachmentPanelOpen = false
                                                        emojiSheetOpen = false
                                                    }
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Inline3DEmojiInputField(
                                            value = inputText,
                                            onValueChange = {
                                                inputText = it
                                                if (it.isNotBlank()) {
                                                    attachmentPanelOpen = false
                                                }
                                            },
                                            placeholderText = "Tape yon mesaj...",
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 15.sp,
                                                color = PlaspamGlassTokens.TextPrimary
                                            ),
                                            cursorColor = PlaspamGlassTokens.PrimaryIndigo,
                                            maxLines = 6,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("media_viewer_reply_input")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Box(
                                        modifier = Modifier
                                            .padding(bottom = 1.dp)
                                            .size(28.dp)
                                            .plaspam3DGlassOrb(elevation = 2.dp, isActive = emojiSheetOpen)
                                            .clickable {
                                                keyboardController?.hide()
                                                attachmentPanelOpen = false
                                                emojiSheetOpen = !emojiSheetOpen
                                            }
                                            .testTag("media_viewer_emoji_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEmotions,
                                            contentDescription = "Emoji ak stickers",
                                            tint = if (emojiSheetOpen) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.SecondaryViolet,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .plaspam3DGlassOrb(elevation = 4.dp, isActive = false)
                                    .clickable {
                                        keyboardController?.hide()
                                        attachmentPanelOpen = false
                                        emojiSheetOpen = false
                                        onOpenCameraFromViewer()
                                    }
                                    .testTag("media_viewer_camera_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Kamera",
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        val emojiRepo = remember { EmojiRepository.getInstance(context) }
                        val hasText = inputText.isNotBlank()
                        val hasPendingAttachment = pendingAttachment != null
                        val canSend = hasText || hasPendingAttachment

                        val startVoiceCaptureWithPermissionCheck: (Boolean) -> Unit = { initialLocked ->
                            attachmentPanelOpen = false
                            emojiSheetOpen = false
                            keyboardController?.hide()
                            val hasAudioPerm = RuntimePermissionUtils.hasPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            )
                            if (hasAudioPerm) {
                                voiceSession.startRecording(initialLocked = initialLocked)
                            } else if (RuntimePermissionUtils.isPermissionPermanentlyDenied(
                                    context, Manifest.permission.RECORD_AUDIO, hasPromptedAudio
                                )
                            ) {
                                RuntimePermissionUtils.openAppPermissionSettings(context)
                            } else {
                                pendingVoiceLockMode = initialLocked
                                hasPromptedAudio = true
                                try {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } catch (_: Exception) {
                                    pendingVoiceLockMode = null
                                    Toast.makeText(
                                        context,
                                        "Otorizasyon mikwo nesesè pou anrejistre nòt vwa.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 42.dp else 36.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 21.dp else 18.dp,
                                    elevation = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 9.dp else 6.dp,
                                    gradient = if (canSend) {
                                        PlaspamGlassTokens.BrandVioletGradient
                                    } else if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                        Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899)))
                                    } else {
                                        PlaspamGlassTokens.GlossyVioletPinkGradient
                                    }
                                )
                                .then(
                                    if (canSend) {
                                        Modifier.clickable {
                                            emojiSheetOpen = false
                                            attachmentPanelOpen = false
                                            keyboardController?.hide()

                                            val staged = pendingAttachment
                                            if (staged != null) {
                                                when (staged) {
                                                    is PendingChatAttachment.Document -> {
                                                        dispatchReplyWithMediaPreview(
                                                            "${staged.name}|${staged.formattedSize}|${staged.mimeType}",
                                                            staged.uri.toString(),
                                                            "DOCUMENT"
                                                        )
                                                    }
                                                    is PendingChatAttachment.Audio -> {
                                                        dispatchReplyWithMediaPreview(
                                                            "🎵 ${staged.name} (${staged.formattedSize})",
                                                            staged.uri.toString(),
                                                            "AUDIO"
                                                        )
                                                    }
                                                    is PendingChatAttachment.Contact -> {
                                                        dispatchReplyWithMediaPreview(
                                                            encodeContactAttachmentPayload(
                                                                name = staged.name,
                                                                phone = staged.phone,
                                                                avatarUrl = staged.avatarUrl
                                                            ),
                                                            "tel:${staged.phone}",
                                                            "CONTACT"
                                                        )
                                                    }
                                                }
                                                pendingAttachment = null
                                            }

                                            if (hasText) {
                                                val normalizedMsg = normalizeInline3DEmojisForStorage(inputText, emojiRepo)
                                                val (plainPart, emojisPart) = parseTextAnd3DEmojis(normalizedMsg, emojiRepo)
                                                if (plainPart.isBlank() && emojisPart.size == 1) {
                                                    val singleEmoji = emojisPart.first()
                                                    dispatchReplyWithMediaPreview(
                                                        singleEmoji.name,
                                                        singleEmoji.filePath,
                                                        "EMOJI_3D"
                                                    )
                                                } else {
                                                    dispatchReplyWithMediaPreview(normalizedMsg, null, null)
                                                }
                                                inputText = ""
                                            }
                                        }
                                    } else {
                                        Modifier.pointerInput(Unit) {
                                            val lockSwipeThresholdPx = -58.dp.toPx()
                                            val cancelSwipeThresholdPx = -110.dp.toPx()

                                            awaitEachGesture {
                                                val down = awaitFirstDown(requireUnconsumed = false)
                                                val downTimeMs = System.currentTimeMillis()
                                                startVoiceCaptureWithPermissionCheck(false)

                                                var totalDx = 0f
                                                var totalDy = 0f
                                                var gestureEndedBySwipe = false

                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                                    if (change == null || !change.pressed) {
                                                        break
                                                    }
                                                    val delta = change.position - change.previousPosition
                                                    totalDx += delta.x
                                                    totalDy += delta.y
                                                    change.consume()

                                                    voiceSession.dragOffsetX = totalDx.coerceAtMost(0f)
                                                    voiceSession.dragOffsetY = totalDy.coerceAtMost(0f)

                                                    if (totalDy <= lockSwipeThresholdPx && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx)) {
                                                        voiceSession.lockRecordingHandsFree()
                                                        gestureEndedBySwipe = true
                                                        break
                                                    }

                                                    if (totalDx <= cancelSwipeThresholdPx && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                                                        voiceSession.cancelRecording()
                                                        gestureEndedBySwipe = true
                                                        break
                                                    }
                                                }

                                                if (!gestureEndedBySwipe && voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                                    val pressDurationMs = System.currentTimeMillis() - downTimeMs
                                                    if (pressDurationMs < 500L) {
                                                        voiceSession.lockRecordingHandsFree()
                                                    } else {
                                                        voiceSession.lockRecordingHandsFree()
                                                        voiceSession.pauseRecording()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                                .testTag(if (canSend) "media_viewer_send_btn" else "media_viewer_mic_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (canSend) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                                contentDescription = if (canSend) "Voye" else "Voye vwa",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = emojiSheetOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val emojiRepo = remember { EmojiRepository.getInstance(context) }
                Plaspam3DEmojiPicker(
                    onEmojiSelected = { emojiItem ->
                        inputText = insertInline3DEmojiInText(inputText, emojiItem, emojiRepo)
                    },
                    onBackspaceClick = {
                        if (inputText.isNotEmpty()) {
                            inputText = deleteLastGraphemeOr3DEmoji(inputText)
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = attachmentPanelOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                WhatsAppAttachmentPanel(
                    onPickDocument = {
                        attachmentPanelOpen = false
                        try {
                            documentPickerLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "text/plain",
                                    "application/zip"
                                )
                            )
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erè dokiman: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onLaunchCamera = {
                        attachmentPanelOpen = false
                        onOpenCameraFromViewer()
                    },
                    onPickGallery = {
                        attachmentPanelOpen = false
                        try {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erè galeri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onPickAudio = {
                        attachmentPanelOpen = false
                        try {
                            audioPickerLauncher.launch("audio/*")
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erè odyo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onShareLocation = {
                        attachmentPanelOpen = false
                        val hasCoarse = RuntimePermissionUtils.hasPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                        if (hasCoarse) {
                            showLocationDialog = true
                        } else if (RuntimePermissionUtils.isPermissionPermanentlyDenied(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION, hasPromptedLocation
                            )
                        ) {
                            RuntimePermissionUtils.openAppPermissionSettings(context)
                        } else {
                            hasPromptedLocation = true
                            try {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "Otorizasyon lokalizasyon nesesè pou pataje pozisyon ou.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    onShareContact = {
                        attachmentPanelOpen = false
                        if (onOpenContactPicker != null) {
                            onOpenContactPicker()
                        } else {
                            pendingAttachment = PendingChatAttachment.Contact(
                                name = "Kontak Plaspam",
                                phone = "+509 3700-0000"
                            )
                        }
                    },
                    onPickVideo = {
                        attachmentPanelOpen = false
                        try {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erè videyo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        if (showAllMediaGrid) {
            FullScreenAllMediaGridOverlay(
                displayedMediaItems = displayedMediaItems,
                onBack = { showAllMediaGrid = false },
                onSelectItem = { globalIdx ->
                    showAllMediaGrid = false
                    coroutineScope.launch {
                        pagerState.scrollToPage(globalIdx.coerceIn(0, displayedMediaItems.size - 1))
                    }
                }
            )
        }

        if (showSetAsDialog) {
            FullScreenSetAsDialog(
                currentMediaItem = currentMediaItem,
                onDismiss = { showSetAsDialog = false }
            )
        }

        if (showLocationDialog) {
            WhatsAppLocationShareDialog(
                onDismiss = { showLocationDialog = false },
                onShareLocation = { lat, lng, placeName, address ->
                    showLocationDialog = false
                    dispatchReplyWithMediaPreview(
                        "$placeName|$address|$lat|$lng",
                        "https://maps.google.com/?q=$lat,$lng",
                        "LOCATION"
                    )
                }
            )
        }
    }
}
