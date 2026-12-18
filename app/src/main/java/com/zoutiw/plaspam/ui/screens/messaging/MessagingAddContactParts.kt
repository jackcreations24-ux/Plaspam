package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.zoutiw.plaspam.util.PlaspamImageModelResolver

@Composable
internal fun AddContactDetectedContactsSection(
    visibleDetectedContacts: List<DetectedDeviceContact>,
    isDark: Boolean,
    onSelectDetected: (DetectedDeviceContact, String) -> Unit
) {
    AnimatedVisibility(visible = visibleDetectedContacts.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Kontak detekte (${visibleDetectedContacts.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_contact_detected_list")
            ) {
                itemsIndexed(
                    items = visibleDetectedContacts,
                    key = { index, detected -> "detected_${detected.id}_$index" }
                ) { _, detected ->
                    val isMatchedOnPlaspam = !detected.matchedPlaspamUid.isNullOrBlank()
                    val displayHandle = detected.matchedPlaspamUsername?.takeIf { it.isNotBlank() }
                        ?: detected.suggestedUsername
                    Surface(
                        onClick = { onSelectDetected(detected, displayHandle) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF111B2E) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (isMatchedOnPlaspam) {
                                PlaspamEmerald.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("add_contact_detected_item_${detected.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                val avatar = detected.matchedPlaspamAvatarUrl.orEmpty()
                                val resolvedDetectedAvatar = remember(avatar) {
                                    PlaspamImageModelResolver.resolve(avatar)
                                }
                                if (resolvedDetectedAvatar != null) {
                                    AsyncImage(
                                        model = resolvedDetectedAvatar,
                                        contentDescription = detected.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = detected.displayName.trim().take(1).uppercase().ifBlank { "P" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = detected.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (detected.isVerified) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Verifye",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                if (displayHandle.isNotBlank()) {
                                    Text(
                                        text = if (isMatchedOnPlaspam) "@$displayHandle • Plaspam" else "@$displayHandle",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                        color = if (isMatchedOnPlaspam) PlaspamEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReadContactsDeniedDialog(
    isPermanentlyDenied: Boolean,
    onPrimaryAction: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.ContactPhone,
                contentDescription = "Pèmisyon kontak",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Aksè ak Kontak yo nesesè",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = if (isPermanentlyDenied) {
                    "Ou te refize pèmisyon kontak yo pou Plaspam. Pou sistèm nan detekte kontak nan telefòn ou otomatikman, louvri Paramèt epi aktive pèmisyon Kontak la. Sinon, ou ka kontinye antre Prenon, Non, ak Username manyèlman."
                } else {
                    "Plaspam bezwen pèmisyon pou li kontak ou yo pou l ka detekte zanmi ou yo otomatikman nan telefòn nan epi ranpli fòm lan pi vit. Ou ka toujou kontinye antre Prenon, Non, ak Username manyèlman."
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onPrimaryAction,
                modifier = Modifier.testTag("read_contacts_denied_primary_btn")
            ) {
                Text(
                    text = if (isPermanentlyDenied) "Ouvri Paramèt" else "Otorize aksè a",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("read_contacts_denied_dismiss_btn")
            ) {
                Text("Kontinye manyèlman")
            }
        },
        modifier = Modifier.testTag("read_contacts_denied_dialog")
    )
}
