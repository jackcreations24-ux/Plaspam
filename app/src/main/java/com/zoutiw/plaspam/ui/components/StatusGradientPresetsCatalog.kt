package com.zoutiw.plaspam.ui.components

import androidx.compose.ui.graphics.Color

data class StatusSubmissionPayload(
    val title: String = "",
    val content: String,
    val mediaUrl: String? = null,
    val mediaType: String = "TEXT",
    val backgroundGradientIndex: Int = 0,
    val audioTrackTitle: String = "",
    val audioTrackUri: String? = null,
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
    StatusGradientPreset(0, "Cyber Indigo", listOf(Color(0xFF1E1B4B), Color(0xFF3730A3), Color(0xFF0E7490)), Color(0xFF38BDF8), Color(0xFF7DD3FC).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(1, "Emerald Aurora", listOf(Color(0xFF022C22), Color(0xFF047857), Color(0xFF0D9488)), Color(0xFF34D399), Color(0xFF6EE7B7).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(2, "Sunset Rose", listOf(Color(0xFF4C0519), Color(0xFFBE123C), Color(0xFFC2410C)), Color(0xFFFB7185), Color(0xFFFDA4AF).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(3, "Royal Velvet", listOf(Color(0xFF2E1065), Color(0xFF6D28D9), Color(0xFFBE185D)), Color(0xFFE879F9), Color(0xFFF0ABFC).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(4, "Midnight Gold", listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFFB45309)), Color(0xFFFBBF24), Color(0xFFFDE68A).copy(alpha = 0.25f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(5, "Oceanic Pulse", listOf(Color(0xFF082F49), Color(0xFF0369A1), Color(0xFF1D4ED8)), Color(0xFF67E8F9), Color(0xFFA5F3FC).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(6, "Crimson Noir", listOf(Color(0xFF18181B), Color(0xFF7F1D1D), Color(0xFF991B1B)), Color(0xFFF87171), Color(0xFFFCA5A5).copy(alpha = 0.25f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(7, "Obsidian Neon", listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF0F766E)), Color(0xFF2DD4BF), Color(0xFF5EEAD4).copy(alpha = 0.25f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(8, "Electric Violet", listOf(Color(0xFF170B3B), Color(0xFF4C1D95), Color(0xFF7C3AED)), Color(0xFFC4B5FD), Color(0xFFDDD6FE).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(9, "Tropical Lagoon", listOf(Color(0xFF042F2E), Color(0xFF0F766E), Color(0xFF0284C7)), Color(0xFF5EEAD4), Color(0xFF99F6E4).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(10, "Amber Flame", listOf(Color(0xFF451A03), Color(0xFF9A3412), Color(0xFFD97706)), Color(0xFFFCD34D), Color(0xFFFDE68A).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(11, "Magenta Pulse", listOf(Color(0xFF3B0764), Color(0xFF86198F), Color(0xFFDB2777)), Color(0xFFF472B6), Color(0xFFFBCFE8).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(12, "Sapphire Cosmos", listOf(Color(0xFF020617), Color(0xFF1E3A8A), Color(0xFF2563EB)), Color(0xFF60A5FA), Color(0xFFBFDBFE).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(13, "Forest Jade", listOf(Color(0xFF052E16), Color(0xFF166534), Color(0xFF15803D)), Color(0xFF4ADE80), Color(0xFFBBF7D0).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(14, "Coral Horizon", listOf(Color(0xFF431407), Color(0xFF9A3412), Color(0xFFE11D48)), Color(0xFFFB923C), Color(0xFFFED7AA).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(15, "Cosmic Plum", listOf(Color(0xFF1E1B4B), Color(0xFF581C87), Color(0xFF701A75)), Color(0xFFD8B4FE), Color(0xFFE9D5FF).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(16, "Arctic Cyan", listOf(Color(0xFF083344), Color(0xFF155E75), Color(0xFF0891B2)), Color(0xFF22D3EE), Color(0xFFCFFAFE).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(17, "Ruby Espresso", listOf(Color(0xFF271215), Color(0xFF691423), Color(0xFF881337)), Color(0xFFFB7185), Color(0xFFFECDD3).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(18, "Cyber Lime", listOf(Color(0xFF1A2E05), Color(0xFF365314), Color(0xFF065F46)), Color(0xFFA3E635), Color(0xFFD9F99D).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(19, "Golden Bronze", listOf(Color(0xFF291D0A), Color(0xFF713F12), Color(0xFFA16207)), Color(0xFFFACC15), Color(0xFFFEF08A).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(20, "Lavender Night", listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF6366F1)), Color(0xFFA5B4FC), Color(0xFFE0E7FF).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(21, "Turquoise Reef", listOf(Color(0xFF042F2E), Color(0xFF115E59), Color(0xFF0D9488)), Color(0xFF2DD4BF), Color(0xFF99F6E4).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(22, "Burgundy Luxe", listOf(Color(0xFF310B19), Color(0xFF701A3C), Color(0xFF9D174D)), Color(0xFFF472B6), Color(0xFFFCE7F3).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(23, "Deep Space Slate", listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF334155)), Color(0xFF38BDF8), Color(0xFFBAE6FD).copy(alpha = 0.26f), StatusBackgroundType.DOODLE_WALLPAPER),
    StatusGradientPreset(24, "Haitian Caribbean", listOf(Color(0xFF0A1E5E), Color(0xFF1D4ED8), Color(0xFFBE123C)), Color(0xFF60A5FA), Color(0xFFE0F2FE).copy(alpha = 0.27f), StatusBackgroundType.DOODLE_WALLPAPER)
)

/**
 * 15 Multicolor Presets with Soft Animated Light Glow (no seamless doodle pattern)
 */
private val MulticolorSoftLightPresets = listOf(
    StatusGradientPreset(100, "Aurora Limyè Dous", listOf(Color(0xFF0F172A), Color(0xFF311068), Color(0xFF065F46)), Color(0xFF38BDF8), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFF472B6)),
    StatusGradientPreset(101, "Prismatik Solèy Kouche", listOf(Color(0xFF2E1065), Color(0xFF9D174D), Color(0xFFB45309)), Color(0xFFFBBF24), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFFB7185)),
    StatusGradientPreset(102, "Nebula Siyan & Vyolèt", listOf(Color(0xFF082F49), Color(0xFF3730A3), Color(0xFF701A75)), Color(0xFF22D3EE), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFE879F9)),
    StatusGradientPreset(103, " Twopikal Limyè Emwòd", listOf(Color(0xFF022C22), Color(0xFF0F766E), Color(0xFF1D4ED8)), Color(0xFF34D399), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFF38BDF8)),
    StatusGradientPreset(104, "Flanm Roz & lò", listOf(Color(0xFF4C0519), Color(0xFF881337), Color(0xFF92400E)), Color(0xFFFB7185), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFFACC15)),
    StatusGradientPreset(105, "Galaksi Indigo & Roz", listOf(Color(0xFF090D16), Color(0xFF312E81), Color(0xFF831843)), Color(0xFFA5B4FC), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFF472B6)),
    StatusGradientPreset(106, "Oseyan Bioliminesan", listOf(Color(0xFF020617), Color(0xFF0369A1), Color(0xFF0D9488)), Color(0xFF67E8F9), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFF2DD4BF)),
    StatusGradientPreset(107, "Velours Magenta & Amber", listOf(Color(0xFF3B0764), Color(0xFF9D174D), Color(0xFF78350F)), Color(0xFFF472B6), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFFBBF24)),
    StatusGradientPreset(108, " Siyan Elektrik & Indigo", listOf(Color(0xFF083344), Color(0xFF1E3A8A), Color(0xFF4C1D95)), Color(0xFF38BDF8), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFC084FC)),
    StatusGradientPreset(109, " Limyè Forè & Lò", listOf(Color(0xFF052E16), Color(0xFF115E59), Color(0xFF713F12)), Color(0xFF4ADE80), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFFDE047)),
    StatusGradientPreset(110, "Kosmòs Koray & Vyolèt", listOf(Color(0xFF1E1B4B), Color(0xFF6B21A8), Color(0xFFBE123C)), Color(0xFFFB7185), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFD8B4FE)),
    StatusGradientPreset(111, " Aura Karayib", listOf(Color(0xFF0A1E5E), Color(0xFF0284C7), Color(0xFF059669)), Color(0xFF38BDF8), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFF34D399)),
    StatusGradientPreset(112, " Rubi & Safi Limyè", listOf(Color(0xFF172554), Color(0xFF581C87), Color(0xFF9F1239)), Color(0xFF60A5FA), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFFFB7185)),
    StatusGradientPreset(113, " Eklat Sitwon & Tèkwaz", listOf(Color(0xFF042F2E), Color(0xFF065F46), Color(0xFF365314)), Color(0xFFA3E635), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFF2DD4BF)),
    StatusGradientPreset(114, " Nuit Etwal Polè", listOf(Color(0xFF090D16), Color(0xFF1E1B4B), Color(0xFF155E75)), Color(0xFF67E8F9), bgType = StatusBackgroundType.MULTICOLOR_SOFT_LIGHT, secondaryGlowColor = Color(0xFF818CF8))
)

/**
 * 15 Simple Clean Solid Color Presets (without seamless doodle pattern)
 */
private val SimpleSolidColorPresets = listOf(
    StatusGradientPreset(200, "Ble Nuit Senp", listOf(Color(0xFF1E293B), Color(0xFF1E293B)), Color(0xFF38BDF8), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(201, "Indigo Rwayal Senp", listOf(Color(0xFF312E81), Color(0xFF312E81)), Color(0xFF818CF8), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(202, "Emwòd Pwofon Senp", listOf(Color(0xFF064E3B), Color(0xFF064E3B)), Color(0xFF34D399), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(203, " Bòdo Velours Senp", listOf(Color(0xFF7F1D1D), Color(0xFF7F1D1D)), Color(0xFFFCA5A5), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(204, "Obsidyen Nwa Senp", listOf(Color(0xFF0F172A), Color(0xFF0F172A)), Color(0xFF67E8F9), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(205, "Vyolèt Enperyal Senp", listOf(Color(0xFF4C1D95), Color(0xFF4C1D95)), Color(0xFFD8B4FE), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(206, "Tèkwaz Oseyan Senp", listOf(Color(0xFF134E4A), Color(0xFF134E4A)), Color(0xFF5EEAD4), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(207, "Safi Klasik Senp", listOf(Color(0xFF1E3A8A), Color(0xFF1E3A8A)), Color(0xFF93C5FD), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(208, "Prunye Nuit Senp", listOf(Color(0xFF581C87), Color(0xFF581C87)), Color(0xFFF0ABFC), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(209, "Kafe Espresso Senp", listOf(Color(0xFF3E2723), Color(0xFF3E2723)), Color(0xFFFCD34D), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(210, "Vè Forè Senp", listOf(Color(0xFF14532D), Color(0xFF14532D)), Color(0xFF86EFAC), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(211, "Roz Franbwaz Senp", listOf(Color(0xFF831843), Color(0xFF831843)), Color(0xFFF9A8D4), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(212, "Ble Aktik Senp", listOf(Color(0xFF164E63), Color(0xFF164E63)), Color(0xFF67E8F9), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(213, " Terakota Cho Senp", listOf(Color(0xFF7C2D12), Color(0xFF7C2D12)), Color(0xFFFDBA74), bgType = StatusBackgroundType.SIMPLE_SOLID),
    StatusGradientPreset(214, "Gri Ardwaz Senp", listOf(Color(0xFF334155), Color(0xFF334155)), Color(0xFFCBD5E1), bgType = StatusBackgroundType.SIMPLE_SOLID)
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
