package com.zoutiw.plaspam.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.zoutiw.plaspam.data.model.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.KREYOL }
val LocalIsDarkTheme = compositionLocalOf { false }

private val WhiteGlassColorScheme =
  lightColorScheme(
    primary = PlaspamBrandBlue,
    onPrimary = Color.White,
    primaryContainer = PlaspamBrandBlueSoftContainer,
    onPrimaryContainer = PlaspamBrandBlueDark,
    secondary = Color(0xFF334155),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F5F9),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = PlaspamBrandBlueHighlight,
    onTertiary = Color.White,
    background = PlaspamWhiteBackground,
    onBackground = PlaspamLightTextPrimary,
    surface = PlaspamWhiteBackground,
    onSurface = PlaspamLightTextPrimary,
    surfaceVariant = PlaspamSubtleSurface,
    onSurfaceVariant = PlaspamLightTextSecondary,
    outline = PlaspamLightBorder,
    outlineVariant = Color(0x33CBD5E1),
  )

val DarkGlassColorScheme =
  darkColorScheme(
    primary = PlaspamBrandBlueLight,
    onPrimary = Color.White,
    primaryContainer = PlaspamBrandBlueDarkContainer,
    onPrimaryContainer = Color(0xFFD8E8FF),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0B1120),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = PlaspamBrandBlueBright,
    onTertiary = Color(0xFF001A4D),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0B1120),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF162135),
    onSurfaceVariant = Color(0xFFB8C5D9),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0B1120),
    surfaceContainer = Color(0xFF101829),
    surfaceContainerHigh = Color(0xFF162135),
    surfaceContainerHighest = Color(0xFF1E2D45),
    outline = Color(0xFF475569),
    outlineVariant = Color(0x66475569),
  )

@Composable
fun PlaspamTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkGlassColorScheme else WhiteGlassColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      runCatching {
        val window = (view.context as? Activity)?.window
        if (window != null) {
          WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
          WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
      }
    }
  }

  CompositionLocalProvider(
    LocalIsDarkTheme provides darkTheme
  ) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  PlaspamTheme(darkTheme = darkTheme, dynamicColor = false, content = content)
}
