package com.zoutiw.plaspam.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.zoutiw.plaspam.data.model.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.KREYOL }
val LocalIsDarkTheme = compositionLocalOf { false }

private val WhiteGlassColorScheme =
  lightColorScheme(
    primary = PlaspamIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = PlaspamIndigoPrimary,
    secondary = PlaspamSecondaryAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = PlaspamSecondaryAccent,
    tertiary = PlaspamHighlightPink,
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
    primary = PlaspamIndigoLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFEEF2FF),
    secondary = PlaspamSecondaryAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4C1D95),
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = PlaspamHighlightPink,
    onTertiary = Color.White,
    background = Color(0xFF000000),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0B1120),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF131D31),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0x33334155),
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
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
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
  PlaspamTheme(darkTheme = false, dynamicColor = false, content = content)
}

