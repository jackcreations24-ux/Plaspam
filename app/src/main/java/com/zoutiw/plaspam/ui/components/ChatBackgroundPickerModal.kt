package com.zoutiw.plaspam.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

/**
 * Curated wallpaper preset for Private Chat conversations, with harmonized
 * incoming and outgoing message bubble color palettes.
 */
data class ChatBackgroundPreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val gradientColors: List<Color>,
    val doodleColor: Color,
    val ambientTopColor: Color,
    val ambientBottomColor: Color,
    val isDark: Boolean,
    val outgoingBubbleColors: List<Color>,
    val outgoingBorderColors: List<Color>,
    val incomingBubbleColors: List<Color>,
    val incomingBorderColors: List<Color>,
    val incomingTextColor: Color,
    val incomingSecondaryTextColor: Color,
    val accentColor: Color
) {
    val brush: Brush
        get() = Brush.verticalGradient(colors = gradientColors)

    val outgoingBubbleBrush: Brush
        get() = Brush.linearGradient(
            colors = outgoingBubbleColors,
            start = Offset(0f, 0f),
            end = Offset(500f, 400f)
        )

    val outgoingBorderBrush: Brush
        get() = Brush.linearGradient(colors = outgoingBorderColors)

    val incomingBubbleBrush: Brush
        get() = Brush.verticalGradient(colors = incomingBubbleColors)

    val incomingBorderBrush: Brush
        get() = Brush.linearGradient(colors = incomingBorderColors)
}

