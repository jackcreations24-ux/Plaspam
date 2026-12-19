package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.ui.theme.PlaspamLogoMark

@Composable
internal fun WelcomeLegalInfoDialog(
    legalDialogType: String,
    onDismiss: () -> Unit
) {
    val isPrivacy = legalDialogType == "privacy"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isPrivacy) "Politik ak Konfidansyalite" else "Tèm Kondisyon Sèvis",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = if (isPrivacy) {
                    "Plaspam pwoteje done pèsonèl ou ak vi prive ou. Koneksyon an fèt an sekirite dirèkteman ak kont Google ou. Si w chwazi pèmèt lokalizasyon pou detekte peyi w otomatikman, se sèlman non peyi a ki itilize pou pèsonalize eksperyans lokal ou — pozisyon egzak aparèy ou pa janm estoke ni pataje."
                } else {
                    "Lè w itilize Plaspam, ou angaje w pou respekte kominote a, pa kreye fo kont, epi pa pibliye kontni ki vyole règ sekirite platfòm nan. Chak kont konekte an sekirite ak Google epi asosye ak yon @username inik."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Mwen Konprann", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
internal fun WelcomeAnimatedIllustration(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_illustration")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 1f) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = (size.minDimension * 0.36f).coerceAtLeast(1f)
            val glowRadius = (baseRadius * 1.20f * pulseScale).coerceAtLeast(1f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.14f),
                        primaryColor.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            drawCircle(
                color = primaryColor.copy(alpha = 0.16f),
                radius = baseRadius * 0.95f * pulseScale,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            drawCircle(
                color = primaryColor.copy(alpha = 0.10f),
                radius = baseRadius * 0.72f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        PlaspamLogoMark(
            size = 92.dp,
            withNeutralBadge = true,
            contentDescription = "PLASPAM — Espas pa mwen",
            modifier = Modifier
                .offset(y = floatOffset.dp)
                .testTag("welcome_brand_logo")
        )
    }
}
