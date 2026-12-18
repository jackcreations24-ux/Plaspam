package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamBrandWordmark
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun ProfileTopAppBar(
    onBack: (() -> Unit)?,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onOpenPrivacySettings: (() -> Unit)? = null,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    isOwnProfile: Boolean = true,
    targetUsername: String = "",
    isTargetUserBlocked: Boolean = false,
    blockedUsersCount: Int = 0,
    onBlockUserClick: () -> Unit = {},
    onReportUserClick: () -> Unit = {},
    onOpenBlockedUsersList: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isOwnProfile) {
        if (!isOwnProfile) {
            showLogoutConfirmDialog = false
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .clickable { onBack?.invoke() }
                .testTag("profile_back_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retounen",
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(20.dp)
            )
        }

        Box(
            modifier = Modifier
                .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 3.dp)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            PlaspamBrandWordmark(
                fontSize = 21.sp,
                modifier = Modifier.testTag("profile_brand_wordmark")
            )
        }

        Box {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .plaspam3DGlassOrb(elevation = 4.dp)
                    .clickable { onToggleOverflowMenu(true) }
                    .testTag("profile_overflow_menu_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Plis opsyon",
                    tint = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { onToggleOverflowMenu(false) }
            ) {
                if (isOwnProfile) {
                    DropdownMenuItem(
                        text = { Text("Kont Bloke & Moderasyon ($blockedUsersCount)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onOpenBlockedUsersList()
                        },
                        modifier = Modifier.testTag("profile_overflow_blocked_users_list")
                    )
                    DropdownMenuItem(
                        text = { Text("Siyale yon Kont") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onReportUserClick()
                        },
                        modifier = Modifier.testTag("profile_overflow_report_user")
                    )
                    if (onOpenPrivacySettings != null) {
                        DropdownMenuItem(
                            text = { Text("Konfidansyalite & Vizibilite") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                onToggleOverflowMenu(false)
                                onOpenPrivacySettings()
                            },
                            modifier = Modifier.testTag("profile_privacy_settings_menu_item")
                        )
                    }
                    if (onOpenSettings != null) {
                        DropdownMenuItem(
                            text = { Text("Paramèt") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                onToggleOverflowMenu(false)
                                onOpenSettings()
                            },
                            modifier = Modifier.testTag("settings_btn")
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Bloke Sesyon") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onLockSession()
                        },
                        modifier = Modifier.testTag("profile_lock_session_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Dekonekte", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            showLogoutConfirmDialog = true
                        },
                        modifier = Modifier.testTag("profile_logout_menu_item")
                    )
                } else {
                    DropdownMenuItem(
                        text = { Text("Siyale @$targetUsername") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onReportUserClick()
                        },
                        modifier = Modifier.testTag("profile_overflow_report_user")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isTargetUserBlocked) "Debloke @$targetUsername" else "Bloke @$targetUsername",
                                color = if (isTargetUserBlocked) PlaspamGlassTokens.PrimaryIndigo else MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isTargetUserBlocked) Icons.Default.LockOpen else Icons.Default.Block,
                                contentDescription = null,
                                tint = if (isTargetUserBlocked) PlaspamGlassTokens.PrimaryIndigo else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onBlockUserClick()
                        },
                        modifier = Modifier.testTag("profile_overflow_block_user")
                    )
                }
            }
        }
    }

    if (isOwnProfile && showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Dekonekte nan Plaspam?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Èske ou sèten ou vle dekonekte nan kont ou a? Ou ka toujou rekonekte nenpòt lè avèk kont Google ou oswa imèl ak modpas ou.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("profile_confirm_logout_btn")
                ) {
                    Text("Dekonekte", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false },
                    modifier = Modifier.testTag("profile_cancel_logout_btn")
                ) {
                    Text("Anile")
                }
            }
        )
    }
}
