package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

enum class CommentSortOption(val label: String, val shortLabel: String) {
    NEWEST("Ki pi resan", "Resan"),
    OLDEST("Ki pi ansyen", "Pi ansyen"),
    RELEVANT("Ki pi enpòtan", "Ki pi enpòtan")
}

fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diffMillis = (now - timestamp).coerceAtLeast(0)
    val seconds = diffMillis / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    val weeks = days / 7
    val months = days / 30

    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        weeks < 4 -> "${weeks}w ago"
        months < 12 -> "${months}mo ago"
        else -> "${days / 365}y ago"
    }
}

@Composable
internal fun PostCommentsRulesDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlaspamGlassTokens.SheetSurface,
        title = {
            Text(
                text = "Règ Kominote ak Kòmantè",
                fontWeight = FontWeight.ExtraBold,
                color = PlaspamGlassTokens.TextPrimary
            )
        },
        text = {
            Text(
                text = "1. Rete poliman ak respè nan mitan itilizatè yo.\n2. Pa pibliye spam ni kontni ki pa apwopriye.\n3. Sèvi ak bouton reponn lan pou kenbe konvèsasyon yo an pye bwa (tree) nan kòmantè a.",
                color = PlaspamGlassTokens.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Mwen konprann",
                    fontWeight = FontWeight.Bold,
                    color = PlaspamGlassTokens.PrimaryIndigo
                )
            }
        }
    )
}

@Composable
internal fun PostCommentsHeaderControlBlock(
    commentsCount: Int,
    sortOption: CommentSortOption,
    sortDropdownExpanded: Boolean,
    onShowRulesDialog: () -> Unit,
    onSetSortDropdownExpanded: (Boolean) -> Unit,
    onSelectSortOption: (CommentSortOption) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("comments_header_control_block")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kòmantè",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
                Box(
                    modifier = Modifier
                        .plaspam3DGlossyPill(
                            cornerRadius = 50.dp,
                            elevation = 2.dp,
                            gradient = PlaspamGlassTokens.BrandVioletGradient
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$commentsCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .plaspam3DGlassOrb(
                            elevation = 2.dp,
                            tint = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                        )
                        .clickable { onShowRulesDialog() }
                        .testTag("comment_rules_info_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Règ kòmantè",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Box {
                Box(
                    modifier = Modifier
                        .plaspam3DFrostedWhitePill(
                            cornerRadius = 14.dp,
                            elevation = 2.dp
                        )
                        .clickable { onSetSortDropdownExpanded(true) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("sort_dropdown_trigger")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = sortOption.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = PlaspamGlassTokens.PrimaryIndigo
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Chwazi triye",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = sortDropdownExpanded,
                    onDismissRequest = { onSetSortDropdownExpanded(false) },
                    containerColor = PlaspamGlassTokens.PrimaryWhite,
                    modifier = Modifier.background(PlaspamGlassTokens.PrimaryWhite)
                ) {
                    CommentSortOption.values().forEach { option ->
                        val isSelected = sortOption == option
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp,
                                            color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary
                                        )
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Chwazi",
                                            tint = PlaspamGlassTokens.PrimaryIndigo,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSelectSortOption(option)
                                onSetSortDropdownExpanded(false)
                            },
                            modifier = Modifier.testTag("sort_menu_${option.name.lowercase()}")
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 0.8.dp,
            color = PlaspamGlassTokens.CoolBorder,
            modifier = Modifier.padding(bottom = 6.dp)
        )
    }
}

@Composable
internal fun PostCommentsReplyingBanner(
    target: Comment,
    onCancelReply: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF1E1B4B), Color(0xFF1E163D))
                    } else {
                        listOf(Color(0xFFEEF2FF), Color(0xFFF5F3FF))
                    }
                )
            )
            .border(
                1.dp,
                if (isDark) Color(0xFF3730A3) else Color(0xFFC7D2FE),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Reponn ak @${target.author.name}",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            ),
            color = PlaspamGlassTokens.PrimaryIndigo
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .plaspam3DGlassOrb(elevation = 2.dp)
                .clickable { onCancelReply() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Anile repons",
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
internal fun PostCommentsInputComposer(
    post: Post?,
    postId: String,
    commentTextFieldValue: TextFieldValue,
    replyingTo: Comment?,
    showEmojiInSheet: Boolean,
    onCommentValueChange: (TextFieldValue) -> Unit,
    onSetShowEmojiInSheet: (Boolean) -> Unit,
    onClearReplyingTo: () -> Unit,
    onAddComment: (String, String, String?) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val context = LocalContext.current
    val emojiRepo = remember { EmojiRepository.getInstance(context) }
    var showVirtualGiftSheet by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 38.dp, max = 110.dp)
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = Color(0x140F172A),
                    spotColor = Color(0x185145E5)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF0F172A), Color(0xFF0B1120))
                        } else {
                            listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC))
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF334155), Color(0xFF1E293B))
                        } else {
                            listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            // composer content placeholder
        }
    }
}