val ChatBackgroundPresets: List<ChatBackgroundPreset> = listOf(
    ChatBackgroundPreset(
        id = "default",
        label = "Klasik Plaspam",
        subtitle = "Blan Pèl & Glas",
        gradientColors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF8FAFC),
            Color(0xFFEEF2FF)
        ),
        doodleColor = Color(0xFF5145E5).copy(alpha = 0.075f),
        ambientTopColor = Color(0xFF5145E5).copy(alpha = 0.06f),
        ambientBottomColor = Color(0xFF7C3AED).copy(alpha = 0.055f),
        isDark = false,
        outgoingBubbleColors = listOf(
            Color(0xFF5145E5).copy(alpha = 0.95f),
            Color(0xFF5B4CF0).copy(alpha = 0.96f),
            Color(0xFF7C3AED).copy(alpha = 0.94f)
        ),
        outgoingBorderColors = listOf(
            Color.White.copy(alpha = 0.45f),
            Color(0xFF7C3AED).copy(alpha = 0.35f),
            Color(0xFF5145E5).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color.White.copy(alpha = 0.94f),
            PlaspamGlassTokens.LightSecondaryPearl.copy(alpha = 0.90f),
            PlaspamGlassTokens.LightSubtleIceSurface.copy(alpha = 0.86f)
        ),
        incomingBorderColors = listOf(
            Color.White.copy(alpha = 0.96f),
            Color(0xFF5145E5).copy(alpha = 0.18f),
            Color(0xFF7C3AED).copy(alpha = 0.14f)
        ),
        incomingTextColor = PlaspamGlassTokens.LightTextPrimary,
        incomingSecondaryTextColor = PlaspamGlassTokens.LightTextSecondary,
        accentColor = Color(0xFF5145E5)
    ),
    ChatBackgroundPreset(
        id = "royal_gold",
        label = "Lò Wayal",
        subtitle = "Obsidyen & Lò",
        gradientColors = listOf(
            Color(0xFF1C1408),
            Color(0xFF3B280C),
            Color(0xFF6B4710)
        ),
        doodleColor = Color(0xFFFBBF24).copy(alpha = 0.14f),
        ambientTopColor = Color(0xFFF59E0B).copy(alpha = 0.16f),
        ambientBottomColor = Color(0xFFD97706).copy(alpha = 0.14f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFFD97706).copy(alpha = 0.96f),
            Color(0xFFB45309).copy(alpha = 0.96f),
            Color(0xFF92400E).copy(alpha = 0.95f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFFFDE68A).copy(alpha = 0.65f),
            Color(0xFFF59E0B).copy(alpha = 0.45f),
            Color(0xFFB45309).copy(alpha = 0.60f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF2E210D).copy(alpha = 0.92f),
            Color(0xFF231809).copy(alpha = 0.90f),
            Color(0xFF1A1206).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color(0xFFFBBF24).copy(alpha = 0.42f),
            Color(0xFFD97706).copy(alpha = 0.25f),
            Color(0xFF78350F).copy(alpha = 0.35f)
        ),
        incomingTextColor = Color(0xFFFEF3C7),
        incomingSecondaryTextColor = Color(0xFFFDE68A).copy(alpha = 0.78f),
        accentColor = Color(0xFFFBBF24)
    ),
    ChatBackgroundPreset(
        id = "midnight_blue",
        label = "Ble Minwi",
        subtitle = "Nwi Kosmik",
        gradientColors = listOf(
            Color(0xFF0B1120),
            Color(0xFF1E1B4B),
            Color(0xFF1D4ED8)
        ),
        doodleColor = Color(0xFF93C5FD).copy(alpha = 0.13f),
        ambientTopColor = Color(0xFF6366F1).copy(alpha = 0.18f),
        ambientBottomColor = Color(0xFF38BDF8).copy(alpha = 0.15f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFF2563EB).copy(alpha = 0.96f),
            Color(0xFF1D4ED8).copy(alpha = 0.96f),
            Color(0xFF4F46E5).copy(alpha = 0.95f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFF93C5FD).copy(alpha = 0.60f),
            Color(0xFF60A5FA).copy(alpha = 0.40f),
            Color(0xFF3B82F6).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF172554).copy(alpha = 0.92f),
            Color(0xFF0F172A).copy(alpha = 0.90f),
            Color(0xFF1E1B4B).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color(0xFF93C5FD).copy(alpha = 0.40f),
            Color(0xFF6366F1).copy(alpha = 0.28f),
            Color(0xFF1D4ED8).copy(alpha = 0.35f)
        ),
        incomingTextColor = Color(0xFFEFF6FF),
        incomingSecondaryTextColor = Color(0xFFBFDBFE).copy(alpha = 0.80f),
        accentColor = Color(0xFF60A5FA)
    ),
    ChatBackgroundPreset(
        id = "emerald_forest",
        label = "Forè Emwòd",
        subtitle = "Vèt Natirèl",
        gradientColors = listOf(
            Color(0xFF062C22),
            Color(0xFF065F46),
            Color(0xFF0D9488)
        ),
        doodleColor = Color(0xFF6EE7B7).copy(alpha = 0.14f),
        ambientTopColor = Color(0xFF10B981).copy(alpha = 0.16f),
        ambientBottomColor = Color(0xFF2DD4BF).copy(alpha = 0.14f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFF059669).copy(alpha = 0.96f),
            Color(0xFF047857).copy(alpha = 0.96f),
            Color(0xFF0F766E).copy(alpha = 0.95f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFFA7F3D0).copy(alpha = 0.60f),
            Color(0xFF34D399).copy(alpha = 0.42f),
            Color(0xFF059669).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF064E3B).copy(alpha = 0.92f),
            Color(0xFF042F2E).copy(alpha = 0.90f),
            Color(0xFF022C22).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color(0xFF6EE7B7).copy(alpha = 0.40f),
            Color(0xFF10B981).copy(alpha = 0.25f),
            Color(0xFF0D9488).copy(alpha = 0.32f)
        ),
        incomingTextColor = Color(0xFFECFDF5),
        incomingSecondaryTextColor = Color(0xFFA7F3D0).copy(alpha = 0.80f),
        accentColor = Color(0xFF34D399)
    ),
    ChatBackgroundPreset(
        id = "sunset_coral",
        label = "Kouche Solèy",
        subtitle = "Woz & Koray",
        gradientColors = listOf(
            Color(0xFF4C0519),
            Color(0xFF9F1239),
            Color(0xFFEA580C)
        ),
        doodleColor = Color(0xFFFDA4AF).copy(alpha = 0.15f),
        ambientTopColor = Color(0xFFF43F5E).copy(alpha = 0.16f),
        ambientBottomColor = Color(0xFFFB923C).copy(alpha = 0.16f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFFE11D48).copy(alpha = 0.96f),
            Color(0xFFBE123C).copy(alpha = 0.96f),
            Color(0xFFEA580C).copy(alpha = 0.94f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFFFECDD3).copy(alpha = 0.60f),
            Color(0xFFFB7185).copy(alpha = 0.42f),
            Color(0xFFF97316).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF4C0519).copy(alpha = 0.92f),
            Color(0xFF3B0714).copy(alpha = 0.90f),
            Color(0xFF2A0610).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color(0xFFFDA4AF).copy(alpha = 0.42f),
            Color(0xFFF43F5E).copy(alpha = 0.28f),
            Color(0xFFEA580C).copy(alpha = 0.30f)
        ),
        incomingTextColor = Color(0xFFFFF1F2),
        incomingSecondaryTextColor = Color(0xFFFECDD3).copy(alpha = 0.82f),
        accentColor = Color(0xFFFB7185)
    ),
    ChatBackgroundPreset(
        id = "purple_nebula",
        label = "Nèbiloz Vyolèt",
        subtitle = "Vyolèt & Majenta",
        gradientColors = listOf(
            Color(0xFF2E1065),
            Color(0xFF581C87),
            Color(0xFF9D174D)
        ),
        doodleColor = Color(0xFFE9D5FF).copy(alpha = 0.14f),
        ambientTopColor = Color(0xFFA855F7).copy(alpha = 0.18f),
        ambientBottomColor = Color(0xFFEC4899).copy(alpha = 0.16f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFF9333EA).copy(alpha = 0.96f),
            Color(0xFF7E22CE).copy(alpha = 0.96f),
            Color(0xFFC026D3).copy(alpha = 0.94f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFFF3E8FF).copy(alpha = 0.62f),
            Color(0xFFD8B4FE).copy(alpha = 0.42f),
            Color(0xFFA855F7).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF3B0764).copy(alpha = 0.92f),
            Color(0xFF2E1065).copy(alpha = 0.90f),
            Color(0xFF1E093E).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color(0xFFE9D5FF).copy(alpha = 0.42f),
            Color(0xFFC084FC).copy(alpha = 0.28f),
            Color(0xFFEC4899).copy(alpha = 0.30f)
        ),
        incomingTextColor = Color(0xFFFAF5FF),
        incomingSecondaryTextColor = Color(0xFFE9D5FF).copy(alpha = 0.82f),
        accentColor = Color(0xFFD8B4FE)
    ),
    ChatBackgroundPreset(
        id = "ocean_cyan",
        label = "Oseyan Siyan",
        subtitle = "Lagoon & Azir",
        gradientColors = listOf(
            Color(0xFF083344),
            Color(0xFF0E7490),
            Color(0xFF0284C7)
        ),
        doodleColor = Color(0xFFA5F3FC).copy(alpha = 0.15f),
        ambientTopColor = Color(0xFF06B6D4).copy(alpha = 0.18f),
        ambientBottomColor = Color(0xFF38BDF8).copy(alpha = 0.15f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFF0891B2).copy(alpha = 0.96f),
            Color(0xFF0284C7).copy(alpha = 0.96f),
            Color(0xFF0369A1).copy(alpha = 0.95f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFFCFFAFE).copy(alpha = 0.62f),
            Color(0xFF67E8F9).copy(alpha = 0.42f),
            Color(0xFF06B6D4).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF083344).copy(alpha = 0.92f),
            Color(0xFF0C4A6E).copy(alpha = 0.90f),
            Color(0xFF062635).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color(0xFFA5F3FC).copy(alpha = 0.42f),
            Color(0xFF38BDF8).copy(alpha = 0.28f),
            Color(0xFF0284C7).copy(alpha = 0.32f)
        ),
        incomingTextColor = Color(0xFFECFEFF),
        incomingSecondaryTextColor = Color(0xFFA5F3FC).copy(alpha = 0.82f),
        accentColor = Color(0xFF38BDF8)
    ),
    ChatBackgroundPreset(
        id = "rose_quartz",
        label = "Woz Kwatz",
        subtitle = "Pastèl Dou",
        gradientColors = listOf(
            Color(0xFFFFF1F2),
            Color(0xFFFCE7F3),
            Color(0xFFEDE9FE)
        ),
        doodleColor = Color(0xFFDB2777).copy(alpha = 0.10f),
        ambientTopColor = Color(0xFFF472B6).copy(alpha = 0.12f),
        ambientBottomColor = Color(0xFFA78BFA).copy(alpha = 0.12f),
        isDark = false,
        outgoingBubbleColors = listOf(
            Color(0xFFDB2777).copy(alpha = 0.95f),
            Color(0xFFBE185D).copy(alpha = 0.95f),
            Color(0xFF9333EA).copy(alpha = 0.93f)
        ),
        outgoingBorderColors = listOf(
            Color.White.copy(alpha = 0.55f),
            Color(0xFFF9A8D4).copy(alpha = 0.45f),
            Color(0xFFDB2777).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFFFFF9FA).copy(alpha = 0.95f),
            Color(0xFFFDF2F8).copy(alpha = 0.92f),
            Color(0xFFFAF5FF).copy(alpha = 0.90f)
        ),
        incomingBorderColors = listOf(
            Color.White.copy(alpha = 0.98f),
            Color(0xFFF472B6).copy(alpha = 0.26f),
            Color(0xFFC084FC).copy(alpha = 0.22f)
        ),
        incomingTextColor = Color(0xFF4A044E),
        incomingSecondaryTextColor = Color(0xFF831843).copy(alpha = 0.72f),
        accentColor = Color(0xFFDB2777)
    ),
    ChatBackgroundPreset(
        id = "warm_sand",
        label = "Sab Dòre",
        subtitle = "Krèm & Chanpay",
        gradientColors = listOf(
            Color(0xFFFFFBEB),
            Color(0xFFFEF3C7),
            Color(0xFFFDE68A)
        ),
        doodleColor = Color(0xFFB45309).copy(alpha = 0.10f),
        ambientTopColor = Color(0xFFF59E0B).copy(alpha = 0.12f),
        ambientBottomColor = Color(0xFFD97706).copy(alpha = 0.10f),
        isDark = false,
        outgoingBubbleColors = listOf(
            Color(0xFFB45309).copy(alpha = 0.95f),
            Color(0xFF9A3412).copy(alpha = 0.95f),
            Color(0xFFD97706).copy(alpha = 0.94f)
        ),
        outgoingBorderColors = listOf(
            Color.White.copy(alpha = 0.55f),
            Color(0xFFFCD34D).copy(alpha = 0.45f),
            Color(0xFFB45309).copy(alpha = 0.55f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFFFFFDF7).copy(alpha = 0.95f),
            Color(0xFFFFFBEB).copy(alpha = 0.92f),
            Color(0xFFFEF3C7).copy(alpha = 0.88f)
        ),
        incomingBorderColors = listOf(
            Color.White.copy(alpha = 0.98f),
            Color(0xFFF59E0B).copy(alpha = 0.28f),
            Color(0xFFD97706).copy(alpha = 0.22f)
        ),
        incomingTextColor = Color(0xFF451A03),
        incomingSecondaryTextColor = Color(0xFF78350F).copy(alpha = 0.75f),
        accentColor = Color(0xFFB45309)
    ),
    ChatBackgroundPreset(
        id = "cyber_dark",
        label = "Nwa Obsidyen",
        subtitle = "Mòd Nwa Pwofon",
        gradientColors = listOf(
            Color(0xFF090D16),
            Color(0xFF111827),
            Color(0xFF1E293B)
        ),
        doodleColor = Color(0xFF38BDF8).copy(alpha = 0.11f),
        ambientTopColor = Color(0xFF6366F1).copy(alpha = 0.12f),
        ambientBottomColor = Color(0xFF06B6D4).copy(alpha = 0.12f),
        isDark = true,
        outgoingBubbleColors = listOf(
            Color(0xFF3B82F6).copy(alpha = 0.95f),
            Color(0xFF2563EB).copy(alpha = 0.95f),
            Color(0xFF0891B2).copy(alpha = 0.94f)
        ),
        outgoingBorderColors = listOf(
            Color(0xFF7DD3FC).copy(alpha = 0.55f),
            Color(0xFF38BDF8).copy(alpha = 0.38f),
            Color(0xFF2563EB).copy(alpha = 0.50f)
        ),
        incomingBubbleColors = listOf(
            Color(0xFF1E293B).copy(alpha = 0.94f),
            Color(0xFF111827).copy(alpha = 0.92f),
            Color(0xFF0F172A).copy(alpha = 0.90f)
        ),
        incomingBorderColors = listOf(
            Color(0xFF475569).copy(alpha = 0.50f),
            Color(0xFF334155).copy(alpha = 0.35f),
            Color(0xFF1E293B).copy(alpha = 0.45f)
        ),
        incomingTextColor = Color(0xFFF8FAFC),
        incomingSecondaryTextColor = Color(0xFFCBD5E1).copy(alpha = 0.80f),
        accentColor = Color(0xFF38BDF8)
    )
)

