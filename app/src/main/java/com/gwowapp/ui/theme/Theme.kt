package com.gwowapp.ui.theme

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

private val DarkColorScheme =
  darkColorScheme(
    primary = GwowIndigoLight,
    onPrimary = Color.White,
    primaryContainer = GwowIndigoDark,
    onPrimaryContainer = Color.White,
    secondary = GwowCyanLight,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = Color.White,
    tertiary = GwowViolet,
    background = GwowDarkBackground,
    onBackground = GwowDarkTextPrimary,
    surface = GwowDarkSurface,
    onSurface = GwowDarkTextPrimary,
    surfaceVariant = GwowDarkSurfaceVariant,
    onSurfaceVariant = GwowDarkTextSecondary,
    outline = GwowDarkBorder,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = GwowIndigoDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = GwowIndigoDark,
    secondary = GwowCyanAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF155E75),
    tertiary = GwowViolet,
    background = GwowLightBackground,
    onBackground = GwowLightTextPrimary,
    surface = GwowLightSurface,
    onSurface = GwowLightTextPrimary,
    surfaceVariant = GwowLightSurfaceVariant,
    onSurfaceVariant = GwowLightTextSecondary,
    outline = GwowLightBorder,
  )

@Composable
fun GwowTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Use our signature Gwow branding by default
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
      }
    }
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  GwowTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

