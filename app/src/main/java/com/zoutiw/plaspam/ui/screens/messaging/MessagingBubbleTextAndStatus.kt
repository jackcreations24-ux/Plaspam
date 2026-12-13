package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.ui.theme.PlaspamRose

/**
 * Telegram/WhatsApp-style chat bubble text with seamless integrated timestamp:
 * Places the timestamp on the exact same line as the last piece of text whenever there is room,
 * completely eliminating any empty line or gap inside the message bubble.
 */
@Composable
fun ChatBubbleTextWithTimestamp(
    text: String,
    style: TextStyle,
    color: Color,
    timeContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    highlightQuery: String = ""
) {
    val textMeasurer = rememberTextMeasurer()
    val styledText = remember(text, highlightQuery) {
        buildSearchHighlightedAnnotatedString(text = text, query = highlightQuery)
    }

    Layout(
        content = {
            Text(
                text = styledText,
                style = style,
                color = color
            )
            timeContent()
        },
        modifier = modifier
    ) { measurables, constraints ->
        val textMeasurable = measurables[0]
        val timeMeasurable = measurables[1]

        val timePlaceable = timeMeasurable.measure(Constraints())
        val spacing = 7.dp.roundToPx()

        val textResult = textMeasurer.measure(
            text = styledText,
            style = style,
            constraints = Constraints(maxWidth = constraints.maxWidth)
        )
        val textPlaceable = textMeasurable.measure(
            Constraints(
                minWidth = 0,
                maxWidth = constraints.maxWidth,
                minHeight = 0,
                maxHeight = constraints.maxHeight
            )
        )

        val lineCount = textResult.lineCount
        val lastLineIndex = (lineCount - 1).coerceAtLeast(0)
        val lastLineWidth = (textResult.getLineRight(lastLineIndex) - textResult.getLineLeft(lastLineIndex)).toInt()
        val textWidth = textPlaceable.width
        val textHeight = textPlaceable.height

        val timeWidth = timePlaceable.width
        val timeHeight = timePlaceable.height

        // Check if timestamp can fit on the same line as the last piece of text
        val fitsOnLastLine = (lastLineWidth + spacing + timeWidth) <= constraints.maxWidth

        val layoutWidth: Int
        val layoutHeight: Int
        val timeX: Int
        val timeY: Int

        if (fitsOnLastLine) {
            // Timestamp fits directly on the last line of text with ZERO wasted line height
            layoutWidth = maxOf(textWidth, lastLineWidth + spacing + timeWidth)
            layoutHeight = maxOf(textHeight, timeHeight)
            timeX = layoutWidth - timeWidth
            timeY = (layoutHeight - timeHeight).coerceAtLeast(0)
        } else {
            // The last line was full, so timestamp wraps directly below with minimum padding
            layoutWidth = maxOf(textWidth, timeWidth)
            layoutHeight = textHeight + timeHeight + 1.dp.roundToPx()
            timeX = layoutWidth - timeWidth
            timeY = textHeight + 1.dp.roundToPx()
        }

        layout(layoutWidth, layoutHeight) {
            textPlaceable.placeRelative(0, 0)
            timePlaceable.placeRelative(timeX, timeY)
        }
    }
}

@Composable
internal fun MessageMetaBadges(
    messageId: String,
    isLocked: Boolean,
    isFavorited: Boolean,
    iconTint: Color
) {
    if (isLocked) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Mesaj kadnase",
            tint = iconTint,
            modifier = Modifier
                .size(10.dp)
                .testTag("chat_message_locked_icon_$messageId")
        )
    }
    if (isFavorited) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Mesaj favori",
            tint = Color(0xFFF59E0B),
            modifier = Modifier
                .size(11.dp)
                .testTag("chat_message_favorited_icon_$messageId")
        )
    }
}

@Composable
internal fun MessageStatusIndicatorIcons(
    status: MessageStatus?,
    onRetry: () -> Unit,
    tint: Color = Color.Unspecified,
    messageId: String = "",
    isOnDarkBubble: Boolean = true
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Neutral grey/slate for unread state (1 check or 2 checks):
    val defaultIconTint = if (tint != Color.Unspecified) {
        tint.copy(alpha = 0.70f)
    } else if (isOnDarkBubble || isDarkTheme) {
        Color(0xFFCBD5E1) // Slate-200 / silver
    } else {
        Color(0xFF94A3B8) // Slate-400 grey
    }
    // High-contrast vibrant read receipt color: Electric cyan on dark/purple bubbles, rich sky blue on light bubbles
    val readColor = if (isOnDarkBubble || isDarkTheme) {
        Color(0xFF38BDF8) // Electric cyan (Sky-400)
    } else {
        Color(0xFF0284C7) // Vivid sky blue (Sky-600)
    }
    val tagSuffix = if (messageId.isNotEmpty()) "_$messageId" else ""

    when (status) {
        MessageStatus.SENDING -> {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Ap voye...",
                tint = defaultIconTint.copy(alpha = 0.55f),
                modifier = Modifier
                    .size(11.dp)
                    .testTag("sending_status_icon$tagSuffix")
            )
        }
        MessageStatus.SENT -> {
            // Yon sèl ba (1 check mark): Moun lan pa konekte / offline
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Voye (Yon sèl ba gri: kontak la pa konekte sou entènèt)",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(13.dp)
                    .testTag("sent_single_check$tagSuffix")
            )
        }
        MessageStatus.DELIVERED -> {
            // 2 ba gri (2 check marks): Moun lan konekte men li pako li mesaj la
            Icon(
                imageVector = Icons.Default.DoneAll,
                contentDescription = "Distribye (2 ba gri: kontak la konekte sou entènèt)",
                tint = defaultIconTint,
                modifier = Modifier
                    .size(14.dp)
                    .testTag("delivered_double_check$tagSuffix")
            )
        }
        MessageStatus.READ -> {
            // 2 ba ki chanje koulè: Lòt moun lan louvri chat la epi li mesaj la
            Icon(
                imageVector = Icons.Default.DoneAll,
                contentDescription = "Li (2 ba ble/cyan: lòt moun lan louvri chat la)",
                tint = readColor,
                modifier = Modifier
                    .size(14.dp)
                    .testTag("read_receipt_double_check$tagSuffix")
            )
        }
        MessageStatus.FAILED -> {
            IconButton(
                onClick = onRetry,
                modifier = Modifier
                    .size(14.dp)
                    .testTag("failed_retry_button$tagSuffix")
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Echwe",
                    tint = PlaspamRose,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        null -> {}
    }
}
