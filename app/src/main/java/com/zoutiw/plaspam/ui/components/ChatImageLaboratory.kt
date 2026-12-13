package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.content.Intent
import android.media.ExifInterface
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.FontRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Tool modes for the single-row top header in the Private Chat Image Laboratory.
 */
enum class ImageLabToolMode {
    NONE,
    CROP_FREE,
    STICKER,
    TEXT,
    BRUSH
}

/**
 * Bundled Google Font styles for text overlays in the Image Laboratory.
 */
enum class LabTextFontStyle(
    val id: String,
    val labelKreyol: String,
    @FontRes val fontResId: Int,
    val fontWeight: FontWeight
) {
    MODERN(
        id = "modern",
        labelKreyol = "Modèn",
        fontResId = R.font.montserrat,
        fontWeight = FontWeight.ExtraBold
    ),
    CLASSIC(
        id = "classic",
        labelKreyol = "Klasik",
        fontResId = R.font.playfair_display,
        fontWeight = FontWeight.Bold
    ),
    SCRIPT(
        id = "script",
        labelKreyol = "Kreyatif",
        fontResId = R.font.pacifico,
        fontWeight = FontWeight.Normal
    ),
    POSTER(
        id = "poster",
        labelKreyol = "Afich",
        fontResId = R.font.bungee,
        fontWeight = FontWeight.Normal
    ),
    MONO(
        id = "mono",
        labelKreyol = "Kòd",
        fontResId = R.font.roboto_mono,
        fontWeight = FontWeight.Bold
    ),
    ELEGANT(
        id = "elegant",
        labelKreyol = "Elegans",
        fontResId = R.font.cinzel,
        fontWeight = FontWeight.Bold
    ),
    CALLIGRAPHY(
        id = "calligraphy",
        labelKreyol = "Kaligrafi",
        fontResId = R.font.dancing_script,
        fontWeight = FontWeight.Bold
    ),
    COMIC(
        id = "comic",
        labelKreyol = "Komik",
        fontResId = R.font.bangers,
        fontWeight = FontWeight.Normal
    ),
    EDITORIAL(
        id = "editorial",
        labelKreyol = "Jounal",
        fontResId = R.font.abril_fatface,
        fontWeight = FontWeight.Normal
    ),
    FUTURISTIC(
        id = "futuristic",
        labelKreyol = "Fiti",
        fontResId = R.font.orbitron,
        fontWeight = FontWeight.Bold
    ),
    MARKER(
        id = "marker",
        labelKreyol = "Makè",
        fontResId = R.font.permanent_marker,
        fontWeight = FontWeight.Normal
    ),
    SOFT(
        id = "soft",
        labelKreyol = "Dous",
        fontResId = R.font.quicksand,
        fontWeight = FontWeight.Bold
    ),
    IMPACT(
        id = "impact",
        labelKreyol = "Enpak",
        fontResId = R.font.anton,
        fontWeight = FontWeight.Normal
    ),
    HANDWRITTEN(
        id = "handwritten",
        labelKreyol = "Plim",
        fontResId = R.font.caveat,
        fontWeight = FontWeight.Bold
    ),
    RETRO(
        id = "retro",
        labelKreyol = "Retro",
        fontResId = R.font.righteous,
        fontWeight = FontWeight.Normal
    );

    fun toComposeFontFamily(): FontFamily = FontFamily(Font(fontResId, fontWeight))
}

/**
 * Normalized free-form crop rectangle (0f..1f relative to displayed image bounds).
 */
data class CropRectNormalized(
    val left: Float = 0.0f,
    val top: Float = 0.0f,
    val right: Float = 1.0f,
    val bottom: Float = 1.0f
) {
    val isFullImage: Boolean
        get() = left <= 0.005f && top <= 0.005f && right >= 0.995f && bottom >= 0.995f
}

/**
 * Freehand brush stroke recorded in normalized (0f..1f) image coordinates so it maps
 * accurately onto the final exported Bitmap regardless of screen resolution.
 */
data class LabBrushStroke(
    val normalizedPoints: List<Offset>,
    val color: Color,
    val strokeWidthNormalized: Float = 0.012f
)

/**
 * Interactive overlay item (either a 3D Plaspam Sticker/Emoji or Colored Text with Font)
 * positioned in normalized (0f..1f) coordinates over the centered image.
 */
data class LabOverlayItem(
    val id: Long,
    val isSticker: Boolean,
    val stickerAssetPath: String = "",
    val stickerName: String = "",
    val text: String = "",
    val textColor: Color = Color.White,
    val fontStyle: LabTextFontStyle = LabTextFontStyle.MODERN,
    val centerXNormalized: Float = 0.5f,
    val centerYNormalized: Float = 0.5f,
    val scale: Float = 1f,
    val rotationDegrees: Float = 0f
)

/**
 * Immutable snapshot of the Image Laboratory state for Undo / Redo operations.
 */
private data class LabHistorySnapshot(
    val bitmap: Bitmap?,
    val cropRect: CropRectNormalized,
    val brushStrokes: List<LabBrushStroke>,
    val overlayItems: List<LabOverlayItem>
)

/**
 * Per-image state when the user selects multiple images inside the Image Laboratory
 * using the left-side Gallery-Plus button (`image_lab_add_more_images_btn`).
 */
private data class LabQueuedImageEntry(
    val uri: Uri,
    val bitmap: Bitmap?,
    val cropRect: CropRectNormalized = CropRectNormalized(),
    val brushStrokes: List<LabBrushStroke> = emptyList(),
    val overlayItems: List<LabOverlayItem> = emptyList()
)

private val LAB_COLOR_PALETTE = listOf(
    Color(0xFF5145E5), // Primary Indigo
    Color(0xFFFF2D95), // Highlight Pink
    Color(0xFF7C3AED), // Secondary Violet
    Color(0xFFFFFFFF), // Pure White
    Color(0xFF111827), // Obsidian Black
    Color(0xFF10B981), // Emerald
    Color(0xFFF59E0B), // Amber Gold
    Color(0xFFEF4444), // Vivid Red
    Color(0xFF06B6D4)  // Cyan
)

/**
 * Backgroundless, ultra-clean 3D Glassmorphism Image Laboratory for Private Chat.
 *
 * Capabilities:
 * 1. Top Header Row: Single clean row of 3D Glass Orb buttons — Close [✕] on the left,
 *    Delete Selected Item [🗑] (when an item is selected), Undo [↶] / Redo [↷],
 *    and [Crop Free], [Stikè 3D], [Aa], [Kreyon] on the right.
 * 2. Tap or Double-Tap to Edit Text, Change Text Color & Change Font (`LabTextFontStyle`):
 *    Tapping any placed text overlay selects it and opens the inline text editor with
 *    live color and font family switching (`Modèn`, `Klasik`, `Kreyatif`, `Afich`, `Kòd`).
 * 3. Individual Item Removal: Users can remove any specific text or sticker via its corner `✕`
 *    badge, the Delete button in the text editor/header, or by dragging it to the bottom trash zone.
 * 4. Unified App Message Composer Bar: Uses the exact same 3D Glassmorphism message input dock
 *    as the general chat, with a left-side Gallery Plus icon (`image_lab_add_more_images_btn`)
 *    inside the caption input capsule so the user can add more images to the batch before sending.
 */
