package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.ProfilePhotoManager

@Composable
internal fun ReportSubmittedConfirmationCard(
    submittedReport: UserModerationReport,
    isDark: Boolean,
    onDismiss: () -> Unit
) {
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReportUserTargetSelector(
    isOwnProfileContext: Boolean,
    communityCandidates: List<User>,
    selectedTarget: User,
    customHandleInput: String,
    fieldColors: TextFieldColors,
    onSelectCandidate: (User) -> Unit,
    onCustomHandleChange: (String) -> Unit
) {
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
                                .clickable { onSelectCandidate(candidate) }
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
                onValueChange = onCustomHandleChange,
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
}
