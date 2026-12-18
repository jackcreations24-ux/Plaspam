package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.formatFileSize
import com.zoutiw.plaspam.ui.components.getDocumentMetadata
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.delay

internal data class ChatDetailMediaLaunchers(
    val postNotificationPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    val recordAudioPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    val documentPickerLauncher: ManagedActivityResultLauncher<Array<String>, Uri?>,
    val photoPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    val videoPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    val bgGalleryPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    val audioPickerLauncher: ManagedActivityResultLauncher<String, Uri?>,
    val triggerLocationShare: () -> Unit
)

@Composable
internal fun rememberChatDetailMediaLaunchers(
    activeConvId: String,
    partnerDisplayName: String,
    conversation: Conversation?,
    voiceSession: ChatVoiceRecorderSession,
    hasPromptedAudioPerm: Boolean,
    hasPromptedLocationPerm: Boolean,
    onSetHasPromptedAudioPerm: (Boolean) -> Unit,
    onSetHasPromptedLocationPerm: (Boolean) -> Unit,
    onUpdateMuteAndPhoneState: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onSetHeaderNotice: (String?, Boolean) -> Unit,
    onSetPendingAttachment: (PendingChatAttachment) -> Unit,
    onSetPendingLabImageUri: (Uri) -> Unit,
    onSetPendingLabVideoUri: (Uri) -> Unit,
    onSetActiveChatBgSpec: (String) -> Unit,
    onOpenLocationDialog: () -> Unit
): ChatDetailMediaLaunchers {
    val context = LocalContext.current

    val postNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
            context = context,
            conversationId = activeConvId,
            conversationTitle = partnerDisplayName,
            defaultMuted = conversation?.isMuted == true
        )
        onUpdateMuteAndPhoneState(syncedCfg, syncedPhone)
        val msg = if (granted) {
            "🔔 Notifikasyon ak son re-aktive • Senkronize ak paramèt telefòn ou"
        } else {
            "🔕 Son konvèsasyon an louvri, men otorizasyon notifikasyon sistèm lan refize."
        }
        onSetHeaderNotice(msg, false)
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetHeaderNotice(null, false)
            if (voiceSession.isActive) {
                voiceSession.startHardwareMicCaptureIfPermitted()
            } else {
                voiceSession.startRecording(initialLocked = true)
            }
        } else {
            if (voiceSession.isActive) {
                voiceSession.cancelRecording()
            }
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.RECORD_AUDIO,
                hasPromptedBefore = hasPromptedAudioPerm
            )
            onSetHasPromptedAudioPerm(true)
            val notice = if (permanentlyDenied) {
                "Otorizasyon mikwo bloke. Ouvè Paramèt pou aktive nòt vwa."
            } else {
                "Otorizasyon mikwo refize. Ou dwe aksepte l pou anrejistre nòt vwa."
            }
            onSetHeaderNotice(notice, permanentlyDenied)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, mime) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSetPendingAttachment(
                PendingChatAttachment.Document(
                    uri = uri,
                    name = name,
                    formattedSize = formattedSize,
                    mimeType = mime
                )
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSetPendingLabImageUri(uri)
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSetPendingLabVideoUri(uri)
        }
    }

    val bgGalleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val savedSpec = ChatDraftLocalStore.persistGalleryImageAsChatBackground(
                context = context,
                conversationId = activeConvId,
                sourceUri = uri
            )
            onSetActiveChatBgSpec(savedSpec)
            onSetHeaderNotice("Background foto galri a aplike avèk siksè!", false)
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            onSetPendingAttachment(
                PendingChatAttachment.Audio(
                    uri = uri,
                    name = name,
                    formattedSize = formattedSize
                )
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetHeaderNotice(null, false)
            onOpenLocationDialog()
        } else {
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.ACCESS_COARSE_LOCATION,
                hasPromptedBefore = hasPromptedLocationPerm
            )
            onSetHasPromptedLocationPerm(true)
            val notice = if (permanentlyDenied) {
                "Otorizasyon lokalizasyon bloke. Ouvè Paramèt pou pataje kote w ye."
            } else {
                "Otorizasyon lokalizasyon refize. Ou dwe aksepte l pou pataje pozisyon ou."
            }
            onSetHeaderNotice(notice, permanentlyDenied)
        }
    }

    val triggerLocationShare: () -> Unit = {
        val hasCoarse = RuntimePermissionUtils.hasPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (hasCoarse) {
            onSetHeaderNotice(null, false)
            onOpenLocationDialog()
        } else if (RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context, Manifest.permission.ACCESS_COARSE_LOCATION, hasPromptedLocationPerm
            )
        ) {
            RuntimePermissionUtils.openAppPermissionSettings(context)
        } else {
            onSetHasPromptedLocationPerm(true)
            try {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            } catch (_: Exception) {
                onSetHeaderNotice("Otorizasyon lokalizasyon nesesè pou pataje pozisyon ou.", false)
            }
        }
    }

    return ChatDetailMediaLaunchers(
        postNotificationPermissionLauncher = postNotificationPermissionLauncher,
        recordAudioPermissionLauncher = recordAudioPermissionLauncher,
        documentPickerLauncher = documentPickerLauncher,
        photoPickerLauncher = photoPickerLauncher,
        videoPickerLauncher = videoPickerLauncher,
        bgGalleryPickerLauncher = bgGalleryPickerLauncher,
        audioPickerLauncher = audioPickerLauncher,
        triggerLocationShare = triggerLocationShare
    )
}