/**
 * Automatic OLED Dark Mode wallpaper & bubble preset:
 * Pure OLED black (#000000) -> deep midnight (#050814) canvas with subtle indigo doodles
 * and deep midnight slate glass (#0F172A -> #1E293B) incoming bubbles with subtle border.
 */
val OledMidnightGlassChatPreset: ChatBackgroundPreset = ChatBackgroundPreset(
    id = "oled_midnight_glass",
    label = "OLED Nwa Glas",
    subtitle = "Nwa Pi & Adwaz",
    gradientColors = listOf(
        Color(0xFF000000),
        Color(0xFF030712),
        Color(0xFF050814)
    ),
    doodleColor = Color(0xFF818CF8).copy(alpha = 0.085f),
    ambientTopColor = Color(0xFF4F46E5).copy(alpha = 0.08f),
    ambientBottomColor = Color(0xFF7C3AED).copy(alpha = 0.07f),
    isDark = true,
    outgoingBubbleColors = listOf(
        Color(0xFF4F46E5).copy(alpha = 0.96f),
        Color(0xFF5B4CF0).copy(alpha = 0.96f),
        Color(0xFF7C3AED).copy(alpha = 0.94f)
    ),
    outgoingBorderColors = listOf(
        Color(0xFFA5B4FC).copy(alpha = 0.45f),
        Color(0xFF818CF8).copy(alpha = 0.30f),
        Color(0xFF6366F1).copy(alpha = 0.50f)
    ),
    incomingBubbleColors = listOf(
        Color(0xFF0F172A).copy(alpha = 0.96f),
        Color(0xFF131D31).copy(alpha = 0.95f),
        Color(0xFF1E293B).copy(alpha = 0.92f)
    ),
    incomingBorderColors = listOf(
        Color(0xFF334155).copy(alpha = 0.80f),
        Color(0xFF818CF8).copy(alpha = 0.24f),
        Color(0xFF1E293B).copy(alpha = 0.70f)
    ),
    incomingTextColor = Color(0xFFF8FAFC),
    incomingSecondaryTextColor = Color(0xFF94A3B8),
    accentColor = Color(0xFF818CF8)
)

