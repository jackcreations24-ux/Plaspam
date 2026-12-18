package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun VideoFilmstripTrimChannel(
    filmstripFrames: List<Bitmap>,
    totalDurationMs: Long,
    startTrimMs: Long,
    endTrimMs: Long,
    currentPositionMs: Long,
    channelHeight: Dp,
    channelShape: Shape,
    channelBackground: Color,
    handleWidth: Dp,
    handleGripWidth: Dp,
    handleGripHeight: Dp,
    frameStrokeWidth: Dp,
    minEndGapPx: Float,
    timelineTag: String,
    filmstripRowTag: String?,
    leftHandleTag: String,
    rightHandleTag: String,
    showEmptyFrameGradient: Boolean,
    onTapPosition: (Long) -> Unit,
    onDragStartDeltaMs: (Long) -> Unit,
    onDragEndDeltaMs: (Long) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(channelHeight)
            .clip(channelShape)
            .background(channelBackground)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = channelShape
            )
            .pointerInput(totalDurationMs, startTrimMs, endTrimMs) {
                detectTapGestures { tapOffset ->
                    val widthPx = size.width.toFloat().coerceAtLeast(1f)
                    val tappedMs = ((tapOffset.x / widthPx) * totalDurationMs.toFloat())
                        .toLong()
                        .coerceIn(startTrimMs, endTrimMs)
                    onTapPosition(tappedMs)
                }
            }
            .testTag(timelineTag)
    ) {
        val trackWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val totalMsSafe = totalDurationMs.coerceAtLeast(1_000L).toFloat()

        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(if (filmstripRowTag != null) Modifier.testTag(filmstripRowTag) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            val slotCount = filmstripFrames.size.coerceAtLeast(8)
            repeat(slotCount) { idx ->
                val frameBmp = filmstripFrames.getOrNull(idx)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    if (frameBmp != null) {
                        Image(
                            bitmap = frameBmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (showEmptyFrameGradient) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF1E293B),
                                            Color(0xFF312E81).copy(alpha = 0.70f),
                                            Color(0xFF0F172A)
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }

        val startX = (startTrimMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(0f, trackWidthPx)
        val endX = (endTrimMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(startX + minEndGapPx, trackWidthPx)
        val playheadX = (currentPositionMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(startX, endX)

        Canvas(modifier = Modifier.fillMaxSize()) {
            if (startX > 0f) {
                drawRect(
                    color = Color(0xFF050811).copy(alpha = 0.72f),
                    topLeft = Offset(0f, 0f),
                    size = Size(startX, size.height)
                )
            }
            if (endX < size.width) {
                drawRect(
                    color = Color(0xFF050811).copy(alpha = 0.72f),
                    topLeft = Offset(endX, 0f),
                    size = Size(size.width - endX, size.height)
                )
            }
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF6366F1),
                        Color(0xFF38BDF8),
                        Color(0xFF8B5CF6)
                    ),
                    startX = startX,
                    endX = endX
                ),
                topLeft = Offset(startX, 1.5.dp.toPx()),
                size = Size((endX - startX).coerceAtLeast(1f), size.height - 3.dp.toPx()),
                style = Stroke(width = frameStrokeWidth.toPx())
            )
            drawLine(
                color = Color.White,
                start = Offset(playheadX, 0f),
                end = Offset(playheadX, size.height),
                strokeWidth = 2.dp.toPx()
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(startX.roundToInt(), 0) }
                .width(handleWidth)
                .fillMaxHeight()
                .clip(RectangleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PlaspamGlassTokens.PrimaryIndigo,
                            PlaspamGlassTokens.SecondaryViolet
                        )
                    )
                )
                .pointerInput(totalDurationMs) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val deltaMs = (dragAmount.x / trackWidthPx * totalMsSafe).toLong()
                        onDragStartDeltaMs(deltaMs)
                    }
                }
                .testTag(leftHandleTag),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(handleGripWidth)
                    .height(handleGripHeight)
                    .background(Color.White.copy(alpha = 0.95f))
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset((endX - handleWidth.toPx()).roundToInt(), 0) }
                .width(handleWidth)
                .fillMaxHeight()
                .clip(RectangleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PlaspamGlassTokens.PrimaryIndigo,
                            PlaspamGlassTokens.SecondaryViolet
                        )
                    )
                )
                .pointerInput(totalDurationMs) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val deltaMs = (dragAmount.x / trackWidthPx * totalMsSafe).toLong()
                        onDragEndDeltaMs(deltaMs)
                    }
                }
                .testTag(rightHandleTag),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(handleGripWidth)
                    .height(handleGripHeight)
                    .background(Color.White.copy(alpha = 0.95f))
            )
        }
    }
}

@Composable
internal fun FeedVideoTrimmerPresetsRow(
    startTrimMs: Long,
    endTrimMs: Long,
    totalDurationMs: Long,
    onSelectPresetDuration: (Long) -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feed_video_trimmer_presets_row"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val presets = listOf(
            Triple("5s", 5_000L, "feed_video_trimmer_preset_5s"),
            Triple("10s", 10_000L, "feed_video_trimmer_preset_10s"),
            Triple("15s", 15_000L, "feed_video_trimmer_preset_15s")
        )
        presets.forEach { (label, targetDurMs, tag) ->
            val effectiveTargetEnd = (startTrimMs + targetDurMs).coerceAtMost(totalDurationMs)
            val isSelected = abs((endTrimMs - startTrimMs) - (effectiveTargetEnd - startTrimMs)) < 400L &&
                effectiveTargetEnd > startTrimMs
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else Color.White.copy(alpha = 0.08f),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.16f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelectPresetDuration(targetDurMs) }
                    .testTag(tag)
            ) {
                Text(
                    text = "✂ $label",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onReset)
                .testTag("feed_video_trimmer_reset_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reyinisyalize",
                    tint = Color(0xFF7DD3FC),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Reyinisyalize",
                    color = Color(0xFF7DD3FC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
