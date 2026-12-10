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
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WhiteGlassColorScheme =
  lightColorScheme(
    primary = GwowIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = GwowIndigoPrimary,
    secondary = GwowSecondaryAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = GwowSecondaryAccent,
    tertiary = GwowHighlightPink,
    onTertiary = Color.White,
    background = GwowWhiteBackground,
    onBackground = GwowLightTextPrimary,
    surface = GwowWhiteBackground,
    onSurface = GwowLightTextPrimary,
    surfaceVariant = GwowSubtleSurface,
    onSurfaceVariant = GwowLightTextSecondary,
    outline = GwowLightBorder,
    outlineVariant = Color(0x33CBD5E1),
  )

@Composable
fun GwowTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  // Strict White-Background 3D Glassmorphism visual target
  val colorScheme = WhiteGlassColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
      }
    }
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  GwowTheme(darkTheme = false, dynamicColor = false, content = content)
}