fun resolveChatBackgroundPreset(
    bgSpec: String,
    isDarkTheme: Boolean = false
): ChatBackgroundPreset {
    if (isCustomImageChatBackground(bgSpec)) {
        // Harmonious translucent dark-glass bubble palette when a custom photo wallpaper is active
        return ChatBackgroundPresets.last()
    }
    val presetId = if (bgSpec.startsWith("preset:")) {
        bgSpec.removePrefix("preset:").trim()
    } else {
        bgSpec.trim()
    }
    if (presetId.equals(OledMidnightGlassChatPreset.id, ignoreCase = true)) {
        return OledMidnightGlassChatPreset
    }
    val resolved = ChatBackgroundPresets.find { it.id.equals(presetId, ignoreCase = true) }
        ?: ChatBackgroundPresets.first()
    // Automatic OLED dark wallpaper override whenever dark theme is enabled and a light/default preset is active
    return if (isDarkTheme && !resolved.isDark) {
        OledMidnightGlassChatPreset
    } else {
        resolved
    }
}

fun isCustomImageChatBackground(bgSpec: String): Boolean {
    return bgSpec.startsWith("image:") && bgSpec.removePrefix("image:").isNotBlank()
}

fun extractCustomImageUriFromChatBackground(bgSpec: String): String? {
    if (!isCustomImageChatBackground(bgSpec)) return null
    return bgSpec.removePrefix("image:").trim().takeIf { it.isNotBlank() }
}

