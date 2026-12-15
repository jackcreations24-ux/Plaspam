package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.ProfilePhotoManager

/**
 * 3D Liquid-Glass Banner displayed on a user's profile when that user is currently blocked.
 */
@Composable
fun ProfileBlockedUserBanner(
    targetUser: User,
    blockReason: String,
    revealBlockedPosts: Boolean,
    onToggleRevealPosts: () -> Unit,
    onUnblockClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(
                cornerRadius = 22.dp,
                elevation = 6.dp,
                surfaceColor = if (isDark) Color(0xFF2A0D12) else Color(0xFFFFF8F8),
                secondaryColor = if (isDark) Color(0xFF1A090D) else Color(0xFFFEF2F2)
            )
            .padding(16.dp)
            .testTag("profile_blocked_state_banner")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                                ),
                                shadowColor = Color(0x44DC2626)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Ou bloke @${targetUser.username}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            ),
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B)
                        )
                        Text(
                            text = if (blockReason.isNotBlank()) "Rezon: $blockReason" else "Kont sa a bloke pou sekirite w",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (isDark) Color(0xFFFECACA) else Color(0xFFB91C1C)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) Color(0xFF450A0A) else Color(0xFFFEE2E2),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFFEF4444).copy(alpha = 0.55f) else Color(0xFFFCA5A5))
                ) {
                    Text(
                        text = "Bloke",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Pòs, medya ak entèraksyon @${targetUser.username} kache nan fil aktiyalite w. Li p'ap resevwa notifikasyon ke ou bloke l. Ou ka debloke l nenpòt lè.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = PlaspamGlassTokens.TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Primary Unblock Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(42.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 50.dp,
                            elevation = 5.dp,
                            gradient = Brush.horizontalGradient(
                                colors = listOf(PlaspamGlassTokens.PrimaryIndigo, PlaspamGlassTokens.SecondaryViolet)
                            ),
                            shadowColor = Color(0x444F46E5)
                        )
                        .clickable { onUnblockClick() }
                        .testTag("profile_unblock_user_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Debloke",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                // Toggle temporary post preview
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(42.dp)
                        .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                        .clickable { onToggleRevealPosts() }
                        .padding(horizontal = 12.dp)
                        .testTag("profile_blocked_toggle_posts_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (revealBlockedPosts) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (revealBlockedPosts) "Kache Pòs" else "Wè Pòs",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }
                }

                // Report Button
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(42.dp)
                        .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                        .clickable { onReportClick() }
                        .padding(horizontal = 12.dp)
                        .testTag("profile_blocked_report_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Siyale",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = Color(0xFFDC2626)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3D Styled Block User Confirmation Modal Sheet.
 * Supports blocking the currently viewed profile user OR picking/entering a user when opened from Own Profile Safety Center.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockUserConfirmationSheet(
    targetUser: User,
    isOwnProfileContext: Boolean,
    communityCandidates: List<User>,
    isSubmitting: Boolean,
    onConfirmBlock: (targetUser: User, reason: String) -> Unit,
    onOpenReportInstead: (targetUser: User) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTarget by remember(targetUser, isOwnProfileContext, communityCandidates) {
        mutableStateOf(
            if (isOwnProfileContext && communityCandidates.isNotEmpty()) {
                communityCandidates.first()
            } else {
                targetUser
            }
        )
    }

    val presetBlockReasons = remember {
        listOf(
            "Spam oswa kont sispèk",
            "Asèlman oswa kominikasyon endezirab",
            "Kontni enapwopriye",
            "Mwen pa vle wè kontni kont sa a"
        )
    }
    var selectedReason by rememberSaveable { mutableStateOf(presetBlockReasons.first()) }

    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.72f else 0.6f))
            .clickable(enabled = !isSubmitting) { onDismiss() }
            .testTag("block_user_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = PlaspamGlassTokens.PrimaryBackground,
            tonalElevation = if (isDark) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PlaspamGlassTokens.CoolBorder)
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                                    ),
                                    shadowColor = Color(0x44DC2626)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Bloke @${selectedTarget.username}?",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pwoteksyon ak sekirite kont ou sou Plaspam",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                            .clickable(enabled = !isSubmitting) { onDismiss() }
                            .testTag("close_block_user_sheet_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // If opened from Own Profile, let user pick which community creator to block
                if (isOwnProfileContext && communityCandidates.isNotEmpty()) {
                    Text(
                        text = "Chwazi kont ou vle bloke a:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        communityCandidates.forEach { candidate ->
                            val isSelected = selectedTarget.id == candidate.id
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (isSelected) {
                                            Modifier.plaspam3DGlossyPill(
                                                cornerRadius = 50.dp,
                                                elevation = 4.dp,
                                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                            )
                                        } else {
                                            Modifier.plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                                        }
                                    )
                                    .clickable { selectedTarget = candidate }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("block_candidate_chip_${candidate.id}")
                            ) {
                                Text(
                                    text = "@${candidate.username}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                                )
                            }
                        }
                    }
                }

                // Target User Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspamWhiteGlassCard(cornerRadius = 18.dp, elevation = 3.dp)
                        .padding(12.dp)
                        .testTag("block_target_user_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = ProfilePhotoManager.resolveDisplayAvatar(selectedTarget.avatarUrl),
                            contentDescription = selectedTarget.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFFFCA5A5), CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedTarget.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = "@${selectedTarget.username}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }
                }

                // Explanation bullets of what blocking does
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Sa k ap pase lè ou bloke @${selectedTarget.username}:",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        BlockConsequenceRow(
                            text = "Pòs, videyo ak estati li yo p'ap parèt nan fil aktiyalite w ankò."
                        )
                        BlockConsequenceRow(
                            text = "Li p'ap ka voye mesaj prive ba ou oswa kòmante sou kontni w."
                        )
                        BlockConsequenceRow(
                            text = "Plaspam p'ap avèti @${selectedTarget.username} ke ou bloke l, epi ou ka debloke l nenpòt lè."
                        )
                    }
                }

                // Reason selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Poukisa w ap bloke kont sa a? (Opsyonèl)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    presetBlockReasons.forEachIndexed { idx, reasonText ->
                        val isSelected = selectedReason == reasonText
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) {
                                        if (isDark) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                                    } else {
                                        if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFFEF4444) else PlaspamGlassTokens.CoolBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedReason = reasonText }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("block_reason_option_$idx")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                                    } else {
                                        Color(0xFF94A3B8)
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = reasonText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.5.sp
                                    ),
                                    color = if (isSelected) {
                                        if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B)
                                    } else {
                                        PlaspamGlassTokens.TextPrimary
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Confirm Block 3D Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 50.dp,
                            elevation = 6.dp,
                            gradient = Brush.horizontalGradient(
                                colors = listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                            ),
                            shadowColor = Color(0x55DC2626)
                        )
                        .clickable(enabled = !isSubmitting) {
                            onConfirmBlock(selectedTarget, selectedReason)
                        }
                        .testTag("confirm_block_user_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Konfime & Bloke @${selectedTarget.username}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Secondary row: Report as well OR Cancel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                            .clickable(enabled = !isSubmitting) {
                                onOpenReportInstead(selectedTarget)
                            }
                            .testTag("block_sheet_switch_to_report_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Siyale tou",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                color = Color(0xFFDC2626)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                            .clickable(enabled = !isSubmitting) { onDismiss() }
                            .testTag("cancel_block_user_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Anile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockConsequenceRow(text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = Color(0xFFDC2626),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 16.5.sp
            ),
            color = PlaspamGlassTokens.TextSecondary
        )
    }
}

