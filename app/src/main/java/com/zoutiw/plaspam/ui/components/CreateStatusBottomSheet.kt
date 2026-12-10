package com.zoutiw.plaspam.ui.components

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.GwowCyanAccent
import com.zoutiw.plaspam.ui.theme.GwowEmerald
import com.zoutiw.plaspam.ui.theme.GwowIndigoPrimary
import com.zoutiw.plaspam.ui.theme.GwowRose
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StatusSubmissionPayload(
    val title: String = "",
    val content: String,
    val mediaUrl: String? = null,
    val mediaType: String = "TEXT",
    val backgroundGradientIndex: Int = 0,
    val audioTrackTitle: String = "Odyo Pwofesyonèl - Plaspam Master Vibes",
    val categoryBadge: String = "Ide Itil",
    val privacyAudience: String = "Tout kontak",
    val durationHours: Int = 24,
    val fontStyleIndex: Int = 0,
    val textAlignIndex: Int = 0,
    val giftId: String? = null,
    val stickerId: String? = null,
    val voiceDurationSeconds: Int = 0
)

enum class StatusBackgroundType {
    DOODLE_WALLPAPER,
    SIMPLE_SOLID,
    MULTICOLOR_SOFT_LIGHT
}

data class StatusGradientPreset(
    val id: Int,
    val name: String,
    val colors: List<Color>,
    val accentColor: Color,
    val doodleColor: Color = Color.White.copy(alpha = 0.25f),
    val bgType: StatusBackgroundType = StatusBackgroundType.DOODLE_WALLPAPER,
    val secondaryGlowColor: Color = accentColor
)

/**
 * 25 Distinct Seamless Doodle Wallpaper Presets
 */
private val DoodleStatusPresets = listOf(
    StatusGradientPreset(
        id = 0,
        name = "Cyber Indigo",
        colors = listOf(Color(0xFF1E1B4B), Color(0xFF3730A3), Color(0xFF0E7490)),
        accentColor = Color(0xFF38BDF8),
        doodleColor = Color(0xFF7DD3FC).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 1,
        name = "Emerald Aurora",
        colors = listOf(Color(0xFF022C22), Color(0xFF047857), Color(0xFF0D9488)),
        accentColor = Color(0xFF34D399),
        doodleColor = Color(0xFF6EE7B7).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 2,
        name = "Sunset Rose",
        colors = listOf(Color(0xFF4C0519), Color(0xFFBE123C), Color(0xFFC2410C)),
        accentColor = Color(0xFFFB7185),
        doodleColor = Color(0xFFFDA4AF).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 3,
        name = "Royal Velvet",
        colors = listOf(Color(0xFF2E1065), Color(0xFF6D28D9), Color(0xFFBE185D)),
        accentColor = Color(0xFFE879F9),
        doodleColor = Color(0xFFF0ABFC).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 4,
        name = "Midnight Gold",
        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFFB45309)),
        accentColor = Color(0xFFFBBF24),
        doodleColor = Color(0xFFFDE68A).copy(alpha = 0.25f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 5,
        name = "Oceanic Pulse",
        colors = listOf(Color(0xFF082F49), Color(0xFF0369A1), Color(0xFF1D4ED8)),
        accentColor = Color(0xFF67E8F9),
        doodleColor = Color(0xFFA5F3FC).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 6,
        name = "Crimson Noir",
        colors = listOf(Color(0xFF18181B), Color(0xFF7F1D1D), Color(0xFF991B1B)),
        accentColor = Color(0xFFF87171),
        doodleColor = Color(0xFFFCA5A5).copy(alpha = 0.25f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 7,
        name = "Obsidian Neon",
        colors = listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF0F766E)),
        accentColor = Color(0xFF2DD4BF),
        doodleColor = Color(0xFF5EEAD4).copy(alpha = 0.25f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 8,
        name = "Electric Violet",
        colors = listOf(Color(0xFF170B3B), Color(0xFF4C1D95), Color(0xFF7C3AED)),
        accentColor = Color(0xFFC4B5FD),
        doodleColor = Color(0xFFDDD6FE).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 9,
        name = "Tropical Lagoon",
        colors = listOf(Color(0xFF042F2E), Color(0xFF0F766E), Color(0xFF0284C7)),
        accentColor = Color(0xFF5EEAD4),
        doodleColor = Color(0xFF99F6E4).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 10,
        name = "Amber Flame",
        colors = listOf(Color(0xFF451A03), Color(0xFF9A3412), Color(0xFFD97706)),
        accentColor = Color(0xFFFCD34D),
        doodleColor = Color(0xFFFDE68A).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 11,
        name = "Magenta Pulse",
        colors = listOf(Color(0xFF3B0764), Color(0xFF86198F), Color(0xFFDB2777)),
        accentColor = Color(0xFFF472B6),
        doodleColor = Color(0xFFFBCFE8).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 12,
        name = "Sapphire Cosmos",
        colors = listOf(Color(0xFF020617), Color(0xFF1E3A8A), Color(0xFF2563EB)),
        accentColor = Color(0xFF60A5FA),
        doodleColor = Color(0xFFBFDBFE).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 13,
        name = "Forest Jade",
        colors = listOf(Color(0xFF052E16), Color(0xFF166534), Color(0xFF15803D)),
        accentColor = Color(0xFF4ADE80),
        doodleColor = Color(0xFFBBF7D0).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 14,
        name = "Coral Horizon",
        colors = listOf(Color(0xFF431407), Color(0xFF9A3412), Color(0xFFE11D48)),
        accentColor = Color(0xFFFB923C),
        doodleColor = Color(0xFFFED7AA).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 15,
        name = "Cosmic Plum",
        colors = listOf(Color(0xFF1E1B4B), Color(0xFF581C87), Color(0xFF701A75)),
        accentColor = Color(0xFFD8B4FE),
        doodleColor = Color(0xFFE9D5FF).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 16,
        name = "Arctic Cyan",
        colors = listOf(Color(0xFF083344), Color(0xFF155E75), Color(0xFF0891B2)),
        accentColor = Color(0xFF22D3EE),
        doodleColor = Color(0xFFCFFAFE).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 17,
        name = "Ruby Espresso",
        colors = listOf(Color(0xFF271215), Color(0xFF691423), Color(0xFF881337)),
        accentColor = Color(0xFFFB7185),
        doodleColor = Color(0xFFFECDD3).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 18,
        name = "Cyber Lime",
        colors = listOf(Color(0xFF1A2E05), Color(0xFF365314), Color(0xFF065F46)),
        accentColor = Color(0xFFA3E635),
        doodleColor = Color(0xFFD9F99D).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 19,
        name = "Golden Bronze",
        colors = listOf(Color(0xFF291D0A), Color(0xFF713F12), Color(0xFFA16207)),
        accentColor = Color(0xFFFACC15),
        doodleColor = Color(0xFFFEF08A).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 20,
        name = "Lavender Night",
        colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF6366F1)),
        accentColor = Color(0xFFA5B4FC),
        doodleColor = Color(0xFFE0E7FF).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 21,
        name = "Turquoise Reef",
        colors = listOf(Color(0xFF042F2E), Color(0xFF115E59), Color(0xFF0D9488)),
        accentColor = Color(0xFF2DD4BF),
        doodleColor = Color(0xFF99F6E4).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 22,
        name = "Burgundy Luxe",
        colors = listOf(Color(0xFF310B19), Color(0xFF701A3C), Color(0xFF9D174D)),
        accentColor = Color(0xFFF472B6),
        doodleColor = Color(0xFFFCE7F3).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 23,
        name = "Deep Space Slate",
        colors = listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF334155)),
        accentColor = Color(0xFF38BDF8),
        doodleColor = Color(0xFFBAE6FD).copy(alpha = 0.26f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    ),
    StatusGradientPreset(
        id = 24,
        name = "Haitian Caribbean",
        colors = listOf(Color(0xFF0A1E5E), Color(0xFF1D4ED8), Color(0xFFBE123C)),
        accentColor = Color(0xFF60A5FA),
        doodleColor = Color(0xFFE0F2FE).copy(alpha = 0.27f),
        bgType = StatusBackgroundType.DOODLE_WALLPAPER
    )
)

/**
 * 15 Multicolor Presets with Soft Animated Light Glow (no seamless doodle pattern)
 */
private val MulticolorSoftLightPresets = listOf(
    StatusGradientPreset(
        id = 100,
        name = "Aurora Limyè Dous",
        colors = listOf(Color(0xFF0F172A), Color(0xFF311068), Color(0xFF065F46)),
        accentColor = Color(0xFF38BDF8),
        secondaryGlowColor = Color(0xFFF472B6),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 101,
        name = "Prismatik Solèy Kouche",
        colors = listOf(Color(0xFF2E1065), Color(0xFF9D174D), Color(0xFFB45309)),
        accentColor = Color(0xFFFBBF24),
        secondaryGlowColor = Color(0xFFFB7185),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 102,
        name = "Nebula Siyan & Vyolèt",
        colors = listOf(Color(0xFF082F49), Color(0xFF3730A3), Color(0xFF701A75)),
        accentColor = Color(0xFF22D3EE),
        secondaryGlowColor = Color(0xFFE879F9),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 103,
        name = " Twopikal Limyè Emwòd",
        colors = listOf(Color(0xFF022C22), Color(0xFF0F766E), Color(0xFF1D4ED8)),
        accentColor = Color(0xFF34D399),
        secondaryGlowColor = Color(0xFF38BDF8),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 104,
        name = "Flanm Roz & lò",
        colors = listOf(Color(0xFF4C0519), Color(0xFF881337), Color(0xFF92400E)),
        accentColor = Color(0xFFFB7185),
        secondaryGlowColor = Color(0xFFFACC15),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 105,
        name = "Galaksi Indigo & Roz",
        colors = listOf(Color(0xFF090D16), Color(0xFF312E81), Color(0xFF831843)),
        accentColor = Color(0xFFA5B4FC),
        secondaryGlowColor = Color(0xFFF472B6),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 106,
        name = "Oseyan Bioliminesan",
        colors = listOf(Color(0xFF020617), Color(0xFF0369A1), Color(0xFF0D9488)),
        accentColor = Color(0xFF67E8F9),
        secondaryGlowColor = Color(0xFF2DD4BF),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 107,
        name = "Velours Magenta & Amber",
        colors = listOf(Color(0xFF3B0764), Color(0xFF9D174D), Color(0xFF78350F)),
        accentColor = Color(0xFFF472B6),
        secondaryGlowColor = Color(0xFFFBBF24),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 108,
        name = " Siyan Elektrik & Indigo",
        colors = listOf(Color(0xFF083344), Color(0xFF1E3A8A), Color(0xFF4C1D95)),
        accentColor = Color(0xFF38BDF8),
        secondaryGlowColor = Color(0xFFC084FC),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 109,
        name = " Limyè Forè & Lò",
        colors = listOf(Color(0xFF052E16), Color(0xFF115E59), Color(0xFF713F12)),
        accentColor = Color(0xFF4ADE80),
        secondaryGlowColor = Color(0xFFFDE047),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 110,
        name = "Kosmòs Koray & Vyolèt",
        colors = listOf(Color(0xFF1E1B4B), Color(0xFF6B21A8), Color(0xFFBE123C)),
        accentColor = Color(0xFFFB7185),
        secondaryGlowColor = Color(0xFFD8B4FE),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 111,
        name = " Aura Karayib",
        colors = listOf(Color(0xFF0A1E5E), Color(0xFF0284C7), Color(0xFF059669)),
        accentColor = Color(0xFF38BDF8),
        secondaryGlowColor = Color(0xFF34D399),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 112,
        name = " Rubi & Safi Limyè",
        colors = listOf(Color(0xFF172554), Color(0xFF581C87), Color(0xFF9F1239)),
        accentColor = Color(0xFF60A5FA),
        secondaryGlowColor = Color(0xFFFB7185),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 113,
        name = " Eklat Sitwon & Tèkwaz",
        colors = listOf(Color(0xFF042F2E), Color(0xFF065F46), Color(0xFF365314)),
        accentColor = Color(0xFFA3E635),
        secondaryGlowColor = Color(0xFF2DD4BF),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    ),
    StatusGradientPreset(
        id = 114,
        name = " Nuit Etwal Polè",
        colors = listOf(Color(0xFF090D16), Color(0xFF1E1B4B), Color(0xFF155E75)),
        accentColor = Color(0xFF67E8F9),
        secondaryGlowColor = Color(0xFF818CF8),
        bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    )
)

/**
 * 15 Simple Clean Solid Color Presets (without seamless doodle pattern)
 */
private val SimpleSolidColorPresets = listOf(
    StatusGradientPreset(
        id = 200,
        name = "Ble Nuit Senp",
        colors = listOf(Color(0xFF1E293B), Color(0xFF1E293B)),
        accentColor = Color(0xFF38BDF8),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 201,
        name = "Indigo Rwayal Senp",
        colors = listOf(Color(0xFF312E81), Color(0xFF312E81)),
        accentColor = Color(0xFF818CF8),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 202,
        name = "Emwòd Pwofon Senp",
        colors = listOf(Color(0xFF064E3B), Color(0xFF064E3B)),
        accentColor = Color(0xFF34D399),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 203,
        name = " Bòdo Velours Senp",
        colors = listOf(Color(0xFF7F1D1D), Color(0xFF7F1D1D)),
        accentColor = Color(0xFFFCA5A5),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 204,
        name = "Obsidyen Nwa Senp",
        colors = listOf(Color(0xFF0F172A), Color(0xFF0F172A)),
        accentColor = Color(0xFF67E8F9),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 205,
        name = "Vyolèt Enperyal Senp",
        colors = listOf(Color(0xFF4C1D95), Color(0xFF4C1D95)),
        accentColor = Color(0xFFD8B4FE),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 206,
        name = "Tèkwaz Oseyan Senp",
        colors = listOf(Color(0xFF134E4A), Color(0xFF134E4A)),
        accentColor = Color(0xFF5EEAD4),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 207,
        name = "Safi Klasik Senp",
        colors = listOf(Color(0xFF1E3A8A), Color(0xFF1E3A8A)),
        accentColor = Color(0xFF93C5FD),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 208,
        name = "Prunye Nuit Senp",
        colors = listOf(Color(0xFF581C87), Color(0xFF581C87)),
        accentColor = Color(0xFFF0ABFC),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 209,
        name = "Kafe Espresso Senp",
        colors = listOf(Color(0xFF3E2723), Color(0xFF3E2723)),
        accentColor = Color(0xFFFCD34D),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 210,
        name = "Vè Forè Senp",
        colors = listOf(Color(0xFF14532D), Color(0xFF14532D)),
        accentColor = Color(0xFF86EFAC),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 211,
        name = "Roz Franbwaz Senp",
        colors = listOf(Color(0xFF831843), Color(0xFF831843)),
        accentColor = Color(0xFFF9A8D4),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 212,
        name = "Ble Aktik Senp",
        colors = listOf(Color(0xFF164E63), Color(0xFF164E63)),
        accentColor = Color(0xFF67E8F9),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 213,
        name = " Terakota Cho Senp",
        colors = listOf(Color(0xFF7C2D12), Color(0xFF7C2D12)),
        accentColor = Color(0xFFFDBA74),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    ),
    StatusGradientPreset(
        id = 214,
        name = "Gri Ardwaz Senp",
        colors = listOf(Color(0xFF334155), Color(0xFF334155)),
        accentColor = Color(0xFFCBD5E1),
        bgType = StatusBackgroundType.SIMPLE_SOLID
    )
)

