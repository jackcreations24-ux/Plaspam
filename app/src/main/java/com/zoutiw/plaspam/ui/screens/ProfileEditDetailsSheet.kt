package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
internal fun ProfileEditDetailsSheet(
    editName: String,
    onNameChange: (String) -> Unit,
    editUsername: String,
    onUsernameChange: (String) -> Unit,
    editLocation: String,
    onLocationChange: (String) -> Unit,
    editProfession: String,
    onProfessionChange: (String) -> Unit,
    editBio: String,
    onBioChange: (String) -> Unit,
    editInterests: String,
    onInterestsChange: (String) -> Unit,
    editAvatarUrl: String,
    coverUrl: String,
    effectiveRole: UserRole,
    remainingUsernameChangesThisMonth: Int,
    isSavingProfile: Boolean,
    isCheckingUsername: Boolean,
    usernameAvailabilityStatus: UsernameAvailabilityStatus?,
    editProfileErrorMessage: String?,
    onOpenPhotoSetup: () -> Unit,
    onOpenCoverPicker: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitProfile: () -> Unit
) {
    val isUsernameInvalidOrBlocked = usernameAvailabilityStatus is UsernameAvailabilityStatus.InvalidOrReserved ||
        usernameAvailabilityStatus is UsernameAvailabilityStatus.Taken ||
        usernameAvailabilityStatus is UsernameAvailabilityStatus.MonthlyLimitReached
    val canSubmitProfile = !isSavingProfile &&
        !isCheckingUsername &&
        editName.trim().isNotBlank() &&
        !isUsernameInvalidOrBlocked

    val isDarkSheet = LocalIsDarkTheme.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedBorderColor = PlaspamGlassTokens.CoolBorder,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLabelColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedLabelColor = PlaspamGlassTokens.TextSecondary,
        focusedTextColor = PlaspamGlassTokens.TextPrimary,
        unfocusedTextColor = PlaspamGlassTokens.TextPrimary,
        unfocusedContainerColor = if (isDarkSheet) Color(0xFF0F172A) else Color(0xFFFBFDFF),
        focusedContainerColor = if (isDarkSheet) Color(0xFF131D31) else Color.White
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { if (!isSavingProfile) onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .testTag("profile_edit_details_sheet"),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = PlaspamGlassTokens.PrimaryBackground,
            tonalElevation = if (isDarkSheet) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PlaspamGlassTokens.CoolBorder)
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                    shadowColor = Color(0x447C3AED)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Edit Pwofil",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Mete enfòmasyon pwofil ou ajou",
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
                            .clickable(enabled = !isSavingProfile) { onDismiss() }
                            .testTag("close_edit_profile_sheet_btn"),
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

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .plaspam3DFrostedWhitePill(cornerRadius = 14.dp, elevation = 2.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("username_monthly_limit_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (effectiveRole == UserRole.SUPER_ADMIN) {
                                "Super Admin • Chanjman @username san limit & non ofisyèl otorize"
                            } else {
                                "Ou ka chanje @username ou 2 fwa pa mwa • Disponib: $remainingUsernameChangesThisMonth/2"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ProfileEditPhotoAndCoverRows(
                    editAvatarUrl = editAvatarUrl,
                    coverUrl = coverUrl,
                    onOpenPhotoSetup = onOpenPhotoSetup,
                    onOpenCoverPicker = onOpenCoverPicker
                )

                Spacer(modifier = Modifier.height(10.dp))

                ProfileEditFormFieldsCard(
                    editName = editName,
                    onNameChange = onNameChange,
                    editUsername = editUsername,
                    onUsernameChange = onUsernameChange,
                    editLocation = editLocation,
                    onLocationChange = onLocationChange,
                    editProfession = editProfession,
                    onProfessionChange = onProfessionChange,
                    editBio = editBio,
                    onBioChange = onBioChange,
                    editInterests = editInterests,
                    onInterestsChange = onInterestsChange,
                    isCheckingUsername = isCheckingUsername,
                    isUsernameInvalidOrBlocked = isUsernameInvalidOrBlocked,
                    usernameAvailabilityStatus = usernameAvailabilityStatus,
                    isDarkSheet = isDarkSheet,
                    fieldColors = fieldColors
                )

                editProfileErrorMessage?.let { errMsg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2))
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("edit_profile_error_banner")
                    ) {
                        Text(
                            text = errMsg,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .then(
                            if (canSubmitProfile) {
                                Modifier.plaspam3DGlossyPill(
                                    cornerRadius = 16.dp,
                                    elevation = 6.dp,
                                    gradient = Brush.horizontalGradient(
                                        colors = listOf(
                                            PlaspamGlassTokens.PrimaryIndigo,
                                            PlaspamGlassTokens.SecondaryViolet
                                        )
                                    ),
                                    shadowColor = Color(0x555145E5)
                                )
                            } else {
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFCBD5E1))
                            }
                        )
                        .clickable(enabled = canSubmitProfile, onClick = onSubmitProfile)
                        .testTag("save_profile_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSavingProfile) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Text(
                                text = "N ap sove...",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Text(
                            text = "Sove Chanjman yo",
                            color = if (canSubmitProfile) Color.White else Color(0xFF64748B),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
