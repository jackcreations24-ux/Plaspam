package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.util.ProfilePhotoManager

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
                    ReportSubmittedConfirmationCard(
                        submittedReport = submittedReport,
                        isDark = isDark,
                        onDismiss = onDismiss
                    )
                } else {
                    ReportUserTargetSelector(
                        isOwnProfileContext = isOwnProfileContext,
                        communityCandidates = communityCandidates,
                        selectedTarget = selectedTarget,
                        customHandleInput = customHandleInput,
                        fieldColors = fieldColors,
                        onSelectCandidate = { candidate ->
                            selectedTarget = candidate
                            customHandleInput = ""
                        },
                        onCustomHandleChange = { customHandleInput = it }
                    )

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
