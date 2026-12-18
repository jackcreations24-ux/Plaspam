package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

/**
 * Section Header Label with icon and count pill.
 */
@Composable
internal fun SectionHeaderLabel(
    title: String,
    icon: ImageVector,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "($count)",
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        )
    }
}

/**
 * Clean Empty State when search or filter yields no results.
 */
@Composable
internal fun ChatListEmptyState(
    searchQuery: String,
    selectedCategory: ConversationCategory,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (searchQuery.isNotEmpty()) "Pa jwenn rezilta pou \"$searchQuery\"" else "Pa gen konvèsasyon nan kategori sa a",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Eseye chanje filtre a oswa chèche yon lòt non moun oswa mesaj.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onReset) {
            Text("Afiche tout konvèsasyon yo")
        }
    }
}

@Composable
fun SegmentedStoryRing(
    segmentCount: Int,
    isAllViewed: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (size.minDimension <= 1f) return@Canvas
        val totalSegments = segmentCount.coerceAtLeast(1)
        val sweepAngleTotal = 360f
        val gapAngle = if (totalSegments > 1) 6f else 0f
        val availableSweep = sweepAngleTotal - (gapAngle * totalSegments)
        val segmentSweep = (availableSweep / totalSegments).coerceAtLeast(5f)

        var startAngle = -90f
        for (i in 0 until totalSegments) {
            drawArc(
                brush = if (isAllViewed) {
                    Brush.sweepGradient(listOf(Color.Gray.copy(alpha = 0.5f), Color.DarkGray))
                } else {
                    Brush.sweepGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent, PlaspamEmerald))
                },
                startAngle = startAngle,
                sweepAngle = segmentSweep,
                useCenter = false,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
            startAngle += segmentSweep + gapAngle
        }
    }
}
