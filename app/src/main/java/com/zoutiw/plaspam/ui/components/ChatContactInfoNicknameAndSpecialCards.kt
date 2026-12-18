package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ChatContactNicknameNoteCard(
    isEditingNickname: Boolean,
    onToggleEditing: () -> Unit,
    draftNickname: String,
    onNicknameChange: (String) -> Unit,
    draftNote: String,
    onNoteChange: (String) -> Unit,
    bgPreset: ChatBackgroundPreset,
    onReset: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ti non & Nòt pèsonèl",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
                Text(
                    text = "Pèsonalize kijan kontak sa a parèt nan chat ou",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.8.sp),
                    color = PlaspamGlassTokens.TextSecondary
                )
            }

            IconButton(
                onClick = onToggleEditing,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(
                        if (isEditingNickname) {
                            bgPreset.accentColor.copy(alpha = 0.16f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .testTag("chat_contact_info_edit_nickname_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = if (isEditingNickname) "Fèmen edisyon ti non" else "Modifye ti non ak nòt",
                    tint = bgPreset.accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(visible = isEditingNickname) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PlaspamGlassTokens.SubtleIceSurface)
                        .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (draftNickname.isEmpty()) {
                        Text(
                            text = "Ti non pou kontak la (egz: Bestie, Kliyan VIP)...",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.7f)
                        )
                    }
                    BasicTextField(
                        value = draftNickname,
                        onValueChange = onNicknameChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(bgPreset.accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_contact_info_nickname_input")
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PlaspamGlassTokens.SubtleIceSurface)
                        .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (draftNote.isEmpty()) {
                        Text(
                            text = "Ajoute yon nòt pèsonèl sou kontak sa a...",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.7f)
                        )
                    }
                    BasicTextField(
                        value = draftNote,
                        onValueChange = onNoteChange,
                        singleLine = false,
                        maxLines = 3,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(bgPreset.accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_contact_info_note_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (draftNickname.isNotBlank() || draftNote.isNotBlank()) {
                        Text(
                            text = "Reyinisyalize",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = PlaspamGlassTokens.HighlightPink,
                            modifier = Modifier
                                .clickable(onClick = onReset)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 12.dp,
                                elevation = 3.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(bgPreset.accentColor, PlaspamGlassTokens.PrimaryIndigo)
                                )
                            )
                            .clickable(onClick = onSave)
                            .padding(horizontal = 16.dp)
                            .testTag("chat_contact_info_save_note_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Anrejistre",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ChatContactSpecialMessagesCard(
    favoriteMessages: List<Message>,
    lockedMessages: List<Message>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onJumpToMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Mesaj Favori (⭐ ${favoriteMessages.size}) & Kadnase (🔒 ${lockedMessages.size})",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            ),
            color = PlaspamGlassTokens.TextPrimary
        )

        val combinedSpecial = (favoriteMessages + lockedMessages).distinctBy { it.id }.take(5)
        combinedSpecial.forEach { msg ->
            val isFav = msg.id in favoriteMessageIds
            val isLocked = msg.id in lockedMessageIds
            val (_, afterFwd) = extractForwardedMessagePrefix(msg.text)
            val (_, cleanBody) = extractQuotedReplyPrefix(afterFwd)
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
                    imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.Star,
                    contentDescription = null,
                    tint = if (isLocked) bgPreset.accentColor else Color(0xFFF59E0B),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = cleanBody.ifBlank { "Medya (${msg.mediaType ?: "Mesaj"})" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isFav && isLocked) {
                    Text(text = "⭐🔒", fontSize = 11.sp)
                }
                Text(
                    text = formatContactInfoMessageTime(msg.timestamp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = PlaspamGlassTokens.TextSecondary
                )
            }
        }
    }
}

internal fun formatContactInfoMessageTime(timestamp: Long): String {
    return try {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
    } catch (_: Exception) {
        ""
    }
}
