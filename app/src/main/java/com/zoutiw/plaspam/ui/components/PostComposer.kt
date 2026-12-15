package com.zoutiw.plaspam.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Panorama
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import android.content.Context
import android.media.MediaMetadataRetriever
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.data.repository.EmojiRepository

/**
 * Detects whether a video is in Portrait orientation (vertical aspect ratio).
 * Handles device rotation metadata (90° / 270°) and aspect ratio calculation.
 */
fun copyPickerUriToInternalStorage(context: Context, uri: Uri, isVideo: Boolean): String {
    val raw = uri.toString()
    if (raw.startsWith("file://") ||
        raw.startsWith("http://") ||
        raw.startsWith("https://") ||
        raw.contains("chat_camera_video_", ignoreCase = true) ||
        uri.authority?.contains(context.packageName, ignoreCase = true) == true
    ) {
        return raw
    }
    return try {
        val ext = if (isVideo) "mp4" else "jpg"
        val destFile = java.io.File(context.filesDir, "plaspam_media_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        if (destFile.exists() && destFile.length() > 0L) {
            Uri.fromFile(destFile).toString()
        } else {
            raw
        }
    } catch (_: Exception) {
        raw
    }
}

fun copyAudioUriToInternalStorage(context: Context, uri: Uri): String {
    val raw = uri.toString()
    if (raw.startsWith("file://") ||
        raw.startsWith("http://") ||
        raw.startsWith("https://") ||
        uri.authority?.contains(context.packageName, ignoreCase = true) == true
    ) {
        return raw
    }
    return try {
        val destFile = java.io.File(context.filesDir, "plaspam_audio_${System.currentTimeMillis()}.m4a")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        if (destFile.exists() && destFile.length() > 0L) {
            Uri.fromFile(destFile).toString()
        } else {
            raw
        }
    } catch (_: Exception) {
        raw
    }
}

fun detectVideoOrientation(context: Context, videoUriString: String): Boolean {
    if (videoUriString.isBlank()) return false
    val strippedThumb = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(videoUriString)
    val cleanUriStr = strippedThumb.substringBefore("#")
    var retriever: MediaMetadataRetriever? = null
    return try {
        val uri = Uri.parse(cleanUriStr)
        retriever = MediaMetadataRetriever()
        when {
            cleanUriStr.startsWith("file://") -> {
                val path = uri.path
                if (!path.isNullOrBlank() && java.io.File(path).exists()) {
                    retriever.setDataSource(path)
                } else {
                    retriever.setDataSource(context, uri)
                }
            }
            cleanUriStr.startsWith("content://") || cleanUriStr.startsWith("android.resource://") -> {
                retriever.setDataSource(context, uri)
            }
            cleanUriStr.startsWith("http://") || cleanUriStr.startsWith("https://") -> {
                retriever.setDataSource(cleanUriStr, HashMap<String, String>())
            }
            else -> {
                retriever.setDataSource(context, uri)
            }
        }

        val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
        val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
        val rotationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)

        var width = widthStr?.toIntOrNull() ?: 0
        var height = heightStr?.toIntOrNull() ?: 0
        val rotation = rotationStr?.toIntOrNull() ?: 0

        if (width <= 0 || height <= 0) {
            val frame = try {
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } catch (_: Exception) {
                null
            }
            if (frame != null) {
                width = frame.width
                height = frame.height
            }
        }

        val effectiveWidth = if ((rotation == 90 || rotation == 270) && width > 0 && height > 0) height else width
        val effectiveHeight = if ((rotation == 90 || rotation == 270) && width > 0 && height > 0) width else height

        if (effectiveWidth > 0 && effectiveHeight > 0) {
            effectiveHeight > effectiveWidth
        } else {
            cleanUriStr.contains("portrait", ignoreCase = true) ||
                cleanUriStr.contains("vertical", ignoreCase = true) ||
                cleanUriStr.contains("reel", ignoreCase = true) ||
                cleanUriStr.contains("story", ignoreCase = true)
        }
    } catch (e: Exception) {
        // Fallback for keyword hints or unit tests
        cleanUriStr.contains("portrait", ignoreCase = true) ||
            cleanUriStr.contains("vertical", ignoreCase = true) ||
            cleanUriStr.contains("reel", ignoreCase = true) ||
            cleanUriStr.contains("story", ignoreCase = true)
    } finally {
        runCatching { retriever?.release() }
    }
}

/**
 * Curated Vibrant Background Gradient Presets for Studio Piblikasyon
 */
data class StudioBgPreset(
    val id: String,
    val name: String,
    val colors: List<Color>,
    val isCleanGlass: Boolean = false
)

val StudioBgGradientPresets = listOf(
    // 0. Clean 3D White Glass (Default)
    StudioBgPreset(
        id = "clean_glass",
        name = "Blan Glass",
        colors = listOf(Color.White, Color(0xFFF8FAFC)),
        isCleanGlass = true
    ),
    // 1. Jòn Lò (Luxury Gold)
    StudioBgPreset(
        id = "gold",
        name = "Jòn Lò",
        colors = listOf(Color(0xFFFFD700), Color(0xFFFFA000), Color(0xFFD4AF37))
    ),
    // 2. Jòn Klere (Vibrant Yellow)
    StudioBgPreset(
        id = "yellow",
        name = "Jòn",
        colors = listOf(Color(0xFFFFEA00), Color(0xFFFF9100))
    ),
    // 3. Blu Glow (Electric Cyan / Neon Glow)
    StudioBgPreset(
        id = "blue_glow",
        name = "Blu Glow",
        colors = listOf(Color(0xFF00E5FF), Color(0xFF0091EA), Color(0xFF0D47A1))
    ),
    // 4. Vèt (Emerald Glow)
    StudioBgPreset(
        id = "vert",
        name = "Vèt",
        colors = listOf(Color(0xFF00E676), Color(0xFF00B0FF), Color(0xFF1B5E20))
    ),
    // 5. Koulè Melanje: Woz / Mòv / Ble / Glow
    StudioBgPreset(
        id = "mix_pink_purple_blue",
        name = "Woz / Mòv / Ble / Glow",
        colors = listOf(Color(0xFFFF007F), Color(0xFF7C3AED), Color(0xFF00E5FF))
    ),
    // 6. Ble Glow / Woz
    StudioBgPreset(
        id = "blue_glow_pink",
        name = "Ble Glow / Woz",
        colors = listOf(Color(0xFF00F0FF), Color(0xFFFF1493), Color(0xFF7928CA))
    ),
    // 7. Sunset Coral (Zoranj / Wouj)
    StudioBgPreset(
        id = "sunset_coral",
        name = "Sunset Coral",
        colors = listOf(Color(0xFFFF5722), Color(0xFFFF9800), Color(0xFFFFEB3B))
    ),
    // 8. Midnight Neon (Mòv / Ble Fonse)
    StudioBgPreset(
        id = "midnight_neon",
        name = "Midnight Neon",
        colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF4F46E5))
    )
)

/**
 * Parsed styling metadata for a Text Post created in Studio Piblikasyon (Background preset, Font, Italic, Alignment).
 */
