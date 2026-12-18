package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.ProfilePhotoManager

@Composable
internal fun BlockedUsersListSection(
    blockedUsers: List<BlockedUserRecord>,
    onUnblockUser: (String) -> Unit
) {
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
}

@Composable
internal fun SubmittedReportsListSection(
    submittedReports: List<UserModerationReport>
) {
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