/**
 * 3D Styled Report User Modal Sheet (`Siyale Pwofil / Itilizatè`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportUserModerationSheet(
    targetUser: User,
    isOwnProfileContext: Boolean,
    communityCandidates: List<User>,
    isSubmitting: Boolean,
    submittedReport: UserModerationReport?,
    errorMessage: String?,
    onSubmitReport: (
        targetUser: User,
        reason: UserReportReason,
        details: String,
        alsoBlock: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTarget by remember(targetUser, isOwnProfileContext, communityCandidates) {
        mutableStateOf(
            if (isOwnProfileContext && communityCandidates.isNotEmpty()) {
                communityCandidates.first()
            } else {
                targetUser
            }
        )
    }
    var customHandleInput by rememberSaveable { mutableStateOf("") }
    var selectedReason by rememberSaveable { mutableStateOf(UserReportReason.SPAM) }
    var detailsInput by rememberSaveable { mutableStateOf("") }
    var alsoBlockUser by rememberSaveable { mutableStateOf(true) }

    val isDark = LocalIsDarkTheme.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedBorderColor = PlaspamGlassTokens.CoolBorder,
        focusedLabelColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedLabelColor = PlaspamGlassTokens.TextSecondary,
        focusedTextColor = PlaspamGlassTokens.TextPrimary,
        unfocusedTextColor = PlaspamGlassTokens.TextPrimary,
        focusedPlaceholderColor = PlaspamGlassTokens.TextSecondary,
        unfocusedPlaceholderColor = PlaspamGlassTokens.TextSecondary,
        cursorColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedContainerColor = if (isDark) Color(0xFF0F172A) else Color(0xFFFBFDFF),
        focusedContainerColor = if (isDark) Color(0xFF131D31) else Color.White
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.72f else 0.6f))
            .clickable(enabled = !isSubmitting) { onDismiss() }
            .testTag("report_user_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = PlaspamGlassTokens.PrimaryBackground,
            tonalElevation = if (isDark) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PlaspamGlassTokens.CoolBorder)
                )

                // Sheet Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(Color(0xFFF59E0B), Color(0xFFDC2626))
                                    ),
                                    shadowColor = Color(0x44DC2626)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Siyale Pwofil / Itilizatè",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Moderasyon & Sekirite Kominote Plaspam",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                            .clickable(enabled = !isSubmitting) { onDismiss() }
                            .testTag("close_report_user_sheet_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (submittedReport != null) {
                    // ==============================================================
                    // CONFIRMATION VIEW AFTER SUBMITTING REPORT
                    // ==============================================================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .plaspamWhiteGlassCard(
                                cornerRadius = 20.dp,
                                elevation = 4.dp,
                                surfaceColor = if (isDark) Color(0xFF06291E) else Color(0xFFF0FDF4),
                                secondaryColor = if (isDark) Color(0xFF041D16) else Color(0xFFECFDF5)
                            )
                            .padding(18.dp)
                            .testTag("report_submitted_confirmation_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(PlaspamEmerald.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = PlaspamEmerald,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(
                                text = "Mèsi! Rapò ou a anrejistre.",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF065F46),
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Ekip moderasyon Plaspam la resevwa rapò w sou @${submittedReport.reportedUsername} pou '${submittedReport.reason.title}'. Kont ou rete anonim pandan verifikasyon an.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                ),
                                color = if (isDark) Color(0xFFA7F3D0) else Color(0xFF047857),
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0xFF0F172A) else Color.White,
                                border = BorderStroke(1.dp, PlaspamEmerald.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Referans Rapò: #${submittedReport.reportId.takeLast(8).uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = "Estati: An revizyon pa moderatè • ${if (submittedReport.alsoBlocked) "Kont lan bloke tou" else "Rapò sèlman"}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .height(46.dp)
                                    .plaspam3DGlossyPill(
                                        cornerRadius = 50.dp,
                                        elevation = 5.dp,
                                        gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                    )
                                    .clickable { onDismiss() }
                                    .testTag("close_report_confirmation_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Fèmen",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    // ==============================================================
                    // REPORT FORM VIEW
                    // ==============================================================
                    if (isOwnProfileContext) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Chwazi oswa antre @username kont ou vle siyale a:",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            if (communityCandidates.isNotEmpty()) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    communityCandidates.forEach { candidate ->
                                        val isSelected = customHandleInput.isBlank() && selectedTarget.id == candidate.id
                                        Box(
                                            modifier = Modifier
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.plaspam3DGlossyPill(
                                                            cornerRadius = 50.dp,
                                                            elevation = 4.dp,
                                                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                                        )
                                                    } else {
                                                        Modifier.plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                                                    }
                                                )
                                                .clickable {
                                                    selectedTarget = candidate
                                                    customHandleInput = ""
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                .testTag("report_candidate_chip_${candidate.id}")
                                        ) {
                                            Text(
                                                text = "@${candidate.username}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = customHandleInput,
                                onValueChange = { customHandleInput = it },
                                label = { Text("Oswa tape @username kont lan") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AlternateEmail,
                                        contentDescription = null,
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_target_username_input")
                            )
                        }
                    } else {
                        // Target User Identity Summary Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = ProfilePhotoManager.resolveDisplayAvatar(selectedTarget.avatarUrl),
                                    contentDescription = selectedTarget.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Kont w ap siyale: ${selectedTarget.name}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = "@${selectedTarget.username} • Rapò w la konfidansyèl",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Selectable Moderation Reasons
                    Text(
                        text = "Chwazi rezon rapò a:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        UserReportReason.entries.forEach { reason ->
                            val isSelected = selectedReason == reason
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) {
                                            if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                                        } else {
                                            if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.CoolBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedReason = reason }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("report_reason_${reason.wireValue}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else Color(0xFF94A3B8),
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reason.title,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp
                                            ),
                                            color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary
                                        )
                                        Text(
                                            text = reason.subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                lineHeight = 14.5.sp
                                            ),
                                            color = PlaspamGlassTokens.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Additional Details Input
                    OutlinedTextField(
                        value = detailsInput,
                        onValueChange = { if (it.length <= 1000) detailsInput = it },
                        label = { Text("Detay siplemantè pou moderatè yo (opsyonèl)") },
                        placeholder = { Text("Eksplike sa ki pase a oswa ki règ ki vyole...") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_details_input")
                    )

                    // Switch to also Block User upon submitting Report
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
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
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Bloke kont sa a tou",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = "Kache tout pòs ak mesaj li yo imedyatman",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }

                            Switch(
                                checked = alsoBlockUser,
                                onCheckedChange = { alsoBlockUser = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFFDC2626)
                                ),
                                modifier = Modifier.testTag("report_also_block_switch")
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF3F1219) else Color(0xFFFEF2F2))
                                .border(1.dp, if (isDark) Color(0xFFEF4444).copy(alpha = 0.55f) else Color(0xFFFCA5A5), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                                .testTag("report_error_banner")
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                            )
                        }
                    }

                    // Submit Report Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 6.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                shadowColor = Color(0x557C3AED)
                            )
                            .clickable(enabled = !isSubmitting) {
                                val resolvedUser = if (customHandleInput.trim().isNotBlank()) {
                                    val cleanHandle = customHandleInput.trim().removePrefix("@")
                                    User(
                                        id = "usr_reported_${cleanHandle.lowercase().filter { it.isLetterOrDigit() || it == '_' }.ifBlank { "target" }}",
                                        username = cleanHandle,
                                        name = cleanHandle,
                                        avatarUrl = ProfilePhotoManager.DEFAULT_AVATAR_URL,
                                        bio = ""
                                    )
                                } else {
                                    selectedTarget
                                }
                                onSubmitReport(
                                    resolvedUser,
                                    selectedReason,
                                    detailsInput.trim(),
                                    alsoBlockUser
                                )
                            }
                            .testTag("submit_user_report_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = Color.White
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Voye Rapò Moderasyon",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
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
 * 3D Styled Blocked Users & Moderation History Sheet (`Kont Bloke & Rapò Moderasyon`).
 */
