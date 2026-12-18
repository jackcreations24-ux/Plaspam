package com.zoutiw.plaspam.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

internal fun DrawScope.drawStatusDoodleMotif(
    motifType: Int,
    cx: Float,
    cy: Float,
    r: Float,
    color: Color,
    stroke: Stroke,
    path: Path
) {
    when (motifType) {
        0 -> {
            // 1. Chat (Rounded speech bubble with tail + inner text lines)
            path.reset()
            path.addRoundRect(
                RoundRect(
                    left = cx - r * 0.90f,
                    top = cy - r * 0.72f,
                    right = cx + r * 0.90f,
                    bottom = cy + r * 0.50f,
                    cornerRadius = CornerRadius(r * 0.40f, r * 0.40f)
                )
            )
            drawPath(path = path, color = color, style = stroke)
            path.reset()
            path.moveTo(cx - r * 0.44f, cy + r * 0.50f)
            path.lineTo(cx - r * 0.70f, cy + r * 0.84f)
            path.lineTo(cx - r * 0.12f, cy + r * 0.50f)
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx - r * 0.50f, cy - r * 0.24f),
                end = Offset(cx + r * 0.50f, cy - r * 0.24f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.50f, cy + r * 0.12f),
                end = Offset(cx + r * 0.20f, cy + r * 0.12f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        1 -> {
            // 2. Edikasyon (Lightbulb / Lide & Kononesans with filament and rays)
            drawCircle(
                color = color,
                radius = r * 0.56f,
                center = Offset(cx, cy - r * 0.20f),
                style = stroke
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.30f, cy + r * 0.36f),
                size = Size(r * 0.60f, r * 0.34f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
                style = stroke
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.18f, cy - r * 0.12f),
                end = Offset(cx, cy - r * 0.34f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.34f),
                end = Offset(cx + r * 0.18f, cy - r * 0.12f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.94f),
                end = Offset(cx, cy - r * 0.80f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        2 -> {
            // 3. Gradye (Graduation cap / Mortarboard with tassel)
            path.reset()
            path.moveTo(cx, cy - r * 0.72f)
            path.lineTo(cx + r * 0.96f, cy - r * 0.18f)
            path.lineTo(cx, cy + r * 0.34f)
            path.lineTo(cx - r * 0.96f, cy - r * 0.18f)
            path.close()
            drawPath(path = path, color = color, style = stroke)

            path.reset()
            path.moveTo(cx - r * 0.54f, cy + r * 0.06f)
            path.lineTo(cx - r * 0.54f, cy + r * 0.52f)
            path.quadraticTo(cx, cy + r * 0.84f, cx + r * 0.54f, cy + r * 0.52f)
            path.lineTo(cx + r * 0.54f, cy + r * 0.06f)
            drawPath(path = path, color = color, style = stroke)

            drawLine(
                color = color,
                start = Offset(cx + r * 0.78f, cy - r * 0.08f),
                end = Offset(cx + r * 0.78f, cy + r * 0.58f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        3 -> {
            // 4. Kreyon (Pencil with pointed tip, body, and eraser)
            path.reset()
            path.moveTo(cx - r * 0.35f, cy + r * 0.65f)
            path.lineTo(cx - r * 0.75f, cy + r * 0.75f)
            path.lineTo(cx - r * 0.65f, cy + r * 0.35f)
            path.lineTo(cx + r * 0.45f, cy - r * 0.75f)
            path.lineTo(cx + r * 0.75f, cy - r * 0.45f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx + r * 0.25f, cy - r * 0.55f),
                end = Offset(cx + r * 0.55f, cy - r * 0.25f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.62f, cy + r * 0.38f),
                end = Offset(cx - r * 0.38f, cy + r * 0.62f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        4 -> {
            // 5. Kaye (Spiral Notebook with left binding rings and ruled lines)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.66f, cy - r * 0.82f),
                size = Size(r * 1.40f, r * 1.64f),
                cornerRadius = CornerRadius(r * 0.20f, r * 0.20f),
                style = stroke
            )
            for (ringIdx in -1..1) {
                val ry = cy + ringIdx * (r * 0.46f)
                drawLine(
                    color = color,
                    start = Offset(cx - r * 0.84f, ry),
                    end = Offset(cx - r * 0.50f, ry),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
            }
            drawLine(
                color = color,
                start = Offset(cx - r * 0.26f, cy - r * 0.32f),
                end = Offset(cx + r * 0.42f, cy - r * 0.32f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.26f, cy + r * 0.08f),
                end = Offset(cx + r * 0.42f, cy + r * 0.08f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.26f, cy + r * 0.46f),
                end = Offset(cx + r * 0.20f, cy + r * 0.46f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        5 -> {
            // 6. Liv (Open Book with pages & central spine)
            path.reset()
            path.moveTo(cx, cy - r * 0.56f)
            path.quadraticTo(cx - r * 0.48f, cy - r * 0.74f, cx - r * 0.92f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.92f, cy + r * 0.58f)
            path.quadraticTo(cx - r * 0.48f, cy + r * 0.38f, cx, cy + r * 0.60f)
            path.quadraticTo(cx + r * 0.48f, cy + r * 0.38f, cx + r * 0.92f, cy + r * 0.58f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.52f)
            path.quadraticTo(cx + r * 0.48f, cy - r * 0.74f, cx, cy - r * 0.56f)
            drawPath(path = path, color = color, style = stroke)

            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.56f),
                end = Offset(cx, cy + r * 0.60f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        6 -> {
            // 7. Mikwo (Microphone capsule + U-stand + base)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.84f),
                size = Size(r * 0.68f, r * 1.10f),
                cornerRadius = CornerRadius(r * 0.34f, r * 0.34f),
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.46f),
                size = Size(r * 1.24f, r * 1.04f),
                style = stroke
            )
            drawLine(
                color = color,
                start = Offset(cx, cy + r * 0.58f),
                end = Offset(cx, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.34f, cy + r * 0.88f),
                end = Offset(cx + r * 0.34f, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        7 -> {
            // 8. Kè (Heart outline doodle)
            path.reset()
            path.moveTo(cx, cy + r * 0.78f)
            path.cubicTo(
                cx - r * 1.12f, cy + r * 0.12f,
                cx - r * 0.96f, cy - r * 0.86f,
                cx, cy - r * 0.28f
            )
            path.cubicTo(
                cx + r * 0.96f, cy - r * 0.86f,
                cx + r * 1.12f, cy + r * 0.12f,
                cx, cy + r * 0.78f
            )
            drawPath(path = path, color = color, style = stroke)
        }
        8 -> {
            // 9. Mizik (Beamed double eighth note)
            val noteR = r * 0.27f
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx - r * 0.44f, cy + r * 0.50f),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx + r * 0.36f, cy + r * 0.34f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.17f, cy + r * 0.50f)
            path.lineTo(cx - r * 0.17f, cy - r * 0.56f)
            path.lineTo(cx + r * 0.63f, cy - r * 0.74f)
            path.lineTo(cx + r * 0.63f, cy + r * 0.34f)
            drawPath(path = path, color = color, style = stroke)
        }
        9 -> {
            // 10. Send (Paper airplane with wing fold)
            path.reset()
            path.moveTo(cx - r * 0.92f, cy + r * 0.08f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.22f, cy + r * 0.86f)
            path.lineTo(cx - r * 0.14f, cy + r * 0.22f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx + r * 0.92f, cy - r * 0.78f),
                end = Offset(cx - r * 0.14f, cy + r * 0.22f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        10 -> {
            // 11. Etwal (Four-point sparkle star + mini dot)
            path.reset()
            path.moveTo(cx, cy - r * 0.88f)
            path.quadraticTo(cx, cy, cx + r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy + r * 0.88f)
            path.quadraticTo(cx, cy, cx - r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy - r * 0.88f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = stroke.width * 0.8f,
                center = Offset(cx + r * 0.58f, cy - r * 0.58f)
            )
        }
        11 -> {
            // 12. Emoji (Smiley face circle with eyes & smile arc)
            drawCircle(
                color = color,
                radius = r * 0.86f,
                center = Offset(cx, cy),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx - r * 0.30f, cy - r * 0.20f)
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx + r * 0.30f, cy - r * 0.20f)
            )
            drawArc(
                color = color,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.24f),
                size = Size(r * 0.92f, r * 0.70f),
                style = stroke
            )
        }
        else -> {
            // 13. Kamera (Camera body, top viewfinder, and lens circle)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.52f),
                size = Size(r * 1.84f, r * 1.32f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.42f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.42f, cy - r * 0.52f)
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = r * 0.36f,
                center = Offset(cx, cy + r * 0.14f),
                style = stroke
            )
        }
    }
}
