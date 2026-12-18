package com.zoutiw.plaspam.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Reusable 3D Glassmorphism & Glossy Material Design System tokens for Plaspam.
 */
object PlaspamGlassTokens {
    val LightPrimaryWhite = Color(0xFFFFFFFF)
    val LightSecondaryPearl = Color(0xFFF8FAFC)
    val LightSubtleIceSurface = Color(0xFFF4F7FB)
    val LightTextPrimary = Color(0xFF111827)
    val LightTextSecondary = Color(0xFF64748B)
    val LightCoolBorder = Color(0xFFE2E8F0)

    val DarkOledBlack = Color(0xFF000000)
    val DarkOledSurface = Color(0xFF0B1120)
    val DarkSecondarySlate = Color(0xFF101829)
    val DarkSubtleSurface = Color(0xFF162135)
    val DarkSheetSurface = Color(0xFF0E1626)
    val DarkSheetElevated = Color(0xFF152035)
    val DarkSheetBorder = Color(0xFF3B4C66)
    val DarkSheetDragHandle = Color(0xFF64748B)
    val DarkInputContainer = Color(0xFF162135)
    val DarkInputBorder = Color(0xFF3B4C66)
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0xFFB8C5D9)
    val DarkCoolBorder = Color(0xFF283548)

    val PrimaryWhite: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkOledSurface else LightPrimaryWhite

    val PrimaryBackground: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkOledBlack else LightPrimaryWhite

    val SecondaryPearl: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSecondarySlate else LightSecondaryPearl

    val SecondaryBackground: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSecondarySlate else LightSecondaryPearl

    val SubtleIceSurface: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSubtleSurface else LightSubtleIceSurface

    val SubtleSurface: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSubtleSurface else LightSubtleIceSurface

    val SheetSurface: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSheetSurface else LightPrimaryWhite

    val SheetElevatedSurface: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSheetElevated else LightSecondaryPearl

    val SheetBorder: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSheetBorder else LightCoolBorder

    val SheetDragHandle: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSheetDragHandle else Color(0xFFCBD5E1)

    val SheetScrim: Color
        @Composable get() = if (LocalIsDarkTheme.current) Color(0xBD000000) else Color(0x52000000)

    val InputContainer: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkInputContainer else LightSubtleIceSurface

    val InputBorder: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkInputBorder else Color(0xFFCBD5E1)

    val PrimaryIndigo: Color
        @Composable get() = if (LocalIsDarkTheme.current) PlaspamBrandBlueBright else PlaspamBrandBlue

    val SecondaryViolet: Color
        @Composable get() = if (LocalIsDarkTheme.current) PlaspamBrandBlueHighlight else PlaspamBrandBlueDark

    val HighlightPink = Color(0xFFFF2D95)

    val TextPrimary: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkTextPrimary else LightTextPrimary

    val TextSecondary: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkTextSecondary else LightTextSecondary

    val CoolBorder: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkCoolBorder else LightCoolBorder

    val SpecularRimLight: Color
        @Composable get() = if (LocalIsDarkTheme.current) Color(0x3DFFFFFF) else Color(0xFFFFFFFF)

    val SoftIndigoShadow = Color(0x220055F0)
    val SoftPinkShadow = Color(0x33FF2D95)

    val BrandVioletGradient = Brush.linearGradient(
        colors = listOf(PlaspamBrandBlue, PlaspamBrandBlueHighlight)
    )

    val GlossyVioletPinkGradient = Brush.linearGradient(
        colors = listOf(PlaspamBrandBlueDark, PlaspamBrandBlue, PlaspamBrandBlueHighlight)
    )

    val GlossyLivePinkGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF2D95), Color(0xFFFF1E8A), Color(0xFFD946EF))
    )
    val LivePinkPurpleGradient = GlossyLivePinkGradient

    val PearlOrbBrush: Brush
        @Composable get() = if (LocalIsDarkTheme.current) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF1F2D45), Color(0xFF152035), Color(0xFF0E1626)),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F7FB), Color(0xFFE9EFF8)),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        }

    val PearlOrbBorderBrush: Brush
        @Composable get() = if (LocalIsDarkTheme.current) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF475A77), Color(0xFF2D3C54), PlaspamBrandBlue.copy(alpha = 0.55f)),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD8E2F2), Color(0xFFBFDBFE)),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        }
}
