package com.zoutiw.plaspam.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

internal fun DrawScope.drawStatusGiftGeometry(
    artType: StatusGiftArtType,
    w: Float,
    cx: Float,
    cy: Float,
    r: Float,
    primary: Color,
    secondary: Color,
    goldHighlight: Color
) {
    when (artType) {
        StatusGiftArtType.ROYAL_BOX -> {
            val boxW = r * 0.94f
            val boxH = r * 0.76f
            val left = cx - boxW / 2f
            val top = cy - boxH * 0.22f
            drawRoundRect(
                brush = Brush.linearGradient(listOf(secondary, primary, goldHighlight)),
                topLeft = Offset(left, top),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            val lidW = boxW * 1.12f
            val lidH = boxH * 0.30f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(primary, goldHighlight, primary)),
                topLeft = Offset(cx - lidW / 2f, top - lidH * 0.72f),
                size = Size(lidW, lidH),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            val ribW = boxW * 0.21f
            drawRect(
                color = Color(0xFFFFFBEB),
                topLeft = Offset(cx - ribW / 2f, top - lidH * 0.72f),
                size = Size(ribW, boxH + lidH * 0.72f)
            )
            drawRect(
                color = Color(0xFFFFFBEB),
                topLeft = Offset(left, top + boxH * 0.38f),
                size = Size(boxW, ribW * 0.85f)
            )
            drawOval(
                color = goldHighlight,
                topLeft = Offset(cx - ribW * 1.55f, top - lidH * 1.48f),
                size = Size(ribW * 1.45f, lidH * 0.88f),
                style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
            )
            drawOval(
                color = goldHighlight,
                topLeft = Offset(cx + ribW * 0.1f, top - lidH * 1.48f),
                size = Size(ribW * 1.45f, lidH * 0.88f),
                style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
            )
        }

        StatusGiftArtType.VIP_DIAMOND -> {
            val path = Path().apply {
                moveTo(cx - r * 0.40f, cy - r * 0.44f)
                lineTo(cx + r * 0.40f, cy - r * 0.44f)
                lineTo(cx + r * 0.66f, cy - r * 0.08f)
                lineTo(cx, cy + r * 0.62f)
                lineTo(cx - r * 0.66f, cy - r * 0.08f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(listOf(Color(0xFFE0F2FE), primary, secondary, Color(0xFFBAE6FD)))
            )
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = (w * 0.045f).coerceAtLeast(1.6f))
            )
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(cx - r * 0.64f, cy - r * 0.08f),
                end = Offset(cx + r * 0.64f, cy - r * 0.08f),
                strokeWidth = (w * 0.032f).coerceAtLeast(1.4f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(cx - r * 0.22f, cy - r * 0.44f),
                end = Offset(cx, cy + r * 0.60f),
                strokeWidth = 1.3f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(cx + r * 0.22f, cy - r * 0.44f),
                end = Offset(cx, cy + r * 0.60f),
                strokeWidth = 1.3f
            )
        }

        StatusGiftArtType.GOLD_CROWN -> {
            val crownPath = Path().apply {
                moveTo(cx - r * 0.58f, cy + r * 0.36f)
                lineTo(cx - r * 0.64f, cy - r * 0.26f)
                lineTo(cx - r * 0.26f, cy + r * 0.05f)
                lineTo(cx, cy - r * 0.52f)
                lineTo(cx + r * 0.26f, cy + r * 0.05f)
                lineTo(cx + r * 0.64f, cy - r * 0.26f)
                lineTo(cx + r * 0.58f, cy + r * 0.36f)
                close()
            }
            drawPath(
                path = crownPath,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), goldHighlight, primary, secondary))
            )
            drawPath(
                path = crownPath,
                color = Color.White.copy(alpha = 0.8f),
                style = Stroke(width = (w * 0.035f).coerceAtLeast(1.3f))
            )
            drawCircle(color = Color(0xFFF43F5E), radius = w * 0.062f, center = Offset(cx, cy + r * 0.14f))
            drawCircle(color = Color(0xFF38BDF8), radius = w * 0.050f, center = Offset(cx - r * 0.30f, cy + r * 0.18f))
            drawCircle(color = Color(0xFF38BDF8), radius = w * 0.050f, center = Offset(cx + r * 0.30f, cy + r * 0.18f))
            drawCircle(color = goldHighlight, radius = w * 0.045f, center = Offset(cx, cy - r * 0.54f))
        }

        StatusGiftArtType.CHAMPION_TROPHY -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), goldHighlight, primary, secondary)),
                topLeft = Offset(cx - r * 0.42f, cy - r * 0.48f),
                size = Size(r * 0.84f, r * 0.62f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
            )
            drawArc(
                color = goldHighlight,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.66f, cy - r * 0.40f),
                size = Size(r * 0.42f, r * 0.42f),
                style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
            )
            drawArc(
                color = goldHighlight,
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx + r * 0.24f, cy - r * 0.40f),
                size = Size(r * 0.42f, r * 0.42f),
                style = Stroke(width = (w * 0.06f).coerceAtLeast(2f))
            )
            drawRect(
                color = secondary,
                topLeft = Offset(cx - r * 0.12f, cy + r * 0.12f),
                size = Size(r * 0.24f, r * 0.28f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(secondary, goldHighlight, primary)),
                topLeft = Offset(cx - r * 0.40f, cy + r * 0.36f),
                size = Size(r * 0.80f, r * 0.18f),
                cornerRadius = CornerRadius(5f, 5f)
            )
        }

        StatusGiftArtType.TREASURE_CHEST -> {
            val chestW = r * 1.10f
            val chestH = r * 0.80f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(primary, Color(0xFF92400E), Color(0xFF78350F))),
                topLeft = Offset(cx - chestW / 2f, cy - chestH * 0.35f),
                size = Size(chestW, chestH),
                cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(primary, goldHighlight, secondary)),
                topLeft = Offset(cx - chestW / 2f, cy - chestH * 0.02f),
                size = Size(chestW, chestH * 0.20f)
            )
            drawCircle(
                color = Color(0xFFFFFBEB),
                radius = r * 0.16f,
                center = Offset(cx, cy + chestH * 0.08f)
            )
        }

        StatusGiftArtType.ROSE_BOUQUET -> {
            val cone = Path().apply {
                moveTo(cx - r * 0.42f, cy - r * 0.04f)
                lineTo(cx + r * 0.42f, cy - r * 0.04f)
                lineTo(cx, cy + r * 0.64f)
                close()
            }
            drawPath(cone, brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))))
            drawCircle(color = primary, radius = r * 0.28f, center = Offset(cx - r * 0.23f, cy - r * 0.22f))
            drawCircle(color = secondary, radius = r * 0.28f, center = Offset(cx + r * 0.23f, cy - r * 0.22f))
            drawCircle(color = Color(0xFFE11D48), radius = r * 0.32f, center = Offset(cx, cy - r * 0.35f))
            drawCircle(color = Color.White.copy(alpha = 0.55f), radius = r * 0.10f, center = Offset(cx, cy - r * 0.35f))
        }

        StatusGiftArtType.ROCKET_BOOST -> {
            val body = Path().apply {
                moveTo(cx, cy - r * 0.64f)
                lineTo(cx + r * 0.34f, cy + r * 0.20f)
                lineTo(cx - r * 0.34f, cy + r * 0.20f)
                close()
            }
            drawPath(body, brush = Brush.verticalGradient(listOf(Color.White, primary, secondary)))
            drawCircle(color = secondary, radius = r * 0.14f, center = Offset(cx, cy - r * 0.12f))
            drawCircle(color = Color(0xFFF97316), radius = r * 0.20f, center = Offset(cx, cy + r * 0.40f))
            drawCircle(color = goldHighlight, radius = r * 0.11f, center = Offset(cx, cy + r * 0.38f))
        }

        StatusGiftArtType.STAR_MEDAL -> {
            val ribbon = Path().apply {
                moveTo(cx - r * 0.34f, cy - r * 0.56f)
                lineTo(cx, cy - r * 0.04f)
                lineTo(cx + r * 0.34f, cy - r * 0.56f)
            }
            drawPath(ribbon, color = primary, style = Stroke(width = (w * 0.13f).coerceAtLeast(3f), cap = StrokeCap.Round))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFFBEB), goldHighlight, secondary)),
                radius = r * 0.44f,
                center = Offset(cx, cy + r * 0.16f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = r * 0.17f,
                center = Offset(cx, cy + r * 0.16f)
            )
        }

        StatusGiftArtType.PHOENIX_FIRE -> {
            val outerFlame = Path().apply {
                moveTo(cx, cy - r * 0.64f)
                cubicTo(cx + r * 0.58f, cy - r * 0.22f, cx + r * 0.52f, cy + r * 0.42f, cx, cy + r * 0.60f)
                cubicTo(cx - r * 0.52f, cy + r * 0.42f, cx - r * 0.58f, cy - r * 0.22f, cx, cy - r * 0.64f)
                close()
            }
            drawPath(outerFlame, brush = Brush.verticalGradient(listOf(goldHighlight, primary, secondary)))
            val innerCore = Path().apply {
                moveTo(cx, cy - r * 0.26f)
                cubicTo(cx + r * 0.28f, cy + r * 0.02f, cx + r * 0.24f, cy + r * 0.38f, cx, cy + r * 0.48f)
                cubicTo(cx - r * 0.24f, cy + r * 0.38f, cx - r * 0.28f, cy + r * 0.02f, cx, cy - r * 0.26f)
                close()
            }
            drawPath(innerCore, brush = Brush.verticalGradient(listOf(Color.White, goldHighlight)))
        }

        StatusGiftArtType.GALAXY_ORB -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, secondary, primary, Color(0xFF1E1B4B))),
                radius = r * 0.48f,
                center = Offset(cx, cy)
            )
            withTransform({ rotate(degrees = -24f, pivot = Offset(cx, cy)) }) {
                drawOval(
                    brush = Brush.horizontalGradient(listOf(goldHighlight, secondary, primary)),
                    topLeft = Offset(cx - r * 0.72f, cy - r * 0.20f),
                    size = Size(r * 1.44f, r * 0.40f),
                    style = Stroke(width = (w * 0.065f).coerceAtLeast(2.2f))
                )
            }
        }

        StatusGiftArtType.GOLDEN_MIC -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, goldHighlight, secondary)),
                topLeft = Offset(cx - r * 0.26f, cy - r * 0.56f),
                size = Size(r * 0.52f, r * 0.66f),
                cornerRadius = CornerRadius(r * 0.26f, r * 0.26f)
            )
            drawArc(
                color = primary,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.38f, cy - r * 0.32f),
                size = Size(r * 0.76f, r * 0.60f),
                style = Stroke(width = (w * 0.055f).coerceAtLeast(2f), cap = StrokeCap.Round)
            )
            drawLine(
                color = goldHighlight,
                start = Offset(cx, cy + r * 0.28f),
                end = Offset(cx, cy + r * 0.56f),
                strokeWidth = (w * 0.065f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = primary,
                start = Offset(cx - r * 0.26f, cy + r * 0.56f),
                end = Offset(cx + r * 0.26f, cy + r * 0.56f),
                strokeWidth = (w * 0.065f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
        }

        StatusGiftArtType.CRYSTAL_HEART -> {
            val heart = Path().apply {
                moveTo(cx, cy + r * 0.52f)
                cubicTo(cx - r * 0.68f, cy + r * 0.08f, cx - r * 0.56f, cy - r * 0.52f, cx, cy - r * 0.20f)
                cubicTo(cx + r * 0.56f, cy - r * 0.52f, cx + r * 0.68f, cy + r * 0.08f, cx, cy + r * 0.52f)
                close()
            }
            drawPath(heart, brush = Brush.linearGradient(listOf(Color(0xFFFFE4E6), primary, secondary)))
            drawPath(heart, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = (w * 0.04f).coerceAtLeast(1.5f)))
        }

        StatusGiftArtType.LUXURY_CAR -> {
            val carBody = Path().apply {
                moveTo(cx - r * 0.66f, cy + r * 0.18f)
                lineTo(cx - r * 0.52f, cy - r * 0.06f)
                lineTo(cx - r * 0.22f, cy - r * 0.30f)
                lineTo(cx + r * 0.24f, cy - r * 0.30f)
                lineTo(cx + r * 0.64f, cy - r * 0.02f)
                lineTo(cx + r * 0.68f, cy + r * 0.18f)
                close()
            }
            drawPath(carBody, brush = Brush.horizontalGradient(listOf(primary, goldHighlight, secondary)))
            drawCircle(color = Color(0xFF0F172A), radius = r * 0.16f, center = Offset(cx - r * 0.36f, cy + r * 0.22f))
            drawCircle(color = goldHighlight, radius = r * 0.08f, center = Offset(cx - r * 0.36f, cy + r * 0.22f))
            drawCircle(color = Color(0xFF0F172A), radius = r * 0.16f, center = Offset(cx + r * 0.36f, cy + r * 0.22f))
            drawCircle(color = goldHighlight, radius = r * 0.08f, center = Offset(cx + r * 0.36f, cy + r * 0.22f))
        }

        StatusGiftArtType.MAGIC_WAND -> {
            drawLine(
                brush = Brush.linearGradient(listOf(goldHighlight, primary, secondary)),
                start = Offset(cx - r * 0.46f, cy + r * 0.46f),
                end = Offset(cx + r * 0.22f, cy - r * 0.22f),
                strokeWidth = (w * 0.10f).coerceAtLeast(2.6f),
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, goldHighlight, primary)),
                radius = r * 0.28f,
                center = Offset(cx + r * 0.26f, cy - r * 0.26f)
            )
        }
    }
}
