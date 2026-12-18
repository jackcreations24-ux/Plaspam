package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.toHarmonyPalette
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

/**
 * Centered frosted-glass date divider rendered between distinct calendar days
 * inside the private chat message stream (e.g., "Jodi a", "Yè", "Mèkredi", "12 Novanm").
 */
@Composable
internal fun ChatDateSeparatorRow(
    dayKey: Long,
    label: String,
    activeBgPreset: ChatBackgroundPreset,
    hasCustomBgImage: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val harmony = remember(activeBgPreset, isDark, hasCustomBgImage) {
        activeBgPreset.toHarmonyPalette(
            isDarkTheme = isDark,
            hasCustomBgImage = hasCustomBgImage
        )
    }

    val hairlineColor = if (harmony.isDarkChrome) {
        Color.White.copy(alpha = 0.12f)
    } else {
        harmony.accentColor.copy(alpha = 0.16f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 8.dp)
            .semantics { heading() }
            .testTag("chat_date_separator_$dayKey"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (!hasCustomBgImage) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, hairlineColor)
                        )
                    )
            )
        }

        ChatDateGlassPill(
            label = label,
            isDarkChrome = harmony.isDarkChrome,
            hasCustomBgImage = hasCustomBgImage,
            bgColors = harmony.headerBgColors,
            borderColors = harmony.headerBorderColors,
            textColor = harmony.headerTextPrimary,
            shadowTint = harmony.accentColor,
            modifier = Modifier.padding(horizontal = if (hasCustomBgImage) 0.dp else 10.dp)
        )

        if (!hasCustomBgImage) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(hairlineColor, Color.Transparent)
                        )
                    )
            )
        }
    }
}

/**
 * Floating sticky date indicator that smoothly appears at the top of the message viewport
 * while scrolling through multi-day private chat history, then fades away once scrolling settles.
 */
@Composable
internal fun ChatFloatingStickyDateBadge(
    visible: Boolean,
    label: String?,
    activeBgPreset: ChatBackgroundPreset,
    hasCustomBgImage: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val harmony = remember(activeBgPreset, isDark, hasCustomBgImage) {
        activeBgPreset.toHarmonyPalette(
            isDarkTheme = isDark,
            hasCustomBgImage = hasCustomBgImage
        )
    }

    AnimatedVisibility(
        visible = visible && !label.isNullOrBlank(),
        enter = fadeIn(animationSpec = tween(160)) + slideInVertically(
            initialOffsetY = { -it / 2 },
            animationSpec = tween(180)
        ),
        exit = fadeOut(animationSpec = tween(220)) + slideOutVertically(
            targetOffsetY = { -it / 2 },
            animationSpec = tween(200)
        ),
        modifier = modifier
    ) {
        ChatDateGlassPill(
            label = label.orEmpty(),
            isDarkChrome = harmony.isDarkChrome,
            hasCustomBgImage = hasCustomBgImage,
            bgColors = harmony.headerBgColors,
            borderColors = harmony.headerBorderColors,
            textColor = harmony.headerTextPrimary,
            shadowTint = harmony.accentColor,
            elevatedFloating = true,
            modifier = Modifier.testTag("chat_floating_date_badge")
        )
    }
}

@Composable
private fun ChatDateGlassPill(
    label: String,
    isDarkChrome: Boolean,
    hasCustomBgImage: Boolean,
    bgColors: List<Color>,
    borderColors: List<Color>,
    textColor: Color,
    shadowTint: Color,
    elevatedFloating: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(14.dp)
    val resolvedBgColors = remember(bgColors, isDarkChrome, hasCustomBgImage, elevatedFloating) {
        when {
            hasCustomBgImage -> listOf(
                Color(0xFF0B1120).copy(alpha = if (elevatedFloating) 0.86f else 0.74f),
                Color(0xFF111827).copy(alpha = if (elevatedFloating) 0.82f else 0.70f)
            )
            isDarkChrome -> bgColors.map { it.copy(alpha = if (elevatedFloating) 0.96f else 0.88f) }
            else -> bgColors.map { it.copy(alpha = if (elevatedFloating) 0.96f else 0.90f) }
        }
    }
    val resolvedBorderColors = remember(borderColors, hasCustomBgImage) {
        if (hasCustomBgImage) {
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.12f))
        } else {
            borderColors
        }
    }
    val resolvedTextColor = if (hasCustomBgImage) Color.White else textColor

    Box(
        modifier = modifier
            .shadow(
                elevation = when {
                    isDarkChrome && !elevatedFloating -> 0.dp
                    elevatedFloating -> 6.dp
                    else -> 2.5.dp
                },
                shape = pillShape,
                ambientColor = shadowTint.copy(alpha = 0.22f),
                spotColor = shadowTint.copy(alpha = 0.22f)
            )
            .clip(pillShape)
            .background(
                brush = Brush.verticalGradient(colors = resolvedBgColors),
                shape = pillShape
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(colors = resolvedBorderColors),
                shape = pillShape
            )
            .padding(horizontal = 13.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.25.sp
            ),
            color = resolvedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
