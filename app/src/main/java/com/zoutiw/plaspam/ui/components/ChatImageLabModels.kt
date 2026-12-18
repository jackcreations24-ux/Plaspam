package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.FontRes
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.zoutiw.plaspam.R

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
internal data class LabHistorySnapshot(
    val bitmap: Bitmap?,
    val cropRect: CropRectNormalized,
    val brushStrokes: List<LabBrushStroke>,
    val overlayItems: List<LabOverlayItem>
)

/**
 * Per-image state when the user selects multiple images inside the Image Laboratory
 * using the left-side Gallery-Plus button (`image_lab_add_more_images_btn`).
 */
internal data class LabQueuedImageEntry(
    val uri: Uri,
    val bitmap: Bitmap?,
    val cropRect: CropRectNormalized = CropRectNormalized(),
    val brushStrokes: List<LabBrushStroke> = emptyList(),
    val overlayItems: List<LabOverlayItem> = emptyList()
)

internal val LAB_COLOR_PALETTE = listOf(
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
