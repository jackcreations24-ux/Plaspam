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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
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
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.ProfilePhotoManager

@Composable
internal fun ProfileEditPhotoAndCoverRows(
    editAvatarUrl: String,
    coverUrl: String,
    onOpenPhotoSetup: () -> Unit,
    onOpenCoverPicker: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
            .clickable(onClick = onOpenPhotoSetup)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("edit_profile_change_photo_row")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp, isActive = true)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    PlaspamGlassTokens.PrimaryIndigo,
                                    PlaspamGlassTokens.SecondaryViolet
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(2.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ProfilePhotoManager.resolveDisplayAvatar(editAvatarUrl),
                        contentDescription = "Foto Pwofil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "Foto Pwofil",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .plaspam3DGlossyPill(
                        cornerRadius = 50.dp,
                        elevation = 3.dp,
                        gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                        shadowColor = Color(0x337C3AED)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("edit_profile_open_photo_sheet_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Chanje",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
            .clickable(onClick = onOpenCoverPicker)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("edit_profile_change_cover_row")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp, 36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = 1.5.dp,
                            color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    ProfileDefaultChatStyleCoverBackground(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("edit_profile_default_cover_preview")
                    )
                    if (coverUrl.isNotBlank()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = "Banyè Kouvèti",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column {
                    Text(
                        text = "Banyè Kouvèti",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Chanje foto kouvèti pwofil ou a",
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
                    .plaspam3DGlossyPill(
                        cornerRadius = 50.dp,
                        elevation = 3.dp,
                        gradient = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF3B82F6),
                                Color(0xFF1D4ED8)
                            )
                        ),
                        shadowColor = Color(0x331D4ED8)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("edit_profile_open_cover_picker_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Chanje",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun ProfileEditFormFieldsCard(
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
    isCheckingUsername: Boolean,
    isUsernameInvalidOrBlocked: Boolean,
    usernameAvailabilityStatus: UsernameAvailabilityStatus?,
    isDarkSheet: Boolean,
    fieldColors: TextFieldColors
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(
                cornerRadius = 18.dp,
                elevation = 3.dp,
                surfaceColor = PlaspamGlassTokens.PrimaryWhite,
                secondaryColor = PlaspamGlassTokens.SecondaryPearl
            )
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = editName,
                onValueChange = onNameChange,
                label = { Text("Non konplè") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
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
                    .testTag("edit_profile_name_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = editUsername,
                onValueChange = onUsernameChange,
                label = { Text("Non itilizatè (@username)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.AlternateEmail,
                        contentDescription = null,
                        tint = if (isUsernameInvalidOrBlocked) {
                            MaterialTheme.colorScheme.error
                        } else {
                            PlaspamGlassTokens.PrimaryIndigo
                        },
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    when {
                        isCheckingUsername -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = PlaspamGlassTokens.PrimaryIndigo
                            )
                        }
                        isUsernameInvalidOrBlocked -> {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Non itilizatè pa valab",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        usernameAvailabilityStatus is UsernameAvailabilityStatus.Available -> {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Disponib",
                                tint = PlaspamEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                isError = isUsernameInvalidOrBlocked,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_username_input")
            )

            val statusSnapshot = usernameAvailabilityStatus
            if (statusSnapshot != null && statusSnapshot !is UsernameAvailabilityStatus.Unchanged) {
                Spacer(modifier = Modifier.height(6.dp))
                val (statusText, statusColor, statusBg) = when (statusSnapshot) {
                    is UsernameAvailabilityStatus.Available -> Triple(
                        "✓ @${statusSnapshot.normalizedUsername} disponib",
                        if (isDarkSheet) Color(0xFF34D399) else Color(0xFF047857),
                        if (isDarkSheet) Color(0xFF064E3B) else Color(0xFFECFDF5)
                    )
                    is UsernameAvailabilityStatus.InvalidOrReserved -> Triple(
                        statusSnapshot.message,
                        if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                        if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                    )
                    is UsernameAvailabilityStatus.Taken -> Triple(
                        statusSnapshot.message,
                        if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                        if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                    )
                    is UsernameAvailabilityStatus.MonthlyLimitReached -> Triple(
                        statusSnapshot.message,
                        if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                        if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                    )
                    is UsernameAvailabilityStatus.Error -> Triple(
                        statusSnapshot.message,
                        if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                        if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                    )
                    is UsernameAvailabilityStatus.Unchanged -> Triple("", Color.Unspecified, Color.Transparent)
                }
                if (statusText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusBg)
                            .border(
                                width = 1.dp,
                                color = statusColor.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("edit_profile_username_status")
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 15.sp
                            ),
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = editLocation,
                    onValueChange = onLocationChange,
                    label = { Text("Kote w ye") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = editProfession,
                    onValueChange = onProfessionChange,
                    label = { Text("Pwofesyon") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = editBio,
                onValueChange = onBioChange,
                label = { Text("Biyografi") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_bio_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = editInterests,
                onValueChange = onInterestsChange,
                label = { Text("Enterè (separe pa vigil)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
