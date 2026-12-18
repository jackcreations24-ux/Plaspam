package com.zoutiw.plaspam.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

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
        Color(0xFF070D1C)
    ),
    doodleColor = Color(0xFF818CF8).copy(alpha = 0.105f),
    ambientTopColor = Color(0xFF4F46E5).copy(alpha = 0.10f),
    ambientBottomColor = Color(0xFF7C3AED).copy(alpha = 0.085f),
    isDark = true,
    outgoingBubbleColors = listOf(
        Color(0xFF4F46E5).copy(alpha = 0.97f),
        Color(0xFF5B4CF0).copy(alpha = 0.97f),
        Color(0xFF7C3AED).copy(alpha = 0.95f)
    ),
    outgoingBorderColors = listOf(
        Color(0xFFC7D2FE).copy(alpha = 0.55f),
        Color(0xFF818CF8).copy(alpha = 0.36f),
        Color(0xFF6366F1).copy(alpha = 0.55f)
    ),
    incomingBubbleColors = listOf(
        Color(0xFF111A2E).copy(alpha = 0.97f),
        Color(0xFF162238).copy(alpha = 0.96f),
        Color(0xFF1D2B44).copy(alpha = 0.94f)
    ),
    incomingBorderColors = listOf(
        Color(0xFF475A77).copy(alpha = 0.85f),
        Color(0xFF818CF8).copy(alpha = 0.30f),
        Color(0xFF283548).copy(alpha = 0.80f)
    ),
    incomingTextColor = Color(0xFFFFFFFF),
    incomingSecondaryTextColor = Color(0xFFB8C5D9),
    accentColor = Color(0xFF818CF8)
)

/**
 * Harmonized chrome palette derived from the active [ChatBackgroundPreset] (or custom photo wallpaper),
 * keeping top header, composer dock, input capsule, search bar, reply banner, and attachment/emoji panels
 * visually cohesive with the chat wallpaper while preserving strict high contrast in OLED dark & light modes.
 */
data class ChatWallpaperHarmonyPalette(
    val isDarkChrome: Boolean,
    val headerBgColors: List<Color>,
    val headerBorderColors: List<Color>,
    val headerGlowColors: List<Color>,
    val headerTextPrimary: Color,
    val headerTextSecondary: Color,
    val headerIconTint: Color,
    val headerOrbFillColors: List<Color>,
    val headerOrbBorderColors: List<Color>,
    val composerDockBgColors: List<Color>,
    val composerDockBorderColors: List<Color>,
    val composerDockGlowColors: List<Color>,
    val composerInputBgColors: List<Color>,
    val composerInputBorderColors: List<Color>,
    val composerTextColor: Color,
    val composerPlaceholderColor: Color,
    val composerCursorColor: Color,
    val composerIconTint: Color,
    val composerSecondaryIconTint: Color,
    val composerGiftIconTint: Color,
    val composerOrbFillColors: List<Color>,
    val composerOrbBorderColors: List<Color>,
    val composerSendColors: List<Color>,
    val composerMicColors: List<Color>,
    val panelBgColors: List<Color>,
    val panelBorderColors: List<Color>,
    val panelElevatedSurface: Color,
    val accentColor: Color
)