@Composable
fun ChatImageLaboratory(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onSendEditedImage: (editedImageUri: String, caption: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val emojiRepository = remember {
        EmojiRepository.getInstance(context).apply { attachContextIfNeeded(context) }
    }
    val availableStickers = remember(emojiRepository) {
        emojiRepository.getUniqueEmojis().take(48)
    }

    val initialDecodedBmp = remember(imageUri) {
        decodeUriPreservingOrientation(context, imageUri)
    }
    var workingBitmap by remember(imageUri) {
        mutableStateOf<Bitmap?>(initialDecodedBmp)
    }

    // Multi-image batch queue (starts with the initial image; user can add more via left-side Gallery+ button)
    val imageQueue = remember(imageUri) {
        mutableStateListOf(
            LabQueuedImageEntry(
                uri = imageUri,
                bitmap = initialDecodedBmp
            )
        )
    }
    var activeQueueIndex by remember(imageUri) { mutableIntStateOf(0) }

    var activeTool by remember { mutableStateOf(ImageLabToolMode.NONE) }
    var selectedColor by remember { mutableStateOf(LAB_COLOR_PALETTE[0]) }
    var selectedFontStyle by remember { mutableStateOf(LabTextFontStyle.MODERN) }
    var captionText by remember { mutableStateOf("") }
    var labEmojiSheetOpen by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    // Free-form crop normalized coordinates (0f..1f)
    var cropRect by remember { mutableStateOf(CropRectNormalized()) }

    // Freehand brush strokes & active stroke points
    val brushStrokes = remember { mutableStateListOf<LabBrushStroke>() }
    val activeStrokePoints = remember { mutableStateListOf<Offset>() }

    // Placed 3D Stickers and Colored Text overlays
    val overlayItems = remember { mutableStateListOf<LabOverlayItem>() }
    var nextOverlayId by remember { mutableIntStateOf(1) }

    // Currently selected overlay item ID (for 1-tap individual removal or editing)
    var selectedOverlayId by remember { mutableStateOf<Long?>(null) }

    // Inline text entry state when TEXT tool is active (supports creating new or tap/double-tap editing existing)
    var pendingOverlayText by remember { mutableStateOf("") }
    var editingOverlayId by remember { mutableStateOf<Long?>(null) }

    // Drag-to-trash state when moving an overlay item
    var draggingOverlayId by remember { mutableStateOf<Long?>(null) }
    var isHoveringTrashZone by remember { mutableStateOf(false) }

    // Undo / Redo History Stacks
    val undoStack = remember { mutableStateListOf<LabHistorySnapshot>() }
    val redoStack = remember { mutableStateListOf<LabHistorySnapshot>() }

    // Save current active image's edits back into imageQueue[activeQueueIndex]
    val syncCurrentToQueue: () -> Unit = {
        if (activeQueueIndex in imageQueue.indices) {
            val currentEntry = imageQueue[activeQueueIndex]
            imageQueue[activeQueueIndex] = currentEntry.copy(
                bitmap = workingBitmap,
                cropRect = cropRect,
                brushStrokes = brushStrokes.toList(),
                overlayItems = overlayItems.toList()
            )
        }
    }

    val switchActiveQueueImage: (Int) -> Unit = { targetIndex ->
        if (targetIndex in imageQueue.indices && targetIndex != activeQueueIndex) {
            syncCurrentToQueue()
            activeQueueIndex = targetIndex
            val nextEntry = imageQueue[targetIndex]
            workingBitmap = nextEntry.bitmap ?: decodeUriPreservingOrientation(context, nextEntry.uri)
            cropRect = nextEntry.cropRect
            brushStrokes.clear()
            brushStrokes.addAll(nextEntry.brushStrokes)
            overlayItems.clear()
            overlayItems.addAll(nextEntry.overlayItems)
            selectedOverlayId = null
            editingOverlayId = null
            pendingOverlayText = ""
            undoStack.clear()
            redoStack.clear()
        }
    }

    // Multi-Photo Picker Launcher triggered by the left-side Gallery Plus icon inside the caption bar
    val addMoreImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            syncCurrentToQueue()
            uris.forEach { pickedUri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        pickedUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
                val decoded = decodeUriPreservingOrientation(context, pickedUri)
                imageQueue.add(
                    LabQueuedImageEntry(
                        uri = pickedUri,
                        bitmap = decoded
                    )
                )
            }
            // Automatically focus the newly added image so the user sees it immediately
            switchActiveQueueImage(imageQueue.lastIndex)
        }
    }

    val captureSnapshot: () -> LabHistorySnapshot = {
        LabHistorySnapshot(
            bitmap = workingBitmap,
            cropRect = cropRect,
            brushStrokes = brushStrokes.toList(),
            overlayItems = overlayItems.toList()
        )
    }

    val recordUndoState: () -> Unit = {
        undoStack.add(captureSnapshot())
        if (undoStack.size > 30) {
            undoStack.removeAt(0)
        }
        redoStack.clear()
    }

    val restoreSnapshot: (LabHistorySnapshot) -> Unit = { snap ->
        workingBitmap = snap.bitmap
        cropRect = snap.cropRect
        brushStrokes.clear()
        brushStrokes.addAll(snap.brushStrokes)
        overlayItems.clear()
        overlayItems.addAll(snap.overlayItems)
        if (selectedOverlayId != null && overlayItems.none { it.id == selectedOverlayId }) {
            selectedOverlayId = null
        }
    }

    val performUndo: () -> Unit = {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.removeAt(undoStack.lastIndex)
            redoStack.add(captureSnapshot())
            restoreSnapshot(previous)
        }
    }

    val performRedo: () -> Unit = {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.lastIndex)
            undoStack.add(captureSnapshot())
            restoreSnapshot(next)
        }
    }

    // Remove a single specific overlay item by ID (preserving all other edits)
    val removeSpecificOverlayById: (Long) -> Unit = { targetId ->
        val idx = overlayItems.indexOfFirst { it.id == targetId }
        if (idx >= 0) {
            recordUndoState()
            overlayItems.removeAt(idx)
            if (selectedOverlayId == targetId) selectedOverlayId = null
            if (editingOverlayId == targetId) {
                editingOverlayId = null
                pendingOverlayText = ""
                if (activeTool == ImageLabToolMode.TEXT) {
                    activeTool = ImageLabToolMode.NONE
                }
            }
        }
    }

    // Decode bitmap asynchronously if needed
    LaunchedEffect(imageUri) {
        if (workingBitmap == null) {
            workingBitmap = withContext(Dispatchers.IO) {
                decodeUriPreservingOrientation(context, imageUri)
            }
        }
    }

    // Helper to commit the current free-form crop directly to the working Bitmap
    val applyCurrentFreeCrop: () -> Unit = {
        val currentBmp = workingBitmap
        if (currentBmp != null && !cropRect.isFullImage) {
            val w = currentBmp.width
            val h = currentBmp.height
            val x = (cropRect.left * w).roundToInt().coerceIn(0, (w - 1).coerceAtLeast(0))
            val y = (cropRect.top * h).roundToInt().coerceIn(0, (h - 1).coerceAtLeast(0))
            val cropW = ((cropRect.right - cropRect.left) * w).roundToInt().coerceIn(1, (w - x).coerceAtLeast(1))
            val cropH = ((cropRect.bottom - cropRect.top) * h).roundToInt().coerceIn(1, (h - y).coerceAtLeast(1))
            try {
                recordUndoState()
                workingBitmap = Bitmap.createBitmap(currentBmp, x, y, cropW, cropH)
                cropRect = CropRectNormalized()
            } catch (_: Exception) {
                cropRect = CropRectNormalized()
            }
        }
    }

    // Helper to commit pending text (new or edited via tap / double-tap)
    val commitPendingTextOverlay: () -> Unit = {
        val trimmed = pendingOverlayText.trim()
        val targetEditId = editingOverlayId
        if (targetEditId != null) {
            val existingIdx = overlayItems.indexOfFirst { it.id == targetEditId }
            if (existingIdx >= 0) {
                recordUndoState()
                if (trimmed.isNotEmpty()) {
                    overlayItems[existingIdx] = overlayItems[existingIdx].copy(
                        text = trimmed,
                        textColor = selectedColor,
                        fontStyle = selectedFontStyle
                    )
                    selectedOverlayId = targetEditId
                } else {
                    overlayItems.removeAt(existingIdx)
                    if (selectedOverlayId == targetEditId) selectedOverlayId = null
                }
            }
        } else if (trimmed.isNotEmpty()) {
            recordUndoState()
            val newId = (nextOverlayId++).toLong()
            overlayItems.add(
                LabOverlayItem(
                    id = newId,
                    isSticker = false,
                    text = trimmed,
                    textColor = selectedColor,
                    fontStyle = selectedFontStyle,
                    centerXNormalized = 0.5f,
                    centerYNormalized = (0.38f + (overlayItems.size % 4) * 0.12f).coerceIn(0.20f, 0.78f)
                )
            )
            selectedOverlayId = newId
        }
        pendingOverlayText = ""
        editingOverlayId = null
    }

    BackHandler {
        when {
            labEmojiSheetOpen -> labEmojiSheetOpen = false
            activeTool != ImageLabToolMode.NONE -> {
                if (activeTool == ImageLabToolMode.CROP_FREE) {
                    cropRect = CropRectNormalized()
                } else if (activeTool == ImageLabToolMode.TEXT) {
                    pendingOverlayText = ""
                    editingOverlayId = null
                }
                activeTool = ImageLabToolMode.NONE
            }
            selectedOverlayId != null -> selectedOverlayId = null
            else -> onDismiss()
        }
    }

    // Backgroundless overlay container: subtle frosted glass veil over the chat without any heavy box
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.82f))
            .pointerInput(Unit) {
                detectTapGestures {
                    selectedOverlayId = null
                    labEmojiSheetOpen = false
                    if (activeTool == ImageLabToolMode.STICKER) {
                        activeTool = ImageLabToolMode.NONE
                    }
                }
            }
            .testTag("chat_image_laboratory_root")
    ) {
        // Subtle ambient backdrop blur layer so the chat beneath feels like frosted glass
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(18.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // =========================================================================
            // ZONE 1: TOP HEADER — SINGLE CLEAN ROW OF 3D GLASS ORB BUTTONS (NO TITLE)
            // =========================================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_lab_header_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Close button [✕] on the left
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .plaspam3DGlassOrb(elevation = 6.dp, isActive = false)
                            .clickable { onDismiss() }
                            .testTag("image_lab_close_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    // Single clean row of tools on the right:
                    // [🗑 (if item selected)] [↶] [↷] [Crop Free] [Stikè 3D] [Aa] [Kreyon]
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Delete Selected Item Button (removes ONLY the currently selected text/sticker)
                        val activeTargetId = editingOverlayId ?: selectedOverlayId
                        if (activeTargetId != null) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .plaspam3DGlassOrb(
                                        elevation = 5.dp,
                                        isActive = false,
                                        tint = Color(0xFFFFE4E6)
                                    )
                                    .clickable {
                                        removeSpecificOverlayById(activeTargetId)
                                    }
                                    .testTag("image_lab_delete_selected_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Retire eleman sa a",
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Undo Button
                        val canUndo = undoStack.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .alpha(if (canUndo) 1f else 0.42f)
                                .plaspam3DGlassOrb(elevation = if (canUndo) 5.dp else 2.dp, isActive = false)
                                .clickable(enabled = canUndo) { performUndo() }
                                .testTag("image_lab_undo_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Anile dènye aksyon (Undo)",
                                tint = PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Redo Button
                        val canRedo = redoStack.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .alpha(if (canRedo) 1f else 0.42f)
                                .plaspam3DGlassOrb(elevation = if (canRedo) 5.dp else 2.dp, isActive = false)
                                .clickable(enabled = canRedo) { performRedo() }
                                .testTag("image_lab_redo_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Refè aksyon (Redo)",
                                tint = PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // 1. Free Crop Button
                        val isCropActive = activeTool == ImageLabToolMode.CROP_FREE
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .plaspam3DGlassOrb(elevation = 6.dp, isActive = isCropActive)
                                .clickable {
                                    labEmojiSheetOpen = false
                                    if (isCropActive) {
                                        applyCurrentFreeCrop()
                                        activeTool = ImageLabToolMode.NONE
                                    } else {
                                        if (cropRect.isFullImage) {
                                            cropRect = CropRectNormalized(
                                                left = 0.06f,
                                                top = 0.06f,
                                                right = 0.94f,
                                                bottom = 0.94f
                                            )
                                        }
                                        activeTool = ImageLabToolMode.CROP_FREE
                                    }
                                }
                                .testTag("image_lab_crop_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCropActive) Icons.Default.Check else Icons.Default.Crop,
                                contentDescription = "Rekadre imaj la libman",
                                tint = if (isCropActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // 2. 3D Sticker / Emoji Button
                        val isStickerActive = activeTool == ImageLabToolMode.STICKER
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .plaspam3DGlassOrb(elevation = 6.dp, isActive = isStickerActive)
                                .clickable {
                                    labEmojiSheetOpen = false
                                    if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                                    activeTool = if (isStickerActive) ImageLabToolMode.NONE else ImageLabToolMode.STICKER
                                }
                                .testTag("image_lab_sticker_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEmotions,
                                contentDescription = "Ajoute stikè 3D",
                                tint = if (isStickerActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // 3. Colored Text & Font (Aa) Button
                        val isTextActive = activeTool == ImageLabToolMode.TEXT
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .plaspam3DGlassOrb(elevation = 6.dp, isActive = isTextActive)
                                .clickable {
                                    labEmojiSheetOpen = false
                                    if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                                    if (isTextActive) {
                                        commitPendingTextOverlay()
                                        activeTool = ImageLabToolMode.NONE
                                    } else {
                                        editingOverlayId = null
                                        pendingOverlayText = ""
                                        activeTool = ImageLabToolMode.TEXT
                                    }
                                }
                                .testTag("image_lab_text_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Title,
                                contentDescription = "Ekri tèks sou imaj la",
                                tint = if (isTextActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // 4. Freehand Brush (Kreyon) Button
                        val isBrushActive = activeTool == ImageLabToolMode.BRUSH
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .plaspam3DGlassOrb(elevation = 6.dp, isActive = isBrushActive)
                                .clickable {
                                    labEmojiSheetOpen = false
                                    if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                                    activeTool = if (isBrushActive) ImageLabToolMode.NONE else ImageLabToolMode.BRUSH
                                }
                                .testTag("image_lab_brush_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Brush,
                                contentDescription = "Desinen ak kreyon",
                                tint = if (isBrushActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Slim floating Color Palette + Font Switcher when TEXT or BRUSH is active (or when a text item is selected)
                val selectedTextOverlay = overlayItems.firstOrNull { it.id == selectedOverlayId && !it.isSticker }
                val showColorAndFontControls = activeTool == ImageLabToolMode.BRUSH ||
                    activeTool == ImageLabToolMode.TEXT ||
                    selectedTextOverlay != null

                AnimatedVisibility(
                    visible = showColorAndFontControls,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Color Dots Row (updates pending text/brush OR live selected text overlay!)
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("image_lab_color_strip"),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            items(LAB_COLOR_PALETTE) { colorItem ->
                                val activeColor = selectedTextOverlay?.textColor ?: selectedColor
                                val isSelected = activeColor == colorItem
                                val hexIdx = LAB_COLOR_PALETTE.indexOf(colorItem)
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 30.dp else 24.dp)
                                        .shadow(4.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(colorItem, CircleShape)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.2.dp,
                                            color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            selectedColor = colorItem
                                            // Live update if a text overlay is currently selected or being edited
                                            val targetId = editingOverlayId ?: selectedOverlayId
                                            if (targetId != null) {
                                                val idx = overlayItems.indexOfFirst { it.id == targetId && !it.isSticker }
                                                if (idx >= 0 && overlayItems[idx].textColor != colorItem) {
                                                    recordUndoState()
                                                    overlayItems[idx] = overlayItems[idx].copy(textColor = colorItem)
                                                }
                                            }
                                        }
                                        .testTag("image_lab_color_dot_$hexIdx")
                                )
                            }
                        }

                        // Font Switcher Strip (shown when TEXT tool is active OR when a placed text overlay is selected)
                        if (activeTool == ImageLabToolMode.TEXT || selectedTextOverlay != null) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("image_lab_font_strip"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                items(LabTextFontStyle.entries) { fontOption ->
                                    val currentFont = selectedTextOverlay?.fontStyle ?: selectedFontStyle
                                    val isFontSelected = currentFont == fontOption
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isFontSelected) {
                                                    Modifier.plaspam3DGlossyPill(
                                                        cornerRadius = 16.dp,
                                                        elevation = 5.dp,
                                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                                    )
                                                } else {
                                                    Modifier.plaspam3DFrostedWhitePill(
                                                        cornerRadius = 16.dp,
                                                        elevation = 3.dp
                                                    )
                                                }
                                            )
                                            .clickable {
                                                selectedFontStyle = fontOption
                                                val targetId = editingOverlayId ?: selectedOverlayId
                                                if (targetId != null) {
                                                    val idx = overlayItems.indexOfFirst { it.id == targetId && !it.isSticker }
                                                    if (idx >= 0 && overlayItems[idx].fontStyle != fontOption) {
                                                        recordUndoState()
                                                        overlayItems[idx] = overlayItems[idx].copy(fontStyle = fontOption)
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("image_lab_font_chip_${fontOption.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fontOption.labelKreyol,
                                            fontFamily = fontOption.toComposeFontFamily(),
                                            fontWeight = fontOption.fontWeight,
                                            fontSize = 13.sp,
                                            color = if (isFontSelected) Color.White else PlaspamGlassTokens.TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // ZONE 2: CENTERED IMAGE STAGE (BACKGROUNDLESS, UPRIGHT ASPECT RATIO)
            // =========================================================================
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("image_lab_center_stage"),
                contentAlignment = Alignment.Center
            ) {
                val bmp = workingBitmap
                if (bmp != null) {
                    val density = LocalDensity.current
                    val containerWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                    val containerHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                    val bmpRatio = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
                    val containerRatio = containerWidthPx / containerHeightPx

                    val displayedWidthPx = if (bmpRatio > containerRatio) {
                        containerWidthPx
                    } else {
                        containerHeightPx * bmpRatio
                    }
                    val displayedHeightPx = if (bmpRatio > containerRatio) {
                        containerWidthPx / bmpRatio
                    } else {
                        containerHeightPx
                    }

                    val displayedWidthDp = with(density) { displayedWidthPx.toDp() }
                    val displayedHeightDp = with(density) { displayedHeightPx.toDp() }

                    val latestActiveTool by rememberUpdatedState(activeTool)
                    val latestSelectedId by rememberUpdatedState(selectedOverlayId)

                    Box(
                        modifier = Modifier
                            .size(width = displayedWidthDp, height = displayedHeightDp)
                            .pointerInput(displayedWidthPx, displayedHeightPx) {
                                // Full-stage 2-finger pinch-to-zoom & rotate anywhere on the image canvas
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    var recordedUndoForPinch = false
                                    do {
                                        val event = awaitPointerEvent()
                                        val pressedCount = event.changes.count { it.pressed }
                                        val toolNow = latestActiveTool
                                        if (pressedCount >= 2 &&
                                            toolNow != ImageLabToolMode.CROP_FREE &&
                                            toolNow != ImageLabToolMode.BRUSH &&
                                            overlayItems.isNotEmpty()
                                        ) {
                                            val targetId = latestSelectedId ?: overlayItems.last().id
                                            val targetIdx = overlayItems.indexOfFirst { it.id == targetId }
                                            if (targetIdx >= 0) {
                                                val rawZoom = event.calculateZoom()
                                                val rawRotation = event.calculateRotation()
                                                val rawPan = event.calculatePan()
                                                val smoothZoom = 1f + (rawZoom - 1f) * 0.92f
                                                if (abs(smoothZoom - 1f) > 0.002f || abs(rawRotation) > 0.15f || rawPan != Offset.Zero) {
                                                    if (!recordedUndoForPinch) {
                                                        recordUndoState()
                                                        recordedUndoForPinch = true
                                                    }
                                                    selectedOverlayId = targetId
                                                    val current = overlayItems[targetIdx]
                                                    val updatedScale = (current.scale * smoothZoom).coerceIn(0.35f, 4.5f)
                                                    val updatedRotation = if (abs(rawRotation) > 0.15f) {
                                                        current.rotationDegrees + rawRotation * 0.9f
                                                    } else {
                                                        current.rotationDegrees
                                                    }
                                                    val updatedX = (current.centerXNormalized + (rawPan.x / displayedWidthPx)).coerceIn(0.05f, 0.95f)
                                                    val updatedY = (current.centerYNormalized + (rawPan.y / displayedHeightPx)).coerceIn(0.05f, 0.96f)
                                                    overlayItems[targetIdx] = current.copy(
                                                        centerXNormalized = updatedX,
                                                        centerYNormalized = updatedY,
                                                        scale = updatedScale,
                                                        rotationDegrees = updatedRotation
                                                    )
                                                    event.changes.forEach { change ->
                                                        if (change.positionChanged()) {
                                                            change.consume()
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } while (event.changes.any { it.pressed })
                                }
                            }
                            .testTag("image_lab_canvas_box")
                    ) {
                        // 1. Centered Source/Working Image (never rotated into landscape!)
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Imaj nan laboratwa",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        // 2. Freehand Brush Drawing Canvas Layer
                        val latestSelectedColor by rememberUpdatedState(selectedColor)
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (activeTool == ImageLabToolMode.BRUSH) {
                                        Modifier.pointerInput(Unit) {
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    activeStrokePoints.clear()
                                                    activeStrokePoints.add(
                                                        Offset(
                                                            x = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f),
                                                            y = (offset.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                                        )
                                                    )
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    activeStrokePoints.add(
                                                        Offset(
                                                            x = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f),
                                                            y = (change.position.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                                        )
                                                    )
                                                },
                                                onDragEnd = {
                                                    if (activeStrokePoints.isNotEmpty()) {
                                                        recordUndoState()
                                                        brushStrokes.add(
                                                            LabBrushStroke(
                                                                normalizedPoints = activeStrokePoints.toList(),
                                                                color = latestSelectedColor
                                                            )
                                                        )
                                                        activeStrokePoints.clear()
                                                    }
                                                },
                                                onDragCancel = {
                                                    activeStrokePoints.clear()
                                                }
                                            )
                                        }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            val drawStrokePath = { points: List<Offset>, strokeColor: Color, strokeWidthNorm: Float ->
                                if (points.size == 1) {
                                    val pt = points.first()
                                    drawCircle(
                                        color = strokeColor,
                                        radius = (min(size.width, size.height) * strokeWidthNorm) * 0.6f,
                                        center = Offset(pt.x * size.width, pt.y * size.height)
                                    )
                                } else if (points.size > 1) {
                                    val path = Path().apply {
                                        val first = points.first()
                                        moveTo(first.x * size.width, first.y * size.height)
                                        for (i in 1 until points.size) {
                                            val pt = points[i]
                                            lineTo(pt.x * size.width, pt.y * size.height)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = strokeColor,
                                        style = Stroke(
                                            width = min(size.width, size.height) * strokeWidthNorm,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }

                            brushStrokes.forEach { stroke ->
                                drawStrokePath(stroke.normalizedPoints, stroke.color, stroke.strokeWidthNormalized)
                            }
                            if (activeStrokePoints.isNotEmpty()) {
                                drawStrokePath(activeStrokePoints, latestSelectedColor, 0.012f)
                            }
                        }

                        // 3. Interactive 3D Stickers & Colored Text Overlays
                        // Supports Single-Tap or Double-Tap to Edit Text, Color/Font change, Individual Delete, and Smooth Drag/Zoom/Rotate
                        overlayItems.forEach { item ->
                            val itemOffsetX = (item.centerXNormalized * displayedWidthPx).roundToInt()
                            val itemOffsetY = (item.centerYNormalized * displayedHeightPx).roundToInt()
                            val isSelected = selectedOverlayId == item.id

                            val openEditForThisText: () -> Unit = {
                                val latestItem = overlayItems.firstOrNull { it.id == item.id } ?: item
                                selectedOverlayId = latestItem.id
                                if (!latestItem.isSticker) {
                                    if (editingOverlayId != latestItem.id || activeTool != ImageLabToolMode.TEXT) {
                                        editingOverlayId = latestItem.id
                                        pendingOverlayText = latestItem.text
                                        selectedColor = latestItem.textColor
                                        selectedFontStyle = latestItem.fontStyle
                                        activeTool = ImageLabToolMode.TEXT
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = itemOffsetX - with(density) { 48.dp.roundToPx() },
                                            y = itemOffsetY - with(density) { 42.dp.roundToPx() }
                                        )
                                    }
                                    .pointerInput(item.id, displayedWidthPx, displayedHeightPx) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            var recordedUndoForGesture = false
                                            var didMove = false
                                            do {
                                                val event = awaitPointerEvent()
                                                val pointerCount = event.changes.count { it.pressed }
                                                val canceled = event.changes.any { it.isConsumed }
                                                // Single-finger drag is handled here in untransformed space; 2-finger pinch is handled smoothly by the stage
                                                if (!canceled && pointerCount == 1) {
                                                    val panChange = event.calculatePan()
                                                    if (panChange != Offset.Zero) {
                                                        val currentIdx = overlayItems.indexOfFirst { it.id == item.id }
                                                        if (currentIdx >= 0) {
                                                            if (!recordedUndoForGesture) {
                                                                recordUndoState()
                                                                recordedUndoForGesture = true
                                                            }
                                                            didMove = true
                                                            selectedOverlayId = item.id
                                                            draggingOverlayId = item.id
                                                            val current = overlayItems[currentIdx]
                                                            val newX = (current.centerXNormalized + (panChange.x / displayedWidthPx)).coerceIn(0.05f, 0.95f)
                                                            val newY = (current.centerYNormalized + (panChange.y / displayedHeightPx)).coerceIn(0.05f, 0.96f)
                                                            isHoveringTrashZone = newY >= 0.87f && abs(newX - 0.5f) <= 0.24f
                                                            overlayItems[currentIdx] = current.copy(
                                                                centerXNormalized = newX,
                                                                centerYNormalized = newY
                                                            )
                                                        }
                                                        event.changes.forEach { change ->
                                                            if (change.positionChanged()) {
                                                                change.consume()
                                                            }
                                                        }
                                                    }
                                                }
                                            } while (event.changes.any { it.pressed })

                                            if (didMove) {
                                                if (isHoveringTrashZone) {
                                                    val idx = overlayItems.indexOfFirst { it.id == item.id }
                                                    if (idx >= 0) {
                                                        overlayItems.removeAt(idx)
                                                        if (selectedOverlayId == item.id) selectedOverlayId = null
                                                    }
                                                }
                                                draggingOverlayId = null
                                                isHoveringTrashZone = false
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = item.scale
                                        scaleY = item.scale
                                        rotationZ = item.rotationDegrees
                                    },
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isSelected) {
                                                    Modifier
                                                        .border(
                                                            width = 1.2.dp,
                                                            color = Color.White.copy(alpha = 0.85f),
                                                            shape = RoundedCornerShape(14.dp)
                                                        )
                                                        .padding(6.dp)
                                                } else {
                                                    Modifier.padding(6.dp)
                                                }
                                            )
                                            .clickable {
                                                openEditForThisText()
                                            }
                                            .testTag("image_lab_overlay_${item.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (item.isSticker) {
                                            Plaspam3DEmojiImage(
                                                filePath = item.stickerAssetPath,
                                                contentDescription = item.stickerName,
                                                size = 76.dp,
                                                eagerInlineLoad = true
                                            )
                                        } else {
                                            Text(
                                                text = item.text,
                                                fontFamily = item.fontStyle.toComposeFontFamily(),
                                                fontWeight = item.fontStyle.fontWeight,
                                                fontSize = 24.sp,
                                                color = item.textColor,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .background(
                                                        Color.Black.copy(alpha = 0.24f),
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    // Individual Delete Badge (`✕`) next to the selected item (non-overlapping touch target)
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .shadow(4.dp, CircleShape)
                                                .background(Color(0xFFE11D48), CircleShape)
                                                .border(1.2.dp, Color.White, CircleShape)
                                                .clickable {
                                                    removeSpecificOverlayById(item.id)
                                                }
                                                .testTag("image_lab_delete_overlay_${item.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Retire eleman sa a",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Drag-to-Trash Pill at bottom center of the image stage while dragging an item
                        androidx.compose.animation.AnimatedVisibility(
                            visible = draggingOverlayId != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .shadow(6.dp, RoundedCornerShape(20.dp))
                                    .background(
                                        if (isHoveringTrashZone) Color(0xFFE11D48) else Color(0xCC111827),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Glise pou retire",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isHoveringTrashZone) "Lage pou retire l" else "Glise isit pou retire",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // 4. Silky-Smooth Interactive Free-Form Crop Overlay (`CROP_FREE` mode)
                        if (activeTool == ImageLabToolMode.CROP_FREE) {
                            FreeFormCropOverlay(
                                cropRect = cropRect,
                                onCropRectChange = { updated -> cropRect = updated },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("image_lab_crop_overlay")
                            )
                        }
                    }
                }

                // Inline Text Input Overlay when TEXT (`Aa`) tool is active (New or Tap / Double-Tap Edit)
                if (activeTool == ImageLabToolMode.TEXT) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                            .fillMaxWidth(0.90f)
                            .plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 10.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { /* consume taps inside editor box */ }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("image_lab_text_overlay_box")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (pendingOverlayText.isEmpty()) {
                                    Text(
                                        text = if (editingOverlayId != null) "Modifye tèks la..." else "Ekri sou imaj la...",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = PlaspamGlassTokens.TextSecondary
                                        )
                                    )
                                }
                                BasicTextField(
                                    value = pendingOverlayText,
                                    onValueChange = { pendingOverlayText = it },
                                    textStyle = TextStyle(
                                        color = if (selectedColor == Color.White) PlaspamGlassTokens.PrimaryIndigo else selectedColor,
                                        fontFamily = selectedFontStyle.toComposeFontFamily(),
                                        fontSize = 19.sp,
                                        fontWeight = selectedFontStyle.fontWeight
                                    ),
                                    cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("image_lab_text_overlay_input")
                                )
                            }

                            // If editing an existing text overlay, show a 1-tap Delete button right inside the editor!
                            val currentEditId = editingOverlayId
                            if (currentEditId != null) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .plaspam3DGlassOrb(
                                            elevation = 4.dp,
                                            isActive = false,
                                            tint = Color(0xFFFFE4E6)
                                        )
                                        .clickable {
                                            removeSpecificOverlayById(currentEditId)
                                        }
                                        .testTag("image_lab_text_delete_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Retire tèks sa a",
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .plaspam3DGlossyPill(cornerRadius = 19.dp, elevation = 4.dp)
                                    .clickable {
                                        commitPendingTextOverlay()
                                        activeTool = ImageLabToolMode.NONE
                                    }
                                    .testTag("image_lab_text_confirm_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Mete tèks la",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Floating 3D Sticker & Emoji Picker Card when STICKER tool is active
                if (activeTool == ImageLabToolMode.STICKER) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .heightIn(max = 230.dp)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .plaspamWhiteGlassCard(cornerRadius = 24.dp, elevation = 10.dp)
                            .padding(12.dp)
                            .testTag("image_lab_sticker_sheet")
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 56.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(availableStickers, key = { it.id }) { emojiItem ->
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            recordUndoState()
                                            val newId = (nextOverlayId++).toLong()
                                            overlayItems.add(
                                                LabOverlayItem(
                                                    id = newId,
                                                    isSticker = true,
                                                    stickerAssetPath = emojiItem.filePath,
                                                    stickerName = emojiItem.name,
                                                    centerXNormalized = 0.5f,
                                                    centerYNormalized = 0.5f,
                                                    scale = 1.15f
                                                )
                                            )
                                            selectedOverlayId = newId
                                            activeTool = ImageLabToolMode.NONE
                                        }
                                        .testTag("image_lab_sticker_item_${emojiItem.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Plaspam3DEmojiImage(
                                        filePath = emojiItem.filePath,
                                        contentDescription = emojiItem.name,
                                        size = 46.dp,
                                        eagerInlineLoad = true
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // ZONE 3: GENERAL APP 3D GLASSMORPHISM MESSAGE COMPOSER DOCK (GALLERY+ ON LEFT + CAPTION + 3D EMOJI + SEND)
            // =========================================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("image_lab_bottom_bar")
            ) {
                // Multi-Image Batch Thumbnail Strip (visible when >1 image is selected)
                AnimatedVisibility(
                    visible = imageQueue.size > 1,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("image_lab_multi_thumb_strip"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(imageQueue) { index, item ->
                            val isSelectedThumb = index == activeQueueIndex
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.85f))
                                    .border(
                                        width = if (isSelectedThumb) 2.2.dp else 1.dp,
                                        color = if (isSelectedThumb) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.CoolBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        switchActiveQueueImage(index)
                                    }
                                    .testTag("image_lab_queue_thumb_$index")
                            ) {
                                AsyncImage(
                                    model = item.uri,
                                    contentDescription = "Imaj ${index + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (imageQueue.size > 1) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp)
                                            .size(16.dp)
                                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                            .clickable {
                                                if (imageQueue.size > 1) {
                                                    imageQueue.removeAt(index)
                                                    val safeIdx = activeQueueIndex.coerceIn(0, imageQueue.lastIndex)
                                                    activeQueueIndex = safeIdx
                                                    val activeEntry = imageQueue[safeIdx]
                                                    workingBitmap = activeEntry.bitmap
                                                    cropRect = activeEntry.cropRect
                                                    brushStrokes.clear()
                                                    brushStrokes.addAll(activeEntry.brushStrokes)
                                                    overlayItems.clear()
                                                    overlayItems.addAll(activeEntry.overlayItems)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Retire imaj",
                                            tint = Color.White,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                    // Subtle backdrop blur inside the composer dock matching the general chat input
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Auto-expanding Translucent White 3D Glass TextField with Gallery-Plus button on the LEFT and 3D Emoji button on the RIGHT
                        val inputCapsuleShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp, max = 120.dp)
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
                                    .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                // Left-Side Gallery Plus Button inside the caption input capsule (allows selecting additional images)
                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 1.dp)
                                        .size(28.dp)
                                        .plaspam3DGlassOrb(
                                            elevation = 2.dp,
                                            isActive = imageQueue.size > 1
                                        )
                                        .clickable {
                                            keyboardController?.hide()
                                            labEmojiSheetOpen = false
                                            try {
                                                addMoreImagesLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            } catch (_: Exception) {}
                                        }
                                        .testTag("image_lab_add_more_images_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "Ajoute lòt imaj nan galeri a",
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .pointerInput(labEmojiSheetOpen) {
                                            if (labEmojiSheetOpen) {
                                                awaitEachGesture {
                                                    awaitFirstDown(requireUnconsumed = false)
                                                    labEmojiSheetOpen = false
                                                }
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Inline3DEmojiInputField(
                                        value = captionText,
                                        onValueChange = { captionText = it },
                                        placeholderText = "Tape yon mesaj...",
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            color = PlaspamGlassTokens.TextPrimary
                                        ),
                                        cursorColor = PlaspamGlassTokens.PrimaryIndigo,
                                        maxLines = 6,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("image_lab_caption_input")
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Emoji / Sticker 3D Glass Orb Button inside the input capsule on the right
                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 1.dp)
                                        .size(28.dp)
                                        .plaspam3DGlassOrb(elevation = 2.dp, isActive = labEmojiSheetOpen)
                                        .clickable {
                                            keyboardController?.hide()
                                            labEmojiSheetOpen = !labEmojiSheetOpen
                                        }
                                        .testTag("image_lab_emoji_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEmotions,
                                        contentDescription = "Emoji 3D",
                                        tint = if (labEmojiSheetOpen) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.SecondaryViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // 3D Glossy Violet-Blue Send Button matching the general chat composer
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 19.dp,
                                    elevation = 6.dp,
                                    gradient = PlaspamGlassTokens.BrandVioletGradient
                                )
                                .clickable(enabled = !isExporting) {
                                    if (isExporting) return@clickable
                                    isExporting = true
                                    labEmojiSheetOpen = false
                                    if (activeTool == ImageLabToolMode.TEXT || pendingOverlayText.isNotBlank()) {
                                        commitPendingTextOverlay()
                                    }
                                    if (activeTool == ImageLabToolMode.CROP_FREE) {
                                        applyCurrentFreeCrop()
                                    }
                                    syncCurrentToQueue()

                                    val normalizedCaption = normalizeInline3DEmojisForStorage(
                                        captionText.trim(),
                                        emojiRepository
                                    )

                                    val entriesToSend = imageQueue.toList()
                                    entriesToSend.forEachIndexed { idx, entry ->
                                        val exportedUriString = exportEditedLabBitmap(
                                            context = context,
                                            fallbackUri = entry.uri,
                                            baseBitmap = entry.bitmap,
                                            brushStrokes = entry.brushStrokes,
                                            overlays = entry.overlayItems
                                        )
                                        val itemCaption = if (idx == entriesToSend.lastIndex) {
                                            normalizedCaption
                                        } else {
                                            ""
                                        }
                                        onSendEditedImage(exportedUriString, itemCaption)
                                    }
                                    isExporting = false
                                }
                                .testTag("image_lab_send_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Voye imaj la",
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // General App 3D Emoji Sheet when Emoji button in caption composer is toggled
                AnimatedVisibility(
                    visible = labEmojiSheetOpen,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Plaspam3DEmojiPicker(
                        onEmojiSelected = { emojiItem ->
                            captionText = insertInline3DEmojiInText(captionText, emojiItem, emojiRepository)
                        },
                        onBackspaceClick = {
                            if (captionText.isNotEmpty()) {
                                captionText = deleteLastGraphemeOr3DEmoji(captionText)
                            }
                        }
                    )
                }
            }
        }
    }
}

private const val CROP_HANDLE_NONE = 0
private const val CROP_HANDLE_TL = 1
private const val CROP_HANDLE_TR = 2
private const val CROP_HANDLE_BL = 3
private const val CROP_HANDLE_BR = 4
private const val CROP_HANDLE_TOP = 5
private const val CROP_HANDLE_BOTTOM = 6
private const val CROP_HANDLE_LEFT = 7
private const val CROP_HANDLE_RIGHT = 8
private const val CROP_HANDLE_MOVE = 9

/**
 * Silky-smooth, zero-jitter Free-Form Crop (`Crop Free`) overlay directly on the centered image.
 * Supports 4 corners, 4 edges, and interior pan with pixel-accurate touch targets and live state accumulation.
 */
@Composable
private fun FreeFormCropOverlay(
    cropRect: CropRectNormalized,
    onCropRectChange: (CropRectNormalized) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestCropRect by rememberUpdatedState(cropRect)
    val latestOnCropChange by rememberUpdatedState(onCropRectChange)

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                val minSpan = 0.12f
                val cornerTouchRadiusPx = 38.dp.toPx()
                val edgeTouchRadiusPx = 28.dp.toPx()

                var activeHandle = CROP_HANDLE_NONE
                var liveRect = latestCropRect

                detectDragGestures(
                    onDragStart = { startOffset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        liveRect = latestCropRect

                        val leftPx = liveRect.left * w
                        val topPx = liveRect.top * h
                        val rightPx = liveRect.right * w
                        val bottomPx = liveRect.bottom * h

                        val distTL = hypot(startOffset.x - leftPx, startOffset.y - topPx)
                        val distTR = hypot(startOffset.x - rightPx, startOffset.y - topPx)
                        val distBL = hypot(startOffset.x - leftPx, startOffset.y - bottomPx)
                        val distBR = hypot(startOffset.x - rightPx, startOffset.y - bottomPx)

                        val minCornerDist = minOf(distTL, distTR, distBL, distBR)

                        activeHandle = when {
                            minCornerDist <= cornerTouchRadiusPx -> {
                                when (minCornerDist) {
                                    distTL -> CROP_HANDLE_TL
                                    distTR -> CROP_HANDLE_TR
                                    distBL -> CROP_HANDLE_BL
                                    else -> CROP_HANDLE_BR
                                }
                            }
                            abs(startOffset.y - topPx) <= edgeTouchRadiusPx && startOffset.x in leftPx..rightPx -> CROP_HANDLE_TOP
                            abs(startOffset.y - bottomPx) <= edgeTouchRadiusPx && startOffset.x in leftPx..rightPx -> CROP_HANDLE_BOTTOM
                            abs(startOffset.x - leftPx) <= edgeTouchRadiusPx && startOffset.y in topPx..bottomPx -> CROP_HANDLE_LEFT
                            abs(startOffset.x - rightPx) <= edgeTouchRadiusPx && startOffset.y in topPx..bottomPx -> CROP_HANDLE_RIGHT
                            startOffset.x in leftPx..rightPx && startOffset.y in topPx..bottomPx -> CROP_HANDLE_MOVE
                            else -> CROP_HANDLE_NONE
                        }
                    },
                    onDrag = { change, dragAmount ->
                        if (activeHandle == CROP_HANDLE_NONE) return@detectDragGestures
                        change.consume()

                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val dx = dragAmount.x / w
                        val dy = dragAmount.y / h

                        liveRect = when (activeHandle) {
                            CROP_HANDLE_TL -> {
                                val newLeft = (liveRect.left + dx).coerceIn(0f, liveRect.right - minSpan)
                                val newTop = (liveRect.top + dy).coerceIn(0f, liveRect.bottom - minSpan)
                                liveRect.copy(left = newLeft, top = newTop)
                            }
                            CROP_HANDLE_TR -> {
                                val newRight = (liveRect.right + dx).coerceIn(liveRect.left + minSpan, 1f)
                                val newTop = (liveRect.top + dy).coerceIn(0f, liveRect.bottom - minSpan)
                                liveRect.copy(right = newRight, top = newTop)
                            }
                            CROP_HANDLE_BL -> {
                                val newLeft = (liveRect.left + dx).coerceIn(0f, liveRect.right - minSpan)
                                val newBottom = (liveRect.bottom + dy).coerceIn(liveRect.top + minSpan, 1f)
                                liveRect.copy(left = newLeft, bottom = newBottom)
                            }
                            CROP_HANDLE_BR -> {
                                val newRight = (liveRect.right + dx).coerceIn(liveRect.left + minSpan, 1f)
                                val newBottom = (liveRect.bottom + dy).coerceIn(liveRect.top + minSpan, 1f)
                                liveRect.copy(right = newRight, bottom = newBottom)
                            }
                            CROP_HANDLE_TOP -> {
                                val newTop = (liveRect.top + dy).coerceIn(0f, liveRect.bottom - minSpan)
                                liveRect.copy(top = newTop)
                            }
                            CROP_HANDLE_BOTTOM -> {
                                val newBottom = (liveRect.bottom + dy).coerceIn(liveRect.top + minSpan, 1f)
                                liveRect.copy(bottom = newBottom)
                            }
                            CROP_HANDLE_LEFT -> {
                                val newLeft = (liveRect.left + dx).coerceIn(0f, liveRect.right - minSpan)
                                liveRect.copy(left = newLeft)
                            }
                            CROP_HANDLE_RIGHT -> {
                                val newRight = (liveRect.right + dx).coerceIn(liveRect.left + minSpan, 1f)
                                liveRect.copy(right = newRight)
                            }
                            CROP_HANDLE_MOVE -> {
                                val widthSpan = liveRect.right - liveRect.left
                                val heightSpan = liveRect.bottom - liveRect.top
                                val newLeft = (liveRect.left + dx).coerceIn(0f, 1f - widthSpan)
                                val newTop = (liveRect.top + dy).coerceIn(0f, 1f - heightSpan)
                                CropRectNormalized(
                                    left = newLeft,
                                    top = newTop,
                                    right = newLeft + widthSpan,
                                    bottom = newTop + heightSpan
                                )
                            }
                            else -> liveRect
                        }
                        latestOnCropChange(liveRect)
                    },
                    onDragEnd = { activeHandle = CROP_HANDLE_NONE },
                    onDragCancel = { activeHandle = CROP_HANDLE_NONE }
                )
            }
    ) {
        val leftPx = cropRect.left * size.width
        val topPx = cropRect.top * size.height
        val rightPx = cropRect.right * size.width
        val bottomPx = cropRect.bottom * size.height
        val cropW = (rightPx - leftPx).coerceAtLeast(1f)
        val cropH = (bottomPx - topPx).coerceAtLeast(1f)

        // Subtle dim outside the crop area
        val dimColor = Color.Black.copy(alpha = 0.38f)
        drawRect(color = dimColor, topLeft = Offset(0f, 0f), size = Size(size.width, topPx))
        drawRect(color = dimColor, topLeft = Offset(0f, bottomPx), size = Size(size.width, size.height - bottomPx))
        drawRect(color = dimColor, topLeft = Offset(0f, topPx), size = Size(leftPx, cropH))
        drawRect(color = dimColor, topLeft = Offset(rightPx, topPx), size = Size(size.width - rightPx, cropH))

        // Crisp 3D Glass Crop Border + Rule-of-Thirds Grid
        drawRect(
            color = Color.White,
            topLeft = Offset(leftPx, topPx),
            size = Size(cropW, cropH),
            style = Stroke(width = 2.dp.toPx())
        )

        val gridColor = Color.White.copy(alpha = 0.45f)
        val thirdW = cropW / 3f
        val thirdH = cropH / 3f
        for (i in 1..2) {
            drawLine(
                color = gridColor,
                start = Offset(leftPx + thirdW * i, topPx),
                end = Offset(leftPx + thirdW * i, bottomPx),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(leftPx, topPx + thirdH * i),
                end = Offset(rightPx, topPx + thirdH * i),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 4 Glossy Corner Handles + 4 Edge Pill Handles for effortless Free-Form Cropping
        val handleRadius = 9.dp.toPx()
        val corners = listOf(
            Offset(leftPx, topPx),
            Offset(rightPx, topPx),
            Offset(leftPx, bottomPx),
            Offset(rightPx, bottomPx)
        )
        corners.forEach { corner ->
            drawCircle(
                color = PlaspamGlassTokens.PrimaryIndigo,
                radius = handleRadius,
                center = corner
            )
            drawCircle(
                color = Color.White,
                radius = handleRadius * 0.55f,
                center = corner
            )
        }

        // Edge pill handles (Top, Bottom, Left, Right)
        val pillLong = 22.dp.toPx()
        val pillShort = 5.dp.toPx()
        val midX = (leftPx + rightPx) / 2f
        val midY = (topPx + bottomPx) / 2f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(midX - pillLong / 2f, topPx - pillShort / 2f),
            size = Size(pillLong, pillShort),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(midX - pillLong / 2f, bottomPx - pillShort / 2f),
            size = Size(pillLong, pillShort),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(leftPx - pillShort / 2f, midY - pillLong / 2f),
            size = Size(pillShort, pillLong),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(rightPx - pillShort / 2f, midY - pillLong / 2f),
            size = Size(pillShort, pillLong),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
    }
}

/**
 * Decodes a Bitmap from [uri] supporting all image formats (JPEG, PNG, WebP, HEIC, BMP, GIF)
 * while strictly reading EXIF and MediaStore orientation metadata so portrait images NEVER
 * rotate sideways into landscape mode.
 */
internal fun decodeUriPreservingOrientation(context: Context, uri: Uri): Bitmap {
    return try {
        val exifOrientation = try {
            context.contentResolver.openInputStream(uri)?.use { exifStream ->
                val exif = ExifInterface(exifStream)
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_UNDEFINED
                )
            } ?: ExifInterface.ORIENTATION_UNDEFINED
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_UNDEFINED
        }

        val mediaStoreRotationDegrees = if (
            exifOrientation == ExifInterface.ORIENTATION_UNDEFINED ||
            exifOrientation == ExifInterface.ORIENTATION_NORMAL
        ) {
            queryMediaStoreOrientationDegrees(context, uri)
        } else {
            0
        }

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use { boundsStream ->
            BitmapFactory.decodeStream(boundsStream, null, boundsOptions)
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateSafeSampleSize(boundsOptions.outWidth, boundsOptions.outHeight, 2048)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { decodeStream ->
            BitmapFactory.decodeStream(decodeStream, null, decodeOptions)
        } ?: return createFallbackStudioBitmap()

        applyUprightOrientationMatrix(rawBitmap, exifOrientation, mediaStoreRotationDegrees)
    } catch (_: Exception) {
        createFallbackStudioBitmap()
    }
}

private fun queryMediaStoreOrientationDegrees(context: Context, uri: Uri): Int {
    return try {
        context.contentResolver.query(
            uri,
            arrayOf(MediaStore.Images.ImageColumns.ORIENTATION),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getInt(0)
            } else {
                0
            }
        } ?: 0
    } catch (_: Exception) {
        0
    }
}

private fun calculateSafeSampleSize(width: Int, height: Int, maxDimension: Int): Int {
    var inSampleSize = 1
    if (width > maxDimension || height > maxDimension) {
        val halfW = width / 2
        val halfH = height / 2
        while ((halfW / inSampleSize) >= maxDimension || (halfH / inSampleSize) >= maxDimension) {
            inSampleSize *= 2
        }
    }
    return inSampleSize.coerceAtLeast(1)
}

internal fun applyUprightOrientationMatrix(
    bitmap: Bitmap,
    exifOrientation: Int,
    mediaStoreDegrees: Int = 0
): Bitmap {
    val matrix = Matrix()
    when (exifOrientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(270f)
            matrix.postScale(-1f, 1f)
        }
        else -> {
            if (mediaStoreDegrees != 0 && mediaStoreDegrees % 360 != 0) {
                matrix.postRotate(mediaStoreDegrees.toFloat())
            } else {
                return bitmap
            }
        }
    }
    return try {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (_: Exception) {
        bitmap
    }
}

private fun createFallbackStudioBitmap(): Bitmap {
    val bmp = Bitmap.createBitmap(720, 900, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.parseColor("#F4F7FB"))
    return bmp
}

/**
 * Renders all Freehand Brush Strokes, 3D Stickers, and Colored/Custom-Font Text overlays
 * onto the cropped Bitmap and writes the composed image to cache.
 */
private fun exportEditedLabBitmap(
    context: Context,
    fallbackUri: Uri,
    baseBitmap: Bitmap?,
    brushStrokes: List<LabBrushStroke>,
    overlays: List<LabOverlayItem>
): String {
    val source = baseBitmap ?: return fallbackUri.toString()
    return try {
        val mutableBmp = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(mutableBmp)
        val w = mutableBmp.width.toFloat().coerceAtLeast(1f)
        val h = mutableBmp.height.toFloat().coerceAtLeast(1f)
        val minDim = min(w, h)

        // 1. Draw all Freehand Brush Strokes
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        brushStrokes.forEach { stroke ->
            paint.color = stroke.color.toArgb()
            paint.strokeWidth = minDim * stroke.strokeWidthNormalized
            val pts = stroke.normalizedPoints
            if (pts.size == 1) {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(pts[0].x * w, pts[0].y * h, paint.strokeWidth * 0.6f, paint)
                paint.style = Paint.Style.STROKE
            } else if (pts.size > 1) {
                val androidPath = android.graphics.Path().apply {
                    moveTo(pts[0].x * w, pts[0].y * h)
                    for (i in 1 until pts.size) {
                        lineTo(pts[i].x * w, pts[i].y * h)
                    }
                }
                canvas.drawPath(androidPath, paint)
            }
        }

        // 2. Draw all 3D Stickers & Colored Text Overlays with their custom Typeface
        overlays.forEach { item ->
            val cx = item.centerXNormalized * w
            val cy = item.centerYNormalized * h
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(item.rotationDegrees)
            canvas.scale(item.scale, item.scale)

            if (item.isSticker) {
                val stickerBmp = EmojiBitmapCache.loadOrDecode(context, item.stickerAssetPath)?.asAndroidBitmap()
                if (stickerBmp != null) {
                    val targetSize = minDim * 0.18f
                    val half = targetSize / 2f
                    val dstRect = android.graphics.RectF(-half, -half, half, half)
                    canvas.drawBitmap(stickerBmp, null, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                }
            } else if (item.text.isNotBlank()) {
                val customTypeface = try {
                    ResourcesCompat.getFont(context, item.fontStyle.fontResId)
                } catch (_: Exception) {
                    null
                } ?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = item.textColor.toArgb()
                    textSize = minDim * 0.06f
                    typeface = customTypeface
                    textAlign = Paint.Align.CENTER
                    setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(120, 0, 0, 0))
                }
                canvas.drawText(item.text, 0f, textPaint.textSize * 0.35f, textPaint)
            }
            canvas.restore()
        }

        val hasTransparency = mutableBmp.hasAlpha() && fallbackUri.toString().lowercase().endsWith(".png")
        val ext = if (hasTransparency) "png" else "jpg"
        val outFile = File(context.cacheDir, "plaspam_lab_img_${System.currentTimeMillis()}.$ext")
        FileOutputStream(outFile).use { out ->
            if (hasTransparency) {
                mutableBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            } else {
                mutableBmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
        }
        try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            ).toString()
        } catch (_: Exception) {
            Uri.fromFile(outFile).toString()
        }
    } catch (_: Exception) {
        fallbackUri.toString()
    }
}
