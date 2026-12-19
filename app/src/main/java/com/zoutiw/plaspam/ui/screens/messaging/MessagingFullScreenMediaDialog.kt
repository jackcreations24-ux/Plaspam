package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.WhatsAppLocationShareDialog
import com.zoutiw.plaspam.ui.components.formatFileSize
import com.zoutiw.plaspam.ui.components.getDocumentMetadata
import com.zoutiw.plaspam.ui.components.resolveContactDetails
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    onOpenContactPicker: (() -> Unit)? = null,
    onClearVoiceDraft: () -> Unit = {}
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

    var displayedMediaItems by remember(initialMediaList) { mutableStateOf(initialMediaList) }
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

    DisposableEffect(Unit) { onDispose { voiceSession.releaseAll() } }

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
            if (voiceSession.isActive) voiceSession.cancelRecording()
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
            pendingAttachment = PendingChatAttachment.Document(
                uri = uri, name = name, formattedSize = formatFileSize(size), mimeType = mime
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) onEditMedia(uri.toString(), "IMAGE") }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) onEditMedia(uri.toString(), "VIDEO") }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            pendingAttachment = PendingChatAttachment.Audio(
                uri = uri, name = name, formattedSize = formatFileSize(size)
            )
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            resolveContactDetails(context, uri)?.let { info ->
                pendingAttachment = PendingChatAttachment.Contact(name = info.name, phone = info.phoneNumber)
            }
        }
    }

    val dispatchReplyWithMediaPreview: (String, String?, String?) -> Unit =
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

        MessagingMediaViewerHeader(
            currentMediaItem = currentMediaItem,
            isCurrentFavorited = isCurrentFavorited,
            showHeaderMenu = showHeaderMenu,
            context = context,
            coroutineScope = coroutineScope,
            onDismiss = onDismiss,
            onToggleFavorite = {
                val nextFav = !isCurrentFavorited
                favoriteMediaUrls[currentMediaItem.url] = nextFav
                Toast.makeText(
                    context,
                    if (nextFav) "Ajoute nan favori" else "Retire nan favori",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onSetShowHeaderMenu = { showHeaderMenu = it },
            onEditMedia = onEditMedia,
            onShowAllMediaGrid = { showAllMediaGrid = true },
            onShowSetAsDialog = { showSetAsDialog = true },
            onDeleteCurrentMedia = {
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
            modifier = Modifier.align(Alignment.TopCenter)
        )

        MessagingMediaViewerComposerDock(
            inputText = inputText,
            onInputTextChange = { inputText = it },
            pendingAttachment = pendingAttachment,
            onClearPendingAttachment = { pendingAttachment = null },
            attachmentPanelOpen = attachmentPanelOpen,
            onSetAttachmentPanelOpen = { attachmentPanelOpen = it },
            emojiSheetOpen = emojiSheetOpen,
            onSetEmojiSheetOpen = { emojiSheetOpen = it },
            voiceSession = voiceSession,
            keyboardController = keyboardController,
            onClearVoiceDraft = onClearVoiceDraft,
            onStartVoiceCapture = { initialLocked ->
                attachmentPanelOpen = false
                emojiSheetOpen = false
                keyboardController?.hide()
                val hasAudioPerm = RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
                if (hasAudioPerm) {
                    voiceSession.startRecording(initialLocked = initialLocked)
                } else if (RuntimePermissionUtils.isPermissionPermanentlyDenied(
                        context, Manifest.permission.RECORD_AUDIO, hasPromptedAudio
                    )
                ) {
                    hasPromptedAudio = true
                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onSendRecordedVoiceNote = {
                val note = voiceSession.finishAndBuildResult()
                if (onSendReplyPayload != null) {
                    onSendReplyPayload(note.audioUriString, note.audioUriString, "AUDIO")
                } else {
                    onSendMessage(note.audioUriString)
                }
            },
            onDispatchReply = { txt, attUrl, attType ->
                if (onSendReplyPayload != null) {
                    onSendReplyPayload(txt, attUrl, attType)
                } else {
                    onSendMessage(txt)
                }
                inputText = ""
                pendingAttachment = null
            },
            onOpenCameraFromViewer = { onOpenCameraFromViewer() },
            onPickDocument = { documentPickerLauncher.launch(arrayOf("*/*")) },
            onPickGallery = { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onPickAudio = { audioPickerLauncher.launch("audio/*") },
            onShareLocation = { showLocationDialog = true },
            onShareContact = { onOpenContactPicker?.invoke() },
            onPickVideo = { videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        if (showAllMediaGrid) {
            FullScreenAllMediaGridOverlay(
                displayedMediaItems = displayedMediaItems,
                onBack = { showAllMediaGrid = false },
                onSelectItem = { index ->
                    showAllMediaGrid = false
                    coroutineScope.launch { pagerState.scrollToPage(index) }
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
                onShareLocation = { placeName, address, lat, lng ->
                    showLocationDialog = false
                    val locationText = "📍 $placeName — $address"
                    if (onSendReplyPayload != null) {
                        onSendReplyPayload(locationText, "geo:$lat,$lng", "LOCATION")
                    } else {
                        onSendMessage(locationText)
                    }
                }
            )
        }
    }
}
