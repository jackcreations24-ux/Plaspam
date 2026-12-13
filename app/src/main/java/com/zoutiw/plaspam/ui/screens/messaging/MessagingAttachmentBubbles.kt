package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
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
    val docMime = parts.getOrNull(2) ?: ""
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
                    if (!message.mediaUrl.isNullOrBlank()) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(Uri.parse(message.mediaUrl), docMime.ifBlank { "*/*" })
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Ouvri dokiman: $docName", Toast.LENGTH_SHORT).show()
                        }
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
    val lat = parts.getOrNull(2) ?: ""
    val lng = parts.getOrNull(3) ?: ""
    val mapsUrl = message.mediaUrl ?: "https://maps.google.com/?q=$lat,$lng"

    Column(
        modifier = Modifier
            .wrapContentSize()
            .widthIn(min = 220.dp, max = 290.dp)
            .clickable {
                try {
                    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl))
                    context.startActivity(mapIntent)
                } catch (_: Exception) {
                    Toast.makeText(context, "Lokalizasyon: $placeName", Toast.LENGTH_SHORT).show()
                }
            }
            .padding(8.dp)
    ) {
        // 3D Glass Map graphic header preview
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
                        .plaspam3DGlassOrb(
                            elevation = 5.dp,
                            tint = Color(0xFFD1FAE5)
                        ),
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

@Composable
internal fun ContactMessageBubbleContent(
    message: Message,
    context: Context,
    knownUsers: List<User>,
    isOut: Boolean,
    isSelectionMode: Boolean,
    formattedTime: String,
    textColor: Color,
    timeColor: Color,
    statusIconTint: Color,
    bgPreset: ChatBackgroundPreset,
    searchQuery: String,
    onRetry: () -> Unit,
    onOpenContactChat: ((name: String, phone: String, avatarUrl: String?) -> Unit)?,
    onClickMessage: (() -> Unit)?
) {
    val contactPayload = remember(message.text, message.mediaUrl) {
        parseContactAttachmentPayload(message.text, message.mediaUrl)
    }
    val contactName = contactPayload.name
    val contactPhone = contactPayload.phone
    val resolvedAvatarUrl = remember(contactPayload, knownUsers) {
        resolveSharedContactAvatarUrl(
            name = contactName,
            phone = contactPhone,
            payloadAvatarUrl = contactPayload.avatarUrl,
            knownUsers = knownUsers
        )
    }

    val openContactConversation: () -> Unit = {
        if (isSelectionMode) {
            onClickMessage?.invoke()
        } else if (onOpenContactChat != null) {
            onOpenContactChat(contactName, contactPhone, resolvedAvatarUrl)
        } else {
            try {
                val smsIntent = Intent(
                    Intent.ACTION_SENDTO,
                    Uri.parse("smsto:$contactPhone")
                )
                context.startActivity(smsIntent)
            } catch (_: Exception) {
                Toast.makeText(context, "Voye mesaj bay $contactName", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .wrapContentSize()
            .widthIn(min = 230.dp, max = 285.dp)
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = openContactConversation)
                .testTag("contact_card_header_${message.id}")
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isOut) Color.White.copy(alpha = 0.24f) else bgPreset.accentColor.copy(alpha = 0.16f),
                        CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = if (isOut) Color.White.copy(alpha = 0.50f) else bgPreset.accentColor.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                    .testTag("contact_avatar_container_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Kontak $contactName",
                    tint = if (isOut) Color.White else bgPreset.accentColor,
                    modifier = Modifier.size(22.dp)
                )
                if (!resolvedAvatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = resolvedAvatarUrl,
                        contentDescription = "Avatar $contactName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .testTag("contact_avatar_image_${message.id}")
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildSearchHighlightedAnnotatedString(contactName, searchQuery),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildSearchHighlightedAnnotatedString(
                        contactPhone.ifBlank { "Nimewo enkoni" },
                        searchQuery
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = timeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 6.dp),
            color = if (isOut) Color.White.copy(alpha = 0.22f) else bgPreset.accentColor.copy(alpha = 0.18f),
            thickness = 0.6.dp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOut) Color.White.copy(alpha = 0.20f) else bgPreset.accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isOut) Color.White.copy(alpha = 0.35f) else bgPreset.accentColor.copy(alpha = 0.26f)
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (isSelectionMode) {
                                onClickMessage?.invoke()
                            } else {
                                try {
                                    val dialIntent = Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:$contactPhone")
                                    )
                                    context.startActivity(dialIntent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Rele $contactPhone", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Rele",
                            tint = if (isOut) Color.White else bgPreset.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Rele",
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = if (isOut) Color.White else bgPreset.accentColor
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOut) Color.White.copy(alpha = 0.28f) else bgPreset.accentColor.copy(alpha = 0.20f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isOut) Color.White.copy(alpha = 0.45f) else bgPreset.accentColor.copy(alpha = 0.34f)
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("contact_message_button_${message.id}")
                        .clickable(onClick = openContactConversation)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Mesaj",
                            tint = if (isOut) Color.White else bgPreset.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mesaj",
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = if (isOut) Color.White else bgPreset.accentColor
                        )
                    }
                }
            }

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
