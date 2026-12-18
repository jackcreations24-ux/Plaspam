package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
internal fun ChatForwardMessagePreviewCard(
    messageToForward: Message,
    sourcePreset: ChatBackgroundPreset,
    cleanMessagePreview: String
) {
    val previewShape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(previewShape)
            .background(brush = sourcePreset.brush, shape = previewShape)
            .border(
                width = 1.2.dp,
                color = sourcePreset.accentColor.copy(alpha = 0.45f),
                shape = previewShape
            )
            .padding(12.dp)
            .testTag("chat_forward_message_preview")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if ((messageToForward.mediaType == "IMAGE" || messageToForward.mediaType == "VIDEO") && !messageToForward.mediaUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (messageToForward.mediaType == "VIDEO") {
                        SmartVideoThumbnailImage(
                            videoUrl = messageToForward.mediaUrl,
                            contentDescription = "Videyo transfere",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        AsyncImage(
                            model = messageToForward.mediaUrl,
                            contentDescription = "Foto transfere",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(brush = sourcePreset.outgoingBubbleBrush)
                    .border(1.dp, brush = sourcePreset.outgoingBorderBrush, shape = RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CurvedTurnArrowIcon(
                        turnLeft = false,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Transfere • Tèm ${sourcePreset.label}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 10.sp
                        ),
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                InlineRich3DEmojiText(
                    text = cleanMessagePreview.ifBlank {
                        when (messageToForward.mediaType) {
                            "IMAGE" -> "📷 Foto"
                            "VIDEO" -> "🎬 Videyo"
                            "AUDIO" -> "🎤 Nòt vwa"
                            "DOCUMENT" -> "📄 Dokiman"
                            "LOCATION" -> "📍 Lokalizasyon"
                            "CONTACT" -> "👤 Kontak"
                            else -> messageToForward.text
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp
                    ),
                    color = Color.White,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
internal fun ChatForwardContactRow(
    user: User,
    isSelected: Boolean,
    sourcePreset: ChatBackgroundPreset,
    onToggleSelect: () -> Unit
) {
    Surface(
        onClick = onToggleSelect,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            sourcePreset.accentColor.copy(alpha = 0.12f)
        } else {
            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (isSelected) 1.4.dp else 0.8.dp,
            color = if (isSelected) sourcePreset.accentColor else PlaspamGlassTokens.CoolBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_forward_contact_item_${user.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.size(44.dp)) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(1.5.dp, sourcePreset.accentColor.copy(alpha = 0.5f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(PlaspamEmerald, CircleShape)
                        .border(1.8.dp, PlaspamGlassTokens.PrimaryWhite, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (user.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verifye",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "@${user.username} • ${user.bio.ifBlank { "Kontak Plaspam" }}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = PlaspamGlassTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) sourcePreset.accentColor else PlaspamGlassTokens.SubtleIceSurface
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) sourcePreset.accentColor else PlaspamGlassTokens.CoolBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Seleksyone",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
