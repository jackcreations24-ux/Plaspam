package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
internal fun SharePostPreviewAndLinkCards(
    post: Post,
    shortShareLink: String,
    shareLink: String,
    isDark: Boolean,
    context: Context
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .plaspamWhiteGlassCard(
                cornerRadius = 16.dp,
                elevation = 3.dp,
                surfaceColor = PlaspamGlassTokens.SecondaryBackground,
                secondaryColor = PlaspamGlassTokens.SubtleSurface
            )
            .padding(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (post.thumbnailUrl.isNotBlank() || post.mediaUrl.isNotBlank()) {
                AsyncImage(
                    model = post.thumbnailUrl.ifBlank { post.mediaUrl },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFFDCE4FF), RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.author.name.ifBlank { post.author.username },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PlaspamGlassTokens.PrimaryIndigo,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = post.title.ifBlank { post.content.ifBlank { shareLink } },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .plaspamWhiteGlassCard(
                cornerRadius = 15.dp,
                elevation = 2.dp,
                surfaceColor = if (isDark) Color(0xFF0F172A) else Color(0xFFF4F6FF),
                secondaryColor = PlaspamGlassTokens.SubtleSurface
            )
            .padding(horizontal = 11.dp, vertical = 8.dp)
            .testTag("plaspam_share_link_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .plaspam3DGlossyPill(
                        cornerRadius = 9.dp,
                        elevation = 2.dp,
                        gradient = PlaspamGlassTokens.BrandVioletGradient
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = "Lyen Plaspam",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shortShareLink.removePrefix("https://"),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    ),
                    color = PlaspamGlassTokens.PrimaryIndigo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = shareLink.removePrefix("https://"),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = PlaspamGlassTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                    .clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Plaspam Link", shortShareLink))
                        Toast.makeText(context, "Lyen $shortShareLink kopye!", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("copy_plas_me_pill_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kopye",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    ),
                    color = PlaspamGlassTokens.PrimaryIndigo
                )
            }
        }
    }
}

@Composable
internal fun SharePostContactsSelector(
    allContacts: List<ShareContactItem>,
    selectedContactIds: Set<String>,
    isDark: Boolean,
    context: Context,
    shareText: String,
    onToggleContact: (String) -> Unit,
    onSendToChat: (conversationId: String, text: String) -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Voye nan Mesaj",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            ),
            color = PlaspamGlassTokens.TextPrimary
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = if (selectedContactIds.isNotEmpty()) {
                if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
            } else {
                if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
            },
            border = BorderStroke(
                1.dp,
                if (selectedContactIds.isNotEmpty()) {
                    if (isDark) Color(0xFF4F46E5) else Color(0xFFC7D2FE)
                } else {
                    PlaspamGlassTokens.CoolBorder
                }
            )
        ) {
            Text(
                text = "${selectedContactIds.size}/25 seleksyone",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selectedContactIds.isNotEmpty()) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 11.sp,
                    color = if (selectedContactIds.isNotEmpty()) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary
                ),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("share_contacts_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)
    ) {
        items(allContacts, key = { it.id }) { contact ->
            val isSelected = selectedContactIds.contains(contact.id)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(58.dp)
                    .clickable { onToggleContact(contact.id) }
                    .testTag("share_contact_${contact.id}")
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = contact.avatarUrl,
                        contentDescription = contact.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 2.2.dp else 1.2.dp,
                                brush = if (isSelected) {
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF5145E5), Color(0xFF7C3AED), Color(0xFFFF2D95))
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = if (isDark) {
                                            listOf(Color(0xFF1E293B), Color(0xFF334155))
                                        } else {
                                            listOf(Color(0xFFE2E8F0), Color(0xFFC7D2FE))
                                        }
                                    )
                                },
                                shape = CircleShape
                            )
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .align(Alignment.BottomEnd)
                                .shadow(3.dp, CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF5145E5), Color(0xFF7C3AED))
                                    ),
                                    CircleShape
                                )
                                .border(1.5.dp, PlaspamGlassTokens.PrimaryBackground, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Seleksyone",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = contact.name.ifBlank { contact.username }.substringBefore(" "),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    AnimatedVisibility(
        visible = selectedContactIds.isNotEmpty(),
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(150))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .height(40.dp)
                .plaspam3DGlossyPill(
                    cornerRadius = 14.dp,
                    elevation = 5.dp,
                    gradient = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF5145E5), Color(0xFF7C3AED), Color(0xFFFF2D95))
                    )
                )
                .clickable {
                    val count = selectedContactIds.size
                    selectedContactIds.forEach { contactId ->
                        val targetConvId = allContacts.find { it.id == contactId }?.conversationId ?: contactId
                        onSendToChat(targetConvId, shareText)
                    }
                    Toast.makeText(context, "Voye bay $count kontak avèk siksè!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
                .testTag("send_multi_contacts_btn"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Voye bay ${selectedContactIds.size} kontak",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}
