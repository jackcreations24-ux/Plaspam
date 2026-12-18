package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.ui.components.LiveDeepViolet
import com.zoutiw.plaspam.ui.components.LiveElectricBlue
import com.zoutiw.plaspam.ui.components.LiveGlassBorder
import com.zoutiw.plaspam.ui.components.LiveGlassSurface
import com.zoutiw.plaspam.ui.components.LiveImperialGold
import com.zoutiw.plaspam.ui.components.LiveNeonPink

@Composable
internal fun LiveChatFloatingBubble(
    message: LiveChatMessage,
    isMuted: Boolean,
    onClickMessage: () -> Unit
) {
    val bgBrush = when (message.type) {
        LiveChatMessageType.GIFT_SENT -> Brush.horizontalGradient(
            listOf(LiveNeonPink.copy(alpha = 0.78f), LiveDeepViolet.copy(alpha = 0.85f))
        )
        LiveChatMessageType.HOST_ANNOUNCEMENT -> Brush.horizontalGradient(
            listOf(LiveDeepViolet.copy(alpha = 0.88f), Color(0xFF0A2446).copy(alpha = 0.85f))
        )
        LiveChatMessageType.SYSTEM_JOIN -> Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.35f))
        )
        else -> Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.65f), Color(0xFF140B28).copy(alpha = 0.65f))
        )
    }

    val borderStrokeColor = when (message.type) {
        LiveChatMessageType.GIFT_SENT -> LiveImperialGold.copy(alpha = 0.85f)
        LiveChatMessageType.HOST_ANNOUNCEMENT -> LiveElectricBlue.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.12f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderStrokeColor),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .clickable { onClickMessage() }
            .testTag("live_chat_bubble_${message.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = message.sender.avatarUrl,
                contentDescription = message.sender.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(1.dp, if (message.isTopSupporter) LiveImperialGold else LiveElectricBlue, CircleShape)
            )

            Spacer(modifier = Modifier.width(7.dp))

            Column(modifier = Modifier.weight(1f, fill = false)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (message.vipLevel > 0) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (message.isTopSupporter) LiveImperialGold else LiveElectricBlue.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "VIP ${message.vipLevel}",
                                color = if (message.isTopSupporter) Color.Black else LiveElectricBlue,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    if (message.isModerator) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = LiveNeonPink
                        ) {
                            Text(
                                text = "HOST",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Text(
                        text = message.sender.username,
                        color = if (message.isTopSupporter) LiveImperialGold else LiveElectricBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = if (isMuted) "[Muted]" else message.text,
                    color = if (message.type == LiveChatMessageType.GIFT_SENT) LiveImperialGold else Color.White,
                    fontWeight = if (message.type == LiveChatMessageType.GIFT_SENT) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
internal fun LiveBottomActionBar(
    isHost: Boolean,
    guestCount: Int,
    pendingInvitesCount: Int,
    isPkActive: Boolean,
    onOpenChatInput: () -> Unit,
    onOpenGuests: () -> Unit,
    onTogglePKBattle: () -> Unit,
    onOpenGifts: () -> Unit,
    onShareRoom: () -> Unit,
    onOpenMore: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_bottom_action_bar"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = LiveGlassSurface,
            border = BorderStroke(1.dp, LiveGlassBorder),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable { onOpenChatInput() }
                .testTag("live_action_chat_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Chat",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ekri yon kòmantè...",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(LiveElectricBlue, Color(0xFF7C4DFF))))
                        .testTag("live_inline_invite_cohost_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Envite Co-Host",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (guestCount >= 1 || isPkActive) {
            Spacer(modifier = Modifier.width(6.dp))
            LiveActionIconOrb(
                icon = Icons.Default.Bolt,
                label = "PK Battle",
                badgeText = if (isPkActive) "ON" else if (guestCount >= 2) "2v2" else "VS",
                tint = if (isPkActive) LiveImperialGold else LiveNeonPink,
                testTag = "live_action_pk_button",
                onClick = onTogglePKBattle
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        LiveActionIconOrb(
            icon = Icons.Default.CardGiftcard,
            label = "Gifts",
            badgeText = "3D",
            tint = LiveImperialGold,
            isHighlighted = true,
            testTag = "live_action_gifts_button",
            onClick = onOpenGifts
        )

        Spacer(modifier = Modifier.width(6.dp))

        LiveActionIconOrb(
            icon = Icons.Default.Share,
            label = "Share",
            tint = Color.White,
            testTag = "live_action_share_button",
            onClick = onShareRoom
        )

        Spacer(modifier = Modifier.width(6.dp))

        LiveActionIconOrb(
            icon = Icons.Default.MoreHoriz,
            label = "More",
            tint = Color.White,
            testTag = "live_action_more_button",
            onClick = onOpenMore
        )
    }
}

@Composable
internal fun LiveActionIconOrb(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    badgeText: String? = null,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable { onClick() }
            .semantics { contentDescription = label }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (isHighlighted) {
                        Brush.linearGradient(listOf(LiveNeonPink, Color(0xFF7C4DFF)))
                    } else {
                        Brush.linearGradient(listOf(LiveGlassSurface, LiveGlassSurface))
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isHighlighted) LiveImperialGold else LiveGlassBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveNeonPink,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
internal fun LiveKeyboardChatComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    onQuickEmoji: (String) -> Unit,
    onSend: () -> Unit,
    onInviteCoHost: () -> Unit,
    onCloseComposer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xEE100720))
            .border(1.dp, LiveElectricBlue.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("live_chat_composer_panel")
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        ) {
            items(listOf("🔥", "💎", "👑", "🚀", "❤️", "👏", "⚡", "🎉")) { emoji ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.clickable { onQuickEmoji(emoji) }
                ) {
                    Text(
                        text = emoji,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isBlank = text.isBlank()

            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Ekri yon mesaj an dirèk...", color = Color.White.copy(alpha = 0.5f), fontSize = 12.5.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = if (isBlank) ImeAction.Default else ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (!isBlank) onSend() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = LiveElectricBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .testTag("live_chat_text_input")
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = {
                    if (isBlank) onInviteCoHost() else onSend()
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isBlank) {
                            Brush.linearGradient(listOf(LiveElectricBlue, Color(0xFF7C4DFF)))
                        } else {
                            Brush.linearGradient(listOf(LiveNeonPink, Color(0xFFE91E63)))
                        }
                    )
                    .testTag(if (isBlank) "live_chat_invite_cohost_button" else "live_chat_send_button")
            ) {
                if (isBlank) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Invite Co-Host",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onCloseComposer,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Chat Input", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }
    }
}