fun ChatBackgroundPreset.toHarmonyPalette(
    isDarkTheme: Boolean,
    hasCustomBgImage: Boolean = false
): ChatWallpaperHarmonyPalette {
    val useDarkChrome = isDarkTheme || hasCustomBgImage || isDark
    val topWall = if (hasCustomBgImage) Color(0xFF0A1120) else (gradientColors.firstOrNull() ?: Color(0xFF000000))
    val bottomWall = if (hasCustomBgImage) Color(0xFF09101E) else (gradientColors.lastOrNull() ?: topWall)
    val isPureOled = !hasCustomBgImage && id == OledMidnightGlassChatPreset.id

    if (useDarkChrome) {
        val safeAccent = accentColor.copy(alpha = 1f)
        val headerTop = if (isPureOled) {
            Color(0xFF060B16).copy(alpha = 0.92f)
        } else {
            lerp(topWall, Color(0xFF050811), 0.36f).copy(alpha = 0.90f)
        }
        val headerBottom = if (isPureOled) {
            Color(0xFF0D1628).copy(alpha = 0.88f)
        } else {
            lerp(topWall, Color(0xFF0D1526), 0.28f).copy(alpha = 0.84f)
        }

        val dockTop = if (isPureOled) {
            Color(0xFF0B1324).copy(alpha = 0.94f)
        } else {
            lerp(bottomWall, Color(0xFF060B16), 0.44f).copy(alpha = 0.92f)
        }
        val dockBottom = if (isPureOled) {
            Color(0xFF0F1A2F).copy(alpha = 0.96f)
        } else {
            lerp(bottomWall, Color(0xFF03060E), 0.56f).copy(alpha = 0.95f)
        }

        val inputTop = if (isPureOled) {
            Color(0xFF152238).copy(alpha = 0.97f)
        } else {
            lerp(bottomWall, Color(0xFF162238), 0.48f).copy(alpha = 0.96f)
        }
        val inputBottom = if (isPureOled) {
            Color(0xFF1B2A45).copy(alpha = 0.96f)
        } else {
            lerp(bottomWall, Color(0xFF1D2C46), 0.54f).copy(alpha = 0.95f)
        }

        val panelTop = if (isPureOled) {
            Color(0xFF0E172A).copy(alpha = 0.98f)
        } else {
            lerp(bottomWall, Color(0xFF0B1222), 0.58f).copy(alpha = 0.97f)
        }
        val panelBottom = if (isPureOled) {
            Color(0xFF080E1B).copy(alpha = 0.99f)
        } else {
            lerp(bottomWall, Color(0xFF050914), 0.72f).copy(alpha = 0.99f)
        }
        val panelElevated = if (isPureOled) {
            Color(0xFF17243B)
        } else {
            lerp(bottomWall, Color(0xFF18253D), 0.56f)
        }

        val crispBorder = if (isPureOled) {
            Color(0xFF475A77)
        } else {
            lerp(Color(0xFF475A77), safeAccent, 0.35f)
        }
        val subtleSecondaryText = if (isPureOled) {
            Color(0xFFB8C5D9)
        } else {
            lerp(incomingSecondaryTextColor.copy(alpha = 1f), Color(0xFFE2E8F0), 0.40f)
        }
        val sendColors = outgoingBubbleColors.map { it.copy(alpha = 1f) }.ifEmpty {
            listOf(Color(0xFF5145E5), Color(0xFF7C3AED))
        }
        val micColors = listOf(
            sendColors.first(),
            lerp(sendColors.last(), Color(0xFFD946EF), 0.25f)
        )

        return ChatWallpaperHarmonyPalette(
            isDarkChrome = true,
            headerBgColors = listOf(headerTop, headerBottom),
            headerBorderColors = listOf(
                crispBorder.copy(alpha = 0.55f),
                safeAccent.copy(alpha = 0.38f),
                crispBorder.copy(alpha = 0.75f)
            ),
            headerGlowColors = listOf(
                headerTop.copy(alpha = 0.55f),
                safeAccent.copy(alpha = 0.16f),
                headerBottom.copy(alpha = 0.45f)
            ),
            headerTextPrimary = Color(0xFFFFFFFF),
            headerTextSecondary = subtleSecondaryText,
            headerIconTint = Color(0xFFF1F5F9),
            headerOrbFillColors = listOf(
                lerp(headerBottom, Color(0xFF22314A), 0.55f).copy(alpha = 0.92f),
                lerp(headerTop, Color(0xFF111B2E), 0.55f).copy(alpha = 0.90f)
            ),
            headerOrbBorderColors = listOf(
                crispBorder.copy(alpha = 0.85f),
                safeAccent.copy(alpha = 0.42f)
            ),
            composerDockBgColors = listOf(dockTop, dockBottom),
            composerDockBorderColors = listOf(
                crispBorder.copy(alpha = 0.88f),
                safeAccent.copy(alpha = 0.40f),
                crispBorder.copy(alpha = 0.52f)
            ),
            composerDockGlowColors = listOf(
                dockTop.copy(alpha = 0.50f),
                safeAccent.copy(alpha = 0.16f),
                dockBottom.copy(alpha = 0.50f)
            ),
            composerInputBgColors = listOf(inputTop, inputBottom),
            composerInputBorderColors = listOf(
                crispBorder.copy(alpha = 0.92f),
                safeAccent.copy(alpha = 0.36f)
            ),
            composerTextColor = Color(0xFFFFFFFF),
            composerPlaceholderColor = subtleSecondaryText,
            composerCursorColor = safeAccent,
            composerIconTint = lerp(safeAccent, Color.White, 0.36f),
            composerSecondaryIconTint = lerp(Color(0xFFF1F5F9), safeAccent, 0.30f),
            composerGiftIconTint = lerp(Color(0xFFFBBF24), safeAccent, 0.16f),
            composerOrbFillColors = listOf(
                lerp(inputBottom, Color(0xFF24344F), 0.55f).copy(alpha = 0.96f),
                lerp(inputTop, safeAccent, 0.14f).copy(alpha = 0.94f)
            ),
            composerOrbBorderColors = listOf(
                crispBorder.copy(alpha = 0.88f),
                safeAccent.copy(alpha = 0.45f)
            ),
            composerSendColors = sendColors,
            composerMicColors = micColors,
            panelBgColors = listOf(panelTop, panelBottom),
            panelBorderColors = listOf(
                crispBorder.copy(alpha = 0.88f),
                safeAccent.copy(alpha = 0.34f),
                Color(0xFF1E2D45).copy(alpha = 0.85f)
            ),
            panelElevatedSurface = panelElevated,
            accentColor = safeAccent
        )
    }

    // Light wallpaper harmony
    val safeAccent = accentColor.copy(alpha = 1f)
    val headerTop = lerp(Color.White, topWall, 0.32f).copy(alpha = 0.93f)
    val headerBottom = lerp(Color(0xFFF8FAFC), topWall, 0.46f).copy(alpha = 0.88f)
    val dockTop = lerp(Color.White, bottomWall, 0.34f).copy(alpha = 0.94f)
    val dockBottom = lerp(Color(0xFFF8FAFC), bottomWall, 0.50f).copy(alpha = 0.90f)
    val inputTop = lerp(Color(0xFFF4F7FB), bottomWall, 0.28f).copy(alpha = 0.94f)
    val inputBottom = Color.White.copy(alpha = 0.97f)
    val sendColors = outgoingBubbleColors.map { it.copy(alpha = 1f) }.ifEmpty {
        listOf(Color(0xFF5145E5), Color(0xFF7C3AED))
    }
    val micColors = listOf(
        sendColors.first(),
        lerp(sendColors.last(), Color(0xFFD946EF), 0.28f)
    )

    return ChatWallpaperHarmonyPalette(
        isDarkChrome = false,
        headerBgColors = listOf(headerTop, headerBottom),
        headerBorderColors = listOf(
            Color.White.copy(alpha = 0.95f),
            PlaspamGlassTokens.LightCoolBorder,
            safeAccent.copy(alpha = 0.28f)
        ),
        headerGlowColors = listOf(
            Color.White.copy(alpha = 0.62f),
            safeAccent.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.45f)
        ),
        headerTextPrimary = PlaspamGlassTokens.LightTextPrimary,
        headerTextSecondary = PlaspamGlassTokens.LightTextSecondary,
        headerIconTint = PlaspamGlassTokens.LightTextPrimary,
        headerOrbFillColors = listOf(Color.White, lerp(Color(0xFFF4F7FB), topWall, 0.30f)),
        headerOrbBorderColors = listOf(Color.White, safeAccent.copy(alpha = 0.24f)),
        composerDockBgColors = listOf(dockTop, dockBottom),
        composerDockBorderColors = listOf(
            Color.White,
            PlaspamGlassTokens.LightCoolBorder,
            safeAccent.copy(alpha = 0.32f)
        ),
        composerDockGlowColors = listOf(
            Color.White.copy(alpha = 0.60f),
            safeAccent.copy(alpha = 0.10f),
            Color.White.copy(alpha = 0.60f)
        ),
        composerInputBgColors = listOf(inputTop, inputBottom),
        composerInputBorderColors = listOf(
            lerp(PlaspamGlassTokens.LightCoolBorder, safeAccent, 0.22f),
            Color.White
        ),
        composerTextColor = PlaspamGlassTokens.LightTextPrimary,
        composerPlaceholderColor = PlaspamGlassTokens.LightTextSecondary,
        composerCursorColor = safeAccent,
        composerIconTint = lerp(safeAccent, Color(0xFF1E1B4B), 0.12f),
        composerSecondaryIconTint = lerp(Color(0xFF334155), safeAccent, 0.42f),
        composerGiftIconTint = lerp(Color(0xFFB45309), safeAccent, 0.14f),
        composerOrbFillColors = listOf(
            Color.White,
            lerp(Color(0xFFF1F5FB), safeAccent, 0.08f)
        ),
        composerOrbBorderColors = listOf(
            Color.White,
            lerp(PlaspamGlassTokens.LightCoolBorder, safeAccent, 0.32f)
        ),
        composerSendColors = sendColors,
        composerMicColors = micColors,
        panelBgColors = listOf(
            lerp(Color.White, bottomWall, 0.20f).copy(alpha = 0.97f),
            lerp(Color(0xFFF8FAFC), bottomWall, 0.34f).copy(alpha = 0.96f)
        ),
        panelBorderColors = listOf(
            Color.White,
            PlaspamGlassTokens.LightCoolBorder,
            safeAccent.copy(alpha = 0.24f)
        ),
        panelElevatedSurface = lerp(Color(0xFFF4F7FB), bottomWall, 0.25f),
        accentColor = safeAccent
    )
}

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
