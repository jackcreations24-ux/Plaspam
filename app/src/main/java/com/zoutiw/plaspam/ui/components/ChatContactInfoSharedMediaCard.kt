package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
internal fun ChatContactSharedMediaTabsCard(
    selectedMediaTab: Int,
    onSelectMediaTab: (Int) -> Unit,
    mediaMessages: List<Message>,
    docAudioMessages: List<Message>,
    linkMessages: List<Message>,
    urlRegex: Regex,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onOpenMediaViewer: (mediaUrl: String, mediaType: String) -> Unit,
    onJumpToMessage: (messageId: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Medya, Dokiman & Lyen Pataje",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                ),
                color = PlaspamGlassTokens.TextPrimary
            )
            Text(
                text = "${mediaMessages.size + docAudioMessages.size + linkMessages.size} eleman",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = bgPreset.accentColor
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val tabs = listOf(
                "Medya (${mediaMessages.size})",
                "Dokiman/Vwa (${docAudioMessages.size})",
                "Lyen (${linkMessages.size})"
            )
            tabs.forEachIndexed { idx, title ->
                val selected = selectedMediaTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) bgPreset.accentColor.copy(alpha = 0.15f)
                            else PlaspamGlassTokens.SubtleIceSurface
                        )
                        .border(
                            width = if (selected) 1.2.dp else 0.8.dp,
                            color = if (selected) bgPreset.accentColor else PlaspamGlassTokens.CoolBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectMediaTab(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = if (selected) bgPreset.accentColor else PlaspamGlassTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        when (selectedMediaTab) {
            0 -> {
                if (mediaMessages.isEmpty()) {
                    Text(
                        text = "Okenn foto oswa videyo poko pataje nan konvèsasyon sa a.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(mediaMessages, key = { "media_${it.id}" }) { msg ->
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PlaspamGlassTokens.SubtleIceSurface)
                                    .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onDismiss()
                                        onOpenMediaViewer(msg.mediaUrl ?: "", msg.mediaType ?: "IMAGE")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = msg.mediaUrl,
                                    contentDescription = "Medya pataje",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (msg.mediaType == "VIDEO") {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Color.Black.copy(alpha = 0.55f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircle,
                                            contentDescription = "Videyo",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (docAudioMessages.isEmpty()) {
                    Text(
                        text = "Okenn dokiman oswa nòt vwa poko pataje nan konvèsasyon sa a.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        docAudioMessages.take(4).forEach { msg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PlaspamGlassTokens.SubtleIceSurface)
                                    .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onDismiss()
                                        onJumpToMessage(msg.id)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (msg.mediaType == "AUDIO") Icons.Default.Mic else Icons.Default.Description,
                                    contentDescription = null,
                                    tint = bgPreset.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = msg.text.substringBefore("|").ifBlank {
                                            if (msg.mediaType == "AUDIO") "Nòt vwa" else "Dokiman"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatContactInfoMessageTime(msg.timestamp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                if (linkMessages.isEmpty()) {
                    Text(
                        text = "Okenn lyen entènèt poko pataje nan konvèsasyon sa a.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        linkMessages.take(4).forEach { msg ->
                            val foundUrl = urlRegex.find(msg.text)?.value ?: msg.text
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PlaspamGlassTokens.SubtleIceSurface)
                                    .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onDismiss()
                                        onJumpToMessage(msg.id)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = bgPreset.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = foundUrl,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = bgPreset.accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatContactInfoMessageTime(msg.timestamp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