data class ParsedStudioTextPostStyle(
    val preset: StudioBgPreset,
    val presetIndex: Int,
    val hasColoredBg: Boolean,
    val fontIndex: Int,
    val fontEnum: LabTextFontStyle,
    val isItalic: Boolean,
    val textAlignCode: Int, // 0 = Start, 1 = Center, 2 = End
    val textAlign: TextAlign
)

fun encodeStudioTextPostMediaUrl(
    presetId: String,
    fontIndex: Int,
    isItalic: Boolean,
    textAlign: TextAlign
): String {
    val alignCode = when (textAlign) {
        TextAlign.Center -> 1
        TextAlign.End -> 2
        else -> 0
    }
    val italicCode = if (isItalic) 1 else 0
    return "BG_PRESET_${presetId}#font=${fontIndex}&align=${alignCode}&italic=${italicCode}"
}

fun parseStudioTextPostStyle(mediaUrl: String?): ParsedStudioTextPostStyle? {
    if (mediaUrl.isNullOrBlank() || !mediaUrl.startsWith("BG_PRESET_")) return null
    val rawPresetId = mediaUrl.removePrefix("BG_PRESET_").substringBefore("#")
    val matchedIdx = StudioBgGradientPresets.indexOfFirst { it.id.equals(rawPresetId, ignoreCase = true) }
        .let { idx ->
            if (idx >= 0) idx
            else rawPresetId.toIntOrNull()?.takeIf { it in StudioBgGradientPresets.indices } ?: 0
        }
    val preset = StudioBgGradientPresets[matchedIdx]
    val fragment = mediaUrl.substringAfter("#", "")
    var fontIdx = 0
    var alignCode = if (!preset.isCleanGlass) 1 else 0
    var italic = false
    if (fragment.isNotBlank()) {
        fragment.split("&").forEach { param ->
            val parts = param.split("=")
            if (parts.size == 2) {
                when (parts[0]) {
                    "font" -> fontIdx = parts[1].toIntOrNull() ?: 0
                    "align" -> alignCode = parts[1].toIntOrNull() ?: alignCode
                    "italic" -> italic = (parts[1] == "1" || parts[1].equals("true", ignoreCase = true))
                }
            }
        }
    }
    val fontCount = LabTextFontStyle.entries.size
    val normalizedFontIdx = ((fontIdx % fontCount) + fontCount) % fontCount
    val fontEnum = LabTextFontStyle.entries[normalizedFontIdx]
    val resolvedAlign = when (alignCode) {
        1 -> TextAlign.Center
        2 -> TextAlign.End
        else -> TextAlign.Start
    }
    return ParsedStudioTextPostStyle(
        preset = preset,
        presetIndex = matchedIdx,
        hasColoredBg = !preset.isCleanGlass,
        fontIndex = normalizedFontIdx,
        fontEnum = fontEnum,
        isItalic = italic,
        textAlignCode = alignCode,
        textAlign = resolvedAlign
    )
}

