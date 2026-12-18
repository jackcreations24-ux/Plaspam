package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.openDocumentIntent
import com.zoutiw.plaspam.ui.components.openMapIntent
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun DocumentMessageBubbleContent(
    message: Message,
    context: Context,
    isOut: Boolean,
    formattedTime: String,
    textColor: Color,
    timeColor: Color,
    statusIconTint: Color,
    bgPreset: ChatBackgroundPreset,
    searchQuery: String,
    onRetry: () -> Unit
) {
    val parts = remember(message.text) { message.text.split("|") }
    val docName = parts.getOrNull(0)?.ifBlank { "Dokiman" } ?: "Dokiman"
    val docSize = parts.getOrNull(1) ?: ""
    val docExt = remember(docName) {
        when {
            docName.endsWith(".pdf", ignoreCase = true) -> "PDF"
            docName.endsWith(".doc", ignoreCase = true) || docName.endsWith(".docx", ignoreCase = true) -> "DOC"
            docName.endsWith(".xls", ignoreCase = true) || docName.endsWith(".xlsx", ignoreCase = true) -> "XLS"
            docName.endsWith(".zip", ignoreCase = true) -> "ZIP"
            else -> "FILE"
        }
    }
    val subtitle = listOf(docSize, docExt).filter { it.isNotBlank() }.joinToString(" • ")

    Column(
        modifier = Modifier
            .wrapContentSize()
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val docUri = message.mediaUrl
                    if (!docUri.isNullOrBlank()) {
                        openDocumentIntent(context, docUri)
                    } else {
                        Toast.makeText(context, "Ouvri dokiman: $docName", Toast.LENGTH_SHORT).show()
                    }
                }
                .background(
                    if (isOut) Color.White.copy(alpha = 0.18f) else if (bgPreset.isDark) Color.White.copy(alpha = 0.10f) else PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.85f),
                    RoundedCornerShape(12.dp)
                )
                .border(
                    width = 0.8.dp,
                    color = if (isOut) Color.White.copy(alpha = 0.28f) else bgPreset.accentColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        when (docExt) {
                            "PDF" -> Color(0xFFE53935)
                            "DOC" -> Color(0xFF1E88E5)
                            "XLS" -> Color(0xFF43A047)
                            else -> PlaspamGlassTokens.SecondaryViolet
                        },
                        RoundedCornerShape(10.dp)
                    )
                    .border(0.8.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = docExt,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildSearchHighlightedAnnotatedString(docName, searchQuery),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle.ifBlank { "Dokiman atache" },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = timeColor
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = timeColor
            )
            if (isOut) {
                MessageStatusIndicatorIcons(
                    status = message.status,
                    messageId = message.id,
                    onRetry = onRetry,
                    tint = statusIconTint,
                    isOnDarkBubble = true
                )
            }
        }
    }
}

@Composable
internal fun LocationMessageBubbleContent(
    message: Message,
    context: Context,
    isOut: Boolean,
    formattedTime: String,
    textColor: Color,
    timeColor: Color,
    statusIconTint: Color,
    bgPreset: ChatBackgroundPreset,
    searchQuery: String,
    onRetry: () -> Unit
) {
    val parts = remember(message.text) { message.text.split("|") }
    val placeName = parts.getOrNull(0)?.ifBlank { "Lokalizasyon an dirèk" } ?: "Lokalizasyon an dirèk"
    val address = parts.getOrNull(1) ?: ""
    val latDouble = parts.getOrNull(2)?.toDoubleOrNull()
    val lngDouble = parts.getOrNull(3)?.toDoubleOrNull()

    Column(
        modifier = Modifier
            .wrapContentSize()
            .widthIn(min = 220.dp, max = 290.dp)
            .clickable {
                if (latDouble != null && lngDouble != null) {
                    openMapIntent(context, latDouble, lngDouble, placeName)
                } else {
                    Toast.makeText(context, "Lokalizasyon: $placeName", Toast.LENGTH_SHORT).show()
                }
            }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PlaspamGlassTokens.SecondaryPearl,
                            PlaspamGlassTokens.SubtleIceSurface
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 5.dp, tint = Color(0xFFD1FAE5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Kat",
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Lokalizasyon an dirèk",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = buildSearchHighlightedAnnotatedString(placeName, searchQuery),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (address.isNotBlank()) {
            Text(
                text = buildSearchHighlightedAnnotatedString(address, searchQuery),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = timeColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Gade sou kat ↗",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = if (isOut) Color.White.copy(alpha = 0.95f) else bgPreset.accentColor
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = timeColor
                )
                if (isOut) {
                    MessageStatusIndicatorIcons(
                        status = message.status,
                        messageId = message.id,
                        onRetry = onRetry,
                        tint = statusIconTint,
                        isOnDarkBubble = true
                    )
                }
            }
        }
    }
}
