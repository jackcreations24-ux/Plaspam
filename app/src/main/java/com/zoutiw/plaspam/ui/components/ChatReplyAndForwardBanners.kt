package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

@Composable
fun ChatReplyComposerBanner(
    replyTarget: Message,
    partnerName: String,
    bgPreset: ChatBackgroundPreset,
    cleanPreviewText: String,
    onCancelReply: () -> Unit,
    hasCustomBgImage: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val harmony = remember(bgPreset, isDark, hasCustomBgImage) {
        bgPreset.toHarmonyPalette(isDarkTheme = isDark, hasCustomBgImage = hasCustomBgImage)
    }
    val headerTitle = if (replyTarget.isOutgoing || partnerName.isBlank()) {
        "Reponn"
    } else {
        "Reponn $partnerName"
    }
    val hasVisualThumbnail = (
        replyTarget.mediaType.equals("IMAGE", ignoreCase = true) ||
            replyTarget.mediaType.equals("PHOTO", ignoreCase = true) ||
            replyTarget.mediaType.equals("VIDEO", ignoreCase = true)
        ) && !replyTarget.mediaUrl.isNullOrBlank()
    val sanitizedPreview = cleanPreviewText
        .replace("📷 Foto", "")
        .replace("📸 Foto Kamera", "")
        .replace("📷", "")
        .trim()
    val bannerShape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .shadow(
                elevation = if (harmony.isDarkChrome) 0.dp else 6.dp,
                shape = bannerShape,
                ambientColor = harmony.accentColor.copy(alpha = 0.20f),
                spotColor = harmony.accentColor.copy(alpha = 0.20f)
            )
            .clip(bannerShape)
            .background(
                brush = Brush.verticalGradient(colors = harmony.panelBgColors),
                shape = bannerShape
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        harmony.accentColor.copy(alpha = 0.52f),
                        harmony.panelBorderColors.first(),
                        harmony.accentColor.copy(alpha = 0.36f)
                    )
                ),
                shape = bannerShape
            )
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
            .testTag("chat_reply_composer_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(if (sanitizedPreview.isNotBlank()) 34.dp else 26.dp)
                    .clip(CircleShape)
                    .background(harmony.accentColor)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CurvedTurnArrowIcon(
                        turnLeft = true,
                        tint = harmony.accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        ),
                        color = harmony.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (sanitizedPreview.isNotBlank()) {
                    Text(
                        text = sanitizedPreview,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        ),
                        color = harmony.headerTextPrimary.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (hasVisualThumbnail) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F172A))
                        .border(
                            width = 1.dp,
                            color = harmony.accentColor.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .testTag("chat_reply_banner_media_thumb"),
                    contentAlignment = Alignment.Center
                ) {
                    if (replyTarget.mediaType.equals("VIDEO", ignoreCase = true)) {
                        SmartVideoThumbnailImage(
                            videoUrl = replyTarget.mediaUrl.orEmpty(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = replyTarget.mediaUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onCancelReply() }
                    .testTag("chat_reply_banner_cancel_btn"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(harmony.headerTextSecondary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Anile repons",
                        tint = harmony.headerTextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatQuotedReplyBubbleHeader(
    quotedMeta: QuotedReplyMessageMeta,
    isOutgoing: Boolean,
    bgPreset: ChatBackgroundPreset,
    messageId: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val containerBg = if (isOutgoing) {
        Color.Black.copy(alpha = 0.18f)
    } else if (bgPreset.isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        bgPreset.accentColor.copy(alpha = 0.10f)
    }
    val barColor = if (isOutgoing) Color.White else bgPreset.accentColor
    val titleColor = if (isOutgoing) Color.White else bgPreset.accentColor
    val snippetColor = if (isOutgoing) Color.White.copy(alpha = 0.88f) else bgPreset.incomingSecondaryTextColor

    Row(
        modifier = modifier
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(containerBg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .testTag("chat_quoted_reply_header_$messageId"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(26.dp)
                .clip(CircleShape)
                .background(barColor)
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = quotedMeta.senderName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = quotedMeta.snippet,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = snippetColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChatForwardedBubbleBadge(
    forwardedMeta: ForwardedMessageMeta,
    isOutgoing: Boolean,
    bgPreset: ChatBackgroundPreset,
    messageId: String,
    modifier: Modifier = Modifier
) {
    val badgeColor = if (isOutgoing) {
        Color.White.copy(alpha = 0.90f)
    } else {
        bgPreset.accentColor
    }
    Row(
        modifier = modifier
            .padding(bottom = 3.dp)
            .testTag("chat_message_forwarded_badge_$messageId"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CurvedTurnArrowIcon(
            turnLeft = false,
            tint = badgeColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "Transfere",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = 10.5.sp
            ),
            color = badgeColor
        )
    }
}
