package com.zoutiw.plaspam.ui.components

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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.ProfilePhotoManager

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
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PlaspamGlassTokens.CoolBorder)
                )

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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_block_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PlaspamGlassTokens.CoolBorder)
                    ) {
                        Text(
                            text = "Anile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }

                    Button(
                        onClick = { onConfirmBlock(selectedTarget, selectedReason) },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_block_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626)
                        )
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Bloke Kounye a",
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
}

@Composable
private fun BlockConsequenceRow(text: String) {
    val isDark = isSystemInDarkTheme()
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = PlaspamGlassTokens.TextSecondary
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

