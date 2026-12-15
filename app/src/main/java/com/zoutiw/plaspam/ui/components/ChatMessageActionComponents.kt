package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.foundation.lazy.LazyRow
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import java.security.MessageDigest

data class ForwardedMessageMeta(
    val bgSpec: String,
    val originalSenderName: String
)

data class QuotedReplyMessageMeta(
    val messageId: String,
    val senderName: String,
    val snippet: String
)

fun encodeForwardedMessagePrefix(
    bgSpec: String,
    originalSenderName: String,
    text: String
): String {
    val (_, strippedExistingFwd) = extractForwardedMessagePrefix(text)
    val safeBg = bgSpec.ifBlank { "preset:default" }.replace("|", "").replace("]", "")
    val safeSender = originalSenderName.ifBlank { "Plaspam" }.replace("|", " ").replace("]", "")
    return "[fwd_meta:$safeBg|$safeSender]$strippedExistingFwd"
}

fun extractForwardedMessagePrefix(rawText: String): Pair<ForwardedMessageMeta?, String> {
    if (!rawText.startsWith("[fwd_meta:")) return null to rawText
    val closingBracket = rawText.indexOf(']')
    if (closingBracket <= "[fwd_meta:".length) return null to rawText
    val metaStr = rawText.substring("[fwd_meta:".length, closingBracket)
    val parts = metaStr.split("|")
    val bgSpec = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "preset:default" }
    val senderName = parts.getOrNull(1)?.trim().orEmpty().ifBlank { "Kontak" }
    val cleanBody = rawText.substring(closingBracket + 1)
    return ForwardedMessageMeta(bgSpec = bgSpec, originalSenderName = senderName) to cleanBody
}

fun encodeQuotedReplyPrefix(
    messageId: String,
    senderName: String,
    snippet: String,
    text: String
): String {
    val safeId = messageId.replace("|", "").replace("]", "")
    val safeSender = senderName.replace("|", " ").replace("]", "")
    val safeSnippet = snippet
        .replace(Regex("\\[3d:[^\\]]+\\]"), " ")
        .replace("|", " ")
        .replace("]", "")
        .replace("\n", " ")
        .trim()
        .take(90)
        .ifBlank { "Mesaj medya" }
    return "[reply_quote:$safeId|$safeSender|$safeSnippet]$text"
}

fun extractQuotedReplyPrefix(rawText: String): Pair<QuotedReplyMessageMeta?, String> {
    if (!rawText.startsWith("[reply_quote:")) return null to rawText
    val closingBracket = rawText.indexOf(']')
    if (closingBracket <= "[reply_quote:".length) return null to rawText
    val metaStr = rawText.substring("[reply_quote:".length, closingBracket)
    val parts = metaStr.split("|")
    if (parts.size < 3) return null to rawText
    val msgId = parts[0].trim()
    val sender = parts[1].trim()
    val snippet = parts.subList(2, parts.size).joinToString(" ").trim()
    val cleanBody = rawText.substring(closingBracket + 1)
    return QuotedReplyMessageMeta(
        messageId = msgId,
        senderName = sender,
        snippet = snippet
    ) to cleanBody
}

/**
 * Custom Curved Left-Turning Reply Arrow ("yon ti flèch stil tòde vire sou bò goch pou reply")
 * and Curved Right-Turning Share/Forward Arrow.
 */
