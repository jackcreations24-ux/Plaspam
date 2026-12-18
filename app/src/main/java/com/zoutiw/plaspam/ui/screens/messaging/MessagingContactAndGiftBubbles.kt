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
import com.zoutiw.plaspam.ui.components.Plaspam3DVirtualGiftImage
import com.zoutiw.plaspam.ui.components.dialPhoneIntent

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
            val sanitizedPhone = contactPhone.filter { it.isDigit() || it in setOf('+', '-', ' ') }.trim()
            if (sanitizedPhone.count { it.isDigit() } >= 3) {
                try {
                    val smsIntent = Intent(
                        Intent.ACTION_SENDTO,
                        Uri.parse("smsto:${Uri.encode(sanitizedPhone)}")
                    )
                    context.startActivity(smsIntent)
                } catch (_: Exception) {
                    Toast.makeText(context, "Voye mesaj bay $contactName", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Nimewo telefòn nan pa valab", Toast.LENGTH_SHORT).show()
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
                                dialPhoneIntent(context, contactPhone)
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

@Composable
internal fun GiftMessageBubbleContent(
    message: Message,
    isOut: Boolean,
    formattedTime: String,
    timeColor: Color,
    statusIconTint: Color,
    onRetry: () -> Unit
) {
    val text = message.text
    val giftId = remember(text) {
        if (text.contains("[3d:")) text.substringAfter("[3d:").substringBefore("]").trim() else "gift_rose"
    }
    val giftName = remember(text) {
        if (text.startsWith("🎁")) text.substringAfter("🎁").substringBefore("x").trim().ifBlank { "Kado 3D" } else "Kado 3D"
    }
    val giftCoinMatch = remember(text) {
        Regex("\\(([0-9]+)\\s*💎\\)").find(text)?.groupValues?.getOrNull(1) ?: "100"
    }

    val resolvedAssetPath = remember(giftId, message.mediaUrl) {
        when (giftId) {
            "gift_rose" -> "gifts/gifts_surprises/royal_surprise_gift_box.png"
            "gift_heart" -> "gifts/diamonds_bijou/pink_rose_diamond.png"
            "gift_magic_mic" -> "gifts/achievements_rewards/golden_champion_trophy.png"
            "gift_love_wings" -> "gifts/gifts_surprises/winged_flying_cash.png"
            "gift_love_ring" -> "gifts/diamonds_bijou/royal_diamond_ring.png"
            "gift_diamond" -> "gifts/diamonds_bijou/blue_sapphire_diamond.png"
            "gift_luxury_yacht" -> "gifts/luxury_lifestyle/mega_luxury_yacht.png"
            "gift_crystal_crown" -> "gifts/vip_premium/imperial_royal_crown.png"
            else -> message.mediaUrl?.takeIf { it.isNotBlank() } ?: "gifts/gifts_surprises/royal_surprise_gift_box.png"
        }
    }

    Column(
        modifier = Modifier
            .wrapContentSize()
            .widthIn(min = 180.dp, max = 240.dp)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
            Plaspam3DVirtualGiftImage(
                filePath = resolvedAssetPath,
                contentDescription = giftName,
                size = 100.dp,
                animated = true
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.28f),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f)),
            modifier = Modifier.wrapContentSize()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = giftName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                    color = Color.White
                )
                Text(
                    text = "$giftCoinMatch 💎",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 11.5.sp),
                    color = Color(0xFFFDE047)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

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
