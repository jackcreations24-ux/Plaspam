package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.ui.screens.ProfileDefaultChatStyleCoverBackground
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun ChatContactInfoCoverBanner(
    coverUrl: String,
    effectiveName: String,
    isGroup: Boolean,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .testTag("chat_contact_info_cover")
    ) {
        ProfileDefaultChatStyleCoverBackground(
            modifier = Modifier
                .fillMaxSize()
                .testTag("chat_contact_info_default_cover")
        )
        if (coverUrl.isNotBlank()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = "Foto kouvèti $effectiveName",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("chat_contact_info_cover_image")
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.22f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.52f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .width(42.dp)
                .height(4.5.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.85f))
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 14.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isGroup) "Detay Gwoup" else "Enfòmasyon kontak",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                ),
                color = Color.White
            )
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(34.dp)
                .plaspam3DGlassOrb(elevation = 5.dp)
                .testTag("chat_contact_info_close_btn")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Fèmen",
                tint = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
internal fun ChatContactInfoAvatarAndBio(
    effectiveName: String,
    defaultName: String,
    username: String,
    avatarUrl: String,
    contactPhone: String,
    bioText: String,
    isVerified: Boolean,
    contactCustomInfo: ContactCustomInfo,
    bgPreset: ChatBackgroundPreset,
    isDark: Boolean,
    onAvatarTap: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .size(92.dp)
            .offset(y = (-46.dp))
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(CircleShape)
            .border(
                width = 3.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        if (isDark) Color(0xFF1E293B) else Color.White,
                        bgPreset.accentColor.copy(alpha = 0.55f),
                        PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.55f)
                    )
                ),
                shape = CircleShape
            )
            .background(PlaspamGlassTokens.SecondaryPearl)
            .clickable(onClick = onAvatarTap)
            .testTag("chat_contact_info_avatar"),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl.isNotBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = effectiveName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlaspamGlassTokens.BrandVioletGradient),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = effectiveName.trim().take(1).uppercase().ifBlank { "P" },
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
            }
        }
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(
                    if (contactCustomInfo.isBlocked) Color(0xFFEF4444) else PlaspamEmerald,
                    CircleShape
                )
                .border(2.5.dp, if (isDark) Color(0xFF000000) else Color.White, CircleShape)
                .align(Alignment.BottomEnd)
        )
    }

    Spacer(modifier = Modifier.height((-34.dp)))

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = effectiveName,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            ),
            color = PlaspamGlassTokens.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("chat_contact_info_name")
        )
        if (isVerified) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verifye",
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (contactCustomInfo.customNickname.isNotBlank() &&
        !contactCustomInfo.customNickname.equals(defaultName, ignoreCase = true)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Non orijinal: $defaultName",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = bgPreset.accentColor
        )
    }

    Spacer(modifier = Modifier.height(4.dp))

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "@$username",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = PlaspamGlassTokens.PrimaryIndigo
        )
        if (contactPhone.isNotBlank()) {
            Text(text = "•", color = PlaspamGlassTokens.TextSecondary)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(PlaspamGlassTokens.SubtleIceSurface)
                    .clickable {
                        try {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Nimewo kontak", contactPhone))
                            Toast.makeText(context, "Nimewo kopye: $contactPhone", Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) {}
                    }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = contactPhone,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = PlaspamGlassTokens.PrimaryIndigo
                )
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Kopye nimewo",
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }

    if (bioText.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = bioText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.8.sp,
                lineHeight = 17.sp
            ),
            color = PlaspamGlassTokens.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }

    if (contactCustomInfo.personalNote.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(bgPreset.accentColor.copy(alpha = 0.10f))
                .border(0.8.dp, bgPreset.accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = "📝 Nòt: ${contactCustomInfo.personalNote}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                color = PlaspamGlassTokens.TextPrimary
            )
        }
    }

    if (contactCustomInfo.isBlocked) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF3F1219) else Color(0xFFFEE2E2))
                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "🚫 Kontak sa a bloke",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                ),
                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
            )
        }
    }
}

@Composable
internal fun ChatContactAvatarFullscreenDialog(
    avatarUrl: String,
    effectiveName: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = effectiveName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fèmen",
                    tint = Color.White
                )
            }
        }
    }
}