/**
 * Combined Status Background Presets:
 * Interleaves all 25 Seamless Doodle Wallpapers, 15 Multicolor Soft Animated Light backgrounds,
 * and 15 Simple Clean Solid Color backgrounds so clicking the palette button smoothly cycles
 * across all three visual families without losing any existing preset.
 */
val StatusGradientPresets: List<StatusGradientPreset> = buildList {
    val maxLen = maxOf(
        DoodleStatusPresets.size,
        MulticolorSoftLightPresets.size,
        SimpleSolidColorPresets.size
    )
    for (i in 0 until maxLen) {
        if (i < DoodleStatusPresets.size) add(DoodleStatusPresets[i])
        if (i < MulticolorSoftLightPresets.size) add(MulticolorSoftLightPresets[i])
        if (i < SimpleSolidColorPresets.size) add(SimpleSolidColorPresets[i])
    }
}

/**
 * Renders the Status Background according to [StatusGradientPreset.bgType]:
 * - [StatusBackgroundType.DOODLE_WALLPAPER]: Rich gradient + 13 custom vector motifs in a seamless repeating grid.
 * - [StatusBackgroundType.SIMPLE_SOLID]: Clean, uniform solid color background without seamless doodle pattern.
 * - [StatusBackgroundType.MULTICOLOR_SOFT_LIGHT]: Multicolor gradient with continuous, silky-smooth animated soft light halos.
 */