/**
 * 3D Glassmorphism Modal Bottom Sheet allowing the user to customize the Private Chat background:
 * - Live Mini Chat Preview showing incoming & outgoing message bubbles harmonized with the active background
 * - Pick custom image from device gallery ("Chwazi nan Galri")
 * - Reset to classic default ("Reyinisyalize")
 * - Toggle decorative Plaspam doodle motifs ("Motif Plaspam sou fon an")
 * - Apply to all conversations ("Aplike pou tout chat")
 * - 10 curated gradient & solid presets
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatBackgroundPickerModal(
    currentBgSpec: String,
    doodlesEnabled: Boolean,
    participantName: String,
    onSelectPreset: (ChatBackgroundPreset) -> Unit,
    onPickFromGallery: () -> Unit,
    onResetDefault: () -> Unit,
    onToggleDoodles: (Boolean) -> Unit,
    onApplyToAllChats: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activePreset = resolveChatBackgroundPreset(currentBgSpec, isDarkTheme = isDark)
    val customImageUri = extractCustomImageUriFromChatBackground(currentBgSpec)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.CoolBorder)
            )
        },
        modifier = Modifier.testTag("chat_bg_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chanje Background Chat",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Pèsonalize konvèsasyon ou ak $participantName",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .plaspam3DGlassOrb(elevation = 3.dp)
                        .testTag("chat_bg_picker_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Live Mini Conversation Preview Card with Harmonized Incoming & Outgoing Bubbles
            val previewShape = RoundedCornerShape(20.dp)
            val incomingPreviewShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 4.dp)
            val outgoingPreviewShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .shadow(6.dp, previewShape)
                    .clip(previewShape)
                    .then(
                        if (customImageUri != null) {
                            Modifier.background(Color(0xFF0F172A), previewShape)
                        } else {
                            Modifier.background(activePreset.brush, previewShape)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = PlaspamGlassTokens.CoolBorder,
                        shape = previewShape
                    )
                    .testTag("chat_bg_live_preview_card")
            ) {
                if (customImageUri != null) {
                    AsyncImage(
                        model = customImageUri,
                        contentDescription = "Foto background chwazi a",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Simulated Incoming Bubble harmonized with activePreset
                    Box(
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clip(incomingPreviewShape)
                            .background(brush = activePreset.incomingBubbleBrush, shape = incomingPreviewShape)
                            .border(
                                width = 0.8.dp,
                                brush = activePreset.incomingBorderBrush,
                                shape = incomingPreviewShape
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Bonjou! Kijan ou renmen nouvo background sa a? ✨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = activePreset.incomingTextColor
                        )
                    }

                    // Simulated Outgoing Bubble harmonized with activePreset
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(outgoingPreviewShape)
                            .background(brush = activePreset.outgoingBubbleBrush, shape = outgoingPreviewShape)
                            .border(
                                width = 0.8.dp,
                                brush = activePreset.outgoingBorderBrush,
                                shape = outgoingPreviewShape
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Boul mesaj yo an amoni ak fon an! 🔥",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 3. Action Buttons Row: Gallery Photo Picker & Reset to Default
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pick Custom Image from Device Gallery
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 16.dp,
                            elevation = 5.dp,
                            gradient = PlaspamGlassTokens.BrandVioletGradient
                        )
                        .clickable { onPickFromGallery() }
                        .padding(horizontal = 12.dp)
                        .testTag("chat_bg_pick_gallery_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Chwazi nan Galri",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Chwazi nan Galri",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Reset to Default Classic White Wallpaper
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PlaspamGlassTokens.SubtleIceSurface)
                        .border(
                            width = 1.dp,
                            color = PlaspamGlassTokens.CoolBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onResetDefault() }
                        .padding(horizontal = 14.dp)
                        .testTag("chat_bg_reset_default_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reyinisyalize",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Defo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                    }
                }
            }

            // 4. Doodles Motif Toggle + Apply to All Chats Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .plaspamWhiteGlassCard(cornerRadius = 16.dp, elevation = 3.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PlaspamGlassTokens.SecondaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Motif Plaspam sou fon an",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = if (doodlesEnabled) "Ikòn filigran yo aktif" else "Fon koulè ini san motif",
                            fontSize = 11.sp,
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                Switch(
                    checked = doodlesEnabled,
                    onCheckedChange = onToggleDoodles,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PlaspamGlassTokens.PrimaryIndigo
                    ),
                    modifier = Modifier.testTag("chat_bg_toggle_doodles_btn")
                )
            }

            // 5. Section Header + Apply to All Chats link
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Koulè & Degrade Plaspam",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.10f))
                        .clickable { onApplyToAllChats() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("chat_bg_apply_all_btn")
                ) {
                    Text(
                        text = "Aplike pou tout chat",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PlaspamGlassTokens.PrimaryIndigo
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.6f)
            )

            // 6. Grid of Curated Color & Gradient Presets
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 310.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ChatBackgroundPresets, key = { it.id }) { preset ->
                    val isSelected = customImageUri == null && activePreset.id == preset.id
                    val cardShape = RoundedCornerShape(18.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .shadow(if (isSelected) 6.dp else 2.dp, cardShape)
                            .clip(cardShape)
                            .background(brush = preset.brush, shape = cardShape)
                            .border(
                                BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        PlaspamEmerald
                                    } else if (preset.isDark) {
                                        Color.White.copy(alpha = 0.18f)
                                    } else {
                                        PlaspamGlassTokens.CoolBorder
                                    }
                                ),
                                shape = cardShape
                            )
                            .clickable { onSelectPreset(preset) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("chat_bg_preset_${preset.id}")
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = preset.label,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (preset.isDark) Color.White else PlaspamGlassTokens.LightTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = preset.subtitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (preset.isDark) {
                                    Color.White.copy(alpha = 0.78f)
                                } else {
                                    PlaspamGlassTokens.LightTextSecondary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.TopEnd)
                                    .background(PlaspamEmerald, CircleShape)
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Chwazi",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
