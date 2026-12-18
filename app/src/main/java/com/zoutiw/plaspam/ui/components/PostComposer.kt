package com.zoutiw.plaspam.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Minimalist Edge-to-Edge Publication Studio for Plaspam.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostBottomSheet(
    currentUser: User?,
    initialType: PostType = PostType.TEXT,
    initialMediaUrl: String = "",
    initialCustomThumbnailUrl: String = "",
    onPublishPost: (
        title: String,
        content: String,
        price: Double,
        category: String,
        tags: List<String>,
        mediaUrl: String,
        type: PostType
    ) -> Unit,
    onStartLiveBroadcast: ((title: String, description: String, topicTag: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isSettingsView by remember { mutableStateOf(false) }
    var contentText by remember { mutableStateOf("") }
    var postTitle by remember { mutableStateOf("") }

    var currentFontIndex by remember { mutableIntStateOf(0) }
    var currentFontStyle by remember { mutableStateOf(FontStyle.Normal) }
    var currentFontWeight by remember { mutableStateOf(FontWeight.Normal) }
    var currentTextAlign by remember { mutableStateOf(TextAlign.Start) }
    var currentBgIndex by remember { mutableIntStateOf(0) }

    var attachedMediaUrl by remember { mutableStateOf(initialMediaUrl) }
    var attachedMediaType by remember {
        mutableStateOf(
            when (initialType) {
                PostType.VIDEO -> "VIDEO"
                PostType.IMAGE -> "IMAGE"
                PostType.AUDIO -> "AUDIO"
                else -> ""
            }
        )
    }
    var attachedAudioLabel by remember { mutableStateOf("") }
    var isPortraitVideo by remember { mutableStateOf(false) }
    var customVideoThumbnailUrl by remember { mutableStateOf(initialCustomThumbnailUrl) }

    var activeEditingImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEditingCoverInLab by remember { mutableStateOf(false) }
    var activeEditingVideoUri by remember { mutableStateOf<Uri?>(null) }
    var isCameraOverlayOpen by remember { mutableStateOf(false) }

    var isTextCustomizationOpen by remember { mutableStateOf(false) }
    var isComposerEmojiPickerOpen by remember { mutableStateOf(false) }
    var isTitleEmojiPickerOpen by remember { mutableStateOf(false) }
    val emojiRepository = remember { EmojiRepository.getInstance(context) }

    BackHandler {
        when {
            isCameraOverlayOpen -> isCameraOverlayOpen = false
            activeEditingImageUri != null -> activeEditingImageUri = null
            activeEditingVideoUri != null -> activeEditingVideoUri = null
            isComposerEmojiPickerOpen -> isComposerEmojiPickerOpen = false
            isTitleEmojiPickerOpen -> isTitleEmojiPickerOpen = false
            isTextCustomizationOpen -> isTextCustomizationOpen = false
            isSettingsView -> isSettingsView = false
            else -> onDismiss()
        }
    }

    var isLiveModeActive by remember { mutableStateOf(initialType == PostType.LIVE) }
    var liveTopicTag by remember { mutableStateOf(if (initialType == PostType.LIVE) "Teknoloji & AI" else "") }

    var audienceLevel by remember { mutableStateOf("Piblik") }
    var allowComments by remember { mutableStateOf(true) }
    var allowShares by remember { mutableStateOf(true) }
    var notifyFollowers by remember { mutableStateOf(true) }
    var postToStatus by remember { mutableStateOf(false) }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isLiveModeActive = false
            currentBgIndex = 0
            val mime = context.contentResolver.getType(uri) ?: ""
            val isVid = mime.startsWith("video") || uri.toString().contains("video", ignoreCase = true)
            attachedMediaType = if (isVid) "VIDEO" else "IMAGE"
            customVideoThumbnailUrl = ""
            coroutineScope.launch {
                val localUriStr = withContext(Dispatchers.IO) {
                    copyPickerUriToInternalStorage(context, uri, isVid)
                }
                val detectedPortrait = if (isVid) {
                    withContext(Dispatchers.IO) { detectVideoOrientation(context, localUriStr) }
                } else false
                isPortraitVideo = detectedPortrait
                if (detectedPortrait) postToStatus = true
                attachedMediaUrl = localUriStr
                val toastMsg = if (detectedPortrait) {
                    "📱 Videyo pòtrè detekte: L ap pibliye sou Estati w otomatikman!"
                } else {
                    "Medya chwazi avèk siksè nan galeri a!"
                }
                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val customThumbnailPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val localThumbUri = withContext(Dispatchers.IO) {
                    copyPickerUriToInternalStorage(context, uri, false)
                }
                customVideoThumbnailUrl = localThumbUri
                val msg = if (attachedMediaType == "AUDIO") {
                    "Kouvèti banyè odyo a enpòte avèk siksè!"
                } else {
                    "Minyati pèsonalize enpòte avèk siksè!"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isLiveModeActive = false
            currentBgIndex = 0
            attachedMediaType = "AUDIO"
            coroutineScope.launch {
                val localAudioUri = withContext(Dispatchers.IO) {
                    copyAudioUriToInternalStorage(context, uri)
                }
                attachedMediaUrl = localAudioUri
                val seg = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "Fichye Odyo"
                attachedAudioLabel = seg.ifBlank { "Fichye Odyo Enpòte" }
                Toast.makeText(context, "Fichye odyo enpòte avèk siksè!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(attachedMediaUrl, attachedMediaType) {
        if (attachedMediaType == "VIDEO" && attachedMediaUrl.isNotBlank()) {
            val isPortrait = withContext(Dispatchers.IO) {
                detectVideoOrientation(context, attachedMediaUrl)
            }
            isPortraitVideo = isPortrait
            if (isPortrait) postToStatus = true
        } else {
            isPortraitVideo = false
        }
    }

    val isMediaPost = attachedMediaUrl.isNotBlank() || attachedMediaType == "IMAGE" || attachedMediaType == "VIDEO" || attachedMediaType == "AUDIO"
    val isTitleRequired = isMediaPost && !isPortraitVideo
    val isTitleValid = !isTitleRequired || postTitle.isNotBlank()
    val canContinue = contentText.isNotBlank() || attachedMediaUrl.isNotBlank() || attachedMediaType == "AUDIO" || (isLiveModeActive && liveTopicTag.isNotBlank())

    val activePreset = if (attachedMediaUrl.isNotBlank()) StudioBgGradientPresets[0] else StudioBgGradientPresets[currentBgIndex % StudioBgGradientPresets.size]
    val hasColoredBg = !activePreset.isCleanGlass
    val canvasTextColor = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary

    val activeFontEnum = LabTextFontStyle.entries[currentFontIndex % LabTextFontStyle.entries.size]
    val activeFontFamily = remember(activeFontEnum) {
        FontFamily(Font(activeFontEnum.fontResId, activeFontEnum.fontWeight))
    }

    val publishAction: () -> Unit = {
        executeCreatePostPublish(
            context = context,
            currentUser = currentUser,
            emojiRepository = emojiRepository,
            isLiveModeActive = isLiveModeActive,
            liveTopicTag = liveTopicTag,
            isPortraitVideo = isPortraitVideo,
            isTitleRequired = isTitleRequired,
            postTitle = postTitle,
            contentText = contentText,
            attachedMediaUrl = attachedMediaUrl,
            attachedMediaType = attachedMediaType,
            customVideoThumbnailUrl = customVideoThumbnailUrl,
            activePresetId = activePreset.id,
            hasColoredBg = hasColoredBg,
            currentBgIndex = currentBgIndex,
            currentFontIndex = currentFontIndex,
            currentFontStyle = currentFontStyle,
            currentTextAlign = currentTextAlign,
            audienceLevel = audienceLevel,
            postToStatus = postToStatus,
            onPublishPost = onPublishPost,
            onStartLiveBroadcast = onStartLiveBroadcast,
            onDismiss = onDismiss
        )
    }

    val isDark = LocalIsDarkTheme.current
    val isAnyLabActive = activeEditingImageUri != null || activeEditingVideoUri != null
    val launchThumbnailPicker = {
        customThumbnailPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        dragHandle = {
            if (!isAnyLabActive) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 2.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(PlaspamGlassTokens.SheetDragHandle)
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = if (isAnyLabActive) 0.12f else 1f }
            ) {
                if (!isSettingsView) {
                    PostComposerStep1Canvas(
                        contentText = contentText,
                        onContentTextChange = { contentText = it },
                        canContinue = canContinue,
                        isLiveModeActive = isLiveModeActive,
                        liveTopicTag = liveTopicTag,
                        onSelectLiveTopicTag = { liveTopicTag = it },
                        activePreset = activePreset,
                        hasColoredBg = hasColoredBg,
                        currentBgIndex = currentBgIndex,
                        canvasTextColor = canvasTextColor,
                        activeFontFamily = activeFontFamily,
                        currentFontStyle = currentFontStyle,
                        currentFontWeight = currentFontWeight,
                        currentTextAlign = currentTextAlign,
                        attachedMediaUrl = attachedMediaUrl,
                        attachedMediaType = attachedMediaType,
                        attachedAudioLabel = attachedAudioLabel,
                        customVideoThumbnailUrl = customVideoThumbnailUrl,
                        isDark = isDark,
                        isTextCustomizationOpen = isTextCustomizationOpen,
                        isComposerEmojiPickerOpen = isComposerEmojiPickerOpen,
                        emojiRepository = emojiRepository,
                        onDismiss = onDismiss,
                        onContinue = { isSettingsView = true },
                        onEditImage = { uri ->
                            isEditingCoverInLab = false
                            activeEditingImageUri = uri
                        },
                        onEditVideo = { uri -> activeEditingVideoUri = uri },
                        onRemoveMedia = {
                            attachedMediaUrl = ""
                            attachedMediaType = ""
                            customVideoThumbnailUrl = ""
                        },
                        onPickCustomThumbnail = launchThumbnailPicker,
                        onClearCustomThumbnail = { customVideoThumbnailUrl = "" },
                        onEditCoverInLab = { uri ->
                            isEditingCoverInLab = true
                            activeEditingImageUri = uri
                        },
                        onPickAudioFile = { audioFilePickerLauncher.launch("audio/*") },
                        onCloseTextCustomization = { isTextCustomizationOpen = false },
                        onOpenTextCustomization = {
                            isLiveModeActive = false
                            isComposerEmojiPickerOpen = false
                            isTextCustomizationOpen = true
                        },
                        onCycleFont = {
                            currentFontIndex = (currentFontIndex + 1) % LabTextFontStyle.entries.size
                            currentFontStyle = if (currentFontIndex % 3 == 0) FontStyle.Italic else FontStyle.Normal
                            Toast.makeText(
                                context,
                                "Polis: ${LabTextFontStyle.entries[currentFontIndex].labelKreyol}",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onCycleAlignment = {
                            currentTextAlign = when (currentTextAlign) {
                                TextAlign.Start -> TextAlign.Center
                                TextAlign.Center -> TextAlign.End
                                else -> TextAlign.Start
                            }
                        },
                        onCycleBgPreset = {
                            currentBgIndex = (currentBgIndex + 1) % StudioBgGradientPresets.size
                        },
                        onToggleEmojiPicker = { isComposerEmojiPickerOpen = !isComposerEmojiPickerOpen },
                        onToggleLiveMode = {
                            isComposerEmojiPickerOpen = false
                            isTextCustomizationOpen = false
                            isLiveModeActive = !isLiveModeActive
                            if (isLiveModeActive && liveTopicTag.isBlank()) liveTopicTag = "Teknoloji & AI"
                        },
                        onToggleAudioMode = {
                            isLiveModeActive = false
                            isComposerEmojiPickerOpen = false
                            isTextCustomizationOpen = false
                            currentBgIndex = 0
                            if (attachedMediaType == "AUDIO") {
                                attachedMediaType = ""
                                attachedMediaUrl = ""
                                customVideoThumbnailUrl = ""
                            } else {
                                attachedMediaType = "AUDIO"
                                if (attachedMediaUrl.isBlank() || !attachedMediaUrl.endsWith(".m4a")) {
                                    attachedMediaUrl = "file:///android_asset/videos/sample_audio_1.m4a"
                                }
                            }
                        },
                        onOpenCamera = {
                            isLiveModeActive = false
                            isComposerEmojiPickerOpen = false
                            isTextCustomizationOpen = false
                            isCameraOverlayOpen = true
                        },
                        onOpenGallery = {
                            isLiveModeActive = false
                            isComposerEmojiPickerOpen = false
                            isTextCustomizationOpen = false
                            galleryPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }
                    )
                } else {
                    PostComposerStep2Settings(
                        currentUser = currentUser,
                        contentText = contentText,
                        postTitle = postTitle,
                        onPostTitleChange = { postTitle = it },
                        isTitleRequired = isTitleRequired,
                        isTitleValid = isTitleValid,
                        isLiveModeActive = isLiveModeActive,
                        liveTopicTag = liveTopicTag,
                        isMediaPost = isMediaPost,
                        isPortraitVideo = isPortraitVideo,
                        hasColoredBg = hasColoredBg,
                        attachedMediaUrl = attachedMediaUrl,
                        attachedMediaType = attachedMediaType,
                        customVideoThumbnailUrl = customVideoThumbnailUrl,
                        isTitleEmojiPickerOpen = isTitleEmojiPickerOpen,
                        onToggleTitleEmojiPicker = { isTitleEmojiPickerOpen = !isTitleEmojiPickerOpen },
                        emojiRepository = emojiRepository,
                        audienceLevel = audienceLevel,
                        onAudienceLevelChange = { audienceLevel = it },
                        postToStatus = postToStatus,
                        onPostToStatusChange = { postToStatus = it },
                        allowComments = allowComments,
                        onAllowCommentsChange = { allowComments = it },
                        allowShares = allowShares,
                        onAllowSharesChange = { allowShares = it },
                        notifyFollowers = notifyFollowers,
                        onNotifyFollowersChange = { notifyFollowers = it },
                        onBack = { isSettingsView = false },
                        onPublish = publishAction,
                        onPickCustomThumbnail = launchThumbnailPicker,
                        onClearCustomThumbnail = { customVideoThumbnailUrl = "" },
                        onTrimChanged = { trimmedUrl -> attachedMediaUrl = trimmedUrl },
                        onOpenFullScreenTrimmer = { activeEditingVideoUri = it }
                    )
                }
            }
        }
    }

    activeEditingImageUri?.let { editUri ->
        ChatImageLaboratory(
            imageUri = editUri,
            onDismiss = { activeEditingImageUri = null },
            onSendEditedImage = { editedUri, _ ->
                if (isEditingCoverInLab) customVideoThumbnailUrl = editedUri else attachedMediaUrl = editedUri
                activeEditingImageUri = null
            }
        )
    }

    activeEditingVideoUri?.let { videoUri ->
        VideoLaboratoryTrimmer(
            videoUri = videoUri,
            onDismiss = { activeEditingVideoUri = null },
            onApplyTrim = { trimmedUri, _, _ ->
                attachedMediaUrl = trimmedUri
                activeEditingVideoUri = null
            }
        )
    }

    if (isCameraOverlayOpen) {
        FullScreenPlaspamCameraDialog(
            onDismiss = { isCameraOverlayOpen = false },
            onImageSelected = { uri ->
                isCameraOverlayOpen = false
                coroutineScope.launch {
                    val localUri = withContext(Dispatchers.IO) { copyPickerUriToInternalStorage(context, uri, false) }
                    attachedMediaType = "IMAGE"
                    attachedMediaUrl = localUri
                }
            },
            onVideoCaptured = { uri, _ ->
                isCameraOverlayOpen = false
                coroutineScope.launch {
                    val localUri = withContext(Dispatchers.IO) { copyPickerUriToInternalStorage(context, uri, true) }
                    attachedMediaType = "VIDEO"
                    attachedMediaUrl = localUri
                }
            }
        )
    }
}