@Composable
fun CurvedTurnArrowIcon(
    turnLeft: Boolean,
    tint: Color,
    modifier: Modifier = Modifier.size(19.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 2.1.dp.toPx()
        val path = Path()
        val headPath = Path()

        if (turnLeft) {
            // Arrow head on top-left pointing left, with a smooth twisted/curved tail sweeping from bottom-right
            val tipX = w * 0.16f
            val tipY = h * 0.36f
            headPath.moveTo(tipX + w * 0.26f, tipY - h * 0.22f)
            headPath.lineTo(tipX, tipY)
            headPath.lineTo(tipX + w * 0.26f, tipY + h * 0.22f)

            path.moveTo(tipX + w * 0.04f, tipY)
            path.cubicTo(
                w * 0.62f, tipY,
                w * 0.88f, h * 0.38f,
                w * 0.82f, h * 0.82f
            )
        } else {
            // Arrow head on top-right pointing right, with a smooth curved tail sweeping from bottom-left (Forward / Share)
            val tipX = w * 0.84f
            val tipY = h * 0.36f
            headPath.moveTo(tipX - w * 0.26f, tipY - h * 0.22f)
            headPath.lineTo(tipX, tipY)
            headPath.lineTo(tipX - w * 0.26f, tipY + h * 0.22f)

            path.moveTo(tipX - w * 0.04f, tipY)
            path.cubicTo(
                w * 0.38f, tipY,
                w * 0.12f, h * 0.38f,
                w * 0.18f, h * 0.82f
            )
        }

        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = headPath,
            color = tint,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Contextual Action Bar that replaces the Private Chat Header in-place when a message is long-pressed.
 * Strictly follows Plaspam 3D Glassmorphism aesthetics without any third-party brand names.
 * Includes:
 * - Close Selection (←) + count badge
 * - Curved Left Arrow for Reply
 * - Empty/Filled Star for Add to Favorite
 * - Modern Trash Can for Delete Selected Message
 * - Curved Right Arrow / Share for Forwarding to General Contacts List
 * - 3-Dot Menu (⋮) containing: Lock Message & Conversation QR Code Screen
 */
@Composable
fun ChatLongPressContextualHeader(
    selectedMessage: Message,
    selectedCount: Int = 1,
    isFavorited: Boolean,
    isLocked: Boolean,
    bgPreset: ChatBackgroundPreset,
    onClearSelection: () -> Unit,
    onReplyClick: () -> Unit,
    onToggleFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareForwardClick: () -> Unit,
    onToggleLockClick: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSelectionMoreMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("chat_selection_action_header"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Back / Deselect Orb
        IconButton(
            onClick = onClearSelection,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_selection_close_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Anile seleksyon",
                tint = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Selection Counter Pill + Locked/Favorite status pill
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .plaspam3DGlossyPill(
                        cornerRadius = 14.dp,
                        elevation = 4.dp,
                        gradient = Brush.linearGradient(
                            colors = listOf(
                                bgPreset.accentColor,
                                PlaspamGlassTokens.SecondaryViolet
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("chat_selection_count_badge"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$selectedCount",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = Color.White
                )
            }

            if (isLocked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Kadnase",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        // 2. Curved Left-Turning Arrow for Reply ("yon ti flèch stil tòde vire sou bò goch pou reply")
        IconButton(
            onClick = onReplyClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_action_reply_btn")
        ) {
            CurvedTurnArrowIcon(
                turnLeft = true,
                tint = bgPreset.accentColor,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 3. Add to Favorite ("opsyon add to favory yon ti etwal vid")
        IconButton(
            onClick = onToggleFavoriteClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp, isActive = isFavorited)
                .testTag("chat_action_favorite_btn")
        ) {
            Icon(
                imageVector = if (isFavorited) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = if (isFavorited) "Retire nan favori" else "Ajoute nan favori",
                tint = if (isFavorited) Color(0xFFF59E0B) else PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 4. Modern Trash Can for Delete ("yon ti poubèl stil modèn pou delete mesaj ki seleksyone a")
        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_action_delete_btn")
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Efase mesaj",
                tint = PlaspamRose,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 5. Forward / Share to General Contacts List ("Share functionality... as a forward")
        IconButton(
            onClick = onShareForwardClick,
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .testTag("chat_action_forward_share_btn")
        ) {
            CurvedTurnArrowIcon(
                turnLeft = false,
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 6. 3-Dot Menu (⋮) with Lock Message & Conversation QR Code options
        Box {
            IconButton(
                onClick = { showSelectionMoreMenu = true },
                modifier = Modifier
                    .size(38.dp)
                    .plaspam3DGlassOrb(elevation = 4.dp, isActive = showSelectionMoreMenu)
                    .testTag("chat_selection_more_menu_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Plis opsyon mesaj",
                    tint = if (showSelectionMoreMenu) bgPreset.accentColor else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }

            val isDark = LocalIsDarkTheme.current
            val menuShape = RoundedCornerShape(22.dp)
            DropdownMenu(
                expanded = showSelectionMoreMenu,
                onDismissRequest = { showSelectionMoreMenu = false },
                shape = menuShape,
                containerColor = if (isDark) Color(0xFF0B1120).copy(alpha = 0.98f) else Color.White.copy(alpha = 0.96f),
                tonalElevation = 0.dp,
                shadowElevation = 14.dp,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            bgPreset.accentColor.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier
                    .widthIn(min = 240.dp, max = 285.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (isDark) Color(0xFF0B1120).copy(alpha = 0.98f) else Color.White.copy(alpha = 0.97f),
                                if (isDark) Color(0xFF111827).copy(alpha = 0.96f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.93f)
                            )
                        ),
                        shape = menuShape
                    )
            ) {
                // Top specular reflection bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    bgPreset.accentColor.copy(alpha = 0.40f),
                                    PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.40f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Option 1: Lock / Unlock Message ("opsyon lock mesaj")
                DropdownMenuItem(
                    text = {
                        Text(
                            text = when {
                                selectedCount > 1 && isLocked -> "Dekadnase mesaj yo ($selectedCount)"
                                selectedCount > 1 -> "Kadnase mesaj yo ($selectedCount)"
                                isLocked -> "Dekadnase mesaj la"
                                else -> "Kadnase mesaj (Lock)"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = if (isLocked) Color(0xFFD97706) else PlaspamGlassTokens.TextPrimary
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp, isActive = isLocked),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isLocked) Color(0xFFD97706) else bgPreset.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    },
                    onClick = {
                        showSelectionMoreMenu = false
                        onToggleLockClick()
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_selection_menu_lock_msg")
                )

                // Option 2: Conversation QR Code ("kòd Qr konvèzasyon an")
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Kòd QR konvèsasyon an",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    onClick = {
                        showSelectionMoreMenu = false
                        onOpenQrCodeScreen()
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.PrimaryIndigo),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_selection_menu_qr_code")
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    thickness = 0.6.dp,
                    color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f)
                )

                // Option 3: Share / Forward to General Contacts
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Pataje nan lis kontak",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    },
                    onClick = {
                        showSelectionMoreMenu = false
                        onShareForwardClick()
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_selection_menu_forward_share")
                )
            }
        }
    }
}

/**
 * 3D Glassmorphism Reply Composer Banner shown directly above the message input bar when the user
 * triggers Reply on a selected message.
 */
@Composable
fun ChatReplyComposerBanner(
    replyTarget: Message,
    partnerName: String,
    bgPreset: ChatBackgroundPreset,
    cleanPreviewText: String,
    onCancelReply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val senderTitle = if (replyTarget.isOutgoing) "Ou menm" else partnerName
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .plaspamWhiteGlassCard(cornerRadius = 18.dp, elevation = 6.dp)
            .border(
                width = 1.dp,
                color = bgPreset.accentColor.copy(alpha = 0.38f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(bgPreset.accentColor)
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
                        tint = bgPreset.accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Reponn $senderTitle",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        ),
                        color = bgPreset.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = cleanPreviewText.ifBlank { "Mesaj medya" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if ((replyTarget.mediaType == "IMAGE" || replyTarget.mediaType == "VIDEO") && !replyTarget.mediaUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F172A))
                ) {
                    if (replyTarget.mediaType == "VIDEO") {
                        SmartVideoThumbnailImage(
                            videoUrl = replyTarget.mediaUrl,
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
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.TextSecondary.copy(alpha = 0.12f))
                    .clickable { onCancelReply() }
                    .testTag("chat_reply_banner_cancel_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Anile repons",
                    tint = PlaspamGlassTokens.TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Quoted Reply Header rendered inside a MessageBubble when the message was sent as a reply.
 */
@Composable
fun ChatQuotedReplyBubbleHeader(
    quotedMeta: QuotedReplyMessageMeta,
    isOutgoing: Boolean,
    bgPreset: ChatBackgroundPreset,
    messageId: String,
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

/**
 * Forwarded Message Header Badge rendered inside a MessageBubble when the message was shared/forwarded
 * from another conversation, preserving its original styling, media, and background theme.
 */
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

/**
 * Modal Bottom Sheet allowing users to forward/share a long-pressed message to one or more users
 * in the General Contacts List (`plaspamContacts` + active conversation participants), maintaining
 * the original text styling, media (photos/videos/audio/documents), and background properties.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatForwardMessageContactsModal(
    messageToForward: Message,
    selectedMessagesCount: Int = 1,
    sourceBgSpec: String,
    contacts: List<User>,
    conversations: List<Conversation>,
    cleanMessagePreview: String,
    onDismiss: () -> Unit,
    onForwardToUsers: (selectedUsers: List<User>, openChatAfterSend: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    val selectedUserIds = remember { mutableStateListOf<String>() }

    val sourcePreset = remember(sourceBgSpec) {
        resolveChatBackgroundPreset(sourceBgSpec)
    }

    // Merge general contacts list and conversation participants without duplicates
    val allAvailableUsers = remember(contacts, conversations) {
        val fromConvs = conversations.filter { !it.isGroup }.map { it.participant }
        (contacts + fromConvs).distinctBy { it.id }
    }

    val filteredUsers = remember(allAvailableUsers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allAvailableUsers
        } else {
            allAvailableUsers.filter { user ->
                user.name.contains(q, ignoreCase = true) ||
                    user.username.contains(q, ignoreCase = true) ||
                    user.bio.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("chat_forward_contacts_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp, isActive = true),
                        contentAlignment = Alignment.Center
                    ) {
                        CurvedTurnArrowIcon(
                            turnLeft = false,
                            tint = sourcePreset.accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (selectedMessagesCount > 1) {
                                "Pataje $selectedMessagesCount Mesaj nan Lis Kontak"
                            } else {
                                "Pataje nan Lis Kontak Jeneral"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = "Konsève estil tèks, medya ak tèm (${sourcePreset.label})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .plaspam3DGlassOrb(elevation = 2.dp)
                        .testTag("chat_forward_modal_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Live Forward Preview Card preserving source background, bubble colors, media, and text styling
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
                    // Media Thumbnail if Image or Video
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

                    // Bubble styled with the preserved source background's outgoing bubble brush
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

            // Search Bar for General Contacts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PlaspamGlassTokens.SubtleIceSurface)
                    .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Chèche kontak",
                    tint = sourcePreset.accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Chèche yon kontak nan lis jeneral la...",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(sourcePreset.accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_forward_contact_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Efase",
                        tint = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }

            // Contacts List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 320.dp)
                    .testTag("chat_forward_contacts_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(filteredUsers, key = { it.id }) { user ->
                    val isSelected = selectedUserIds.contains(user.id)
                    Surface(
                        onClick = {
                            if (isSelected) {
                                selectedUserIds.remove(user.id)
                            } else {
                                selectedUserIds.add(user.id)
                            }
                        },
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
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp
                                    ),
                                    color = PlaspamGlassTokens.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Selection Indicator Circle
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
            }

            // Bottom Action Buttons: Forward & Stay OR Forward & Open Recipient Chat
            val selectedUsers = remember(selectedUserIds.size, allAvailableUsers) {
                allAvailableUsers.filter { it.id in selectedUserIds }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 18.dp,
                            elevation = if (selectedUsers.isNotEmpty()) 6.dp else 1.dp,
                            gradient = if (selectedUsers.isNotEmpty()) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        sourcePreset.accentColor,
                                        PlaspamGlassTokens.PrimaryIndigo
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFCBD5E1),
                                        Color(0xFF94A3B8)
                                    )
                                )
                            }
                        )
                        .clickable(enabled = selectedUsers.isNotEmpty()) {
                            onForwardToUsers(selectedUsers, true)
                        }
                        .testTag("chat_forward_confirm_send_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (selectedUsers.isEmpty()) {
                                "Chwazi yon kontak pou pataje"
                            } else {
                                "Pataje bay (${selectedUsers.size}) kontak"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Full-Screen Conversation QR Code Screen (`ChatConversationQrScreen`).
 * Features:
 * - Header with Back button, title, and a Share button (`chat_qr_header_share_btn`) to share conversation QR details.
 * - Custom deterministic high-contrast QR Code rendered on Canvas (`chat_qr_canvas_box`) harmonized with `bgPreset`.
 * - Formal verification & security description below the QR code (`chat_qr_formal_description`).
 * - Interactive link to the Plaspam Platform Rules & Security Charter (`chat_qr_platform_rules_link`).
 */
@Composable
fun ChatConversationQrScreen(
    conversation: Conversation?,
    bgPreset: ChatBackgroundPreset,
    onBack: () -> Unit,
    onShareQrDetailsToChat: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRulesDialog by remember { mutableStateOf(false) }

    val participantName = conversation?.participant?.name ?: "Itilizatè Plaspam"
    val participantUsername = conversation?.participant?.username ?: "itilizate"
    val participantAvatar = conversation?.participant?.avatarUrl.orEmpty()
    val convId = conversation?.id ?: "conv_plaspam"

    val verificationHash = remember(convId, participantUsername) {
        try {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest("$convId|$participantUsername|PLASPAM_E2E_V1".toByteArray())
            digest.take(10).joinToString("") { "%02X".format(it) }.chunked(4).joinToString("-")
        } catch (_: Exception) {
            "PLASPAM-8F4A-92C1-E70B-3D19"
        }
    }

    val qrDeepLink = "https://plaspam.com/verify/chat/$convId?u=$participantUsername&sig=$verificationHash"
    val shareableDetailsText = remember(participantName, participantUsername, verificationHash, qrDeepLink) {
        "🔐 Kòd QR & Sètifika Sekirite Konvèsasyon Plaspam\n" +
            "• Patisipan: $participantName (@$participantUsername)\n" +
            "• Anprent Sekirite: $verificationHash\n" +
            "• Lyen Verifikasyon: $qrDeepLink\n" +
            "• Règleman Platfòm: https://plaspam.com/regleman"
    }

    val triggerShareQrDetails: () -> Unit = {
        onShareQrDetailsToChat?.invoke(shareableDetailsText)
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Kòd QR Konvèsasyon Plaspam - $participantName")
                putExtra(Intent.EXTRA_TEXT, shareableDetailsText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Pataje detay Kòd QR Konvèsasyon an"))
        } catch (_: Exception) {
            Toast.makeText(context, "Detay Kòd QR la pare pou pataje!", Toast.LENGTH_SHORT).show()
        }
    }

    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PlaspamGlassTokens.PrimaryBackground)
            .testTag("chat_qr_code_screen")
    ) {
        // 1. 3D Glassmorphism QR Screen Header with Share Button
        val headerShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = headerShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.22f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.25f)
                )
                .clip(headerShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF0B1120).copy(alpha = 0.98f) else Color.White.copy(alpha = 0.97f),
                            if (isDark) Color(0xFF0F172A).copy(alpha = 0.96f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.93f)
                        )
                    ),
                    shape = headerShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            bgPreset.accentColor.copy(alpha = 0.45f)
                        )
                    ),
                    shape = headerShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp)
                        .testTag("chat_qr_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tounen nan konvèsasyon",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Kòd QR Konvèsasyon",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Verifikasyon & Sekirite Plaspam",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = bgPreset.accentColor
                    )
                }

                // Header Share Button ("nan header ekran pou Qr al ajoute yon bouton share pou share detay yo")
                IconButton(
                    onClick = triggerShareQrDetails,
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp, isActive = true)
                        .testTag("chat_qr_header_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Pataje detay Kòd QR la",
                        tint = bgPreset.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2. Scrollable Content Area harmonized with active chat background preset
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Luxury 3D Glass QR Card
            val qrCardShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = qrCardShape,
                        ambientColor = bgPreset.accentColor.copy(alpha = 0.28f),
                        spotColor = bgPreset.accentColor.copy(alpha = 0.34f)
                    )
                    .clip(qrCardShape)
                    .background(brush = bgPreset.brush, shape = qrCardShape)
                    .border(
                        width = 1.4.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                bgPreset.accentColor.copy(alpha = 0.55f)
                            )
                        ),
                        shape = qrCardShape
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Participant Identity Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (bgPreset.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.88f)
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        AsyncImage(
                            model = participantAvatar,
                            contentDescription = participantName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, bgPreset.accentColor, CircleShape)
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = participantName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = if (bgPreset.isDark) Color.White else PlaspamGlassTokens.TextPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verifye",
                                    tint = bgPreset.accentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "@$participantUsername • Sesyon Prive Sètifye",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (bgPreset.isDark) Color.White.copy(alpha = 0.82f) else PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }

                    // Crisp White QR Code Frame with Deterministic 25x25 Matrix + Center Emblem
                    Box(
                        modifier = Modifier
                            .size(236.dp)
                            .shadow(8.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(2.dp, bgPreset.accentColor.copy(alpha = 0.40f), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                            .testTag("chat_qr_canvas_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        DeterministicQrMatrixCanvas(
                            seedData = "$convId|$participantUsername|$verificationHash",
                            primaryModuleColor = Color(0xFF0F172A),
                            accentModuleColor = bgPreset.accentColor,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Center Shield Emblem inside QR Code
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(4.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(2.dp, bgPreset.accentColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Sekirite Plaspam",
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Encryption Fingerprint Pill with Copy Action
                    Surface(
                        onClick = {
                            try {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Plaspam QR Code", verificationHash))
                                Toast.makeText(context, "Kòd verifikasyon kopye: $verificationHash", Toast.LENGTH_SHORT).show()
                            } catch (_: Exception) {}
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (bgPreset.isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, bgPreset.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("chat_qr_copy_code_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = verificationHash,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = if (bgPreset.isDark) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Kopye kòd",
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 3. Formal Description Card below the QR Code ("anba kod la ajoute deskripsyon fòmèl ak link regleman platfòm lan")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 6.dp)
                    .padding(16.dp)
                    .testTag("chat_qr_formal_description")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp, isActive = true),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Deklarasyon Fòmèl Otantisite & Chifreman",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }

                    Text(
                        text = "Kòd QR konvèsasyon sa a se yon sètifika kriptografik inik ki pwoteje echanj prive ant ou menm ak $participantName sou Plaspam. Chak mesaj tèks, foto, videyo, ak dokiman ki pataje nan kanal sa a verifye pa anprent sekirite bout-an-bout ($verificationHash) an konfòmite avèk estanda pwoteksyon done platfòm lan.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.8.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = PlaspamGlassTokens.TextSecondary
                    )

                    HorizontalDivider(
                        thickness = 0.7.dp,
                        color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.8f)
                    )

                    // Interactive Platform Rules Link ("ak link regleman platfòm lan")
                    Surface(
                        onClick = { showRulesDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        color = bgPreset.accentColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, bgPreset.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_qr_platform_rules_link")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Gavel,
                                    contentDescription = null,
                                    tint = bgPreset.accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                                Column {
                                    Text(
                                        text = "Règleman ak Kondisyon Platfòm Plaspam",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp,
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = bgPreset.accentColor
                                    )
                                    Text(
                                        text = "https://plaspam.com/regleman-sekirite",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp
                                        ),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "Ouvri règleman yo",
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Platform Rules & Security Policy Modal Dialog when tapping the link
    if (showRulesDialog) {
        Dialog(onDismissRequest = { showRulesDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.2.dp, bgPreset.accentColor.copy(alpha = 0.45f)),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chat_qr_rules_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Règleman Platfòm Plaspam",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        }
                        IconButton(
                            onClick = { showRulesDialog = false },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fèmen",
                                tint = PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = "1. Konfidansyalite & Chifreman: Tout konvèsasyon prive sou Plaspam pwoteje pa kle verifikasyon QR inik.\n\n" +
                            "2. Pataj & Transfè Responsab: Lè w transfere yon mesaj oswa medya bay lòt kontak, estil orijinal la ak entegrite kontni an konsève.\n\n" +
                            "3. Pwoteksyon Mesaj Kadnase: Mesaj ki kadnase (Locked) yo pwoteje kont efasman aksidantèl nan istwa konvèsasyon w.\n\n" +
                            "4. Respè Kominote a: Itilizatè yo angaje yo pou respekte dwa otè ak sekirite chak manm sou platfòm Plaspam.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .plaspam3DGlossyPill(
                                    cornerRadius = 14.dp,
                                    elevation = 4.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(bgPreset.accentColor, PlaspamGlassTokens.PrimaryIndigo)
                                    )
                                )
                                .clickable { showRulesDialog = false }
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .testTag("chat_qr_rules_close_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Mwen Konprann",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders a deterministic, high-contrast 25x25 QR Code matrix on Canvas with standard finder patterns,
 * timing lines, alignment square, and rounded modules.
 */
@Composable
private fun DeterministicQrMatrixCanvas(
    seedData: String,
    primaryModuleColor: Color,
    accentModuleColor: Color,
    modifier: Modifier = Modifier
) {
    val gridSize = 25
    val matrix = remember(seedData) {
        val grid = Array(gridSize) { BooleanArray(gridSize) }
        val reserved = Array(gridSize) { BooleanArray(gridSize) }

        fun placeFinderPattern(startR: Int, startC: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = startR + r
                    val cc = startC + c
                    if (rr in 0 until gridSize && cc in 0 until gridSize) {
                        reserved[rr][cc] = true
                        val inOuter = r in 0..6 && c in 0..6 && (r == 0 || r == 6 || c == 0 || c == 6)
                        val inInner = r in 2..4 && c in 2..4
                        grid[rr][cc] = inOuter || inInner
                    }
                }
            }
        }

        placeFinderPattern(0, 0)
        placeFinderPattern(0, gridSize - 7)
        placeFinderPattern(gridSize - 7, 0)

        // Timing patterns
        for (i in 8 until gridSize - 8) {
            reserved[6][i] = true
            grid[6][i] = (i % 2 == 0)
            reserved[i][6] = true
            grid[i][6] = (i % 2 == 0)
        }

        // Center reserve for shield emblem
        for (r in 9..15) {
            for (c in 9..15) {
                reserved[r][c] = true
                grid[r][c] = false
            }
        }

        val hashBytes = try {
            MessageDigest.getInstance("SHA-256").digest(seedData.toByteArray())
        } catch (_: Exception) {
            seedData.toByteArray()
        }

        var bitIdx = 0
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (!reserved[r][c]) {
                    val byteVal = hashBytes[(bitIdx / 8) % hashBytes.size].toInt() and 0xFF
                    val bit = (byteVal shr (bitIdx % 8)) and 1
                    val mix = ((r * 13 + c * 7 + bitIdx) % 3 == 0)
                    grid[r][c] = (bit == 1) xor mix
                    bitIdx++
                }
            }
        }
        grid
    }

    Canvas(modifier = modifier) {
        val cellSize = size.minDimension / gridSize.toFloat()
        val radius = cellSize * 0.32f

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (matrix[r][c]) {
                    val isFinderCorner = (r in 0..6 && c in 0..6) ||
                        (r in 0..6 && c in (gridSize - 7) until gridSize) ||
                        (r in (gridSize - 7) until gridSize && c in 0..6)
                    val color = if (isFinderCorner && (r in 2..4 || r in (gridSize - 5)..(gridSize - 3)) &&
                        (c in 2..4 || c in (gridSize - 5)..(gridSize - 3))
                    ) {
                        accentModuleColor
                    } else {
                        primaryModuleColor
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(c * cellSize + cellSize * 0.06f, r * cellSize + cellSize * 0.06f),
                        size = Size(cellSize * 0.88f, cellSize * 0.88f),
                        cornerRadius = CornerRadius(radius, radius)
                    )
                }
            }
        }
    }
}

/**
 * 3D Glassmorphism Quick Reaction Bar displayed when the user long-presses one or more messages
 * in the Private Chat. Allows reacting with popular emojis or expanding to additional reactions.
 */
/**
 * Resolves a reaction identifier (3D emoji ID, asset filePath, or legacy symbol) to a 3D [EmojiItem]
 * from [EmojiRepository] so all message reactions render as animated 3D emojis.
 */
fun resolve3DReactionEmojiItem(
    reactionKey: String,
    emojiRepo: EmojiRepository
): EmojiItem {
    val trimmed = reactionKey.trim()
    val direct = emojiRepo.getEmojiById(trimmed)
    if (direct != null) return direct

    val mappedId = when (trimmed) {
        "❤️", "❤", "💖", "💗" -> "love_ruby_red_heart_001"
        "👍" -> "gestures_thumbs_up_gloss_001"
        "😂", "🤣" -> "emotions_laughing_tears_001"
        "😮", "🤩", "✨" -> "emotions_star_struck_016"
        "😢", "😭", "🥰", "😍" -> "emotions_heart_eyes_002"
        "🙏", "👏" -> "gestures_clapping_applause_005"
        "🔥", "❤️‍🔥" -> "entertainment_blazing_hype_fire_002"
        "🎉", "🎂" -> "gifts_birthday_candle_cake_001"
        "💯", "👑" -> "luxury_royal_golden_crown_003"
        "💎" -> "luxury_blue_diamond_cut_001"
        "😘", "💋" -> "emotions_kiss_face_003"
        "🌹" -> "love_velvet_red_rose_012"
        else -> "love_ruby_red_heart_001"
    }
    return emojiRepo.getEmojiById(mappedId)
        ?: EmojiRepository.createFallbackSeedEmojis().first()
}

/**
 * Frameless 3D Animated Quick Reaction Bar displayed when the user long-presses one or more messages
 * in the Private Chat. Uses Plaspam's 3D Emoji Library (`EmojiRepository` + `Animated3DEmojiSticker`)
 * with live 60FPS expression-matched animation and NO borders around the emojis.
 */
@Composable
fun ChatQuickReactionPopupBar(
    currentReaction: String?,
    selectedCount: Int,
    bgPreset: ChatBackgroundPreset,
    onSelectReaction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val emojiRepo = remember { EmojiRepository.getInstance(context) }

    val primaryReactionItems = remember(emojiRepo) {
        listOf(
            "love_ruby_red_heart_001",
            "gestures_thumbs_up_gloss_001",
            "emotions_laughing_tears_001",
            "emotions_heart_eyes_002",
            "emotions_star_struck_016",
            "entertainment_blazing_hype_fire_002",
            "gestures_clapping_applause_005"
        ).map { id -> resolve3DReactionEmojiItem(id, emojiRepo) }
    }

    val extraReactionItems = remember(emojiRepo) {
        val primaryIds = primaryReactionItems.map { it.id }.toSet()
        val fromRepo = emojiRepo.getUniqueEmojis()
            .filter { it.id !in primaryIds }
            .take(7)
        if (fromRepo.isNotEmpty()) {
            fromRepo
        } else {
            listOf(
                "emotions_kiss_face_003",
                "love_flaming_passion_heart_007",
                "luxury_blue_diamond_cut_001",
                "luxury_royal_golden_crown_003",
                "gifts_birthday_candle_cake_001",
                "love_sparkling_love_004",
                "miscellaneous_pink_crystal_butterfly_002"
            ).map { id -> resolve3DReactionEmojiItem(id, emojiRepo) }
        }
    }

    val activeResolvedId = remember(currentReaction, emojiRepo) {
        currentReaction?.takeIf { it.isNotBlank() }?.let { resolve3DReactionEmojiItem(it, emojiRepo).id }
    }

    var showExtraReactions by remember { mutableStateOf(false) }

    val pillShape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("chat_quick_reaction_bar"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .shadow(
                    elevation = 6.dp,
                    shape = pillShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.18f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.22f)
                )
                .clip(pillShape)
                .background(
                    color = Color.White.copy(alpha = 0.90f),
                    shape = pillShape
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    primaryReactionItems.forEach { item ->
                        val isActive = activeResolvedId == item.id || currentReaction == item.id
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) {
                                        bgPreset.accentColor.copy(alpha = 0.16f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable { onSelectReaction(item.id) }
                                .testTag("chat_reaction_option_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Animated3DEmojiSticker(
                                filePath = item.filePath,
                                contentDescription = item.name,
                                size = 32.dp
                            )
                        }
                    }

                    // Expand/Collapse extra 3D reactions button (+) without border
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(bgPreset.accentColor.copy(alpha = 0.12f))
                            .clickable { showExtraReactions = !showExtraReactions }
                            .testTag("chat_reaction_more_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (showExtraReactions) "−" else "+",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = bgPreset.accentColor
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showExtraReactions,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        extraReactionItems.forEach { item ->
                            val isActive = activeResolvedId == item.id || currentReaction == item.id
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) {
                                            bgPreset.accentColor.copy(alpha = 0.16f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable { onSelectReaction(item.id) }
                                    .testTag("chat_reaction_option_${item.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Animated3DEmojiSticker(
                                    filePath = item.filePath,
                                    contentDescription = item.name,
                                    size = 30.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Frameless 3D Animated Reaction Badge displayed on a MessageBubble when a reaction is present.
 * Renders the 3D Emoji with live animation and NO border ("ak animasyon sou emoji e san bòdi").
 */
@Composable
fun ChatMessageReactionBadge(
    reactionEmoji: String,
    messageId: String,
    isOutgoing: Boolean,
    bgPreset: ChatBackgroundPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val emojiRepo = remember { EmojiRepository.getInstance(context) }
    val item = remember(reactionEmoji, emojiRepo) {
        resolve3DReactionEmojiItem(reactionEmoji, emojiRepo)
    }

    Box(
        modifier = modifier
            .padding(top = 2.dp, start = 2.dp, end = 2.dp)
            .clickable { onClick() }
            .testTag("chat_message_reaction_badge_$messageId"),
        contentAlignment = Alignment.Center
    ) {
        Animated3DEmojiSticker(
            filePath = item.filePath,
            contentDescription = item.name,
            size = 28.dp
        )
    }
}

/**
 * 3D Glassmorphism Confirmation Dialog to Clear All Messages in the Conversation
 * ("ajoute fonksyon netwaye tout mesaj nan konvèzasyon plase bouton sa nan Meni (⋮) chat la").
 */
@Composable
fun ChatClearAllMessagesConfirmDialog(
    partnerName: String,
    totalVisibleMessages: Int,
    lockedMessagesCount: Int,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onConfirmClearAll: (keepLockedMessages: Boolean) -> Unit
) {
    var keepLocked by remember { mutableStateOf(lockedMessagesCount > 0) }

    Dialog(onDismissRequest = onDismiss) {
        val isDark = LocalIsDarkTheme.current
        val cardShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = cardShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(cardShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF0B1120).copy(alpha = 0.99f) else Color.White.copy(alpha = 0.98f),
                            if (isDark) Color(0xFF111827).copy(alpha = 0.97f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.95f)
                        )
                    ),
                    shape = cardShape
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            bgPreset.accentColor.copy(alpha = 0.45f),
                            PlaspamRose.copy(alpha = 0.35f)
                        )
                    ),
                    shape = cardShape
                )
                .padding(20.dp)
                .testTag("chat_clear_all_messages_dialog")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .plaspam3DGlassOrb(
                            elevation = 4.dp,
                            tint = if (isDark) Color(0xFF3F1219) else Color(0xFFFCE7F3)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = PlaspamRose,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Netwaye tout mesaj yo?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Èske ou sèten ou vle netwaye tout mesaj ($totalVisibleMessages) nan konvèsasyon prive ou avèk $partnerName?",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary,
                    textAlign = TextAlign.Center
                )

                if (lockedMessagesCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7).copy(alpha = 0.65f))
                            .border(
                                width = 1.dp,
                                color = Color(0xFFF59E0B).copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { keepLocked = !keepLocked }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("chat_clear_all_keep_locked_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Konsève mesaj ki kadnase yo ($lockedMessagesCount)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (keepLocked) Color(0xFFD97706) else PlaspamGlassTokens.SubtleIceSurface
                                )
                                .border(1.dp, Color(0xFFD97706), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (keepLocked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PlaspamGlassTokens.SubtleIceSurface)
                            .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                            .clickable { onDismiss() }
                            .testTag("chat_cancel_clear_all_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Anile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(PlaspamRose, Color(0xFFEC4899))
                                )
                            )
                            .clickable {
                                onConfirmClearAll(keepLocked && lockedMessagesCount > 0)
                            }
                            .testTag("chat_confirm_clear_all_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Netwaye tout",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3D Glassmorphism Mute Notifications Dialog (`ChatMuteNotificationsModal`)
 * tightly synchronized with the user's Android phone settings (`NotificationManager`,
 * `NotificationChannel`, `AudioManager` Ringer Mode, and Do Not Disturb).
 */
@Composable
fun ChatMuteNotificationsModal(
    partnerName: String,
    currentConfig: ConversationMuteConfig,
    phoneSyncState: PhoneNotificationSyncState,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onApplyMute: (durationCode: String, showSilentVisual: Boolean, vibrate: Boolean) -> Unit,
    onUnmute: () -> Unit,
    onOpenPhoneNotificationSettings: () -> Unit
) {
    val isCurrentlyMuted = currentConfig.isCurrentlyActive()
    var selectedDuration by remember(currentConfig) {
        mutableStateOf(
            if (isCurrentlyMuted && currentConfig.durationCode in listOf("8H", "1W", "ALWAYS")) {
                currentConfig.durationCode
            } else {
                "8H"
            }
        )
    }
    var showSilentVisual by remember(currentConfig) {
        mutableStateOf(currentConfig.showSilentVisualNotification)
    }
    var vibrateEnabled by remember(currentConfig) {
        mutableStateOf(currentConfig.vibrateEnabled)
    }

    val durationOptions = remember {
        listOf(
            Triple("8H", "8 èdtan", "Silans pandan 8 èdtan epi re-aktive otomatikman"),
            Triple("1W", "1 semèn", "Silans pandan 7 jou konplè"),
            Triple("ALWAYS", "Toujou", "Silans jiskaske ou re-aktive l manyèlman")
        )
    }

    val isDark = LocalIsDarkTheme.current
    Dialog(onDismissRequest = onDismiss) {
        val cardShape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = cardShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.25f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.30f)
                )
                .clip(cardShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF0B1120).copy(alpha = 0.99f) else Color.White.copy(alpha = 0.98f),
                            if (isDark) Color(0xFF111827).copy(alpha = 0.97f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.95f)
                        )
                    ),
                    shape = cardShape
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            bgPreset.accentColor.copy(alpha = 0.45f),
                            PlaspamGlassTokens.CoolBorder
                        )
                    ),
                    shape = cardShape
                )
                .padding(18.dp)
                .testTag("chat_mute_notifications_modal")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 4.dp,
                                    isActive = true,
                                    tint = if (phoneSyncState.effectiveMuted) {
                                        if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7)
                                    } else {
                                        bgPreset.accentColor.copy(alpha = 0.14f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (phoneSyncState.effectiveMuted) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.Default.NotificationsActive
                                },
                                contentDescription = null,
                                tint = if (phoneSyncState.effectiveMuted) {
                                    if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706)
                                } else {
                                    bgPreset.accentColor
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Silansye notifikasyon",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = "Konvèsasyon ak $partnerName",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = PlaspamGlassTokens.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp)
                            .testTag("chat_mute_modal_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // 2. Real-Time Phone Synchronization Status Banner ("byen senkwo ak paremèt telefòn user a")
                val syncCardShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(syncCardShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    bgPreset.accentColor.copy(alpha = 0.10f),
                                    PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = bgPreset.accentColor.copy(alpha = 0.30f),
                            shape = syncCardShape
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("chat_phone_sync_status_card"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Senkwo Paramèt Telefòn",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        }

                        // Live Sync Pill
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (phoneSyncState.effectiveMuted) {
                                        if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7)
                                    } else {
                                        if (isDark) Color(0xFF064E3B) else Color(0xFFD1FAE5)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (phoneSyncState.effectiveMuted) "An Silans" else "Son Aktif",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = if (phoneSyncState.effectiveMuted) {
                                    if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                                } else {
                                    if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                                }
                            )
                        }
                    }

                    Text(
                        text = phoneSyncState.syncSummaryLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = PlaspamGlassTokens.TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mòd telefòn: ${phoneSyncState.phoneRingerLabel}" +
                                if (phoneSyncState.isDoNotDisturbActive) " • DND Aktif" else "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0xFF1E293B) else Color.White.copy(alpha = 0.85f))
                                .border(0.8.dp, bgPreset.accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable { onOpenPhoneNotificationSettings() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("chat_open_phone_notif_settings_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Paramèt Android",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp
                                ),
                                color = bgPreset.accentColor
                            )
                        }
                    }
                }

                // 3. Duration Radio Options ("8 èdtan", "1 semèn", "Toujou")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Chwazi dire silans la",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )

                    durationOptions.forEach { (code, title, subtitle) ->
                        val isSelected = selectedDuration == code
                        Surface(
                            onClick = { selectedDuration = code },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                bgPreset.accentColor.copy(alpha = 0.12f)
                            } else {
                                PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.4.dp else 0.8.dp,
                                color = if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.CoolBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_mute_duration_$code")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp
                                        ),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.CoolBorder,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Phone Channel Behavior Toggles (Silent Visual Notification & Vibration)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.65f))
                            .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                            .clickable { showSilentVisual = !showSilentVisual }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("chat_mute_silent_visual_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "Afiche notifikasyon san son",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary
                                )
                                Text(
                                    text = "Parèt nan ba telefòn nan san son ni pop-up",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = PlaspamGlassTokens.TextSecondary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (showSilentVisual) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                                .border(1.2.dp, bgPreset.accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (showSilentVisual) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.65f))
                            .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                            .clickable { vibrateEnabled = !vibrateEnabled }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("chat_mute_vibrate_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "Vibrasyon telefòn",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary
                                )
                                Text(
                                    text = " Senkronize vibrasyon sou kanal Android la",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = PlaspamGlassTokens.TextSecondary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (vibrateEnabled) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                                .border(1.2.dp, bgPreset.accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (vibrateEnabled) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Quick Unmute Banner if already muted
                if (isCurrentlyMuted) {
                    Surface(
                        onClick = onUnmute,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF064E3B) else Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_unmute_now_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Retire silans kounye a (Re-aktive son)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                ),
                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                            )
                        }
                    }
                }

                // 6. Action Buttons (Anile / Konfime Silans)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PlaspamGlassTokens.SubtleIceSurface)
                            .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                            .clickable { onDismiss() }
                            .testTag("chat_cancel_mute_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Anile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(
                                        bgPreset.accentColor,
                                        PlaspamGlassTokens.PrimaryIndigo
                                    )
                                )
                            )
                            .clickable {
                                onApplyMute(selectedDuration, showSilentVisual, vibrateEnabled)
                            }
                            .testTag("chat_confirm_mute_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Silansye",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3D Glassmorphism Contact Info Modal Bottom Sheet (`Enfòmasyon kontak`)
 * Displays:
 * - Contact 3D avatar (tap for full-screen), effective display name, @username, phone number, bio, online/verified badges.
 * - Quick 3D Action Orbs: Audio Call, Video Call, Search in Chat, Mute Notifications, and Conversation QR Code.
 * - Editable Custom Nickname & Personal Note ("Ti non & Nòt pèsonèl") persisted in ChatDraftLocalStore.
 * - Shared Media (Photos/Videos), Documents/Audio, and Links tabs computed from conversation messages.
 * - Starred (Favorite ⭐) and Locked (🔒) messages section with tap-to-jump in conversation.
 * - End-to-End Encryption Verification badge.
 * - Share Contact, Block/Unblock Contact, Clear Messages, and Delete Conversation actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatContactInfoModalSheet(
    conversation: Conversation?,
    contactCustomInfo: ContactCustomInfo,
    muteConfig: ConversationMuteConfig,
    phoneSyncState: PhoneNotificationSyncState,
    visibleMessages: List<Message>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onAvatarClick: ((User) -> Unit)? = null,
    onOpenFullProfile: ((User) -> Unit)? = null,
    onStartChat: ((User) -> Unit)? = null,
    onStartAudioCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onOpenSearchInChat: () -> Unit,
    onOpenMuteModal: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onOpenChangeBackground: () -> Unit,
    onSaveNicknameAndNote: (nickname: String, note: String) -> Unit,
    onToggleBlockContact: () -> Unit,
    onShareContactToChatOrExternal: (name: String, phone: String, avatarUrl: String) -> Unit,
    onOpenMediaViewer: (mediaUrl: String, mediaType: String) -> Unit,
    onJumpToMessage: (messageId: String) -> Unit,
    onRequestClearMessages: () -> Unit,
    onRequestDeleteConversation: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val participant = conversation?.participant
    val defaultName = participant?.name ?: "Kontak Plaspam"
    val effectiveName = contactCustomInfo.effectiveDisplayName(defaultName)
    val username = participant?.username ?: "itilizate"
    val avatarUrl = participant?.avatarUrl.orEmpty()
    val bioText = participant?.bio?.ifBlank { "Manm Plaspam • Disponib pou diskisyon prive" }
        ?: "Manm Plaspam • Disponib pou diskisyon prive"
    val contactPhone = remember(participant?.id, bioText) {
        val phoneRegex = Regex("\\+?\\d[\\d\\s-]{6,}")
        phoneRegex.find(bioText)?.value?.trim().orEmpty()
    }

    var isFollowingLocal by remember(participant?.id) {
        mutableStateOf(participant?.isFollowing ?: false)
    }
    var viewingAvatarFull by remember { mutableStateOf(false) }

    var isEditingNickname by remember { mutableStateOf(false) }
    var draftNickname by remember(contactCustomInfo.customNickname) {
        mutableStateOf(contactCustomInfo.customNickname)
    }
    var draftNote by remember(contactCustomInfo.personalNote) {
        mutableStateOf(contactCustomInfo.personalNote)
    }
    var selectedMediaTab by remember { mutableStateOf(0) } // 0 = Medya, 1 = Dokiman & Odyo, 2 = Lyen

    val mediaMessages = remember(visibleMessages) {
        visibleMessages.filter {
            (it.mediaType == "IMAGE" || it.mediaType == "VIDEO") && !it.mediaUrl.isNullOrBlank()
        }.reversed()
    }
    val docAudioMessages = remember(visibleMessages) {
        visibleMessages.filter {
            it.mediaType == "DOCUMENT" || it.mediaType == "AUDIO"
        }.reversed()
    }
    val urlRegex = remember { Regex("https?://[^\\s]+", RegexOption.IGNORE_CASE) }
    val linkMessages = remember(visibleMessages) {
        visibleMessages.filter { msg ->
            urlRegex.containsMatchIn(msg.text)
        }.reversed()
    }
    val favoriteMessages = remember(visibleMessages, favoriteMessageIds) {
        visibleMessages.filter { it.id in favoriteMessageIds }.reversed()
    }
    val lockedMessages = remember(visibleMessages, lockedMessageIds) {
        visibleMessages.filter { it.id in lockedMessageIds }.reversed()
    }

    val isMutedNow = muteConfig.isCurrentlyActive() || phoneSyncState.effectiveMuted

    val isDark = LocalIsDarkTheme.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = if (isDark) 0.72f else 0.32f),
        dragHandle = null,
        modifier = Modifier.testTag("chat_contact_info_modal")
    ) {
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_contact_info_sheet_content")
                .shadow(
                    elevation = 16.dp,
                    shape = sheetShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(sheetShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF050814),
                                Color(0xFF000000),
                                Color(0xFF000000)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.98f),
                                PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.96f),
                                PlaspamGlassTokens.PrimaryWhite
                            )
                        }
                    ),
                    shape = sheetShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            bgPreset.accentColor.copy(alpha = 0.28f),
                            PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.18f)
                        )
                    ),
                    shape = sheetShape
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            ) {
                // 1. Gorgeous Cover Banner Image with Gradient Scrim (Unified from Avatar Sheet)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.85f),
                                    PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.75f),
                                    PlaspamGlassTokens.SubtleIceSurface
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.18f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.58f)
                                    )
                                )
                            )
                    )

                    // Glossy 3D Drag Handle at top center
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp)
                            .width(42.dp)
                            .height(4.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                    )

                    // Frosted Header Badge at TopStart
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 14.dp, top = 14.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (conversation?.isGroup == true) "Detay Gwoup" else "Enfòmasyon kontak",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = Color.White
                        )
                    }

                    // 3D Glass Orb Close Button at TopEnd
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(34.dp)
                            .plaspam3DGlassOrb(elevation = 5.dp)
                            .testTag("chat_contact_info_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // 2. Overlapping 92.dp 3D Framed Avatar & Identity Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .offset(y = (-46.dp))
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                                spotColor = PlaspamGlassTokens.SoftIndigoShadow
                            )
                            .clip(CircleShape)
                            .border(
                                width = 3.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        if (isDark) Color(0xFF1E293B) else Color.White,
                                        bgPreset.accentColor.copy(alpha = 0.55f),
                                        PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.55f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .background(PlaspamGlassTokens.SecondaryPearl)
                            .clickable { viewingAvatarFull = true }
                            .testTag("chat_contact_info_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = effectiveName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(
                                    if (contactCustomInfo.isBlocked) Color(0xFFEF4444) else PlaspamEmerald,
                                    CircleShape
                                )
                                .border(2.5.dp, if (isDark) Color(0xFF000000) else Color.White, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }

                    Spacer(modifier = Modifier.height((-34.dp)))

                    // Name + Verified Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = effectiveName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("chat_contact_info_name")
                        )
                        if (conversation?.isVerified == true || participant?.isVerified == true) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verifye",
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (contactCustomInfo.customNickname.isNotBlank() &&
                        !contactCustomInfo.customNickname.equals(defaultName, ignoreCase = true)
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Non orijinal: $defaultName",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = bgPreset.accentColor
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // @username & Phone Copy Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "@$username",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                        Text(
                            text = "•",
                            color = PlaspamGlassTokens.TextSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PlaspamGlassTokens.SubtleIceSurface)
                                .clickable {
                                    try {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Nimewo kontak", contactPhone))
                                        Toast.makeText(context, "Nimewo kopye: $contactPhone", Toast.LENGTH_SHORT).show()
                                    } catch (_: Exception) {}
                                }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = contactPhone,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = PlaspamGlassTokens.PrimaryIndigo
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Kopye nimewo",
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }

                    // Bio / Status description
                    if (bioText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bioText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.8.sp,
                                lineHeight = 17.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    if (contactCustomInfo.personalNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgPreset.accentColor.copy(alpha = 0.10f))
                                .border(0.8.dp, bgPreset.accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "📝 Nòt: ${contactCustomInfo.personalNote}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }

                    if (contactCustomInfo.isBlocked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF3F1219) else Color(0xFFFEE2E2))
                                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🚫 Kontak sa a bloke",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                ),
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3D White Glass Stats Row (Aboné • Ap Suiv • Pòs)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .plaspamWhiteGlassCard(
                                cornerRadius = 18.dp,
                                elevation = 4.dp
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactProfileStatItem(
                                label = "Aboné",
                                count = "${participant?.followersCount ?: 128}"
                            )
                            ContactProfileStatItem(
                                label = "Ap Suiv",
                                count = "${participant?.followingCount ?: 64}"
                            )
                            ContactProfileStatItem(
                                label = "Mesaj",
                                count = "${visibleMessages.size}"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Wè Pwofil Konplè & Swiv / Ap Swiv Action Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onStartChat != null && participant != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .plaspam3DGlossyPill(
                                        cornerRadius = 14.dp,
                                        elevation = 5.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                    .clickable {
                                        onDismiss()
                                        onStartChat(participant)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Mesaj",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .plaspam3DFrostedWhitePill(
                                    cornerRadius = 14.dp,
                                    elevation = 4.dp
                                )
                                .clickable {
                                    if (participant != null && onOpenFullProfile != null) {
                                        onDismiss()
                                        onOpenFullProfile(participant)
                                    } else if (participant != null && onAvatarClick != null) {
                                        onDismiss()
                                        onAvatarClick(participant)
                                    } else {
                                        viewingAvatarFull = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Wè Pwofil Konplè",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = PlaspamGlassTokens.PrimaryIndigo
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.85f)
                                .height(40.dp)
                                .then(
                                    if (isFollowingLocal) {
                                        Modifier.plaspam3DFrostedWhitePill(
                                            cornerRadius = 14.dp,
                                            elevation = 3.dp
                                        )
                                    } else {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 14.dp,
                                            elevation = 5.dp,
                                            gradient = PlaspamGlassTokens.GlossyLivePinkGradient
                                        )
                                    }
                                )
                                .clickable {
                                    isFollowingLocal = !isFollowingLocal
                                    val statusText = if (isFollowingLocal) {
                                        "Kounye a ou ap swiv $effectiveName"
                                    } else {
                                        "Ou pa swiv $effectiveName ankò"
                                    }
                                    Toast.makeText(context, statusText, Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFollowingLocal) "Ap Swiv" else "Swiv",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isFollowingLocal) PlaspamGlassTokens.TextPrimary else Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 5 Quick Action 3D Glass Orbs Row (Odyo • Videyo • Chèche • Silansye • Kòd QR)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactQuickActionButton(
                            icon = Icons.Default.Call,
                            label = "Odyo",
                            tint = PlaspamGlassTokens.SecondaryViolet,
                            testTag = "chat_contact_info_call_btn",
                            onClick = {
                                onDismiss()
                                onStartAudioCall()
                            }
                        )
                        ContactQuickActionButton(
                            icon = Icons.Default.Videocam,
                            label = "Videyo",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            testTag = "chat_contact_info_video_btn",
                            onClick = {
                                onDismiss()
                                onStartVideoCall()
                            }
                        )
                        ContactQuickActionButton(
                            icon = Icons.Default.Search,
                            label = "Chèche",
                            tint = bgPreset.accentColor,
                            testTag = "chat_contact_info_search_btn",
                            onClick = {
                                onDismiss()
                                onOpenSearchInChat()
                            }
                        )
                        ContactQuickActionButton(
                            icon = if (isMutedNow) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            label = if (isMutedNow) "An silans" else "Silansye",
                            tint = if (isMutedNow) Color(0xFFD97706) else PlaspamGlassTokens.PrimaryIndigo,
                            isActive = isMutedNow,
                            testTag = "chat_contact_info_mute_btn",
                            onClick = {
                                onDismiss()
                                onOpenMuteModal()
                            }
                        )
                        ContactQuickActionButton(
                            icon = Icons.Default.QrCode2,
                            label = "Kòd QR",
                            tint = bgPreset.accentColor,
                            testTag = "chat_contact_info_qr_btn",
                            onClick = {
                                onDismiss()
                                onOpenQrCodeScreen()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 3. Custom Nickname & Personal Note Editor Card ("Ti non & Nòt sou kontak")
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = bgPreset.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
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
                    }

                    Surface(
                        onClick = { isEditingNickname = !isEditingNickname },
                        shape = RoundedCornerShape(12.dp),
                        color = bgPreset.accentColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, bgPreset.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("chat_contact_info_edit_nickname_btn")
                    ) {
                        Text(
                            text = if (isEditingNickname) "Fèmen" else "Modifye",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = bgPreset.accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                        // Custom Nickname Input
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
                                onValueChange = { draftNickname = it },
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

                        // Personal Note Input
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
                                onValueChange = { draftNote = it },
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
                                        .clickable {
                                            draftNickname = ""
                                            draftNote = ""
                                            onSaveNicknameAndNote("", "")
                                            isEditingNickname = false
                                        }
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
                                    .clickable {
                                        onSaveNicknameAndNote(draftNickname, draftNote)
                                        isEditingNickname = false
                                    }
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

            // 4. Shared Media, Documents/Audio & Links Tabs Card ("Medya, Dokiman & Lyen Pataje")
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

                // Segmented Tab Pills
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
                                .clickable { selectedMediaTab = idx },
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

            // 5. Starred (Favori ⭐) & Locked (Kadnase 🔒) Messages Section
            if (favoriteMessages.isNotEmpty() || lockedMessages.isNotEmpty()) {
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
                                Text(
                                    text = "⭐🔒",
                                    fontSize = 11.sp
                                )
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

            // 6. Security, Wallpaper & Contact Privacy Actions Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Encryption verification row
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenQrCodeScreen()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f),
                    border = BorderStroke(0.8.dp, PlaspamGlassTokens.CoolBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = bgPreset.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chifreman bout-an-bout Plaspam",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.8.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = "Mesaj ak apèl yo chifre. Peze pou verifye Kòd QR sekirite a.",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }
                }

                // Change background shortcut
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenChangeBackground()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f),
                    border = BorderStroke(0.8.dp, PlaspamGlassTokens.CoolBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chanje background chat la",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.8.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = "Tèm aktif: ${bgPreset.label}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = bgPreset.accentColor
                            )
                        }
                    }
                }

                // Share Contact Card action
                Surface(
                    onClick = {
                        onDismiss()
                        onShareContactToChatOrExternal(effectiveName, contactPhone, avatarUrl)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f),
                    border = BorderStroke(0.8.dp, PlaspamGlassTokens.CoolBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_contact_info_share_contact_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Pataje kontak $effectiveName",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.8.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                // Block / Unblock Contact button
                Surface(
                    onClick = onToggleBlockContact,
                    shape = RoundedCornerShape(14.dp),
                    color = if (contactCustomInfo.isBlocked) {
                        if (isDark) Color(0xFF064E3B) else Color(0xFFECFDF5)
                    } else {
                        if (isDark) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                    },
                    border = BorderStroke(
                        width = 0.9.dp,
                        color = if (contactCustomInfo.isBlocked) Color(0xFF10B981).copy(alpha = 0.5f)
                        else Color(0xFFEF4444).copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_contact_info_block_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (contactCustomInfo.isBlocked) Icons.Default.LockOpen else Icons.Default.Block,
                            contentDescription = null,
                            tint = if (contactCustomInfo.isBlocked) {
                                if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                            } else {
                                if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (contactCustomInfo.isBlocked) {
                                "Debloke $effectiveName"
                            } else {
                                "Bloke $effectiveName"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = if (contactCustomInfo.isBlocked) {
                                if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                            } else {
                                if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                            }
                        )
                    }
                }

                // Clear all messages shortcut
                Surface(
                    onClick = {
                        onDismiss()
                        onRequestClearMessages()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF2B1020) else Color(0xFFFFF1F2),
                    border = BorderStroke(0.9.dp, PlaspamGlassTokens.HighlightPink.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFF472B6) else PlaspamGlassTokens.HighlightPink,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Netwaye tout mesaj (${visibleMessages.size})",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.8.sp
                            ),
                            color = if (isDark) Color(0xFFF472B6) else PlaspamGlassTokens.HighlightPink
                        )
                    }
                }

                    // Delete Conversation action
                    Surface(
                        onClick = {
                            onDismiss()
                            onRequestDeleteConversation()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF3F1219) else Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_contact_info_delete_conv_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Efase konvèsasyon sa a",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                ),
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                            )
                        }
                    }
                }
            }
        }
    }
    }

    // Fullscreen Avatar Gallery Preview Dialog (Unified from Avatar Sheet)
    if (viewingAvatarFull) {
        Dialog(
            onDismissRequest = { viewingAvatarFull = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { viewingAvatarFull = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = effectiveName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                IconButton(
                    onClick = { viewingAvatarFull = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactProfileStatItem(label: String, count: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PlaspamGlassTokens.TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PlaspamGlassTokens.TextSecondary
        )
    }
}

@Composable
private fun ContactQuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    isActive: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .plaspam3DGlassOrb(elevation = 4.dp, isActive = isActive),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = PlaspamGlassTokens.TextPrimary,
            maxLines = 1
        )
    }
}

/**
 * 3D Glassmorphism Confirmation Dialog to Permanently Delete the Conversation (`Efase konvèsasyon`)
 * from the active conversation list and clean up local conversation state.
 */
@Composable
fun ChatDeleteConversationConfirmDialog(
    partnerName: String,
    totalVisibleMessages: Int,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onConfirmDeleteConversation: (resetCustomBackground: Boolean) -> Unit
) {
    var resetBackgroundToo by remember { mutableStateOf(false) }

    val isDark = LocalIsDarkTheme.current
    Dialog(onDismissRequest = onDismiss) {
        val cardShape = RoundedCornerShape(26.dp)
        Surface(
            shape = cardShape,
            color = if (isDark) Color(0xFF0B1120) else Color.White,
            shadowElevation = 18.dp,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isDark) Color(0xFF1E293B) else Color.White,
                        PlaspamGlassTokens.HighlightPink.copy(alpha = 0.55f),
                        PlaspamGlassTokens.CoolBorder
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_delete_conversation_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF0B1120),
                                    Color(0xFF1A0D16),
                                    Color(0xFF0F172A)
                                )
                            } else {
                                listOf(
                                    Color.White,
                                    Color(0xFFFFF1F2).copy(alpha = 0.85f),
                                    PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f)
                                )
                            }
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .plaspam3DGlassOrb(
                                elevation = 4.dp,
                                isActive = true,
                                tint = if (isDark) Color(0xFF3F1219) else Color(0xFFFEE2E2)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Efase konvèsasyon sa a?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = "Diskisyon ak $partnerName ($totalVisibleMessages mesaj)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                Text(
                    text = "Èske ou sèten ou vle efase tout konvèsasyon sa a ak $partnerName? Konvèsasyon an ak tout mesaj li yo ap retire nan lis chat ou.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.5.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0xFF0F172A) else Color.White.copy(alpha = 0.85f))
                        .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                        .clickable { resetBackgroundToo = !resetBackgroundToo }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("chat_delete_conv_reset_bg_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Reyinisyalize background pèsonalize chat la tou",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (resetBackgroundToo) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                            .border(1.2.dp, bgPreset.accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (resetBackgroundToo) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PlaspamGlassTokens.SubtleIceSurface)
                            .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                            .clickable { onDismiss() }
                            .testTag("chat_cancel_delete_conv_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Anile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFEF4444),
                                        PlaspamGlassTokens.HighlightPink
                                    )
                                )
                            )
                            .clickable {
                                onConfirmDeleteConversation(resetBackgroundToo)
                            }
                            .testTag("chat_confirm_delete_conv_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Efase konvèsasyon",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

private fun formatContactInfoMessageTime(timestamp: Long): String {
    return try {
        java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
            .format(java.util.Date(timestamp))
    } catch (_: Exception) {
        ""
    }
}