fun Modifier.statusDoodleWallpaper(
    preset: StatusGradientPreset
): Modifier = composed {
    val isAnimatedLight = preset.bgType == StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    val patternEntrance = remember(preset.id) { Animatable(0f) }
    LaunchedEffect(preset.id) {
        patternEntrance.snapTo(0f)
        patternEntrance.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    val entranceFactor = patternEntrance.value.coerceIn(0f, 1.12f)
    val entranceAlpha = patternEntrance.value.coerceIn(0f, 1f)

    val infiniteTransition = rememberInfiniteTransition(label = "status_soft_light")
    val lightPhase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isAnimatedLight) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light_phase_1"
    )
    val lightPhase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isAnimatedLight) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light_phase_2"
    )

    this.drawWithCache {
        val cellSizePx = 44.dp.toPx()
        val iconRadiusPx = 12.dp.toPx()
        val strokePx = 1.55.dp.toPx()
        val strokeStyle = Stroke(
            width = strokePx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val miniStrokeStyle = Stroke(
            width = 1.25.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val reusablePath = Path()
        val bgBrush = Brush.linearGradient(preset.colors)
        val patternColor = preset.doodleColor

        onDrawBehind {
            when (preset.bgType) {
                StatusBackgroundType.SIMPLE_SOLID -> {
                    // 1. Clean simple solid color background with subtle entrance bloom that settles into pure solid
                    drawRect(color = preset.colors.first())
                    val settleAlpha = ((1f - entranceAlpha) * 0.22f).coerceIn(0f, 0.22f)
                    if (settleAlpha > 0.005f) {
                        val bloomRadius = (size.maxDimension * (0.45f + 0.55f * entranceFactor)).coerceAtLeast(1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    preset.accentColor.copy(alpha = settleAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                radius = bloomRadius
                            ),
                            radius = bloomRadius,
                            center = Offset(size.width * 0.5f, size.height * 0.5f)
                        )
                    }
                }

                StatusBackgroundType.MULTICOLOR_SOFT_LIGHT -> {
                    // 2. Multicolor background with silky-smooth animated soft light halos + entrance bloom
                    drawRect(brush = bgBrush)

                    val maxDim = size.maxDimension.coerceAtLeast(1f)
                    val minDim = size.minDimension.coerceAtLeast(1f)
                    val haloScale = 0.72f + 0.28f * entranceFactor

                    // Drifting soft light halo 1
                    val center1 = Offset(
                        x = size.width * (0.16f + 0.68f * lightPhase1),
                        y = size.height * (0.20f + 0.32f * lightPhase2)
                    )
                    val radius1 = (maxDim * (0.58f + 0.14f * lightPhase1) * haloScale).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                preset.accentColor.copy(alpha = 0.45f * entranceAlpha),
                                preset.accentColor.copy(alpha = 0.16f * entranceAlpha),
                                Color.Transparent
                            ),
                            center = center1,
                            radius = radius1
                        ),
                        radius = radius1,
                        center = center1
                    )

                    // Drifting soft light halo 2
                    val center2 = Offset(
                        x = size.width * (0.84f - 0.64f * lightPhase2),
                        y = size.height * (0.80f - 0.34f * lightPhase1)
                    )
                    val radius2 = (maxDim * (0.55f + 0.15f * lightPhase2) * haloScale).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                preset.secondaryGlowColor.copy(alpha = 0.42f * entranceAlpha),
                                preset.secondaryGlowColor.copy(alpha = 0.14f * entranceAlpha),
                                Color.Transparent
                            ),
                            center = center2,
                            radius = radius2
                        ),
                        radius = radius2,
                        center = center2
                    )

                    // Breathing warm/cool central ambient light veil
                    val center3 = Offset(
                        x = size.width * (0.38f + 0.24f * lightPhase2),
                        y = size.height * (0.42f + 0.18f * lightPhase1)
                    )
                    val radius3 = (minDim * (0.52f + 0.18f * lightPhase1) * haloScale).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (0.20f + 0.08f * lightPhase1) * entranceAlpha),
                                Color.White.copy(alpha = 0.05f * entranceAlpha),
                                Color.Transparent
                            ),
                            center = center3,
                            radius = radius3
                        ),
                        radius = radius3,
                        center = center3
                    )
                }

                StatusBackgroundType.DOODLE_WALLPAPER -> {
                    // 3. Rich multi-stop gradient + 13-motif seamless vector doodle pattern with spring entrance
                    drawRect(brush = bgBrush)

                    val motifScale = (0.68f + 0.32f * entranceFactor).coerceAtLeast(0.1f)
                    val animatedPatternColor = patternColor.copy(
                        alpha = (patternColor.alpha * entranceAlpha).coerceIn(0f, 1f)
                    )

                    drawCircle(
                        color = preset.accentColor.copy(alpha = 0.14f * entranceAlpha),
                        radius = size.minDimension * 0.46f * motifScale,
                        center = Offset(size.width * 0.85f, size.height * 0.2f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f * entranceAlpha),
                        radius = size.minDimension * 0.36f * motifScale,
                        center = Offset(size.width * 0.15f, size.height * 0.85f)
                    )

                    val cols = (size.width / cellSizePx).toInt() + 2
                    val rows = (size.height / cellSizePx).toInt() + 2

                    for (row in 0 until rows) {
                        val rowOffsetX = if (row % 2 == 1) cellSizePx * 0.48f else 0f
                        for (col in 0 until cols) {
                            val seed = (row * 13 + col * 19 + preset.id * 7) and 0x7FFFFFFF
                            val jitterX = (((seed % 5) - 2) * 0.03f) * cellSizePx
                            val jitterY = ((((seed / 5) % 5) - 2) * 0.03f) * cellSizePx

                            val cx = col * cellSizePx + rowOffsetX + cellSizePx * 0.36f + jitterX
                            val cy = row * cellSizePx + cellSizePx * 0.36f + jitterY
                            if (cx - iconRadiusPx * 2f > size.width || cy - iconRadiusPx * 2f > size.height) continue

                            val motifType = (row * 5 + col + preset.id) % 13
                            val baseAngleDeg = when (seed % 8) {
                                0 -> -18f
                                1 -> 14f
                                2 -> -11f
                                3 -> 16f
                                4 -> -7f
                                5 -> 11f
                                6 -> -14f
                                else -> 8f
                            }
                            val angleDeg = baseAngleDeg * (0.45f + 0.55f * entranceFactor)

                            withTransform({
                                rotate(degrees = angleDeg, pivot = Offset(cx, cy))
                            }) {
                                drawStatusDoodleMotif(
                                    motifType = motifType,
                                    cx = cx,
                                    cy = cy,
                                    r = iconRadiusPx * motifScale,
                                    color = animatedPatternColor,
                                    stroke = strokeStyle,
                                    path = reusablePath
                                )
                            }

                            // Secondary interstitial micro-accents so the doodle background feels richly filled ("byen founi")
                            val ax = cx + cellSizePx * 0.48f
                            val ay = cy + cellSizePx * 0.46f
                            if (ax < size.width && ay < size.height) {
                                val accentR = iconRadiusPx * 0.22f * motifScale
                                val microColor = animatedPatternColor.copy(
                                    alpha = (animatedPatternColor.alpha * 0.88f).coerceAtMost(1f)
                                )
                                when ((row + col + preset.id) % 3) {
                                    0 -> {
                                        drawCircle(
                                            color = microColor,
                                            radius = accentR,
                                            center = Offset(ax, ay),
                                            style = miniStrokeStyle
                                        )
                                    }
                                    1 -> {
                                        drawLine(
                                            color = microColor,
                                            start = Offset(ax - accentR, ay),
                                            end = Offset(ax + accentR, ay),
                                            strokeWidth = miniStrokeStyle.width,
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = microColor,
                                            start = Offset(ax, ay - accentR),
                                            end = Offset(ax, ay + accentR),
                                            strokeWidth = miniStrokeStyle.width,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    else -> {
                                        drawCircle(
                                            color = microColor,
                                            radius = accentR * 0.58f,
                                            center = Offset(ax, ay)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStatusDoodleMotif(
    motifType: Int,
    cx: Float,
    cy: Float,
    r: Float,
    color: Color,
    stroke: Stroke,
    path: Path
) {
    when (motifType) {
        0 -> {
            // 1. Chat (Rounded speech bubble with tail + inner text lines)
            path.reset()
            path.addRoundRect(
                RoundRect(
                    left = cx - r * 0.90f,
                    top = cy - r * 0.72f,
                    right = cx + r * 0.90f,
                    bottom = cy + r * 0.50f,
                    cornerRadius = CornerRadius(r * 0.40f, r * 0.40f)
                )
            )
            drawPath(path = path, color = color, style = stroke)
            path.reset()
            path.moveTo(cx - r * 0.44f, cy + r * 0.50f)
            path.lineTo(cx - r * 0.70f, cy + r * 0.84f)
            path.lineTo(cx - r * 0.12f, cy + r * 0.50f)
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx - r * 0.50f, cy - r * 0.24f),
                end = Offset(cx + r * 0.50f, cy - r * 0.24f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.50f, cy + r * 0.12f),
                end = Offset(cx + r * 0.20f, cy + r * 0.12f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        1 -> {
            // 2. Edikasyon (Lightbulb / Lide & Kononesans with filament and rays)
            drawCircle(
                color = color,
                radius = r * 0.56f,
                center = Offset(cx, cy - r * 0.20f),
                style = stroke
            )
            // Bulb screw base
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.30f, cy + r * 0.36f),
                size = Size(r * 0.60f, r * 0.34f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
                style = stroke
            )
            // Inner filament spark
            drawLine(
                color = color,
                start = Offset(cx - r * 0.18f, cy - r * 0.12f),
                end = Offset(cx, cy - r * 0.34f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.34f),
                end = Offset(cx + r * 0.18f, cy - r * 0.12f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            // Top shine ray
            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.94f),
                end = Offset(cx, cy - r * 0.80f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        2 -> {
            // 3. Gradye (Graduation cap / Mortarboard with tassel)
            path.reset()
            path.moveTo(cx, cy - r * 0.72f)
            path.lineTo(cx + r * 0.96f, cy - r * 0.18f)
            path.lineTo(cx, cy + r * 0.34f)
            path.lineTo(cx - r * 0.96f, cy - r * 0.18f)
            path.close()
            drawPath(path = path, color = color, style = stroke)

            path.reset()
            path.moveTo(cx - r * 0.54f, cy + r * 0.06f)
            path.lineTo(cx - r * 0.54f, cy + r * 0.52f)
            path.quadraticTo(cx, cy + r * 0.84f, cx + r * 0.54f, cy + r * 0.52f)
            path.lineTo(cx + r * 0.54f, cy + r * 0.06f)
            drawPath(path = path, color = color, style = stroke)

            drawLine(
                color = color,
                start = Offset(cx + r * 0.78f, cy - r * 0.08f),
                end = Offset(cx + r * 0.78f, cy + r * 0.58f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        3 -> {
            // 4. Kreyon (Pencil with pointed tip, body, and eraser)
            path.reset()
            // Pencil body rectangle tilted diagonally
            path.moveTo(cx - r * 0.35f, cy + r * 0.65f)
            path.lineTo(cx - r * 0.75f, cy + r * 0.75f)
            path.lineTo(cx - r * 0.65f, cy + r * 0.35f)
            path.lineTo(cx + r * 0.45f, cy - r * 0.75f)
            path.lineTo(cx + r * 0.75f, cy - r * 0.45f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            // Collar line near eraser
            drawLine(
                color = color,
                start = Offset(cx + r * 0.25f, cy - r * 0.55f),
                end = Offset(cx + r * 0.55f, cy - r * 0.25f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            // Tip collar line
            drawLine(
                color = color,
                start = Offset(cx - r * 0.62f, cy + r * 0.38f),
                end = Offset(cx - r * 0.38f, cy + r * 0.62f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        4 -> {
            // 5. Kaye (Spiral Notebook with left binding rings and ruled lines)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.66f, cy - r * 0.82f),
                size = Size(r * 1.40f, r * 1.64f),
                cornerRadius = CornerRadius(r * 0.20f, r * 0.20f),
                style = stroke
            )
            // Spiral rings on the left spine
            for (ringIdx in -1..1) {
                val ry = cy + ringIdx * (r * 0.46f)
                drawLine(
                    color = color,
                    start = Offset(cx - r * 0.84f, ry),
                    end = Offset(cx - r * 0.50f, ry),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
            }
            // Ruled page lines
            drawLine(
                color = color,
                start = Offset(cx - r * 0.26f, cy - r * 0.32f),
                end = Offset(cx + r * 0.42f, cy - r * 0.32f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.26f, cy + r * 0.08f),
                end = Offset(cx + r * 0.42f, cy + r * 0.08f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.26f, cy + r * 0.46f),
                end = Offset(cx + r * 0.20f, cy + r * 0.46f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        5 -> {
            // 6. Liv (Open Book with pages & central spine)
            path.reset()
            path.moveTo(cx, cy - r * 0.56f)
            path.quadraticTo(cx - r * 0.48f, cy - r * 0.74f, cx - r * 0.92f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.92f, cy + r * 0.58f)
            path.quadraticTo(cx - r * 0.48f, cy + r * 0.38f, cx, cy + r * 0.60f)
            path.quadraticTo(cx + r * 0.48f, cy + r * 0.38f, cx + r * 0.92f, cy + r * 0.58f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.52f)
            path.quadraticTo(cx + r * 0.48f, cy - r * 0.74f, cx, cy - r * 0.56f)
            drawPath(path = path, color = color, style = stroke)

            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.56f),
                end = Offset(cx, cy + r * 0.60f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        6 -> {
            // 7. Mikwo (Microphone capsule + U-stand + base)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.84f),
                size = Size(r * 0.68f, r * 1.10f),
                cornerRadius = CornerRadius(r * 0.34f, r * 0.34f),
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.46f),
                size = Size(r * 1.24f, r * 1.04f),
                style = stroke
            )
            drawLine(
                color = color,
                start = Offset(cx, cy + r * 0.58f),
                end = Offset(cx, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.34f, cy + r * 0.88f),
                end = Offset(cx + r * 0.34f, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        7 -> {
            // 8. Kè (Heart outline doodle)
            path.reset()
            path.moveTo(cx, cy + r * 0.78f)
            path.cubicTo(
                cx - r * 1.12f, cy + r * 0.12f,
                cx - r * 0.96f, cy - r * 0.86f,
                cx, cy - r * 0.28f
            )
            path.cubicTo(
                cx + r * 0.96f, cy - r * 0.86f,
                cx + r * 1.12f, cy + r * 0.12f,
                cx, cy + r * 0.78f
            )
            drawPath(path = path, color = color, style = stroke)
        }
        8 -> {
            // 9. Mizik (Beamed double eighth note)
            val noteR = r * 0.27f
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx - r * 0.44f, cy + r * 0.50f),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx + r * 0.36f, cy + r * 0.34f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.17f, cy + r * 0.50f)
            path.lineTo(cx - r * 0.17f, cy - r * 0.56f)
            path.lineTo(cx + r * 0.63f, cy - r * 0.74f)
            path.lineTo(cx + r * 0.63f, cy + r * 0.34f)
            drawPath(path = path, color = color, style = stroke)
        }
        9 -> {
            // 10. Send (Paper airplane with wing fold)
            path.reset()
            path.moveTo(cx - r * 0.92f, cy + r * 0.08f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.22f, cy + r * 0.86f)
            path.lineTo(cx - r * 0.14f, cy + r * 0.22f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx + r * 0.92f, cy - r * 0.78f),
                end = Offset(cx - r * 0.14f, cy + r * 0.22f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        10 -> {
            // 11. Etwal (Four-point sparkle star + mini dot)
            path.reset()
            path.moveTo(cx, cy - r * 0.88f)
            path.quadraticTo(cx, cy, cx + r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy + r * 0.88f)
            path.quadraticTo(cx, cy, cx - r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy - r * 0.88f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = stroke.width * 0.8f,
                center = Offset(cx + r * 0.58f, cy - r * 0.58f)
            )
        }
        11 -> {
            // 12. Emoji (Smiley face circle with eyes & smile arc)
            drawCircle(
                color = color,
                radius = r * 0.86f,
                center = Offset(cx, cy),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx - r * 0.30f, cy - r * 0.20f)
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx + r * 0.30f, cy - r * 0.20f)
            )
            drawArc(
                color = color,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.24f),
                size = Size(r * 0.92f, r * 0.70f),
                style = stroke
            )
        }
        else -> {
            // 13. Kamera (Camera body, top viewfinder, and lens circle)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.52f),
                size = Size(r * 1.84f, r * 1.32f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.42f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.42f, cy - r * 0.52f)
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = r * 0.36f,
                center = Offset(cx, cy + r * 0.14f),
                style = stroke
            )
        }
    }
}

/**
 * Smart Hashtag (#) & Mention (@) item for Status Studio.
 */
data class SmartStatusTagItem(
    val token: String,
    val isMention: Boolean,
    val badgeLabel: String,
    val keywords: List<String>,
    val accentHex: Long
)

val SmartStatusTagCatalog = listOf(
    // Smart Hashtags (#)
    SmartStatusTagItem(
        token = "#Plaspam",
        isMention = false,
        badgeLabel = "🔥 24.5k",
        keywords = listOf("plaspam", "app", "estati", "nouvo", "kominote"),
        accentHex = 0xFF38BDF8
    ),
    SmartStatusTagItem(
        token = "#KreyatèVIP",
        isMention = false,
        badgeLabel = "👑 VIP",
        keywords = listOf("vip", "kreyate", "kado", "rekonpans", "elit", "pro"),
        accentHex = 0xFFF59E0B
    ),
    SmartStatusTagItem(
        token = "#TechAyiti",
        isMention = false,
        badgeLabel = "⚡ Tandans",
        keywords = listOf("tech", "kod", "code", "dev", "android", "compose", "ai", "pwoje"),
        accentHex = 0xFF22D3EE
    ),
    SmartStatusTagItem(
        token = "#VibeMizik",
        isMention = false,
        badgeLabel = "🎵 Beat",
        keywords = listOf("mizik", "son", "odyo", "beat", "konpa", "vibe", "chante"),
        accentHex = 0xFFEC4899
    ),
    SmartStatusTagItem(
        token = "#Inovasyon",
        isMention = false,
        badgeLabel = "🚀 18.2k",
        keywords = listOf("ide", "inovasyon", "lansman", "futur", " solisyon", "kreyativite"),
        accentHex = 0xFF818CF8
    ),
    SmartStatusTagItem(
        token = "#BiznisPro",
        isMention = false,
        badgeLabel = "💼 Biznis",
        keywords = listOf("biznis", "saas", "kliyan", "sikse", "lajan", " kwasans", "travay"),
        accentHex = 0xFF10B981
    ),
    SmartStatusTagItem(
        token = "#Motivasyon",
        isMention = false,
        badgeLabel = "🔥 ChakJou",
        keywords = listOf("motivasyon", "disiplin", "fos", " objektif", "vizyon", "kontinye"),
        accentHex = 0xFFF97316
    ),
    SmartStatusTagItem(
        token = "#DesignUI",
        isMention = false,
        badgeLabel = "🎨 Studio",
        keywords = listOf("design", "ui", "ux", "koule", "foto", "videyo", "bel"),
        accentHex = 0xFFA855F7
    ),
    SmartStatusTagItem(
        token = "#LansmanOfisyèl",
        isMention = false,
        badgeLabel = "📢 Live",
        keywords = listOf("lansman", "anons", "ofisyel", "nouvel", "deploye"),
        accentHex = 0xFFFBBF24
    ),
    SmartStatusTagItem(
        token = "#SiksèJodia",
        isMention = false,
        badgeLabel = "Top",
        keywords = listOf("sikse", "jodia", "laviktwa", " rekonesans", "benediksyon"),
        accentHex = 0xFF34D399
    ),

    // Smart Mentions (@)
    SmartStatusTagItem(
        token = "@PlaspamOfficial",
        isMention = true,
        badgeLabel = "✓ Ofisyèl",
        keywords = listOf("plaspam", "app", "ofisyel", "ekip", "studio"),
        accentHex = 0xFF38BDF8
    ),
    SmartStatusTagItem(
        token = "@JeanTech",
        isMention = true,
        badgeLabel = "👨‍💻 Lead Dev",
        keywords = listOf("tech", "kod", "code", "dev", "android", "jean", "achitekti"),
        accentHex = 0xFF6366F1
    ),
    SmartStatusTagItem(
        token = "@MarieDesign",
        isMention = true,
        badgeLabel = "🎨 UI/UX Pro",
        keywords = listOf("design", "ui", "ux", "marie", "koule", "foto", "art"),
        accentHex = 0xFFEC4899
    ),
    SmartStatusTagItem(
        token = "@AlexBeats",
        isMention = true,
        badgeLabel = "🎧 Pwodiktè",
        keywords = listOf("mizik", "son", "odyo", "beat", "alex", "vwa"),
        accentHex = 0xFFF59E0B
    ),
    SmartStatusTagItem(
        token = "@SophieVIP",
        isMention = true,
        badgeLabel = "💎 Ambassadeur",
        keywords = listOf("vip", "kado", "sophie", "luks", "rekonpans"),
        accentHex = 0xFFA855F7
    ),
    SmartStatusTagItem(
        token = "@KominotePlaspam",
        isMention = true,
        badgeLabel = "🌍 Tout Moun",
        keywords = listOf("kominote", "tout", "zanmi", "gwoup", "pataje", "plaspam"),
        accentHex = 0xFF10B981
    ),
    SmartStatusTagItem(
        token = "@KreyatèPro",
        isMention = true,
        badgeLabel = "⚡ Kreyatè",
        keywords = listOf("kreyate", "pro", "video", "vwa", "estati"),
        accentHex = 0xFF22D3EE
    ),
    SmartStatusTagItem(
        token = "@ToutZanmi",
        isMention = true,
        badgeLabel = "👥 Kontak",
        keywords = listOf("zanmi", "kontak", "fanmi", "ekip"),
        accentHex = 0xFFF43F5E
    )
)

private val SmartTagRegex = Regex("(#[A-Za-z0-9_À-ÿ]+|@[A-Za-z0-9_À-ÿ]+)")

/**
 * Highlights #Hashtags and @Mentions with luminous accent styling inside Status Preview & Feed.
 */
fun buildStatusSmartStyledText(
    rawText: String,
    hashtagColor: Color = Color(0xFF7DD3FC),
    mentionColor: Color = Color(0xFFFDE047)
): AnnotatedString {
    if (rawText.isEmpty()) return AnnotatedString("")
    return buildAnnotatedString {
        append(rawText)
        SmartTagRegex.findAll(rawText).forEach { matchResult ->
            val token = matchResult.value
            val isMention = token.startsWith("@")
            addStyle(
                style = SpanStyle(
                    color = if (isMention) mentionColor else hashtagColor,
                    fontWeight = FontWeight.ExtraBold,
                    textDecoration = if (isMention) TextDecoration.Underline else TextDecoration.None
                ),
                start = matchResult.range.first,
                end = matchResult.range.last + 1
            )
        }
    }
}

@Composable
fun rememberStatusSmartTagVisualTransformation(
    hashtagColor: Color = Color(0xFF7DD3FC),
    mentionColor: Color = Color(0xFFFDE047)
): VisualTransformation {
    return remember(hashtagColor, mentionColor) {
        VisualTransformation { text ->
            TransformedText(
                text = buildStatusSmartStyledText(
                    rawText = text.text,
                    hashtagColor = hashtagColor,
                    mentionColor = mentionColor
                ),
                offsetMapping = OffsetMapping.Identity
            )
        }
    }
}

/**
 * Smart insertion/completion of a #Hashtag or @Mention token into the status content.
 * - If the user is currently typing a trailing `#prefix` or `@prefix`, it completes that token in-place.
 * - If the token is already present in `currentText`, tapping it removes it cleanly.
 * - Otherwise, appends the token cleanly with spacing.
 */
fun applySmartStatusTagToken(currentText: String, token: String, maxLength: Int = 500): String {
    val trimmed = currentText.trimEnd()
    val lastSpaceIdx = currentText.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
    val trailingWord = if (lastSpaceIdx == -1) currentText else currentText.substring(lastSpaceIdx + 1)

    // 1. Check if user is actively typing an incomplete # or @ prefix at the end
    if ((trailingWord.startsWith("#") || trailingWord.startsWith("@")) &&
        !trailingWord.equals(token, ignoreCase = true) &&
        token.startsWith(trailingWord.first())
    ) {
        val prefixPart = if (lastSpaceIdx == -1) "" else currentText.substring(0, lastSpaceIdx + 1)
        val completed = "$prefixPart$token "
        return if (completed.length <= maxLength) completed else currentText
    }

    // 2. Toggle off if already present as a full token
    val existingRegex = Regex("(?<=^|\\s)${Regex.escape(token)}(?=\\s|$)", RegexOption.IGNORE_CASE)
    if (existingRegex.containsMatchIn(currentText)) {
        return currentText.replace(existingRegex, "").replace(Regex("\\s{2,}"), " ").trim()
    }

    // 3. Append cleanly
    val separator = if (trimmed.isEmpty()) "" else " "
    val candidate = "$trimmed$separator$token"
    return if (candidate.length <= maxLength) candidate else currentText
}

private val CuratedVisualBackdrops = listOf(
    "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=900&q=80" to "Abstrait Indigo",
    "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=900&q=80" to "Cyber Tech Studio",
    "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=900&q=80" to "Inovasyon Digital",
    "https://images.unsplash.com/photo-1579546929518-9e396f3cc809?auto=format&fit=crop&w=900&q=80" to "Prism Aurora",
    "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=900&q=80" to "Matrix Kòd",
    "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=900&q=80" to "Orizon Tropikal"
)

private val AmbientAudioTracks = listOf(
    "Odyo Pwofesyonèl - Plaspam Master Vibes",
    "Lo-Fi Focus & Coding Beats",
    "Afro-Tech Future Pulse",
    "Konpa Digital Chill Instrumental",
    "Ambient Synthwave Inspiration",
    "Son Lokal • Tanbou & Kòd Akoustik",
    "Son Lokal • Briz Karayib & Piano Dous",
    "Son Lokal • Beat Studio Kreyatè Pro"
)

enum class StatusGiftArtType {
    ROYAL_BOX,
    VIP_DIAMOND,
    GOLD_CROWN,
    CHAMPION_TROPHY,
    TREASURE_CHEST,
    ROSE_BOUQUET,
    ROCKET_BOOST,
    STAR_MEDAL,
    PHOENIX_FIRE,
    GALAXY_ORB,
    GOLDEN_MIC,
    CRYSTAL_HEART,
    LUXURY_CAR,
    MAGIC_WAND
}

data class StatusGiftItem(
    val id: String,
    val label: String,
    val tierBadge: String,
    val artType: StatusGiftArtType,
    val accentHex: Long,
    val secondaryHex: Long
)

val StatusGiftCatalog = listOf(
    StatusGiftItem("gift_royal", "Kado Rwayal", "VIP", StatusGiftArtType.ROYAL_BOX, 0xFFF59E0B, 0xFFEF4444),
    StatusGiftItem("gift_diamond", "Dyaman VIP", "500 Pts", StatusGiftArtType.VIP_DIAMOND, 0xFF38BDF8, 0xFF6366F1),
    StatusGiftItem("gift_crown", "Kouwòn Lò", "Rwayal", StatusGiftArtType.GOLD_CROWN, 0xFFFBBF24, 0xFFD97706),
    StatusGiftItem("gift_trophy", "Tròfe Lò", "Chanpyon", StatusGiftArtType.CHAMPION_TROPHY, 0xFFEAB308, 0xFFF59E0B),
    StatusGiftItem("gift_treasure", "Kòf Trezò", "1000 Pts", StatusGiftArtType.TREASURE_CHEST, 0xFFD97706, 0xFFFDE047),
    StatusGiftItem("gift_rose", "Bouke Roz", "Prestige", StatusGiftArtType.ROSE_BOUQUET, 0xFFF43F5E, 0xFFEC4899),
    StatusGiftItem("gift_rocket", "Boost Pro", "Turbo", StatusGiftArtType.ROCKET_BOOST, 0xFF22D3EE, 0xFF3B82F6),
    StatusGiftItem("gift_medal", "Meday Etwal", "Elit", StatusGiftArtType.STAR_MEDAL, 0xFFA855F7, 0xFFFBBF24),
    StatusGiftItem("gift_phoenix", "Feniks Dife", "Mitik", StatusGiftArtType.PHOENIX_FIRE, 0xFFF97316, 0xFFEF4444),
    StatusGiftItem("gift_galaxy", "Sfè Galaksi", "Kosmik", StatusGiftArtType.GALAXY_ORB, 0xFF818CF8, 0xFF22D3EE),
    StatusGiftItem("gift_mic", "Mikwo Lò", "Studio", StatusGiftArtType.GOLDEN_MIC, 0xFFFACC15, 0xFFF59E0B),
    StatusGiftItem("gift_crystal_heart", "Kè Kristal", "Liks", StatusGiftArtType.CRYSTAL_HEART, 0xFFEC4899, 0xFFF43F5E),
    StatusGiftItem("gift_sportscar", "Supermachin", "Eksklizif", StatusGiftArtType.LUXURY_CAR, 0xFF06B6D4, 0xFF3B82F6),
    StatusGiftItem("gift_magic_wand", "Bagèt Majik", "Majik", StatusGiftArtType.MAGIC_WAND, 0xFFC084FC, 0xFFFDE047)
)

/**
 * Resplendent Custom Canvas vector artwork for Status Gifts (Kado).
 * Features celestial rotating sunbeams, dual-layer aura glow, twinkling 4-point diamond stars,
 * and high-precision multi-stop metallic/jewel vector geometry.
 */
@Composable
fun StatusGiftArtwork(
    gift: StatusGiftItem,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gift_art_${gift.id}")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gift_pulse"
    )
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gift_shimmer"
    )

    val primary = Color(gift.accentHex)
    val secondary = Color(gift.secondaryHex)
    val goldHighlight = Color(0xFFFEF08A)

    Canvas(modifier = modifier.size(size)) {
        if (this.size.minDimension <= 1f) return@Canvas
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = ((w.coerceAtMost(h) / 2f) * pulse).coerceAtLeast(1f)

        // 1. Outer Resplendent Celestial Halo Aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    goldHighlight.copy(alpha = 0.42f),
                    primary.copy(alpha = 0.36f),
                    secondary.copy(alpha = 0.16f),
                    Color.Transparent
                )
            ),
            radius = (r * 1.12f).coerceAtLeast(1f),
            center = Offset(cx, cy)
        )

        // 2. Rotating Celestial Sunburst Rays behind the Gift
        for (rayIdx in 0 until 8) {
            val rayAngle = Math.toRadians((shimmerPhase * 0.65f + rayIdx * 45f).toDouble())
            val innerR = r * 0.30f
            val outerR = if (rayIdx % 2 == 0) r * 0.96f else r * 0.78f
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        goldHighlight.copy(alpha = 0.48f),
                        primary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    start = Offset(cx, cy),
                    end = Offset(
                        cx + (cos(rayAngle) * outerR).toFloat(),
                        cy + (sin(rayAngle) * outerR).toFloat()
                    )
                ),
                start = Offset(
                    cx + (cos(rayAngle) * innerR).toFloat(),
                    cy + (sin(rayAngle) * innerR).toFloat()
                ),
                end = Offset(
                    cx + (cos(rayAngle) * outerR).toFloat(),
                    cy + (sin(rayAngle) * outerR).toFloat()
                ),
                strokeWidth = (w * 0.048f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round
            )
        }

        // 3. Orbiting 4-Point Diamond Star Sparkles around the Gift
        for (i in 0 until 6) {
            val angleRad = Math.toRadians((shimmerPhase + i * 60f).toDouble())
            val orbitR = if (i % 2 == 0) r * 0.84f else r * 0.72f
            val sx = cx + (cos(angleRad) * orbitR).toFloat()
            val sy = cy + (sin(angleRad) * orbitR).toFloat()
            val starSize = (w * if (i % 2 == 0) 0.068f else 0.048f).coerceAtLeast(1.8f)

            drawLine(
                color = Color(0xFFFFFBEB).copy(alpha = 0.92f),
                start = Offset(sx - starSize, sy),
                end = Offset(sx + starSize, sy),
                strokeWidth = (w * 0.025f).coerceAtLeast(1.1f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFFBEB).copy(alpha = 0.92f),
                start = Offset(sx, sy - starSize),
                end = Offset(sx, sy + starSize),
                strokeWidth = (w * 0.025f).coerceAtLeast(1.1f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = goldHighlight,
                radius = starSize * 0.42f,
                center = Offset(sx, sy)
            )
        }

        // 4. Bespoke High-Precision Vector Gift Geometry
        when (gift.artType) {
            StatusGiftArtType.ROYAL_BOX -> {
                val boxW = r * 0.94f
                val boxH = r * 0.76f
                val left = cx - boxW / 2f
                val top = cy - boxH * 0.22f
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(secondary, primary, goldHighlight)),
                    topLeft = Offset(left, top),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
                )
                val lidW = boxW * 1.12f
                val lidH = boxH * 0.30f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(primary, goldHighlight, primary)),
                    topLeft = Offset(cx - lidW / 2f, top - lidH * 0.72f),
                    size = Size(lidW, lidH),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                val ribW = boxW * 0.21f
                drawRect(
                    color = Color(0xFFFFFBEB),
                    topLeft = Offset(cx - ribW / 2f, top - lidH * 0.72f),
                    size = Size(ribW, boxH + lidH * 0.72f)
                )
                drawRect(
                    color = Color(0xFFFFFBEB),
                    topLeft = Offset(left, top + boxH * 0.38f),
                    size = Size(boxW, ribW * 0.85f)
                )
                drawOval(
                    color = goldHighlight,
                    topLeft = Offset(cx - ribW * 1.55f, top - lidH * 1.48f),
                    size = Size(ribW * 1.45f, lidH * 0.88f),
                    style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
                )
                drawOval(
                    color = goldHighlight,
                    topLeft = Offset(cx + ribW * 0.1f, top - lidH * 1.48f),
                    size = Size(ribW * 1.45f, lidH * 0.88f),
                    style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
                )
            }

            StatusGiftArtType.VIP_DIAMOND -> {
                val path = Path().apply {
                    moveTo(cx - r * 0.40f, cy - r * 0.44f)
                    lineTo(cx + r * 0.40f, cy - r * 0.44f)
                    lineTo(cx + r * 0.66f, cy - r * 0.08f)
                    lineTo(cx, cy + r * 0.62f)
                    lineTo(cx - r * 0.66f, cy - r * 0.08f)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(listOf(Color(0xFFE0F2FE), primary, secondary, Color(0xFFBAE6FD)))
                )
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.92f),
                    style = Stroke(width = (w * 0.045f).coerceAtLeast(1.6f))
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(cx - r * 0.64f, cy - r * 0.08f),
                    end = Offset(cx + r * 0.64f, cy - r * 0.08f),
                    strokeWidth = (w * 0.032f).coerceAtLeast(1.4f)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(cx - r * 0.22f, cy - r * 0.44f),
                    end = Offset(cx, cy + r * 0.60f),
                    strokeWidth = 1.3f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(cx + r * 0.22f, cy - r * 0.44f),
                    end = Offset(cx, cy + r * 0.60f),
                    strokeWidth = 1.3f
                )
            }

            StatusGiftArtType.GOLD_CROWN -> {
                val crownPath = Path().apply {
                    moveTo(cx - r * 0.58f, cy + r * 0.36f)
                    lineTo(cx - r * 0.64f, cy - r * 0.26f)
                    lineTo(cx - r * 0.26f, cy + r * 0.05f)
                    lineTo(cx, cy - r * 0.52f)
                    lineTo(cx + r * 0.26f, cy + r * 0.05f)
                    lineTo(cx + r * 0.64f, cy - r * 0.26f)
                    lineTo(cx + r * 0.58f, cy + r * 0.36f)
                    close()
                }
                drawPath(
                    path = crownPath,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), goldHighlight, primary, secondary))
                )
                drawPath(
                    path = crownPath,
                    color = Color.White.copy(alpha = 0.8f),
                    style = Stroke(width = (w * 0.035f).coerceAtLeast(1.3f))
                )
                drawCircle(color = Color(0xFFF43F5E), radius = w * 0.062f, center = Offset(cx, cy + r * 0.14f))
                drawCircle(color = Color(0xFF38BDF8), radius = w * 0.050f, center = Offset(cx - r * 0.30f, cy + r * 0.18f))
                drawCircle(color = Color(0xFF38BDF8), radius = w * 0.050f, center = Offset(cx + r * 0.30f, cy + r * 0.18f))
                drawCircle(color = goldHighlight, radius = w * 0.045f, center = Offset(cx, cy - r * 0.54f))
            }

            StatusGiftArtType.CHAMPION_TROPHY -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), goldHighlight, primary, secondary)),
                    topLeft = Offset(cx - r * 0.42f, cy - r * 0.48f),
                    size = Size(r * 0.84f, r * 0.62f),
                    cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
                )
                drawArc(
                    color = goldHighlight,
                    startAngle = 90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.66f, cy - r * 0.40f),
                    size = Size(r * 0.42f, r * 0.42f),
                    style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
                )
                drawArc(
                    color = goldHighlight,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx + r * 0.24f, cy - r * 0.40f),
                    size = Size(r * 0.42f, r * 0.42f),
                    style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
                )
                drawRect(
                    color = secondary,
                    topLeft = Offset(cx - r * 0.12f, cy + r * 0.12f),
                    size = Size(r * 0.24f, r * 0.28f)
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(secondary, goldHighlight, primary)),
                    topLeft = Offset(cx - r * 0.40f, cy + r * 0.36f),
                    size = Size(r * 0.80f, r * 0.18f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }

            StatusGiftArtType.TREASURE_CHEST -> {
                val chestW = r * 1.10f
                val chestH = r * 0.80f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(primary, Color(0xFF92400E), Color(0xFF78350F))),
                    topLeft = Offset(cx - chestW / 2f, cy - chestH * 0.35f),
                    size = Size(chestW, chestH),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
                )
                drawRect(
                    brush = Brush.horizontalGradient(listOf(primary, goldHighlight, secondary)),
                    topLeft = Offset(cx - chestW / 2f, cy - chestH * 0.02f),
                    size = Size(chestW, chestH * 0.20f)
                )
                drawCircle(
                    color = Color(0xFFFFFBEB),
                    radius = r * 0.16f,
                    center = Offset(cx, cy + chestH * 0.08f)
                )
            }

            StatusGiftArtType.ROSE_BOUQUET -> {
                val cone = Path().apply {
                    moveTo(cx - r * 0.42f, cy - r * 0.04f)
                    lineTo(cx + r * 0.42f, cy - r * 0.04f)
                    lineTo(cx, cy + r * 0.64f)
                    close()
                }
                drawPath(cone, brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))))
                drawCircle(color = primary, radius = r * 0.28f, center = Offset(cx - r * 0.23f, cy - r * 0.22f))
                drawCircle(color = secondary, radius = r * 0.28f, center = Offset(cx + r * 0.23f, cy - r * 0.22f))
                drawCircle(color = Color(0xFFE11D48), radius = r * 0.32f, center = Offset(cx, cy - r * 0.35f))
                drawCircle(color = Color.White.copy(alpha = 0.55f), radius = r * 0.10f, center = Offset(cx, cy - r * 0.35f))
            }

            StatusGiftArtType.ROCKET_BOOST -> {
                val body = Path().apply {
                    moveTo(cx, cy - r * 0.64f)
                    lineTo(cx + r * 0.34f, cy + r * 0.20f)
                    lineTo(cx - r * 0.34f, cy + r * 0.20f)
                    close()
                }
                drawPath(body, brush = Brush.verticalGradient(listOf(Color.White, primary, secondary)))
                drawCircle(color = secondary, radius = r * 0.14f, center = Offset(cx, cy - r * 0.12f))
                drawCircle(color = Color(0xFFF97316), radius = r * 0.20f, center = Offset(cx, cy + r * 0.40f))
                drawCircle(color = goldHighlight, radius = r * 0.11f, center = Offset(cx, cy + r * 0.38f))
            }

            StatusGiftArtType.STAR_MEDAL -> {
                val ribbon = Path().apply {
                    moveTo(cx - r * 0.34f, cy - r * 0.56f)
                    lineTo(cx, cy - r * 0.04f)
                    lineTo(cx + r * 0.34f, cy - r * 0.56f)
                }
                drawPath(ribbon, color = primary, style = Stroke(width = (w * 0.13f).coerceAtLeast(3f), cap = StrokeCap.Round))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFFBEB), goldHighlight, secondary)),
                    radius = r * 0.44f,
                    center = Offset(cx, cy + r * 0.16f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = r * 0.17f,
                    center = Offset(cx, cy + r * 0.16f)
                )
            }

            StatusGiftArtType.PHOENIX_FIRE -> {
                val outerFlame = Path().apply {
                    moveTo(cx, cy - r * 0.64f)
                    cubicTo(cx + r * 0.58f, cy - r * 0.22f, cx + r * 0.52f, cy + r * 0.42f, cx, cy + r * 0.60f)
                    cubicTo(cx - r * 0.52f, cy + r * 0.42f, cx - r * 0.58f, cy - r * 0.22f, cx, cy - r * 0.64f)
                    close()
                }
                drawPath(outerFlame, brush = Brush.verticalGradient(listOf(goldHighlight, primary, secondary)))
                val innerCore = Path().apply {
                    moveTo(cx, cy - r * 0.26f)
                    cubicTo(cx + r * 0.28f, cy + r * 0.02f, cx + r * 0.24f, cy + r * 0.38f, cx, cy + r * 0.48f)
                    cubicTo(cx - r * 0.24f, cy + r * 0.38f, cx - r * 0.28f, cy + r * 0.02f, cx, cy - r * 0.26f)
                    close()
                }
                drawPath(innerCore, brush = Brush.verticalGradient(listOf(Color.White, goldHighlight)))
            }

            StatusGiftArtType.GALAXY_ORB -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, secondary, primary, Color(0xFF1E1B4B))),
                    radius = r * 0.48f,
                    center = Offset(cx, cy)
                )
                withTransform({ rotate(degrees = -24f, pivot = Offset(cx, cy)) }) {
                    drawOval(
                        brush = Brush.horizontalGradient(listOf(goldHighlight, secondary, primary)),
                        topLeft = Offset(cx - r * 0.72f, cy - r * 0.20f),
                        size = Size(r * 1.44f, r * 0.40f),
                        style = Stroke(width = (w * 0.065f).coerceAtLeast(2.2f))
                    )
                }
            }

            StatusGiftArtType.GOLDEN_MIC -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color.White, goldHighlight, secondary)),
                    topLeft = Offset(cx - r * 0.26f, cy - r * 0.56f),
                    size = Size(r * 0.52f, r * 0.66f),
                    cornerRadius = CornerRadius(r * 0.26f, r * 0.26f)
                )
                drawArc(
                    color = primary,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.38f, cy - r * 0.32f),
                    size = Size(r * 0.76f, r * 0.60f),
                    style = Stroke(width = (w * 0.055f).coerceAtLeast(2f), cap = StrokeCap.Round)
                )
                drawLine(
                    color = goldHighlight,
                    start = Offset(cx, cy + r * 0.28f),
                    end = Offset(cx, cy + r * 0.56f),
                    strokeWidth = (w * 0.065f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = primary,
                    start = Offset(cx - r * 0.26f, cy + r * 0.56f),
                    end = Offset(cx + r * 0.26f, cy + r * 0.56f),
                    strokeWidth = (w * 0.065f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
            }

            StatusGiftArtType.CRYSTAL_HEART -> {
                val heart = Path().apply {
                    moveTo(cx, cy + r * 0.52f)
                    cubicTo(cx - r * 0.68f, cy + r * 0.08f, cx - r * 0.56f, cy - r * 0.52f, cx, cy - r * 0.20f)
                    cubicTo(cx + r * 0.56f, cy - r * 0.52f, cx + r * 0.68f, cy + r * 0.08f, cx, cy + r * 0.52f)
                    close()
                }
                drawPath(heart, brush = Brush.linearGradient(listOf(Color(0xFFFFE4E6), primary, secondary)))
                drawPath(heart, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = (w * 0.04f).coerceAtLeast(1.5f)))
            }

            StatusGiftArtType.LUXURY_CAR -> {
                val carBody = Path().apply {
                    moveTo(cx - r * 0.66f, cy + r * 0.18f)
                    lineTo(cx - r * 0.52f, cy - r * 0.06f)
                    lineTo(cx - r * 0.22f, cy - r * 0.30f)
                    lineTo(cx + r * 0.24f, cy - r * 0.30f)
                    lineTo(cx + r * 0.64f, cy - r * 0.02f)
                    lineTo(cx + r * 0.68f, cy + r * 0.18f)
                    close()
                }
                drawPath(carBody, brush = Brush.horizontalGradient(listOf(primary, goldHighlight, secondary)))
                drawCircle(color = Color(0xFF0F172A), radius = r * 0.16f, center = Offset(cx - r * 0.36f, cy + r * 0.22f))
                drawCircle(color = goldHighlight, radius = r * 0.08f, center = Offset(cx - r * 0.36f, cy + r * 0.22f))
                drawCircle(color = Color(0xFF0F172A), radius = r * 0.16f, center = Offset(cx + r * 0.36f, cy + r * 0.22f))
                drawCircle(color = goldHighlight, radius = r * 0.08f, center = Offset(cx + r * 0.36f, cy + r * 0.22f))
            }

            StatusGiftArtType.MAGIC_WAND -> {
                drawLine(
                    brush = Brush.linearGradient(listOf(goldHighlight, primary, secondary)),
                    start = Offset(cx - r * 0.46f, cy + r * 0.46f),
                    end = Offset(cx + r * 0.22f, cy - r * 0.22f),
                    strokeWidth = (w * 0.10f).coerceAtLeast(2.6f),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, goldHighlight, primary)),
                    radius = r * 0.28f,
                    center = Offset(cx + r * 0.26f, cy - r * 0.26f)
                )
            }
        }
    }
}

