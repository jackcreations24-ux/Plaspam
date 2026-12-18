package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun WhatsAppLocationBubbleCard(
    locationText: String,
    mediaUrl: String?,
    isOut: Boolean,
    isDark: Boolean,
    onOpenMap: (lat: Double, lng: Double, label: String) -> Unit
) {
    val parts = locationText.split("|")
    val placeName = if (parts.isNotEmpty() && parts[0].isNotBlank()) parts[0] else "Lokalizasyon pataje"
    val address = if (parts.size > 1 && parts[1].isNotBlank()) parts[1] else "Port-au-Prince, Haiti"
    val lat = if (parts.size > 2) parts[2].toDoubleOrNull() ?: 18.5392 else 18.5392
    val lng = if (parts.size > 3) parts[3].toDoubleOrNull() ?: -72.3364 else -72.3364

    Column(
        modifier = Modifier
            .widthIn(min = 200.dp, max = 290.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpenMap(lat, lng, placeName) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = Color(0xFF00A884).copy(alpha = 0.25f),
                    radius = 36.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFF00A884).copy(alpha = 0.5f),
                    radius = 20.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = Color(0xFFFF5252),
                modifier = Modifier.size(36.dp)
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = "Google Maps",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isOut) Color.White.copy(alpha = 0.12f) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                .padding(10.dp)
        ) {
            Text(
                text = placeName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                color = if (isOut) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = address,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = if (isOut) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = Color(0xFF00A884),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Gade sou kat",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00A884)
                    )
                )
            }
        }
    }
}

@Composable
fun WhatsAppContactBubbleCard(
    contactText: String,
    isOut: Boolean,
    isDark: Boolean,
    onDialPhone: (String) -> Unit,
    onMessageContact: ((name: String, phone: String, avatarUrl: String?) -> Unit)? = null
) {
    val parts = contactText.split("|")
    val contactName = if (parts.isNotEmpty() && parts[0].isNotBlank()) parts[0].replace("👤", "").trim() else "Kontak"
    val contactPhone = if (parts.size > 1 && parts[1].isNotBlank()) parts[1].replace("📞", "").trim() else ""
    val avatarUrl = parts.getOrNull(2)?.trim()?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .widthIn(min = 210.dp, max = 280.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isOut) Color.White.copy(alpha = 0.12f) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (onMessageContact != null) {
                        Modifier.clickable { onMessageContact(contactName, contactPhone, avatarUrl) }
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0288D1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = contactName,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Avatar $contactName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contactName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                    color = if (isOut) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (contactPhone.isNotBlank()) {
                    Text(
                        text = contactPhone,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = if (isOut) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (contactPhone.isNotBlank() || onMessageContact != null) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = if (isOut) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (contactPhone.isNotBlank()) {
                    TextButton(
                        onClick = { onDialPhone(contactPhone) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Rele",
                            tint = Color(0xFF0288D1),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Rele",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color(0xFF0288D1),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                if (onMessageContact != null) {
                    TextButton(
                        onClick = { onMessageContact(contactName, contactPhone, avatarUrl) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Mesaj",
                            tint = Color(0xFF0288D1),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mesaj",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color(0xFF0288D1),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