@Composable
internal fun ChatDetailLifecycleAndVoiceEffects(
    activeConvId: String,
    partnerDisplayName: String,
    conversation: Conversation?,
    headerNotice: String?,
    voiceSession: ChatVoiceRecorderSession,
    onMarkRead: () -> Unit,
    onUpdateMuteAndPhoneState: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onClearHeaderNotice: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, activeConvId, partnerDisplayName) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onMarkRead()
                val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName,
                    defaultMuted = conversation?.isMuted == true
                )
                onUpdateMuteAndPhoneState(syncedCfg, syncedPhone)
                if (RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO) &&
                    headerNotice?.contains("mikwo", ignoreCase = true) == true
                ) {
                    onClearHeaderNotice()
                }
                if (RuntimePermissionUtils.hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) &&
                    headerNotice?.contains("lokalizasyon", ignoreCase = true) == true
                ) {
                    onClearHeaderNotice()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(activeConvId) {
        if (!voiceSession.isActive && voiceSession.phase == VoiceRecorderPhase.IDLE) {
            val savedVoiceDraft = ChatDraftLocalStore.getVoiceDraft(context, activeConvId)
            if (savedVoiceDraft != null) {
                voiceSession.restoreFromDraft(savedVoiceDraft)
            }
        }
    }

    LaunchedEffect(voiceSession.phase, activeConvId) {
        if (voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED) {
            val draft = voiceSession.buildVoiceDraftData()
            if (draft != null) {
                ChatDraftLocalStore.saveVoiceDraft(context, activeConvId, draft)
            }
        }
    }

    DisposableEffect(activeConvId) {
        onDispose {
            if (voiceSession.isActive || voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED) {
                val draft = voiceSession.buildVoiceDraftData()
                if (draft != null) {
                    ChatDraftLocalStore.saveVoiceDraft(context, activeConvId, draft)
                }
            }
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
}

@Composable
internal fun ChatDetailPendingActionEffect(
    activeConvId: String,
    partnerDisplayName: String,
    conversation: Conversation?,
    visibleMessages: List<Message>,
    timelineSnapshot: ChatTimelineSnapshot,
    listState: LazyListState,
    pendingLaunchAction: PendingChatLaunchAction?,
    onConsumePendingLaunchAction: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenMute: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onOpenQrCode: () -> Unit,
    onOpenChangeBackground: () -> Unit,
    onOpenClearMessages: () -> Unit,
    onOpenMediaViewer: (String, String) -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(activeConvId, pendingLaunchAction, timelineSnapshot.items.size) {
        when (val action = pendingLaunchAction) {
            null -> Unit
            PendingChatLaunchAction.Search -> {
                onOpenSearch()
                onConsumePendingLaunchAction()
            }
            PendingChatLaunchAction.Mute -> {
                val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName,
                    defaultMuted = conversation?.isMuted == true
                )
                onOpenMute(syncedCfg, syncedPhone)
                onConsumePendingLaunchAction()
            }
            PendingChatLaunchAction.QrCode -> {
                onOpenQrCode()
                onConsumePendingLaunchAction()
            }
            PendingChatLaunchAction.ChangeBackground -> {
                onOpenChangeBackground()
                onConsumePendingLaunchAction()
            }
            PendingChatLaunchAction.ClearMessages -> {
                onOpenClearMessages()
                onConsumePendingLaunchAction()
            }
            is PendingChatLaunchAction.MediaViewer -> {
                onOpenMediaViewer(action.mediaUrl, action.mediaType)
                onConsumePendingLaunchAction()
            }
            is PendingChatLaunchAction.JumpToMessage -> {
                val targetIdx = timelineSnapshot.listIndexForMessageId(action.messageId)
                if (targetIdx >= 0) {
                    listState.animateScrollToItem(targetIdx)
                    onConsumePendingLaunchAction()
                } else if (visibleMessages.isNotEmpty()) {
                    onConsumePendingLaunchAction()
                }
            }
        }
    }
}
