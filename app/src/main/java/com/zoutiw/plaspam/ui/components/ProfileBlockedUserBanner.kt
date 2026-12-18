package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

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
