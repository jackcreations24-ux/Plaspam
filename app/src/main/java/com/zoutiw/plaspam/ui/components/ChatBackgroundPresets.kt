package com.zoutiw.plaspam.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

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
        gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC), Color(0xFFEEF2FF)),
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
        gradientColors = listOf(Color(0xFF1C1408), Color(0xFF3B280C), Color(0xFF6B4710)),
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
        gradientColors = listOf(Color(0xFF0B1120), Color(0xFF1E1B4B), Color(0xFF1D4ED8)),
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
        gradientColors = listOf(Color(0xFF062C22), Color(0xFF065F46), Color(0xFF0D9488)),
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
        gradientColors = listOf(Color(0xFF4C0519), Color(0xFF9F1239), Color(0xFFEA580C)),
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
        gradientColors = listOf(Color(0xFF2E1065), Color(0xFF581C87), Color(0xFF9D174D)),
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
        gradientColors = listOf(Color(0xFF083344), Color(0xFF0E7490), Color(0xFF0284C7)),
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
        gradientColors = listOf(Color(0xFFFFF1F2), Color(0xFFFCE7F3), Color(0xFFEDE9FE)),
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
        gradientColors = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFFDE68A)),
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
        gradientColors = listOf(Color(0xFF090D16), Color(0xFF111827), Color(0xFF1E293B)),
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