/**
 * Minimalist Edge-to-Edge Publication Studio for Plaspam
 *
 * Professional Improvements:
 * - Single full-bleed textarea container filling the sheet edge-to-edge.
 * - Zero useless bottom padding: action buttons are anchored right at the bottom inside the container.
 * - Single 3D dynamic color orb cycling 9+ vibrant gradients (Gold, Yellow, Blue Glow, Green, Multi-color mixes).
 * - Instant random/sequential font cycling across 15 bundled Google Fonts with 1 tap on the Font button.
 * - Single-tap 3-way text alignment toggle (Left, Center, Right) with matching animated icon.
 * - Modern 48.dp media preview thumbnail (10.dp rounded corners) docked on the lower left above the gallery button.
 * - Integrated Edit icon (`Icons.Default.Edit`) on media preview launching the app's general Image Laboratory (`ChatImageLaboratory`).
 * - Strictly mutually exclusive tool activations.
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

    // Navigation state: false = Full-bleed Composer, true = Settings & Publish
    var isSettingsView by remember { mutableStateOf(false) }

    // Text & Composition State
    var contentText by remember { mutableStateOf("") }
    var postTitle by remember { mutableStateOf("") }

    // Dynamic Typography State (15 fonts + style + alignment)
    var currentFontIndex by remember { mutableIntStateOf(0) }
    var currentFontStyle by remember { mutableStateOf(FontStyle.Normal) }
    var currentFontWeight by remember { mutableStateOf(FontWeight.Normal) }
    var currentTextAlign by remember { mutableStateOf(TextAlign.Start) }

    // Dynamic Background Preset State (0 = Clean Glass default, 1..N = Curated Gradients)
    var currentBgIndex by remember { mutableIntStateOf(0) }

    // Media State (Photo / Video / Audio selected from gallery or studio)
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

    // System 2: User-imported custom personalized thumbnail for video posts or Banner Cover for audio posts
    var customVideoThumbnailUrl by remember { mutableStateOf(initialCustomThumbnailUrl) }

    // Active Image & Video Laboratory editing sessions (re-using general app Image & Video Trimmer Laboratory)
    var activeEditingImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEditingCoverInLab by remember { mutableStateOf(false) }
    var activeEditingVideoUri by remember { mutableStateOf<Uri?>(null) }

    // Text Customization Sub-Bar State (hides Live & Gallery when open)
    var isTextCustomizationOpen by remember { mutableStateOf(false) }

    // Emoji System States (Ultra Pro 3D Emoji Integration)
    var isComposerEmojiPickerOpen by remember { mutableStateOf(false) }
    var isTitleEmojiPickerOpen by remember { mutableStateOf(false) }
    val emojiRepository = remember { EmojiRepository.getInstance(context) }
    val quickEmojis = remember {
        listOf("🔥", "❤️", "😂", "😍", "🙌", "👏", "🚀", "💡", "💎", "🎯", "👑", "😎", "🇭🇹", "💯", "🎉", "🏆", "🤔", "🙏")
    }

    BackHandler {
        when {
            activeEditingImageUri != null -> activeEditingImageUri = null
            activeEditingVideoUri != null -> activeEditingVideoUri = null
            isComposerEmojiPickerOpen -> isComposerEmojiPickerOpen = false
            isTitleEmojiPickerOpen -> isTitleEmojiPickerOpen = false
            isTextCustomizationOpen -> isTextCustomizationOpen = false
            isSettingsView -> isSettingsView = false
            else -> onDismiss()
        }
    }

    // Live Broadcast State
    var isLiveModeActive by remember { mutableStateOf(initialType == PostType.LIVE) }
    var liveTopicTag by remember { mutableStateOf(if (initialType == PostType.LIVE) "Teknoloji & AI" else "") }

    // Settings State
    var audienceLevel by remember { mutableStateOf("Piblik") }
    var allowComments by remember { mutableStateOf(true) }
    var allowShares by remember { mutableStateOf(true) }
    var notifyFollowers by remember { mutableStateOf(true) }
    var postToStatus by remember { mutableStateOf(false) } // Story share option deactivated by default per user request

    // Unified Gallery Picker (Supports both Photo and Video in one click, persisting to local app storage)
    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isLiveModeActive = false // Mutually exclusive
            currentBgIndex = 0 // Locked to clean white glass when media is attached
            val mime = context.contentResolver.getType(uri) ?: ""
            val isVid = mime.startsWith("video") || uri.toString().contains("video", ignoreCase = true)
            attachedMediaType = if (isVid) "VIDEO" else "IMAGE"
            customVideoThumbnailUrl = ""
            coroutineScope.launch {
                val localUriStr = withContext(Dispatchers.IO) {
                    copyPickerUriToInternalStorage(context, uri, isVid)
                }
                val detectedPortrait = if (isVid) {
                    withContext(Dispatchers.IO) {
                        detectVideoOrientation(context, localUriStr)
                    }
                } else {
                    false
                }
                isPortraitVideo = detectedPortrait
                if (detectedPortrait) {
                    postToStatus = true
                }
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

    // Dedicated Custom Thumbnail / Audio Banner Cover Picker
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

    // Dedicated Audio File Picker for Audio Posts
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

    // Automatic Portrait Video Detection & Auto-Status Routing
    LaunchedEffect(attachedMediaUrl, attachedMediaType) {
        if (attachedMediaType == "VIDEO" && attachedMediaUrl.isNotBlank()) {
            val isPortrait = withContext(Dispatchers.IO) {
                detectVideoOrientation(context, attachedMediaUrl)
            }
            isPortraitVideo = isPortrait
            if (isPortrait) {
                postToStatus = true
            }
        } else {
            isPortraitVideo = false
        }
    }

    val isMediaPost = attachedMediaUrl.isNotBlank() || attachedMediaType == "IMAGE" || attachedMediaType == "VIDEO" || attachedMediaType == "AUDIO"
    val isTitleRequired = isMediaPost && !isPortraitVideo
    val isTitleValid = !isTitleRequired || postTitle.isNotBlank()

    val canContinue = contentText.isNotBlank() || attachedMediaUrl.isNotBlank() || attachedMediaType == "AUDIO" || (isLiveModeActive && liveTopicTag.isNotBlank())

    // When media is attached, background is strictly locked to clean white glass (preset 0)
    val activePreset = if (attachedMediaUrl.isNotBlank()) StudioBgGradientPresets[0] else StudioBgGradientPresets[currentBgIndex % StudioBgGradientPresets.size]
    val hasColoredBg = !activePreset.isCleanGlass
    val canvasTextColor = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary

    val activeFontEnum = LabTextFontStyle.entries[currentFontIndex % LabTextFontStyle.entries.size]
    val activeFontFamily = remember(activeFontEnum) {
        FontFamily(Font(activeFontEnum.fontResId, activeFontEnum.fontWeight))
    }

    val publishAction = {
        if (isLiveModeActive) {
            if (liveTopicTag.isBlank()) {
                Toast.makeText(context, "⚠️ Chwazi yon kategori pou Live la!", Toast.LENGTH_LONG).show()
            } else {
                val finalTitle = postTitle.trim().ifBlank {
                    contentText.take(60).ifBlank { "${currentUser?.name ?: "Itilizatè Plaspam"} • Live $liveTopicTag" }
                }
                val normalizedTitle = normalizeInline3DEmojisForStorage(finalTitle, emojiRepository)
                val normalizedContent = normalizeInline3DEmojisForStorage(contentText, emojiRepository)

                if (onStartLiveBroadcast != null) {
                    onStartLiveBroadcast(
                        normalizedTitle,
                        normalizedContent.ifBlank { "Sesyon an dirèk sou Plaspam nan kategori $liveTopicTag!" },
                        liveTopicTag
                    )
                    onDismiss()
                } else {
                    onPublishPost(
                        normalizedTitle,
                        normalizedContent,
                        0.0,
                        liveTopicTag,
                        listOf("Plaspam", liveTopicTag.replace(" ", "")),
                        "",
                        PostType.LIVE
                    )
                    onDismiss()
                }
            }
        } else if (isPortraitVideo) {
            val finalTitle = postTitle.trim().ifBlank {
                contentText.take(50).ifBlank { "Videyo Estati Plaspam" }
            }
            val normalizedTitle = normalizeInline3DEmojisForStorage(finalTitle, emojiRepository)
            val normalizedContent = normalizeInline3DEmojisForStorage(contentText, emojiRepository)
            val finalPortraitVideoUrl = if (customVideoThumbnailUrl.isNotBlank()) {
                VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(attachedMediaUrl, customVideoThumbnailUrl)
            } else {
                attachedMediaUrl
            }
            val statusAlignIndex = when (currentTextAlign) {
                TextAlign.Start -> 1
                TextAlign.End -> 2
                else -> 0
            }

            PlaspamRepository.getInstance(context).postUsefulIdeaAsync(
                title = normalizedTitle,
                content = normalizedContent,
                mediaUrl = finalPortraitVideoUrl,
                mediaType = "VIDEO",
                backgroundGradientIndex = currentBgIndex,
                categoryBadge = "Videyo Estati",
                privacyAudience = audienceLevel,
                fontStyleIndex = currentFontIndex,
                textAlignIndex = statusAlignIndex
            )
            Toast.makeText(context, "📱 Videyo pòtrè a pibliye sou Estati w otomatikman!", Toast.LENGTH_SHORT).show()
            onDismiss()
        } else {
            if (isTitleRequired && postTitle.trim().isBlank()) {
                Toast.makeText(context, "⚠️ Tanpri mete yon tit pou foto oswa videyo w la!", Toast.LENGTH_LONG).show()
            } else {
                val finalType = when {
                    attachedMediaType == "AUDIO" -> PostType.AUDIO
                    attachedMediaType == "VIDEO" -> PostType.VIDEO
                    attachedMediaUrl.isNotBlank() -> PostType.IMAGE
                    else -> PostType.TEXT
                }
                val finalTitle = when {
                    postTitle.isNotBlank() -> postTitle.trim()
                    finalType == PostType.TEXT -> ""
                    contentText.isNotBlank() -> contentText.take(50)
                    else -> "Piblikasyon Plaspam"
                }
                val finalCategory = when {
                    finalType == PostType.AUDIO -> "Pòdkas & Odyo"
                    hasColoredBg -> "Ti Panse Enstriktif"
                    else -> "Piblikasyon Jeneral"
                }
                val baseMediaUrl = if (finalType == PostType.AUDIO) {
                    attachedMediaUrl.ifBlank { "file:///android_asset/videos/sample_audio_1.m4a" }
                } else {
                    attachedMediaUrl.ifBlank {
                        encodeStudioTextPostMediaUrl(
                            presetId = activePreset.id,
                            fontIndex = currentFontIndex,
                            isItalic = (currentFontStyle == FontStyle.Italic),
                            textAlign = currentTextAlign
                        )
                    }
                }
                val finalMediaUrl = if ((finalType == PostType.VIDEO || finalType == PostType.AUDIO) && customVideoThumbnailUrl.isNotBlank()) {
                    VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(baseMediaUrl, customVideoThumbnailUrl)
                } else {
                    baseMediaUrl
                }

                val normalizedTitle = normalizeInline3DEmojisForStorage(finalTitle, emojiRepository)
                val normalizedContent = normalizeInline3DEmojisForStorage(contentText, emojiRepository)

                onPublishPost(
                    normalizedTitle,
                    normalizedContent,
                    0.0,
                    finalCategory,
                    listOf("Plaspam", finalCategory.replace(" ", "")),
                    finalMediaUrl,
                    finalType
                )

                if (postToStatus) {
                    val statusAlignIndex = when (currentTextAlign) {
                        TextAlign.Start -> 1
                        TextAlign.End -> 2
                        else -> 0
                    }
                    val statusTitle = normalizedTitle.ifBlank {
                        if (hasColoredBg) "Ti Panse Enstriktif" else normalizedContent.take(50).ifBlank { "Ide Itil" }
                    }
                    PlaspamRepository.getInstance(context).postUsefulIdeaAsync(
                        title = statusTitle,
                        content = normalizedContent,
                        mediaUrl = finalMediaUrl.ifBlank { null },
                        mediaType = finalType.name,
                        backgroundGradientIndex = currentBgIndex,
                        categoryBadge = finalCategory,
                        privacyAudience = audienceLevel,
                        fontStyleIndex = currentFontIndex,
                        textAlignIndex = statusAlignIndex
                    )
                }

                val statusMsg = if (postToStatus) " ak Estati w" else ""
                Toast.makeText(context, "Piblikasyon afiche avèk siksè sou Plaspam$statusMsg!", Toast.LENGTH_SHORT).show()
                onDismiss()
            }
        }
    }

    val isDark = LocalIsDarkTheme.current
    val isAnyLabActive = activeEditingImageUri != null || activeEditingVideoUri != null

    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        dragHandle = {
            if (!isAnyLabActive) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp, bottom = 2.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Main Studio Content (stays visible in background at reduced alpha when lab is open)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = if (isAnyLabActive) 0.12f else 1f }
            ) {
                if (!isSettingsView) {
            // ========================================================
            // STEP 1: EDGE-TO-EDGE COMPOSER (Zero bottom dead padding)
            // ========================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 6.dp)
            ) {
                // Header Bar: [✕ Fèmen]   "Studio Piblikasyon"   [Kontinye →]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Studio Piblikasyon",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Button(
                        onClick = {
                            if (canContinue) {
                                isSettingsView = true
                            }
                        },
                        enabled = canContinue,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLiveModeActive) Color(0xFFFF1E8A) else PlaspamIndigoPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("composer_kontinye_btn")
                    ) {
                        Text(
                            text = "Kontinye",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Optional Live Topic Picker (Mutually exclusive, toggled by Live icon)
                AnimatedVisibility(
                    visible = isLiveModeActive,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF16082C),
                        border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "🎯 Sijè Live la :",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            val categories = listOf(
                                "Teknoloji & AI",
                                "Biznis & Finans",
                                "Design & Kreyativite",
                                "Kilti & Mizik",
                                "Sante & Byennèt",
                                "Deba & Sosyete"
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(categories.size) { i ->
                                    val tag = categories[i]
                                    val isSelected = liveTopicTag == tag
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) Color(0xFFFF1E8A) else Color.White.copy(alpha = 0.08f),
                                        border = BorderStroke(1.dp, if (isSelected) Color(0xFFFF1E8A) else Color.White.copy(alpha = 0.12f)),
                                        modifier = Modifier.clickable { liveTopicTag = tag }
                                    ) {
                                        Text(
                                            text = tag,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // ========================================================
                // SINGLE FULL-BLEED TEXTAREA CONTAINER
                // ========================================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .then(
                            if (hasColoredBg) {
                                Modifier.background(Brush.linearGradient(activePreset.colors))
                            } else {
                                Modifier.plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 6.dp)
                            }
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // 1. Spacious Text Input (takes available upper space, auto-expands with precise alignment)
                        val currentAlignment = when (currentTextAlign) {
                            TextAlign.Center -> Alignment.TopCenter
                            TextAlign.End -> Alignment.TopEnd
                            else -> Alignment.TopStart
                        }
                        BasicTextField(
                            value = contentText,
                            onValueChange = { contentText = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = canvasTextColor,
                                fontFamily = activeFontFamily,
                                fontStyle = currentFontStyle,
                                fontWeight = if (hasColoredBg) FontWeight.Bold else currentFontWeight,
                                fontSize = if (hasColoredBg) 18.sp else 16.sp,
                                textAlign = currentTextAlign,
                                lineHeight = 24.sp
                            ),
                            cursorBrush = SolidColor(canvasTextColor),
                            visualTransformation = remember(emojiRepository) { PuaEmojiVisualTransformation(emojiRepository) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 210.dp)
                                .testTag("composer_single_textarea"),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = currentAlignment
                                ) {
                                    if (contentText.isEmpty()) {
                                        Text(
                                            text = if (isLiveModeActive) {
                                                "Ki tèm ou pral abòde nan emisyon live ou a?..."
                                            } else if (hasColoredBg) {
                                                "Ekri yon bèl panse enstriktif ki ka ede moun reflechi yon lòt fason..."
                                            } else {
                                                "Kisa w ap panse jodi a? Pataje yon lide, analiz, oswa istwa..."
                                            },
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                color = canvasTextColor.copy(alpha = 0.65f),
                                                fontFamily = activeFontFamily,
                                                textAlign = currentTextAlign,
                                                fontSize = if (hasColoredBg) 17.sp else 16.sp
                                            ),
                                            textAlign = currentTextAlign,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = currentAlignment
                                    ) {
                                        innerTextField()
                                    }
                                }
                            }
                        )

                        // 2. Modern 48.dp Media Preview (10.dp rounded corners) positioned on lower left
                        // Directly above the gallery action button with clean calculated spacing
                        AnimatedVisibility(
                            visible = attachedMediaUrl.isNotBlank() && attachedMediaType != "AUDIO",
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("post_media_preview_48dp")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = 1.dp,
                                                color = if (hasColoredBg) Color.White.copy(alpha = 0.75f) else PlaspamIndigoPrimary.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .background(Color.Black.copy(alpha = 0.2f))
                                            .clickable {
                                                if (attachedMediaType == "VIDEO") {
                                                    activeEditingVideoUri = Uri.parse(attachedMediaUrl)
                                                } else {
                                                    isEditingCoverInLab = false
                                                    activeEditingImageUri = Uri.parse(attachedMediaUrl)
                                                }
                                            }
                                    ) {
                                        if (attachedMediaType == "VIDEO") {
                                            SmartVideoThumbnailImage(
                                                videoUrl = attachedMediaUrl,
                                                customThumbnailUrl = customVideoThumbnailUrl,
                                                contentDescription = "Preview medya",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .testTag("post_video_thumbnail_48dp")
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.35f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            AsyncImage(
                                                model = attachedMediaUrl.substringBefore("#"),
                                                contentDescription = "Preview medya",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }

                                    // Edit Badge (Opens Image Laboratory or Video Cut Laboratory)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 4.dp, y = (-4).dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (attachedMediaType == "VIDEO") Color(0xFFFF1E8A) else PlaspamIndigoPrimary)
                                            .border(1.dp, Color.White, CircleShape)
                                            .clickable {
                                                if (attachedMediaType == "VIDEO") {
                                                    activeEditingVideoUri = Uri.parse(attachedMediaUrl)
                                                } else {
                                                    isEditingCoverInLab = false
                                                    activeEditingImageUri = Uri.parse(attachedMediaUrl)
                                                }
                                            }
                                            .testTag("post_media_edit_badge_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edite kontni sa a nan laboratwa a",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                    // Remove Media Badge (clears attached photo/video)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .offset(x = (-4).dp, y = (-4).dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF334155))
                                            .border(1.dp, Color.White, CircleShape)
                                            .clickable {
                                                attachedMediaUrl = ""
                                                attachedMediaType = ""
                                                customVideoThumbnailUrl = ""
                                            }
                                            .testTag("post_media_remove_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Retire medya",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }

                                // System 2: User-imported custom personalized thumbnail button for Video Posts
                                if (attachedMediaType == "VIDEO") {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (customVideoThumbnailUrl.isNotBlank()) {
                                                PlaspamIndigoPrimary.copy(alpha = if (isDark) 0.28f else 0.14f)
                                            } else {
                                                if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (customVideoThumbnailUrl.isNotBlank()) PlaspamIndigoPrimary else PlaspamGlassTokens.CoolBorder
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    customThumbnailPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .testTag("post_custom_thumbnail_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PhotoLibrary,
                                                    contentDescription = "Enpòte minyati pèsonalize",
                                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = if (customVideoThumbnailUrl.isNotBlank()) "Minyati pèsonalize ✓" else "Minyati+",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = PlaspamGlassTokens.PrimaryIndigo
                                                )
                                            }
                                        }

                                        if (customVideoThumbnailUrl.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                                                    .clickable { customVideoThumbnailUrl = "" }
                                                    .testTag("post_custom_thumbnail_reset_btn"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Retire minyati pèsonalize",
                                                    tint = PlaspamGlassTokens.TextPrimary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }

                                        // Video Segment Trimmer Quick-Launch Pill
                                        val isSegmentTrimmed = RecordedVideoBundleHelper.hasTrimSegment(attachedMediaUrl)
                                        val trimRangeText = RecordedVideoBundleHelper.formatTrimSegmentLabel(attachedMediaUrl)
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isSegmentTrimmed) {
                                                Color(0xFFFF1E8A).copy(alpha = if (isDark) 0.28f else 0.14f)
                                            } else {
                                                if (isDark) Color(0xFF2B1020) else Color(0xFFFDF2F8)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSegmentTrimmed) Color(0xFFFF1E8A) else if (isDark) Color(0xFF831843) else Color(0xFFFBCFE8)
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    activeEditingVideoUri = Uri.parse(attachedMediaUrl)
                                                }
                                                .testTag("post_video_trim_chip_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCut,
                                                    contentDescription = "Koupe segman videyo",
                                                    tint = if (isDark) Color(0xFFF472B6) else Color(0xFFFF1E8A),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = if (isSegmentTrimmed) "✂ $trimRangeText" else "Koupe",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = if (isDark) Color(0xFFF472B6) else Color(0xFFFF1E8A)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2B. Audio Post & Banner Cover Studio Section (when attachedMediaType == "AUDIO")
                        AnimatedVisibility(
                            visible = attachedMediaType == "AUDIO",
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                                    .border(
                                        width = 1.dp,
                                        color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.30f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(10.dp)
                                    .testTag("post_audio_banner_composer_card"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Wide Banner Cover Image Preview / Selector ("yon imaj ki tankou yon banyè")
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(106.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF0F172A),
                                                    Color(0xFF1E1B4B),
                                                    Color(0xFF312E81)
                                                )
                                            )
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (customVideoThumbnailUrl.isNotBlank()) PlaspamIndigoPrimary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            customThumbnailPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("post_audio_cover_banner_preview")
                                ) {
                                    if (customVideoThumbnailUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = customVideoThumbnailUrl,
                                            contentDescription = "Kouvèti Odyo Banyè",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("post_audio_cover_banner_image")
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Black.copy(alpha = 0.15f),
                                                            Color.Black.copy(alpha = 0.55f)
                                                        )
                                                    )
                                                )
                                        )
                                        // Bottom-left Banner Cover status badge
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.Black.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Panorama,
                                                    contentDescription = null,
                                                    tint = Color(0xFF38BDF8),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "Kouvèti Banyè ✓",
                                                    color = Color.White,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // Top-right Controls: Edit in Image Lab, Change Banner, Reset Banner
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = PlaspamIndigoPrimary.copy(alpha = 0.9f),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable {
                                                        isEditingCoverInLab = true
                                                        activeEditingImageUri = Uri.parse(customVideoThumbnailUrl)
                                                    }
                                                    .testTag("post_audio_cover_edit_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Edite kouvèti banyè",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Text(
                                                        text = "Edite",
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color.Black.copy(alpha = 0.6f),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable {
                                                        customThumbnailPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                                    .testTag("post_audio_cover_picker_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PhotoLibrary,
                                                        contentDescription = "Chanje kouvèti banyè",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Text(
                                                        text = "Chanje",
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.65f))
                                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                                    .clickable { customVideoThumbnailUrl = "" }
                                                    .testTag("post_audio_cover_reset_btn"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Retire kouvèti banyè",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        // Empty Banner Cover state inviting user to add a banner cover image
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color.White.copy(alpha = 0.14f))
                                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Panorama,
                                                        contentDescription = null,
                                                        tint = Color(0xFF38BDF8),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = "Kouvèti Odyo (Imaj Banyè)",
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.5.sp
                                                        ),
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = "Ajoute yon imaj fòma banyè pou kouvèti pòs odyo a",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                        color = Color.White.copy(alpha = 0.75f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = PlaspamIndigoPrimary,
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable {
                                                        customThumbnailPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                                    .testTag("post_audio_cover_picker_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AddPhotoAlternate,
                                                        contentDescription = "Ajoute kouvèti banyè",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "Kouvèti Banyè+",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Audio Track & Import Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("post_audio_track_row"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(PlaspamIndigoPrimary.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.GraphicEq,
                                                contentDescription = null,
                                                tint = PlaspamIndigoPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = attachedAudioLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = PlaspamGlassTokens.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Kapsil Odyo Plaspam • Pare pou pibliye",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = PlaspamGlassTokens.TextSecondary
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.4f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    audioFilePickerLauncher.launch("audio/*")
                                                }
                                                .testTag("post_audio_file_picker_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Audiotrack,
                                                    contentDescription = "Enpòte fichye odyo",
                                                    tint = PlaspamIndigoPrimary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "Enpòte Odyo",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp
                                                    ),
                                                    color = PlaspamIndigoPrimary
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0))
                                                .clickable {
                                                    attachedMediaUrl = ""
                                                    attachedMediaType = ""
                                                    customVideoThumbnailUrl = ""
                                                }
                                                .testTag("post_media_remove_btn"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Retire pòs odyo",
                                                tint = PlaspamGlassTokens.TextPrimary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Embedded Single Action Bar: When text menu is open, Live & Gallery hide, taking their place in-bar!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .then(
                                    if (isTextCustomizationOpen) Modifier.testTag("post_text_customization_bar")
                                    else Modifier.testTag("post_main_action_bar")
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isTextCustomizationOpen) {
                                // ========================================================
                                // TEXT CUSTOMIZATION IN ACTION BAR (Replaces Live & Gallery)
                                // ========================================================
                                // 1. Text Button (Active Indigo state, tap to close / restore Live & Gallery)
                                IconButton(
                                    onClick = {
                                        isTextCustomizationOpen = false
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PlaspamIndigoPrimary)
                                        .testTag("post_tool_text_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TextFields,
                                        contentDescription = "Fèmen pèsonalizasyon tèks la",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // 2. Font Cycle Button
                                IconButton(
                                    onClick = {
                                        currentFontIndex = (currentFontIndex + 1) % LabTextFontStyle.entries.size
                                        if (currentFontIndex % 3 == 0) {
                                            currentFontStyle = FontStyle.Italic
                                        } else {
                                            currentFontStyle = FontStyle.Normal
                                        }
                                        Toast.makeText(
                                            context,
                                            "Polis: ${LabTextFontStyle.entries[currentFontIndex].labelKreyol}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hasColoredBg) Color.White.copy(alpha = 0.22f) else PlaspamIndigoPrimary.copy(alpha = 0.12f)
                                        )
                                        .testTag("post_tool_font_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TextFields,
                                        contentDescription = "Chanje polis tèks la",
                                        tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // 3. Alignment Toggle (Left -> Center -> Right)
                                val alignIcon = when (currentTextAlign) {
                                    TextAlign.Start -> Icons.AutoMirrored.Filled.FormatAlignLeft
                                    TextAlign.Center -> Icons.Default.FormatAlignCenter
                                    else -> Icons.AutoMirrored.Filled.FormatAlignRight
                                }
                                IconButton(
                                    onClick = {
                                        currentTextAlign = when (currentTextAlign) {
                                            TextAlign.Start -> TextAlign.Center
                                            TextAlign.Center -> TextAlign.End
                                            else -> TextAlign.Start
                                        }
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hasColoredBg) Color.White.copy(alpha = 0.22f) else PlaspamIndigoPrimary.copy(alpha = 0.12f)
                                        )
                                        .testTag("post_tool_align_btn")
                                ) {
                                    Icon(
                                        imageVector = alignIcon,
                                        contentDescription = "Pozisyon tèks la",
                                        tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // 4. 3D Color Orb (Cycles 9+ rich gradients) - Hidden when media is attached
                                if (attachedMediaUrl.isBlank()) {
                                    val nextPreset = StudioBgGradientPresets[(currentBgIndex + 1) % StudioBgGradientPresets.size]
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(nextPreset.colors))
                                            .border(
                                                width = 1.5.dp,
                                                color = if (hasColoredBg) Color.White else Color.Black.copy(alpha = 0.2f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                currentBgIndex = (currentBgIndex + 1) % StudioBgGradientPresets.size
                                                Toast.makeText(
                                                    context,
                                                    "Fon: ${StudioBgGradientPresets[currentBgIndex].name}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                            .testTag("post_tool_color_orb"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.7f))
                                        )
                                    }
                                }

                                // 5. Emoji Toggle inside Text Menu (Opens 3D Emoji Picker)
                                IconButton(
                                    onClick = {
                                        isComposerEmojiPickerOpen = !isComposerEmojiPickerOpen
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isComposerEmojiPickerOpen) PlaspamIndigoPrimary.copy(alpha = 0.25f)
                                            else (if (hasColoredBg) Color.White.copy(alpha = 0.22f) else PlaspamIndigoPrimary.copy(alpha = 0.12f))
                                        )
                                        .border(
                                            1.dp,
                                            if (isComposerEmojiPickerOpen) PlaspamIndigoPrimary else Color.Transparent,
                                            CircleShape
                                        )
                                        .testTag("post_tool_emoji_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SentimentSatisfiedAlt,
                                        contentDescription = "Emoji",
                                        tint = if (isComposerEmojiPickerOpen) PlaspamIndigoPrimary else (if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                // ========================================================
                                // DEFAULT ACTION BAR: Clean [Text] [GO LIVE] [Galeri]
                                // Emoji button now only appears when user clicks [Text]
                                // ========================================================
                                // 1. Text Button: Opens Text Customization (reveals fonts, align, color & emoji)
                                IconButton(
                                    onClick = {
                                        isLiveModeActive = false // Mutually exclusive
                                        isComposerEmojiPickerOpen = false
                                        isTextCustomizationOpen = true
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hasColoredBg) Color.White.copy(alpha = 0.2f) else PlaspamIndigoPrimary.copy(alpha = 0.08f)
                                        )
                                        .testTag("post_tool_text_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TextFields,
                                        contentDescription = "Pèsonalize tèks la",
                                        tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // 2. GO LIVE Button (Center SVG Badge with Live Radio Waves & "GO LIVE" Label)
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isLiveModeActive) Color(0xFFFF1E8A) else Color(0xFFFF1E8A).copy(alpha = 0.15f),
                                    border = BorderStroke(
                                        width = 1.2.dp,
                                        color = if (isLiveModeActive) Color.White else Color(0xFFFF1E8A).copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable {
                                            isComposerEmojiPickerOpen = false
                                            isTextCustomizationOpen = false // Mutually exclusive
                                            isLiveModeActive = !isLiveModeActive
                                            if (isLiveModeActive && liveTopicTag.isBlank()) {
                                                liveTopicTag = "Teknoloji & AI"
                                            }
                                        }
                                        .testTag("post_tool_live_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_go_live),
                                            contentDescription = "Go Live",
                                            tint = if (isLiveModeActive) Color.White else Color(0xFFFF1E8A),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "GO LIVE",
                                            color = if (isLiveModeActive) Color.White else Color(0xFFFF1E8A),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.8.sp
                                        )
                                    }
                                }

                                // 3. Audio Post Mode Button (Creates an Audio Capsule Post + Banner Cover)
                                IconButton(
                                    onClick = {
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
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (attachedMediaType == "AUDIO") PlaspamIndigoPrimary.copy(alpha = 0.25f)
                                            else (if (hasColoredBg) Color.White.copy(alpha = 0.2f) else PlaspamIndigoPrimary.copy(alpha = 0.08f))
                                        )
                                        .border(
                                            width = if (attachedMediaType == "AUDIO") 1.dp else 0.dp,
                                            color = if (attachedMediaType == "AUDIO") PlaspamIndigoPrimary else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .testTag("post_tool_audio_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = "Pòs Odyo",
                                        tint = if (attachedMediaType == "AUDIO") PlaspamIndigoPrimary else (if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // 4. Gallery Photo/Video Picker Button
                                IconButton(
                                    onClick = {
                                        isLiveModeActive = false // Mutually exclusive
                                        isComposerEmojiPickerOpen = false
                                        isTextCustomizationOpen = false // Mutually exclusive
                                        galleryPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                        )
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (attachedMediaUrl.isNotBlank() && attachedMediaType != "AUDIO") PlaspamIndigoPrimary.copy(alpha = 0.25f)
                                            else (if (hasColoredBg) Color.White.copy(alpha = 0.2f) else PlaspamIndigoPrimary.copy(alpha = 0.08f))
                                        )
                                        .testTag("post_tool_gallery_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = "Galeri",
                                        tint = if (attachedMediaUrl.isNotBlank() && attachedMediaType != "AUDIO") PlaspamIndigoPrimary else (if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Full 3D Emoji Picker for Main Textarea
                AnimatedVisibility(
                    visible = isComposerEmojiPickerOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("post_composer_emoji_picker")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                RoundedCornerShape(20.dp)
                            )
                    ) {
                        Plaspam3DEmojiPicker(
                            onEmojiSelected = { emojiItem ->
                                contentText = insertInline3DEmojiInText(contentText, emojiItem, emojiRepository)
                            },
                            onLegacyEmojiSelected = { unicodeEmoji ->
                                contentText += unicodeEmoji
                            },
                            onBackspaceClick = {
                                if (contentText.isNotEmpty()) {
                                    contentText = deleteLastGraphemeOr3DEmoji(contentText, emojiRepository)
                                }
                            }
                        )
                    }
                }
            }
        } else {
            // ========================================================
            // STEP 2: PROFESSIONAL POST SETTINGS SCREEN (FLAT & SLEEK)
            // ========================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                // Header with Back Arrow, Title & Final Publish Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isSettingsView = false },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("post_settings_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Tounen",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Anviwònman Piblikasyon",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Button(
                        onClick = publishAction,
                        enabled = isTitleValid,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLiveModeActive) Color(0xFFFF1E8A) else PlaspamIndigoPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("publish_final_header_btn")
                    ) {
                        Text(
                            text = if (isPortraitVideo) "Pibliye sou estati w" else (if (isLiveModeActive) "Difize" else "Pibliye"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                    thickness = 0.8.dp
                )

                // Flat Full-Bleed Author & Title Section (touching edges, no bulky card border)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Author Info Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            AsyncImage(
                                model = currentUser?.avatarUrl.orEmpty(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isLiveModeActive) "Live • $liveTopicTag" else (currentUser?.name ?: "Itilizatè Plaspam"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        attachedMediaType == "AUDIO" -> "Pòs Odyo • Kapsil Sonò"
                                        isMediaPost -> if (attachedMediaType == "VIDEO") (if (isPortraitVideo) "Videyo (Pòtrè • Estati)" else "Videyo") else "Foto"
                                        hasColoredBg -> "Ti Panse Enstriktif"
                                        else -> "Tèks"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (attachedMediaUrl.isNotBlank()) {
                            if (attachedMediaType == "AUDIO") {
                                if (customVideoThumbnailUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = customVideoThumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(60.dp)
                                            .height(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .testTag("step2_media_preview_40dp")
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .width(60.dp)
                                            .height(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF0F172A))
                                            .testTag("step2_media_preview_40dp"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.GraphicEq,
                                            contentDescription = null,
                                            tint = Color(0xFF38BDF8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else if (attachedMediaType == "VIDEO") {
                                SmartVideoThumbnailImage(
                                    videoUrl = attachedMediaUrl,
                                    customThumbnailUrl = customVideoThumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .testTag("step2_media_preview_40dp")
                                )
                            } else {
                                AsyncImage(
                                    model = attachedMediaUrl.substringBefore("#"),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .testTag("step2_media_preview_40dp")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Title Input Field with crisp 3D emoji transformation
                    OutlinedTextField(
                        value = postTitle,
                        onValueChange = { postTitle = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_title_input"),
                        label = {
                            Text(
                                text = if (isTitleRequired) "Tit piblikasyon an *" else "Tit piblikasyon an (Opsyonèl)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        placeholder = {
                            Text(
                                text = if (isTitleRequired) "Tape yon bèl tit pou kontni sa a..." else "Ajoute yon tit si w vle...",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                            )
                        },
                        visualTransformation = remember(emojiRepository) { PuaEmojiVisualTransformation(emojiRepository) },
                        isError = isTitleRequired && postTitle.isBlank(),
                        supportingText = {
                            if (isTitleRequired) {
                                Text(
                                    text = if (postTitle.isBlank()) "⚠️ Tit obligatwa pou pibliye foto oswa videyo" else "Tit valide",
                                    color = if (postTitle.isBlank()) Color(0xFFFF5252) else Color(0xFF10B981),
                                    fontSize = 11.sp
                                )
                            } else {
                                Text(
                                    text = "Opsyonèl — si w pa mete l, n ap sèvi ak tèks ou a",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { isTitleEmojiPickerOpen = !isTitleEmojiPickerOpen },
                                modifier = Modifier.testTag("post_title_emoji_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SentimentSatisfiedAlt,
                                    contentDescription = "Ajoute emoji nan tit la",
                                    tint = if (isTitleEmojiPickerOpen) PlaspamIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isTitleRequired && postTitle.isBlank()) Color(0xFFFF5252) else PlaspamIndigoPrimary,
                            unfocusedBorderColor = if (isTitleRequired && postTitle.isBlank()) Color(0xFFFF5252).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        )
                    )

                    // System 2: Dedicated Custom Thumbnail Import Section for Video Posts in Step 2
                    if (attachedMediaType == "VIDEO" && attachedMediaUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (customVideoThumbnailUrl.isNotBlank()) {
                                    PlaspamIndigoPrimary.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("step2_video_thumbnail_section")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(72.dp)
                                            .height(46.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .border(
                                                1.dp,
                                                PlaspamIndigoPrimary.copy(alpha = 0.45f),
                                                RoundedCornerShape(9.dp)
                                            )
                                            .testTag("step2_video_thumbnail_preview")
                                    ) {
                                        SmartVideoThumbnailImage(
                                            videoUrl = attachedMediaUrl,
                                            customThumbnailUrl = customVideoThumbnailUrl,
                                            contentDescription = "Minyati videyo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = "Minyati Videyo",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (customVideoThumbnailUrl.isNotBlank()) {
                                                "Minyati pèsonalize enpòte"
                                            } else {
                                                "Minyati videyo otomatik"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = if (customVideoThumbnailUrl.isNotBlank()) {
                                                Color(0xFF10B981)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                customThumbnailPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("step2_custom_thumbnail_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PhotoLibrary,
                                                contentDescription = null,
                                                tint = PlaspamIndigoPrimary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (customVideoThumbnailUrl.isNotBlank()) "Chanje" else "Enpòte minyati",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = PlaspamIndigoPrimary
                                            )
                                        }
                                    }

                                    if (customVideoThumbnailUrl.isNotBlank()) {
                                        IconButton(
                                            onClick = { customVideoThumbnailUrl = "" },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .testTag("step2_custom_thumbnail_reset_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Retire minyati pèsonalize",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Inline Media3 ExoPlayer Video Segment Trimming UI Component
                        FeedVideoTrimmerCard(
                            videoUrl = attachedMediaUrl,
                            customThumbnailUrl = customVideoThumbnailUrl,
                            onTrimChanged = { trimmedUri, _, _ ->
                                attachedMediaUrl = trimmedUri
                            },
                            onOpenFullScreenTrimmer = {
                                activeEditingVideoUri = Uri.parse(attachedMediaUrl)
                            }
                        )
                    }

                    // Dedicated Audio Banner Cover Section in Step 2 (for Audio Posts)
                    if (attachedMediaType == "AUDIO") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (customVideoThumbnailUrl.isNotBlank()) {
                                    PlaspamIndigoPrimary.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("step2_audio_cover_section")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Wide Banner Cover Preview inside Step 2
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF0F172A),
                                                    Color(0xFF1E1B4B),
                                                    Color(0xFF312E81)
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            PlaspamIndigoPrimary.copy(alpha = 0.45f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            customThumbnailPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("step2_audio_cover_banner_preview")
                                ) {
                                    if (customVideoThumbnailUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = customVideoThumbnailUrl,
                                            contentDescription = "Kouvèti Odyo Banyè",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Panorama,
                                                contentDescription = null,
                                                tint = Color(0xFF38BDF8),
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Klike pou ajoute yon kouvèti fòma banyè",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = Color.White.copy(alpha = 0.9f)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Kouvèti Odyo (Imaj Banyè)",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (customVideoThumbnailUrl.isNotBlank()) {
                                                "Kouvèti banyè pèsonalize enpòte"
                                            } else {
                                                "Fòma banyè panoramik pou kapsil odyo a"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = if (customVideoThumbnailUrl.isNotBlank()) {
                                                Color(0xFF10B981)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.4f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    customThumbnailPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .testTag("step2_audio_cover_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Panorama,
                                                    contentDescription = null,
                                                    tint = PlaspamIndigoPrimary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = if (customVideoThumbnailUrl.isNotBlank()) "Chanje Kouvèti" else "Enpòte Kouvèti",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = PlaspamIndigoPrimary
                                                )
                                            }
                                        }

                                        if (customVideoThumbnailUrl.isNotBlank()) {
                                            IconButton(
                                                onClick = { customVideoThumbnailUrl = "" },
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("step2_audio_cover_reset_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Retire kouvèti banyè",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Expandable 3D Emoji Picker for Post Title (preserves Plaspam3DEmojiPicker style as requested)
                    AnimatedVisibility(
                        visible = isTitleEmojiPickerOpen,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("post_title_emoji_picker")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                    RoundedCornerShape(14.dp)
                                )
                        ) {
                            Plaspam3DEmojiPicker(
                                onEmojiSelected = { emojiItem ->
                                    postTitle = insertInline3DEmojiInText(postTitle, emojiItem, emojiRepository)
                                },
                                onLegacyEmojiSelected = { unicodeEmoji ->
                                    postTitle += unicodeEmoji
                                },
                                onBackspaceClick = {
                                    if (postTitle.isNotEmpty()) {
                                        postTitle = deleteLastGraphemeOr3DEmoji(postTitle, emojiRepository)
                                    }
                                }
                            )
                        }
                    }

                    if (contentText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = contentText,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                    thickness = 0.8.dp
                )

                // 1. Post Visibility (Flat Section)
                SettingsSectionCard(
                    title = "Vizibilite Piblikasyon an",
                    subtitle = if (isPortraitVideo) "Fòma pòtrè: pibliye sou estati sèlman" else "Chwazi kiyès ki ka wè pòs sa a sou Plaspam",
                    icon = Icons.Default.Public
                ) {
                    if (isPortraitVideo) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, PlaspamIndigoPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoStories,
                                    contentDescription = null,
                                    tint = PlaspamIndigoPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Estati Sèlman (Fòma Pòtrè)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Opsyon Feed la dezaktive pou videyo pòtrè sa a pou li afiche kòrèkteman sou Estati.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            VisibilityOptionCard(
                                title = "Piblik (Tout Moun)",
                                description = "Nenpòt moun sou Plaspam ka wè piblikasyon sa a",
                                icon = Icons.Default.Public,
                                isSelected = audienceLevel == "Piblik",
                                onClick = { audienceLevel = "Piblik" }
                            )

                            VisibilityOptionCard(
                                title = "Zanmi Sèlman (Followers)",
                                description = "Sèlman moun k ap swiv ou ka wè l",
                                icon = Icons.Default.People,
                                isSelected = audienceLevel == "Zanmi",
                                onClick = { audienceLevel = "Zanmi" }
                            )

                            VisibilityOptionCard(
                                title = "Prive (Ou Menm Sèlman)",
                                description = "Se ou menm sèlman ki gen aksè a pòs sa a",
                                icon = Icons.Default.Lock,
                                isSelected = audienceLevel == "Prive",
                                onClick = { audienceLevel = "Prive" }
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                    thickness = 0.8.dp
                )

                // 2. Status Cross-posting (24h story) (Flat Section)
                SettingsSectionCard(
                    title = "Estati Plaspam (24h Story)",
                    subtitle = if (isPortraitVideo) "Aktive otomatikman pou videyo pòtrè" else "Pibliye kontni an tou kòm istwa pou 24 èdtan",
                    icon = Icons.Default.AutoStories
                ) {
                    SettingsToggleRow(
                        title = "Pibliye tou nan Estati mwen",
                        subtitle = if (isPortraitVideo) "Obligatwa pou videyo fòma pòtrè" else "Maksimize vizibilite pami kontak ou yo",
                        checked = postToStatus || isPortraitVideo,
                        enabled = !isPortraitVideo,
                        onCheckedChange = { if (!isPortraitVideo) postToStatus = it }
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                    thickness = 0.8.dp
                )

                // 3. Permissions & Interactions (Flat Section)
                SettingsSectionCard(
                    title = "Aksè & Entèraksyon",
                    subtitle = "Jere kòmantè ak pataj",
                    icon = Icons.Default.Security
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SettingsToggleRow(
                            title = "Pèmèt kòmantè sou piblikasyon an",
                            checked = allowComments,
                            onCheckedChange = { allowComments = it }
                        )

                        SettingsToggleRow(
                            title = "Pèmèt moun reposte oswa pataje",
                            checked = allowShares,
                            onCheckedChange = { allowShares = it }
                        )

                        SettingsToggleRow(
                            title = "Voye notifikasyon bay abòne yo",
                            checked = notifyFollowers,
                            onCheckedChange = { notifyFollowers = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 4. Large Primary Publish Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Button(
                        onClick = publishAction,
                        enabled = isTitleValid,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLiveModeActive) Color(0xFFFF1E8A) else PlaspamIndigoPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("publish_post_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPortraitVideo) "Pibliye sou estati w" else (if (isLiveModeActive) "Difize Live Kounye a" else "Pibliye Piblikasyon an"),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        )
                    }
                }
            }

        }
    }

    // Full-screen Chat Image Laboratory modal for editing the attached image or Audio Banner Cover
    val activeLabUri = activeEditingImageUri
    if (activeLabUri != null) {
        ChatImageLaboratory(
            imageUri = activeLabUri,
            onDismiss = {
                activeEditingImageUri = null
                isEditingCoverInLab = false
            },
            onSendEditedImage = { editedUri, _ ->
                if (isEditingCoverInLab) {
                    customVideoThumbnailUrl = editedUri
                    isEditingCoverInLab = false
                    Toast.makeText(context, "Kouvèti banyè a modifye avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
                } else {
                    attachedMediaUrl = editedUri
                    Toast.makeText(context, "Imaj modifye avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
                }
                activeEditingImageUri = null
            }
        )
    }

    // Full-screen Video Laboratory Trimmer modal for editing/cutting the attached video (keeping studio in background)
    val activeVideoUri = activeEditingVideoUri
    if (activeVideoUri != null) {
        VideoLaboratoryTrimmer(
            videoUri = activeVideoUri,
            onDismiss = { activeEditingVideoUri = null },
            onApplyTrim = { trimmedUri, startMs, endMs ->
                attachedMediaUrl = trimmedUri
                activeEditingVideoUri = null
                Toast.makeText(context, "Videyo koupe avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
}
}

/**
 * Reusable Card for Visibility selection option (Public, Friends, Private)
 */
@Composable
private fun VisibilityOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Reusable Card container for Settings sections (Flat & sleek, touching edges)
 */
@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

/**
 * Reusable Toggle Switch Row for Settings
 */
@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PlaspamIndigoPrimary
            )
        )
    }
}