@Composable
fun BlockedUsersManagementSheet(
    blockedUsers: List<BlockedUserRecord>,
    submittedReports: List<UserModerationReport>,
    onUnblockUser: (String) -> Unit,
    onOpenBlockNewUser: () -> Unit,
    onOpenReportNewUser: () -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) }

    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.72f else 0.6f))
            .clickable { onDismiss() }
            .testTag("blocked_users_management_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = PlaspamGlassTokens.PrimaryBackground,
            tonalElevation = if (isDark) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PlaspamGlassTokens.CoolBorder)
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Sekirite, Bloke & Moderasyon",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Jere kont ou bloke yo ak rapò ou voye yo",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                            .clickable { onDismiss() }
                            .testTag("close_blocked_users_sheet_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Segmented Tabs: Kont Bloke vs Rapò Moderasyon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        "Kont Bloke (${blockedUsers.size})" to "blocked_users_tab_btn",
                        "Rapò Voye (${submittedReports.size})" to "submitted_reports_tab_btn"
                    )
                    tabs.forEachIndexed { idx, (label, tag) ->
                        val isSelected = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(40.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 4.dp,
                                            gradient = Brush.horizontalGradient(
                                                colors = listOf(
                                                    PlaspamGlassTokens.PrimaryIndigo,
                                                    PlaspamGlassTokens.SecondaryViolet
                                                )
                                            )
                                        )
                                    } else {
                                        Modifier.plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                                    }
                                )
                                .clickable { activeTab = idx }
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }

                if (activeTab == 0) {
                    if (blockedUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspamWhiteGlassCard(cornerRadius = 18.dp, elevation = 2.dp)
                                .padding(20.dp)
                                .testTag("empty_blocked_users_state")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GppGood,
                                    contentDescription = null,
                                    tint = PlaspamEmerald,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "Ou pa gen okenn kont bloke kounye a",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Lè ou bloke yon itilizatè sou pwofil li, li pral parèt isit la epi ou ka debloke l nenpòt lè.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = PlaspamGlassTokens.TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            blockedUsers.forEach { record ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .plaspamWhiteGlassCard(cornerRadius = 16.dp, elevation = 3.dp)
                                        .padding(12.dp)
                                        .testTag("blocked_user_card_${record.blockedUid}")
                                ) {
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
                                            AsyncImage(
                                                model = ProfilePhotoManager.resolveDisplayAvatar(record.blockedAvatarUrl),
                                                contentDescription = record.blockedDisplayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = record.blockedDisplayName,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.5.sp
                                                    ),
                                                    color = PlaspamGlassTokens.TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "@${record.blockedUsername} • ${record.reason}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                    color = PlaspamGlassTokens.TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .height(36.dp)
                                                .plaspam3DGlossyPill(
                                                    cornerRadius = 50.dp,
                                                    elevation = 3.dp,
                                                    gradient = Brush.horizontalGradient(
                                                        colors = listOf(
                                                            PlaspamGlassTokens.PrimaryIndigo,
                                                            PlaspamGlassTokens.SecondaryViolet
                                                        )
                                                    )
                                                )
                                                .clickable { onUnblockUser(record.blockedUid) }
                                                .padding(horizontal = 14.dp)
                                                .testTag("unblock_user_item_btn_${record.blockedUid}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Debloke",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (submittedReports.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspamWhiteGlassCard(cornerRadius = 18.dp, elevation = 2.dp)
                                .padding(20.dp)
                                .testTag("empty_submitted_reports_state")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Ou poko voye okenn rapò moderasyon",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tout rapò ou voye sou kont ki vyole règ kominote Plaspam yo ap parèt isit la avèk estati verifikasyon yo.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = PlaspamGlassTokens.TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            submittedReports.forEach { report ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .plaspamWhiteGlassCard(cornerRadius = 16.dp, elevation = 3.dp)
                                        .padding(12.dp)
                                        .testTag("submitted_report_card_${report.reportId}")
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "@${report.reportedUsername}",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = PlaspamGlassTokens.TextPrimary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = PlaspamEmerald.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, PlaspamEmerald.copy(alpha = 0.35f))
                                            ) {
                                                Text(
                                                    text = "An Revizyon",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = PlaspamEmerald,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Kategori: ${report.reason.title}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = PlaspamGlassTokens.PrimaryIndigo
                                        )
                                        if (report.details.isNotBlank()) {
                                            Text(
                                                text = report.details,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                                color = PlaspamGlassTokens.TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = PlaspamGlassTokens.CoolBorder)

                // Quick Actions to Block or Report a User
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 3.dp)
                            .clickable { onOpenBlockNewUser() }
                            .testTag("safety_sheet_open_block_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Bloke yon Kont",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = Color(0xFFDC2626)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                            )
                            .clickable { onOpenReportNewUser() }
                            .testTag("safety_sheet_open_report_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Siyale yon Kont",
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
}