/**
 * Resplendent, open-floating showcase for a Status Gift (Kado) in both the Studio Preview
 * and the Posted Status Feed / Reading Mode. Renders the gift at large high-craft scale
 * with an animated celestial halo and a shimmering golden ribbon label—without any dark boxy frame.
 */
@Composable
fun ResplendentStatusGiftShowcase(
    gift: StatusGiftItem,
    artworkSize: Dp = 68.dp,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "resplendent_gift_${gift.id}")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "resplendent_float"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "resplendent_halo"
    )

    val primaryColor = Color(gift.accentHex)
    val secondaryColor = Color(gift.secondaryHex)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.graphicsLayer {
            translationY = floatOffset
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Radiant open halo behind the gift (no boxy background!)
            Box(
                modifier = Modifier
                    .size(artworkSize * 1.25f)
                    .graphicsLayer {
                        scaleX = haloScale
                        scaleY = haloScale
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFEF08A).copy(alpha = 0.45f),
                                primaryColor.copy(alpha = 0.32f),
                                secondaryColor.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            StatusGiftArtwork(
                gift = gift,
                size = artworkSize
            )

            if (onRemove != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Retire kado",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // Sleek floating golden-shimmer title ribbon underneath the resplendent gift
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.34f),
                            primaryColor.copy(alpha = 0.44f),
                            Color.Black.copy(alpha = 0.34f)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = "💎 ${gift.label}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontSize = 11.sp,
                    shadow = Shadow(
                        color = primaryColor,
                        offset = Offset(0f, 1f),
                        blurRadius = 8f
                    )
                )
            )
            Text(
                text = "• ${gift.tierBadge}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFEF08A),
                    fontSize = 9.5.sp
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStatusBottomSheet(
    currentUser: User,
    onDismiss: () -> Unit,
    onPostStatus: (StatusSubmissionPayload) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Creation state: Studio Estati manages the unified status content directly (not separate title + description)
    var selectedMode by remember { mutableStateOf("TEXT") } // TEXT, PHOTO, VIDEO, VOICE
    var content by remember { mutableStateOf("") }
    var selectedGradientIndex by remember { mutableIntStateOf(0) }
    var smartTagFilterMode by remember { mutableIntStateOf(0) } // 0: Tout Entelijan, 1: #Hashtag, 2: @Mention
    var selectedMediaUrl by remember { mutableStateOf<String?>(null) }
    var selectedMediaType by remember { mutableStateOf("PHOTO") } // PHOTO or VIDEO
    var activeEditingImageUri by remember { mutableStateOf<Uri?>(null) }
    var activeEditingVideoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioTrack by remember { mutableStateOf(AmbientAudioTracks.first()) }
    var isCustomLocalAudio by remember { mutableStateOf(false) }

    // Separated entities: Gift (Kado) vs Animated Sticker
    var selectedGiftItem by remember { mutableStateOf<StatusGiftItem?>(null) }
    var selectedStickerOverlay by remember { mutableStateOf<AnimatedSticker?>(null) }

    var fontStyleIndex by remember { mutableIntStateOf(0) } // 0: Modern Bold, 1: Serif Editorial, 2: Monospace Code, 3: Italic Glow
    var textAlignIndex by remember { mutableIntStateOf(0) } // 0: Center, 1: Left, 2: Right

    // Attachment Panel State: Opens ONLY when the user clicks the attachment toggle button!
    var showAttachmentPanel by remember { mutableStateOf(false) }
    var attachmentTabIndex by remember { mutableIntStateOf(0) } // 0: Emoji, Sticker & Kado | 1: Son Lokal & Odyo
    var attachmentPanelBounds by remember { mutableStateOf<Rect?>(null) }
    var attachmentToggleBounds by remember { mutableStateOf<Rect?>(null) }
    var smartGestureHint by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(smartGestureHint) {
        if (smartGestureHint != null) {
            delay(1800L)
            smartGestureHint = null
        }
    }

    // Audience & Duration interactive selectors
    val audienceOptions = remember { listOf("Tout kontak", "Zanmi Pwòch", "Kominote Plaspam") }
    var audienceIndex by remember { mutableIntStateOf(0) }
    val durationOptions = remember { listOf(24, 48, 168) }
    var durationIndex by remember { mutableIntStateOf(0) }

    // Voice recording studio state (when selectedMode == "VOICE")
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordedVoiceSeconds by remember { mutableIntStateOf(0) }
    var isPlayingVoicePreview by remember { mutableStateOf(false) }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            while (isRecordingVoice && recordedVoiceSeconds < 60) {
                delay(1000L)
                recordedVoiceSeconds += 1
            }
            if (recordedVoiceSeconds >= 60) {
                isRecordingVoice = false
            }
        }
    }

    LaunchedEffect(isPlayingVoicePreview) {
        if (isPlayingVoicePreview) {
            delay((recordedVoiceSeconds.coerceAtLeast(3) * 1000L).coerceAtMost(8000L))
            isPlayingVoicePreview = false
        }
    }

    // Zero-permission Android Photo/Video Picker (persists to internal storage for Image Lab & Video Trimmer)
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: ""
            val isVid = mime.startsWith("video") ||
                uri.toString().contains("video", ignoreCase = true) ||
                uri.toString().endsWith(".mp4", ignoreCase = true) ||
                uri.toString().endsWith(".mov", ignoreCase = true) ||
                uri.toString().endsWith(".webm", ignoreCase = true) ||
                uri.toString().endsWith(".mkv", ignoreCase = true)
            selectedMediaType = if (isVid) "VIDEO" else "PHOTO"
            selectedMode = if (isVid) "VIDEO" else "PHOTO"
            coroutineScope.launch {
                val localUriStr = withContext(Dispatchers.IO) {
                    copyPickerUriToInternalStorage(context, uri, isVid)
                }
                selectedMediaUrl = localUriStr
                smartGestureHint = if (isVid) "🎬 Videyo enpòte avèk siksè" else "🖼️ Foto enpòte avèk siksè"
            }
        }
    }

    // Local Audio / Sound File Picker from Device Storage (Zero-Permission SAF GetContent)
    val localAudioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val resolvedName = runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0 && cursor.moveToFirst()) {
                        cursor.getString(nameIndex)
                    } else null
                }
            }.getOrNull()?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                ?: "Son Lokal Telefòn"

            selectedAudioTrack = "🎵 Son Lokal • $resolvedName"
            isCustomLocalAudio = true
            smartGestureHint = "🎵 Son lokal ajoute: $resolvedName"
        }
    }

    val activeGradient = StatusGradientPresets[selectedGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
    var bgTransitionDirection by remember { mutableIntStateOf(1) }
    var bgSwitchStepCount by remember { mutableIntStateOf(0) }

    val switchBackgroundTheme: (Int, Int) -> Unit = { rawTargetIndex, direction ->
        val normalizedIndex =
            ((rawTargetIndex % StatusGradientPresets.size) + StatusGradientPresets.size) % StatusGradientPresets.size
        bgTransitionDirection = if (direction >= 0) 1 else -1
        bgSwitchStepCount += if (direction >= 0) 1 else -1
        selectedGradientIndex = normalizedIndex
        smartGestureHint = "🎨 ${StatusGradientPresets[normalizedIndex].name}"
    }

    val animatedAccentColor by animateColorAsState(
        targetValue = activeGradient.accentColor,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "status_preview_accent_color"
    )
    val paletteIconRotation by animateFloatAsState(
        targetValue = bgSwitchStepCount * 45f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "palette_icon_rotation"
    )
    val previewCardScale = remember { Animatable(1f) }
    var hasInitializedPreview by remember { mutableStateOf(false) }
    LaunchedEffect(selectedGradientIndex) {
        if (hasInitializedPreview) {
            previewCardScale.snapTo(0.982f)
            previewCardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            hasInitializedPreview = true
        }
    }

    val resolvedTextAlign = when (textAlignIndex) {
        1 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val resolvedFontFamily = when (fontStyleIndex) {
        1 -> FontFamily.Serif
        2 -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val fontStyleLabel = when (fontStyleIndex) {
        1 -> "Editorial"
        2 -> "Tech Code"
        3 -> "Neon Glow"
        else -> "Modèn Bold"
    }

    val canPublish = content.isNotBlank() ||
        selectedGiftItem != null ||
        selectedStickerOverlay != null ||
        selectedMode == "PHOTO" || selectedMode == "VIDEO" ||
        (selectedMode == "VOICE" && recordedVoiceSeconds > 0)

    val detectedSmartTagBadge = remember(content, selectedGiftItem) {
        SmartTagRegex.find(content)?.value
            ?: selectedGiftItem?.let { "🎁 ${it.label}" }
            ?: "#Plaspam"
    }

    val triggerPublishStatus = {
        val trimmedContent = content.trim()
        val activeGift = selectedGiftItem
        val activeSticker = selectedStickerOverlay
        val activeMediaUrl = selectedMediaUrl
        val finalContent = if (selectedMode == "PHOTO" || selectedMode == "VIDEO") {
            trimmedContent
        } else {
            trimmedContent.ifBlank {
                when {
                    activeGift != null -> "🎁 Kado Estati: ${activeGift.label} (${activeGift.tierBadge}) #KreyatèVIP"
                    activeSticker != null -> "${activeSticker.emoji} ${activeSticker.name} #Plaspam"
                    selectedMode == "VOICE" -> "🎙️ Koute nouvo mesaj vokal mwen pibliye sou Estati #Plaspam!"
                    else -> detectedSmartTagBadge
                }
            }
        }

        val lowerMediaUrl = activeMediaUrl?.lowercase().orEmpty()
        val isVideoMedia = activeMediaUrl != null && (
            selectedMediaType == "VIDEO" ||
            lowerMediaUrl.contains("video") ||
            lowerMediaUrl.endsWith(".mp4") ||
            lowerMediaUrl.endsWith(".mov") ||
            lowerMediaUrl.endsWith(".webm") ||
            lowerMediaUrl.endsWith(".mkv")
        )
        val finalMediaType = if (activeMediaUrl != null) {
            if (isVideoMedia) "VIDEO" else "PHOTO"
        } else {
            selectedMode
        }

        onPostStatus(
            StatusSubmissionPayload(
                title = detectedSmartTagBadge,
                content = finalContent,
                mediaUrl = selectedMediaUrl,
                mediaType = finalMediaType,
                backgroundGradientIndex = selectedGradientIndex,
                audioTrackTitle = selectedAudioTrack,
                categoryBadge = detectedSmartTagBadge,
                privacyAudience = audienceOptions[audienceIndex],
                durationHours = durationOptions[durationIndex],
                fontStyleIndex = fontStyleIndex,
                textAlignIndex = textAlignIndex,
                giftId = selectedGiftItem?.id,
                stickerId = selectedStickerOverlay?.id,
                voiceDurationSeconds = if (selectedMode == "VOICE") recordedVoiceSeconds.coerceAtLeast(5) else 0
            )
        )
        Toast.makeText(
            context,
            "Estati w la pibliye avèk siksè!",
            Toast.LENGTH_SHORT
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (isDark) Color(0xFF0B1120) else Color(0xFFF8FAFC),
        tonalElevation = 12.dp,
        scrimColor = Color.Black.copy(alpha = 0.68f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(GwowIndigoPrimary, GwowCyanAccent, GwowEmerald)
                            )
                        )
                )
            }
        },
        modifier = Modifier.testTag("create_status_bottom_sheet")
    ) {
        // Edge-to-edge Column with Smart Outside-Tap Gesture Detection (auto-closes Attachment Panel
        // when user taps anywhere outside the panel & toggle button, matching Private Chat behavior)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(showAttachmentPanel) {
                    if (!showAttachmentPanel) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial
                        )
                        val downPos = down.position
                        val inPanel = attachmentPanelBounds?.contains(downPos) == true
                        val inToggle = attachmentToggleBounds?.contains(downPos) == true
                        if (!inPanel && !inToggle) {
                            val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                            if (up != null) {
                                showAttachmentPanel = false
                            }
                        }
                    }
                }
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp, bottom = if (showAttachmentPanel) 0.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Studio Header with User Ring, Audience & Duration Selectors, and Top-Right "Pibliye" Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Brush.sweepGradient(listOf(GwowIndigoPrimary, GwowCyanAccent, GwowEmerald, GwowIndigoPrimary)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = currentUser.avatarUrl,
                        contentDescription = currentUser.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(39.dp)
                            .clip(CircleShape)
                            .border(2.dp, if (isDark) Color(0xFF0B1120) else Color.White, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Studio Estati",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    // Interactive Audience & Duration Pills
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val currentAudience = audienceOptions[audienceIndex]
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { audienceIndex = (audienceIndex + 1) % audienceOptions.size }
                                .testTag("status_audience_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when (audienceIndex) {
                                        1 -> Icons.Default.Star
                                        2 -> Icons.Default.Lock
                                        else -> Icons.Default.Public
                                    },
                                    contentDescription = null,
                                    tint = GwowEmerald,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = currentAudience,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val currentDuration = durationOptions[durationIndex]
                        val durationLabel = if (currentDuration == 168) "7 Jou" else "${currentDuration}h"
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { durationIndex = (durationIndex + 1) % durationOptions.size }
                                .testTag("status_duration_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = GwowCyanAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = durationLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Top-Right "Pibliye" Button (replaces the old 'X' button and serves directly to publish the status)
                Button(
                    onClick = { triggerPublishStatus() },
                    enabled = canPublish,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GwowIndigoPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("status_publish_button")
                ) {
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .background(
                                if (canPublish) {
                                    Brush.horizontalGradient(
                                        listOf(GwowIndigoPrimary, Color(0xFF4F46E5), GwowCyanAccent)
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
                                },
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Pibliye",
                                tint = if (canPublish) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Pibliye",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = if (canPublish) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // 2. 3-Mode Interactive Creation Selector (Text, Photo/Video, Voice)
            val creationModes = remember {
                listOf(
                    Triple("TEXT", "Tèks & Ide", Icons.Default.AutoAwesome),
                    Triple("PHOTO", "Foto / Videyo", Icons.Default.PhotoLibrary),
                    Triple("VOICE", "Vwa Studio", Icons.Default.Mic)
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) Color(0xFF162032) else Color(0xFFE2E8F0).copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    creationModes.forEach { (modeKey, modeLabel, modeIcon) ->
                        val isSelected = selectedMode == modeKey ||
                            (modeKey == "PHOTO" && (selectedMode == "PHOTO" || selectedMode == "VIDEO"))
                        val tabBgColor by animateColorAsState(
                            targetValue = if (isSelected) GwowIndigoPrimary else Color.Transparent,
                            animationSpec = tween(200),
                            label = "mode_tab_bg"
                        )
                        val tabContentColor = if (isSelected) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tabBgColor)
                                .clickable {
                                    if (modeKey == "PHOTO") {
                                        selectedMode = if (selectedMediaType == "VIDEO" && !selectedMediaUrl.isNullOrBlank()) "VIDEO" else "PHOTO"
                                    } else {
                                        selectedMode = modeKey
                                        if (modeKey == "TEXT") {
                                            selectedMediaUrl = null
                                        }
                                    }
                                }
                                .padding(vertical = 9.dp, horizontal = 2.dp)
                                .testTag("status_mode_$modeKey"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = modeLabel,
                                    tint = tabContentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = modeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 10.5.sp
                                    ),
                                    color = tabContentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. Interactive Live WYSIWYG Story Preview & Direct Unified Status Content Canvas
            //    (Manages the status content directly — not separate title & description!)
            //    Note: Attachment panel ONLY opens when clicking the inner Atachman button.
            var dragAccumX by remember { mutableFloatStateOf(0f) }
            var dragAccumY by remember { mutableFloatStateOf(0f) }

            val isMediaModeActive = selectedMode == "PHOTO" || selectedMode == "VIDEO"
            val currentMediaUrlLower = selectedMediaUrl?.lowercase().orEmpty()
            val isVideoAttachment = selectedMediaUrl != null && (
                selectedMediaType == "VIDEO" ||
                currentMediaUrlLower.contains("video") ||
                currentMediaUrlLower.endsWith(".mp4") ||
                currentMediaUrlLower.endsWith(".mov") ||
                currentMediaUrlLower.endsWith(".webm") ||
                currentMediaUrlLower.endsWith(".mkv")
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (showAttachmentPanel) 232.dp else 284.dp)
                    .graphicsLayer {
                        scaleX = previewCardScale.value
                        scaleY = previewCardScale.value
                    }
                    .pointerInput(isMediaModeActive) {
                        if (isMediaModeActive) return@pointerInput
                        detectTapGestures(
                            onDoubleTap = {
                                fontStyleIndex = (fontStyleIndex + 1) % 4
                                val newFontName = when (fontStyleIndex) {
                                    1 -> "Editorial"
                                    2 -> "Tech Code"
                                    3 -> "Neon Glow"
                                    else -> "Modèn Bold"
                                }
                                smartGestureHint = "Stil polis: $newFontName"
                            }
                        )
                    }
                    .pointerInput(isMediaModeActive) {
                        if (isMediaModeActive) return@pointerInput
                        detectDragGestures(
                            onDragStart = {
                                dragAccumX = 0f
                                dragAccumY = 0f
                            },
                            onDrag = { _, dragAmount ->
                                dragAccumX += dragAmount.x
                                dragAccumY += dragAmount.y
                            },
                            onDragEnd = {
                                val absX = kotlin.math.abs(dragAccumX)
                                val absY = kotlin.math.abs(dragAccumY)
                                if (absX > 65f && absX > absY * 1.2f) {
                                    if (dragAccumX < 0f) {
                                        switchBackgroundTheme(selectedGradientIndex + 1, 1)
                                    } else {
                                        switchBackgroundTheme(selectedGradientIndex - 1, -1)
                                    }
                                }
                            }
                        )
                    }
                    .testTag("status_live_preview_canvas")
            ) {
                // Smooth Entrance & Exit Animated Background Color & Pattern Layer (Hidden in Photo/Video mode)
                if (!isMediaModeActive) {
                    AnimatedContent(
                        targetState = activeGradient,
                        transitionSpec = {
                            val dir = bgTransitionDirection
                            val isChangingPatternFamily = initialState.bgType != targetState.bgType
                            val enterSlideFraction = if (isChangingPatternFamily) 0.34f else 0.26f
                            val exitSlideFraction = if (isChangingPatternFamily) 0.30f else 0.22f
                            val enterInitialScale = when (targetState.bgType) {
                                StatusBackgroundType.DOODLE_WALLPAPER -> 0.91f
                                StatusBackgroundType.MULTICOLOR_SOFT_LIGHT -> 0.93f
                                StatusBackgroundType.SIMPLE_SOLID -> 0.95f
                            }

                            (
                                fadeIn(
                                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                                ) + slideInHorizontally(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) { fullWidth ->
                                    (fullWidth * enterSlideFraction * dir).toInt()
                                } + scaleIn(
                                    initialScale = enterInitialScale,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            ).togetherWith(
                                fadeOut(
                                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                ) + slideOutHorizontally(
                                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                ) { fullWidth ->
                                    (-fullWidth * exitSlideFraction * dir).toInt()
                                } + scaleOut(
                                    targetScale = 1.05f,
                                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                )
                            ).using(SizeTransform(clip = true))
                        },
                        contentKey = { it.id },
                        label = "status_preview_bg_transition",
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("status_preview_bg_animated_content")
                    ) { presetState ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusDoodleWallpaper(presetState)
                                .testTag("status_preview_bg_layer_${presetState.id}")
                        )
                    }
                }

                // Clean Full-Format Media Preview (Supports portrait, square, and landscape cleanly without padding or muddy dark overlays)
                if (isMediaModeActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 260.dp, max = 460.dp)
                            .background(Color(0xFF0B1120)),
                        contentAlignment = Alignment.Center
                    ) {
                        val previewMediaUrl = selectedMediaUrl
                        if (!previewMediaUrl.isNullOrBlank()) {
                            if (isVideoAttachment) {
                                SmartVideoThumbnailImage(
                                    videoUrl = previewMediaUrl,
                                    contentDescription = "Preview videyo estati",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 260.dp, max = 460.dp)
                                        .testTag("status_media_preview_image")
                                )
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.52f))
                                        .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                        .clickable {
                                            activeEditingVideoUri = Uri.parse(previewMediaUrl)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Koupe oswa gade videyo",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            } else {
                                AsyncImage(
                                    model = previewMediaUrl.substringBefore("#"),
                                    contentDescription = "Preview imaj estati",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 260.dp, max = 460.dp)
                                        .testTag("status_media_preview_image")
                                )
                            }
                        } else {
                            // Empty Media Prompt: tap directly to import Photo or Video
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        mediaPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                        )
                                    }
                                    .padding(vertical = 48.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(GwowIndigoPrimary.copy(alpha = 0.22f))
                                        .border(1.dp, GwowCyanAccent.copy(alpha = 0.65f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = "Enpòte Foto oswa Videyo",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = "Peze pou enpòte Foto oswa Videyo",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "Sipòte tout fòma imaj ak videyo pwòp (Pòtrè, Kare, Peyizaj)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 11.5.sp
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Top Canvas Toolbar:
                // Left: Color Theme Palette Icon Button (only in TEXT/VOICE mode; hidden in PHOTO/VIDEO mode)
                // Center: Smart Gesture Feedback Pill (when a gesture occurs)
                // Right: Modern Tt Typography Control (always available for text & description) + Alignment Control (only in TEXT/VOICE mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isMediaModeActive) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(1.2.dp, animatedAccentColor.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    switchBackgroundTheme(selectedGradientIndex + 1, 1)
                                }
                                .testTag("status_theme_cycle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Chanje tèm koulè ak doodle (${activeGradient.name})",
                                    tint = animatedAccentColor,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer {
                                            rotationZ = paletteIconRotation
                                        }
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(34.dp))
                    }

                    AnimatedVisibility(
                        visible = smartGestureHint != null,
                        enter = fadeIn(tween(220)) +
                            slideInVertically(tween(220)) { -it / 2 } +
                            scaleIn(initialScale = 0.88f, animationSpec = tween(220)),
                        exit = fadeOut(tween(180)) +
                            slideOutVertically(tween(180)) { -it / 2 } +
                            scaleOut(targetScale = 0.90f, animationSpec = tween(180))
                    ) {
                        AnimatedContent(
                            targetState = smartGestureHint.orEmpty(),
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 3 })
                                    .togetherWith(fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 3 })
                            },
                            label = "smart_gesture_hint_transition"
                        ) { hintText ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.62f),
                                border = BorderStroke(0.8.dp, animatedAccentColor.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = hintText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Canvas Style Controls (Modern Tt Font Style always active for description; Alignment hidden in PHOTO/VIDEO mode)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { fontStyleIndex = (fontStyleIndex + 1) % 4 }
                                .testTag("status_font_style_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TextFields,
                                    contentDescription = "Stil polis",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = fontStyleLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        if (!isMediaModeActive) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.45f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { textAlignIndex = (textAlignIndex + 1) % 3 }
                                    .testTag("status_align_toggle")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (textAlignIndex) {
                                            1 -> Icons.AutoMirrored.Filled.FormatAlignLeft
                                            2 -> Icons.AutoMirrored.Filled.FormatAlignRight
                                            else -> Icons.Default.FormatAlignCenter
                                        },
                                        contentDescription = "Aliyeman tèks",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Center Content of the Live Preview Canvas:
                // Manages the unified Status Content directly (plus separated Kado & Sticker badges)
                if (selectedMode == "VOICE") {
                    val infiniteWave = rememberInfiniteTransition(label = "voice_wave")
                    val wavePhase by infiniteWave.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(550, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "wave_phase"
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isRecordingVoice) GwowRose else activeGradient.accentColor,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (isRecordingVoice) {
                                            isRecordingVoice = false
                                            if (content.isBlank()) {
                                                content = "🎙️ Mesaj vokal (${recordedVoiceSeconds.coerceAtLeast(5)}s) sou Estati Plaspam"
                                            }
                                        } else if (recordedVoiceSeconds > 0 && !isPlayingVoicePreview) {
                                            isPlayingVoicePreview = true
                                        } else {
                                            recordedVoiceSeconds = 0
                                            isRecordingVoice = true
                                        }
                                    }
                                    .testTag("status_voice_record_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when {
                                            isRecordingVoice -> Icons.Default.Stop
                                            isPlayingVoicePreview -> Icons.Default.Pause
                                            recordedVoiceSeconds > 0 -> Icons.Default.PlayArrow
                                            else -> Icons.Default.Mic
                                        },
                                        contentDescription = "Anrejistre vwa",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    val barWeights = listOf(0.4f, 0.75f, 1f, 0.6f, 0.9f, 0.5f, 0.85f, 1f, 0.65f, 0.45f, 0.8f, 0.55f)
                                    barWeights.forEachIndexed { idx, baseWeight ->
                                        val animatedFactor = if (isRecordingVoice || isPlayingVoicePreview) {
                                            ((baseWeight * wavePhase) + ((idx % 3) * 0.12f)).coerceIn(0.25f, 1f)
                                        } else {
                                            baseWeight * 0.45f
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height((30f * animatedFactor).dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isRecordingVoice) GwowRose else activeGradient.accentColor
                                                )
                                        )
                                    }
                                }

                                val mins = recordedVoiceSeconds / 60
                                val secs = recordedVoiceSeconds % 60
                                val timerFormatted = String.format("%02d:%02d", mins, secs)
                                Text(
                                    text = when {
                                        isRecordingVoice -> "🔴 Ap anrejistre... $timerFormatted"
                                        isPlayingVoicePreview -> "🔊 Ap jwe preview vokal la ($timerFormatted)"
                                        recordedVoiceSeconds > 0 -> "✅ Nòt vokal pare ($timerFormatted) • Peze pou tande"
                                        else -> "Peze mikwo a pou anrejistre yon Estati Vokal"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }

                        BasicTextField(
                            value = content,
                            onValueChange = { if (it.length <= 500) content = it },
                            maxLines = 3,
                            cursorBrush = SolidColor(activeGradient.accentColor),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            ),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (content.isEmpty()) {
                                        Text(
                                            text = "Tape kontni estati vokal ou a isit la...",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White.copy(alpha = 0.65f),
                                                textAlign = TextAlign.Center
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_content_input")
                        )
                    }
                } else if (!isMediaModeActive) {
                    // Direct Inline Unified Status Content on the Live Preview Card (TEXT mode only)
                    // In PHOTO/VIDEO mode, 'Tape kontni...' is removed from the middle of the image!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp, vertical = 48.dp),
                        horizontalAlignment = when (textAlignIndex) {
                            1 -> Alignment.Start
                            2 -> Alignment.End
                            else -> Alignment.CenterHorizontally
                        },
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Resplendent Canvas Overlay for VIP Kado & Animated Sticker
                        if (selectedGiftItem != null || selectedStickerOverlay != null) {
                            Row(
                                modifier = Modifier.padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                selectedGiftItem?.let { gift ->
                                    ResplendentStatusGiftShowcase(
                                        gift = gift,
                                        artworkSize = 68.dp,
                                        onRemove = { selectedGiftItem = null },
                                        modifier = Modifier.testTag("status_canvas_gift_badge")
                                    )
                                }

                                selectedStickerOverlay?.let { sticker ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Black.copy(alpha = 0.46f),
                                        border = BorderStroke(1.dp, activeGradient.accentColor.copy(alpha = 0.75f)),
                                        modifier = Modifier.testTag("status_canvas_sticker_badge")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            AnimatedStickerVisual(
                                                sticker = sticker,
                                                size = 28.dp
                                            )
                                            Text(
                                                text = sticker.name,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    fontSize = 11.sp
                                                )
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Retire sticker",
                                                tint = Color.White.copy(alpha = 0.8f),
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .clickable { selectedStickerOverlay = null }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Adaptive typography size for the unified status content
                        val dynamicFontSize = when {
                            content.length <= 80 -> 21.sp
                            content.length <= 180 -> 17.5.sp
                            else -> 15.sp
                        }
                        val dynamicLineHeight = when {
                            content.length <= 80 -> 27.sp
                            content.length <= 180 -> 23.sp
                            else -> 20.5.sp
                        }

                        val statusContentStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = resolvedFontFamily,
                            fontStyle = if (fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal,
                            fontWeight = if (content.length <= 120) FontWeight.ExtraBold else FontWeight.Bold,
                            fontSize = dynamicFontSize,
                            lineHeight = dynamicLineHeight,
                            color = Color.White,
                            textAlign = resolvedTextAlign,
                            shadow = if (fontStyleIndex == 3) {
                                Shadow(
                                    color = activeGradient.accentColor,
                                    offset = Offset(0f, 0f),
                                    blurRadius = 16f
                                )
                            } else null
                        )

                        val smartTagVisualTransformation = rememberStatusSmartTagVisualTransformation(
                            hashtagColor = Color(0xFF7DD3FC),
                            mentionColor = Color(0xFFFEF08A)
                        )

                        BasicTextField(
                            value = content,
                            onValueChange = { if (it.length <= 500) content = it },
                            maxLines = 7,
                            cursorBrush = SolidColor(activeGradient.accentColor),
                            visualTransformation = smartTagVisualTransformation,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Default
                            ),
                            textStyle = statusContentStyle,
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = when (textAlignIndex) {
                                        1 -> Alignment.CenterStart
                                        2 -> Alignment.CenterEnd
                                        else -> Alignment.Center
                                    }
                                ) {
                                    if (content.isEmpty()) {
                                        Text(
                                            text = "Tape kontni estati w la... (#hashtag @mention)",
                                            style = statusContentStyle.copy(
                                                color = Color.White.copy(alpha = 0.68f)
                                            ),
                                            textAlign = resolvedTextAlign,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_content_input")
                        )
                    }
                } else if (selectedGiftItem != null || selectedStickerOverlay != null) {
                    // In PHOTO/VIDEO mode, keep only optional Kado/Sticker badge at top-start without any text input in the middle of the image
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 12.dp, top = 50.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        selectedGiftItem?.let { gift ->
                            ResplendentStatusGiftShowcase(
                                gift = gift,
                                artworkSize = 56.dp,
                                onRemove = { selectedGiftItem = null },
                                modifier = Modifier.testTag("status_canvas_gift_badge")
                            )
                        }
                        selectedStickerOverlay?.let { sticker ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.46f),
                                border = BorderStroke(1.dp, activeGradient.accentColor.copy(alpha = 0.75f)),
                                modifier = Modifier.testTag("status_canvas_sticker_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AnimatedStickerVisual(
                                        sticker = sticker,
                                        size = 24.dp
                                    )
                                    Text(
                                        text = sticker.name,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Retire sticker",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .clickable { selectedStickerOverlay = null }
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Canvas Footer (INSIDE the Preview Card):
                // - Left: Small interactive Attachment Panel Toggle Button ("Atachman") — ONLY way to open the panel!
                // - Middle: Live Music Ticker
                // - Right: Character Counter & Clear/Reset Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Inner Bottom Preview Attachment Toggle Button (ONLY trigger that opens the Attachment Panel)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (showAttachmentPanel) {
                            activeGradient.accentColor.copy(alpha = 0.92f)
                        } else {
                            Color.Black.copy(alpha = 0.50f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (showAttachmentPanel) Color.White else activeGradient.accentColor.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier
                            .onGloballyPositioned { coords ->
                                attachmentToggleBounds = coords.boundsInRoot()
                            }
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                showAttachmentPanel = !showAttachmentPanel
                            }
                            .testTag("status_attachment_toggle_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (showAttachmentPanel) {
                                    Icons.Default.KeyboardArrowDown
                                } else {
                                    Icons.Default.AddCircle
                                },
                                contentDescription = "Afiche panèl atachman",
                                tint = if (showAttachmentPanel) Color(0xFF0F172A) else activeGradient.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Atachman",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = if (showAttachmentPanel) Color(0xFF0F172A) else Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Live Music Ticker (displays active audio track without auto-opening attachment panel)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = activeGradient.accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = selectedAudioTrack,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selectedMode != "VOICE") {
                            Text(
                                text = "${content.length}/500",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                )
                            )
                        }

                        if (content.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.38f),
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        content = ""
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Efase tèks",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        if (selectedMode == "VOICE" && recordedVoiceSeconds > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        isRecordingVoice = false
                                        isPlayingVoicePreview = false
                                        recordedVoiceSeconds = 0
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Rekòmanse",
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Rekòmanse",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontSize = 9.5.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Contextual Media Action Bar + Dedicated Caption Input outside the image (Shown when in PHOTO or VIDEO mode)
            AnimatedVisibility(
                visible = isMediaModeActive,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Action Row: Import Photo/Video + Image Laboratory + Video Trimmer + Remove Media
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Import Photo / Video Button
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GwowIndigoPrimary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, GwowIndigoPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    mediaPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                }
                                .testTag("status_gallery_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Enpòte Foto oswa Videyo",
                                    tint = if (isDark) GwowCyanAccent else GwowIndigoPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Enpòte Foto / Videyo",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GwowCyanAccent else GwowIndigoPrimary,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }

                        val editableMediaUrl = selectedMediaUrl
                        if (!editableMediaUrl.isNullOrBlank()) {
                            if (isVideoAttachment) {
                                // Video Trimmer Button ("Koupe Videyo")
                                val isSegmentTrimmed = RecordedVideoBundleHelper.hasTrimSegment(editableMediaUrl)
                                val trimRangeText = RecordedVideoBundleHelper.formatTrimSegmentLabel(editableMediaUrl)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFFF1E8A).copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            activeEditingVideoUri = Uri.parse(editableMediaUrl)
                                        }
                                        .testTag("status_open_video_trimmer_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCut,
                                            contentDescription = "Koupe videyo",
                                            tint = Color(0xFFFF1E8A),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isSegmentTrimmed) "✂ $trimRangeText" else "Koupe Videyo",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFF1E8A),
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            } else {
                                // Image Laboratory Button ("Laboratwa Imaj")
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GwowCyanAccent.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            activeEditingImageUri = Uri.parse(editableMediaUrl)
                                        }
                                        .testTag("status_open_image_lab_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Laboratwa Imaj",
                                            tint = if (isDark) GwowCyanAccent else GwowIndigoPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Laboratwa Imaj",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) GwowCyanAccent else GwowIndigoPrimary,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // Clear / Remove Attached Media Button
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        selectedMediaUrl = null
                                    }
                                    .testTag("status_remove_media_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Retire medya",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Clean Description Input (Deskripsyon) outside the image preview, styled by the modern Tt font selector
                    val smartTagVisualTransformation = rememberStatusSmartTagVisualTransformation(
                        hashtagColor = GwowIndigoPrimary,
                        mentionColor = Color(0xFFD97706)
                    )
                    val descriptionTextStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = resolvedFontFamily,
                        fontStyle = if (fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal,
                        fontWeight = if (fontStyleIndex == 0 || fontStyleIndex == 3) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 14.sp,
                        shadow = if (fontStyleIndex == 3) {
                            Shadow(
                                color = GwowCyanAccent.copy(alpha = 0.65f),
                                offset = Offset(0f, 0f),
                                blurRadius = 10f
                            )
                        } else null
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDark) Color(0xFF162032) else Color.White,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BasicTextField(
                            value = content,
                            onValueChange = { if (it.length <= 500) content = it },
                            maxLines = 4,
                            cursorBrush = SolidColor(GwowIndigoPrimary),
                            visualTransformation = smartTagVisualTransformation,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Default
                            ),
                            textStyle = descriptionTextStyle,
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (content.isEmpty()) {
                                        Text(
                                            text = "Ajoute yon deskripsyon pou foto/videyo w la... (#hashtag @mention)",
                                            style = descriptionTextStyle.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                fontSize = 13.5.sp,
                                                shadow = null
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_content_input")
                        )
                    }
                }
            }

            // 5. Status Studio Attachment Panel:
            //    - Flush at the exact same level/width as the Bottom Sheet (menm nivo ak bottom sheet korekteman)
            //    - Opens ONLY when the user clicks the inner Atachman toggle button
            //    - Separates Emoji (Kò Emoji) and Kado (Kò Kado) into 2 completely distinct bodies & behaviors
            AnimatedVisibility(
                visible = showAttachmentPanel,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                var panelDragX by remember { mutableFloatStateOf(0f) }
                var panelDragY by remember { mutableFloatStateOf(0f) }

                Surface(
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    color = if (isDark) Color(0xFF111A2E) else Color(0xFFF1F5F9),
                    tonalElevation = 8.dp,
                    shadowElevation = 10.dp,
                    border = BorderStroke(
                        1.dp,
                        if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            attachmentPanelBounds = coords.boundsInRoot()
                        }
                        .testTag("status_attachment_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Drag/Level Indicator + 2-Tab Selector Header flush inside the Bottom Sheet
                        // (Drag gesture is scoped to the header so horizontal LazyRows scroll smoothly!)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = {
                                            panelDragX = 0f
                                            panelDragY = 0f
                                        },
                                        onDrag = { _, dragAmount ->
                                            panelDragX += dragAmount.x
                                            panelDragY += dragAmount.y
                                        },
                                        onDragEnd = {
                                            val absX = kotlin.math.abs(panelDragX)
                                            val absY = kotlin.math.abs(panelDragY)
                                            if (absX > 60f && absX > absY * 1.2f) {
                                                attachmentTabIndex = if (panelDragX < 0f) 1 else 0
                                            } else if (panelDragY > 65f && absY > absX * 1.2f) {
                                                showAttachmentPanel = false
                                            }
                                        }
                                    )
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDark) Color.White.copy(alpha = 0.22f)
                                        else Color.Black.copy(alpha = 0.16f)
                                    )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isDark) Color(0xFF0B1120).copy(alpha = 0.78f)
                                        else Color.White.copy(alpha = 0.90f)
                                    )
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val tabs = listOf(
                                    Triple(0, "Kado & Sticker", Icons.Default.CardGiftcard),
                                    Triple(1, "Son Lokal & Odyo", Icons.Default.LibraryMusic)
                                )
                                tabs.forEach { (idx, label, icon) ->
                                    val isSelectedTab = attachmentTabIndex == idx
                                    val tabBg by animateColorAsState(
                                        targetValue = if (isSelectedTab) GwowIndigoPrimary else Color.Transparent,
                                        animationSpec = tween(180),
                                        label = "status_attach_tab_bg"
                                    )
                                    val tabTextColor = if (isSelectedTab) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(tabBg)
                                            .clickable { attachmentTabIndex = idx }
                                            .padding(vertical = 8.dp, horizontal = 6.dp)
                                            .testTag(
                                                if (idx == 0) "status_attachment_tab_emoji"
                                                else "status_attachment_tab_audio"
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = tabTextColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelectedTab) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                color = tabTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (attachmentTabIndex == 0) {
                            // TAB 0: Smart Hashtag & Mention System + Seamless Borderless/Backgroundless Scrollable Kado + Animated Stickers
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // A. Smart Hashtag (#) & Mention (@) System (replaces Category & "Ranpli ak modèl")
                                val trailingWord = remember(content) {
                                    val lastIdx = content.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
                                    if (lastIdx == -1) content else content.substring(lastIdx + 1)
                                }
                                val activeTypingPrefix = remember(trailingWord) {
                                    when {
                                        trailingWord.startsWith("#") -> "#"
                                        trailingWord.startsWith("@") -> "@"
                                        else -> null
                                    }
                                }
                                val smartOrderedSuggestions = remember(content, smartTagFilterMode, activeTypingPrefix, selectedGiftItem, selectedMode) {
                                    val lowerContent = content.lowercase()
                                    val baseFiltered = SmartStatusTagCatalog.filter { item ->
                                        when {
                                            activeTypingPrefix == "#" -> !item.isMention &&
                                                (trailingWord.length <= 1 || item.token.contains(trailingWord.drop(1), ignoreCase = true))
                                            activeTypingPrefix == "@" -> item.isMention &&
                                                (trailingWord.length <= 1 || item.token.contains(trailingWord.drop(1), ignoreCase = true))
                                            smartTagFilterMode == 1 -> !item.isMention
                                            smartTagFilterMode == 2 -> item.isMention
                                            else -> true
                                        }
                                    }.ifEmpty { SmartStatusTagCatalog }

                                    baseFiltered.sortedByDescending { item ->
                                        var score = 0
                                        if (activeTypingPrefix == "#" && !item.isMention) score += 50
                                        if (activeTypingPrefix == "@" && item.isMention) score += 50
                                        item.keywords.forEach { kw ->
                                            if (lowerContent.contains(kw.trim())) score += 20
                                        }
                                        if (selectedGiftItem != null && item.token == "#KreyatèVIP") score += 15
                                        if (selectedMode == "VOICE" && item.token == "#VibeMizik") score += 15
                                        score
                                    }
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.testTag("status_smart_hashtag_mention_section")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = GwowCyanAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (activeTypingPrefix == "#") {
                                                    "Sijesyon #Hashtag an tan reyèl"
                                                } else if (activeTypingPrefix == "@") {
                                                    "Sijesyon @Mention an tan reyèl"
                                                } else {
                                                    "Hashtag & Mention Entelijan"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        // Filter & Quick Prefix Trigger Pills (Tout | #Hashtag | @Mention)
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val filterModes = listOf(
                                                0 to "Tout",
                                                1 to "#Hashtag",
                                                2 to "@Mention"
                                            )
                                            filterModes.forEach { (modeIdx, modeLabel) ->
                                                val isSelectedFilter = smartTagFilterMode == modeIdx
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = if (isSelectedFilter) {
                                                        GwowIndigoPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                    },
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .clickable {
                                                            smartTagFilterMode = modeIdx
                                                        }
                                                        .testTag("status_smart_filter_$modeIdx")
                                                ) {
                                                    Text(
                                                        text = modeLabel,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.5.sp,
                                                            color = if (isSelectedFilter) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("status_smart_tag_row"),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(smartOrderedSuggestions, key = { it.token }) { tagItem ->
                                            val isTagActive = remember(content, tagItem.token) {
                                                Regex("(?<=^|\\s)${Regex.escape(tagItem.token)}(?=\\s|$)", RegexOption.IGNORE_CASE)
                                                    .containsMatchIn(content)
                                            }
                                            val tagColor = Color(tagItem.accentHex)

                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (isTagActive) {
                                                    tagColor.copy(alpha = 0.24f)
                                                } else if (isDark) {
                                                    Color(0xFF0B1324).copy(alpha = 0.85f)
                                                } else {
                                                    Color.White
                                                },
                                                border = BorderStroke(
                                                    width = if (isTagActive) 1.4.dp else 1.dp,
                                                    color = if (isTagActive) tagColor else tagColor.copy(alpha = 0.35f)
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable {
                                                        content = applySmartStatusTagToken(content, tagItem.token)
                                                        smartGestureHint = if (isTagActive) {
                                                            "${tagItem.token} retire"
                                                        } else {
                                                            "Ajoute: ${tagItem.token}"
                                                        }
                                                    }
                                                    .testTag("status_smart_tag_${tagItem.token}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Text(
                                                        text = tagItem.token,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.sp,
                                                            color = if (isTagActive) {
                                                                if (isDark) Color.White else GwowIndigoPrimary
                                                            } else if (tagItem.isMention) {
                                                                if (isDark) Color(0xFFFDE047) else Color(0xFFB45309)
                                                            } else {
                                                                if (isDark) Color(0xFF7DD3FC) else GwowIndigoPrimary
                                                            }
                                                        )
                                                    )
                                                    Text(
                                                        text = tagItem.badgeLabel,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 8.5.sp,
                                                            color = tagColor
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // B. KADO & REKONPANS VIP:
                                //    - Zero border & zero card background on the section container ("retire bòdi nan kat kado & rekonpans vip")
                                //    - Zero border & zero card background on each gift item ("ni sou kado yo, pou yo paret komsi yo pa gen bg")
                                //    - Horizontally scrollable across all 14 resplendent VIP gifts ("fè lis tout kado yo kab defile pou si user a vle wè tout")
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("status_gift_body"),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CardGiftcard,
                                                contentDescription = null,
                                                tint = Color(0xFFF59E0B),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Kado & Rekonpans VIP",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                        }
                                        Text(
                                            text = "Glise pou wè tout (${StatusGiftCatalog.size}) →",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 9.5.sp,
                                                color = Color(0xFFF59E0B)
                                            )
                                        )
                                    }

                                    val giftColumns = remember { StatusGiftCatalog.chunked(2) }
                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("status_gift_scroll_row"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(giftColumns) { columnGifts ->
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                columnGifts.forEach { gift ->
                                                    val isGiftSelected = selectedGiftItem?.id == gift.id
                                                    val giftScale by animateFloatAsState(
                                                        targetValue = if (isGiftSelected) 1.12f else 1.0f,
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessMediumLow
                                                        ),
                                                        label = "gift_item_scale_${gift.id}"
                                                    )

                                                    // Pure background-less, border-less floating Gift item
                                                    Column(
                                                        modifier = Modifier
                                                            .width(78.dp)
                                                            .graphicsLayer {
                                                                scaleX = giftScale
                                                                scaleY = giftScale
                                                            }
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .clickable {
                                                                selectedGiftItem = if (isGiftSelected) null else gift
                                                                smartGestureHint = if (isGiftSelected) {
                                                                    "Kado retire"
                                                                } else {
                                                                    "🎁 Kado ajoute: ${gift.label}"
                                                                }
                                                            }
                                                            .padding(vertical = 4.dp, horizontal = 2.dp)
                                                            .testTag("status_gift_${gift.id}"),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            if (isGiftSelected) {
                                                                // Soft open aura glow when selected (no box or border!)
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(54.dp)
                                                                        .background(
                                                                            brush = Brush.radialGradient(
                                                                                colors = listOf(
                                                                                    Color(0xFFFEF08A).copy(alpha = 0.45f),
                                                                                    Color(gift.accentHex).copy(alpha = 0.25f),
                                                                                    Color.Transparent
                                                                                )
                                                                            ),
                                                                            shape = CircleShape
                                                                        )
                                                                )
                                                            }
                                                            StatusGiftArtwork(
                                                                gift = gift,
                                                                size = 46.dp
                                                            )
                                                            if (isGiftSelected) {
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = "Chwazi",
                                                                    tint = Color(0xFFFEF08A),
                                                                    modifier = Modifier
                                                                        .size(14.dp)
                                                                        .align(Alignment.TopEnd)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = gift.label,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 9.5.sp,
                                                                color = if (isGiftSelected) {
                                                                    Color(gift.accentHex)
                                                                } else {
                                                                    MaterialTheme.colorScheme.onSurface
                                                                }
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = gift.tierBadge,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 8.sp,
                                                                color = Color(gift.accentHex)
                                                            ),
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // D. Animated Stickers Grid (Separate from both Text Emojis & VIP Gifts)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                ) {
                                    AnimatedStickerPicker(
                                        onStickerSelected = { sticker ->
                                            selectedStickerOverlay = if (selectedStickerOverlay?.id == sticker.id) {
                                                null
                                            } else {
                                                sticker
                                            }
                                        }
                                    )
                                }
                            }
                        } else {
                            // TAB 1: Son Lokal & Odyo Anbyans
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Button to Pick Local Sound File from Phone Storage
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GwowIndigoPrimary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.2.dp, GwowCyanAccent.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            localAudioPickerLauncher.launch("audio/*")
                                        }
                                        .testTag("status_local_audio_picker_btn")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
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
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(GwowIndigoPrimary, GwowCyanAccent)
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AudioFile,
                                                    contentDescription = "Chwazi son lokal",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = "Chwazi Son Lokal sou Telefòn lan",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                                Text(
                                                    text = if (isCustomLocalAudio) {
                                                        "Chwazi kounye a: $selectedAudioTrack"
                                                    } else {
                                                        "MP3, WAV, M4A oswa nòt odyo lokal pou estati w la"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontSize = 10.sp
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Default.FolderOpen,
                                            contentDescription = "Ouvri fichye odyo",
                                            tint = if (isDark) GwowCyanAccent else GwowIndigoPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Curated Local & Studio Sound Tracks List
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = GwowCyanAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Bibliyotèk Son Lokal & Odyo Anbyans",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AmbientAudioTracks.forEach { track ->
                                        val isTrackSelected = selectedAudioTrack == track
                                        Surface(
                                            shape = RoundedCornerShape(13.dp),
                                            color = if (isTrackSelected) {
                                                GwowCyanAccent.copy(alpha = 0.16f)
                                            } else {
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                            },
                                            border = BorderStroke(
                                                width = if (isTrackSelected) 1.2.dp else 0.8.dp,
                                                color = if (isTrackSelected) GwowCyanAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(13.dp))
                                                .clickable {
                                                    selectedAudioTrack = track
                                                    isCustomLocalAudio = track.startsWith("Son Lokal")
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
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isTrackSelected) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                                                        contentDescription = null,
                                                        tint = if (isTrackSelected) GwowCyanAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = track,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = if (isTrackSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                            color = if (isTrackSelected) {
                                                                if (isDark) GwowCyanAccent else GwowIndigoPrimary
                                                            } else {
                                                                MaterialTheme.colorScheme.onSurface
                                                            }
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (isTrackSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Chwazi",
                                                        tint = GwowCyanAccent,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Subtle Smart Gesture Footer Hint
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Swipe,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Jès Entelijan: Glise agoch/adwat pou chanje tèm oswa onglè • Klike deyò pou fèmen",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // Full-screen Image Laboratory modal for editing the attached status image
    val activeLabUri = activeEditingImageUri
    if (activeLabUri != null) {
        ChatImageLaboratory(
            imageUri = activeLabUri,
            onDismiss = { activeEditingImageUri = null },
            onSendEditedImage = { editedUri, _ ->
                selectedMediaUrl = editedUri
                selectedMediaType = "PHOTO"
                activeEditingImageUri = null
                Toast.makeText(context, "Imaj modifye avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Full-screen Video Laboratory Trimmer modal for cutting/trimming the attached status video
    val activeVideoUri = activeEditingVideoUri
    if (activeVideoUri != null) {
        VideoLaboratoryTrimmer(
            videoUri = activeVideoUri,
            onDismiss = { activeEditingVideoUri = null },
            onApplyTrim = { trimmedUri, _, _ ->
                selectedMediaUrl = trimmedUri
                selectedMediaType = "VIDEO"
                activeEditingVideoUri = null
                Toast.makeText(context, "Videyo koupe avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
