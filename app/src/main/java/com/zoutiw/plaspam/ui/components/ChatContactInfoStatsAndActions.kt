package com.zoutiw.plaspam.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.PlaspamFormattingUtils

@Composable
internal fun ChatContactInfoStatsAndActions(
    displayedFollowersCount: Int,
    displayedFollowingCount: Int,
    visibleMessagesCount: Int,
    participant: User?,
    currentUserId: String,
    isFollowingLocal: Boolean,
    isMutedNow: Boolean,
    bgPreset: ChatBackgroundPreset,
    onStartChat: ((User) -> Unit)?,
    onDismiss: () -> Unit,
    onViewProfileClick: () -> Unit,
    onFollowClick: () -> Unit,
    onStartAudioCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onOpenSearchInChat: () -> Unit,
    onOpenMuteModal: () -> Unit,
    onOpenQrCodeScreen: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(cornerRadius = 18.dp, elevation = 4.dp)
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
                count = PlaspamFormattingUtils.formatCompactCount(displayedFollowersCount)
            )
            ContactProfileStatItem(
                label = "Ap Suiv",
                count = PlaspamFormattingUtils.formatCompactCount(displayedFollowingCount)
            )
            ContactProfileStatItem(
                label = "Mesaj",
                count = "$visibleMessagesCount"
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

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
                .clickable(onClick = onViewProfileClick)
                .testTag("chat_contact_info_view_profile_btn"),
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
                    text = "Wè pwofil",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = PlaspamGlassTokens.PrimaryIndigo
                )
            }
        }

        if (participant != null && (currentUserId.isBlank() || participant.id != currentUserId)) {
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
                    .clickable(onClick = onFollowClick)
                    .testTag("chat_contact_info_follow_btn"),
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
    }

    Spacer(modifier = Modifier.height(12.dp))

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
    icon: ImageVector,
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
