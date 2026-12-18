package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

/**
 * Polished, dedicated Contacts Screen displaying users on Plaspam and invite-ready address book contacts.
 * Engineered with calculated metrics, zero wasted padding, and seamless Edge-to-Edge aesthetics.
 */
@Composable
fun ContactsListScreen(
    contacts: List<User>,
    onBack: () -> Unit,
    onSelectContact: (User) -> Unit,
    onOpenAddContact: () -> Unit = {},
    onOpenGroupSelect: () -> Unit = {},
    onAvatarClick: ((User) -> Unit)? = null,
    isShareMode: Boolean = false,
    onSelectPhoneContact: ((PlaspamChatStateStore.PhoneContact) -> Unit)? = null,
    blockedUsersCount: Int = 0,
    onOpenBlockedUsers: () -> Unit = {},
    onRefreshContacts: () -> Unit = {},
    isRefreshingContacts: Boolean = false,
    hasPendingCloudSync: Boolean = false,
    isShowingOfflineCache: Boolean = false,
    pendingSyncContactIds: Set<String> = emptySet(),
    cloudSyncedContactIds: Set<String> = emptySet(),
    contactPhoneById: Map<String, String> = emptyMap(),
    onExportContactToNative: ((User, String) -> Unit)? = null,
    onShareContact: ((User) -> Unit)? = null,
    onDeleteContact: ((User) -> Unit)? = null,
    detectedPhoneContacts: List<PlaspamChatStateStore.PhoneContact> = emptyList(),
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showOverflowMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current

    BackHandler(onBack = onBack)

    val allPlaspamContacts = contacts
    val allPhoneContacts = detectedPhoneContacts

    val filteredPlaspamContacts = remember(allPlaspamContacts, searchQuery) {
        if (searchQuery.isBlank()) allPlaspamContacts else {
            allPlaspamContacts.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.username.contains(searchQuery, ignoreCase = true) ||
                    it.bio.contains(searchQuery, ignoreCase = true) ||
                    (contactPhoneById[it.id]?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
    }

    val filteredPhoneContacts = remember(allPhoneContacts, searchQuery) {
        if (searchQuery.isBlank()) allPhoneContacts else {
            allPhoneContacts.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.phoneNumber.contains(searchQuery)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContactsListTopBar(
            context = context,
            isDark = isDark,
            isShareMode = isShareMode,
            contactsCount = allPlaspamContacts.size,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            showOverflowMenu = showOverflowMenu,
            onShowOverflowMenuChange = { showOverflowMenu = it },
            isRefreshingContacts = isRefreshingContacts,
            blockedUsersCount = blockedUsersCount,
            onBack = onBack,
            onOpenBlockedUsers = onOpenBlockedUsers,
            onRefreshContacts = onRefreshContacts
        )

        ContactsOfflineSyncBanner(
            isDark = isDark,
            hasPendingCloudSync = hasPendingCloudSync,
            isShowingOfflineCache = isShowingOfflineCache
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("contacts_list"),
            contentPadding = PaddingValues(top = 4.dp, bottom = 110.dp)
        ) {
            if (!isShareMode && searchQuery.isBlank()) {
                item(key = "action_new_group") {
                    ContactActionItem(
                        icon = Icons.Default.Groups,
                        title = "Nouvo gwoup",
                        subtitle = "Kreye yon diskisyon ak plizyè manm",
                        onClick = onOpenGroupSelect
                    )
                }
                item(key = "action_new_contact") {
                    ContactActionItem(
                        icon = Icons.Default.PersonAdd,
                        title = "Nouvo kontak",
                        subtitle = "Ajoute yon nouvo moun nan lis ou",
                        onClick = onOpenAddContact
                    )
                }

                item(key = "divider_quick_actions") {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                        thickness = 0.5.dp
                    )
                }
            }

            if (filteredPlaspamContacts.isNotEmpty()) {
                item(key = "header_plaspam_contacts") {
                    Text(
                        text = "KONTAK SOU PLASPAM (${filteredPlaspamContacts.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                itemsIndexed(
                    items = filteredPlaspamContacts,
                    key = { index, user -> "plaspam_${user.id}_$index" }
                ) { _, user ->
                    val phoneForUser = contactPhoneById[user.id].orEmpty()
                    PlaspamContactRowItem(
                        user = user,
                        isShareMode = isShareMode,
                        isPendingSync = pendingSyncContactIds.contains(user.id),
                        isCloudSynced = cloudSyncedContactIds.contains(user.id),
                        onClick = { onSelectContact(user) },
                        onAvatarClick = { onAvatarClick?.invoke(user) },
                        onExportToNative = if (!isShareMode && onExportContactToNative != null && phoneForUser.isNotBlank()) {
                            { onExportContactToNative(user, phoneForUser) }
                        } else {
                            null
                        },
                        onShareContact = { onShareContact?.invoke(user) },
                        onDeleteContact = { onDeleteContact?.invoke(user) }
                    )
                }
            }

            if (filteredPhoneContacts.isNotEmpty()) {
                item(key = "header_invite_contacts") {
                    Text(
                        text = if (isShareMode) "KONTAK TELEFÒN (${filteredPhoneContacts.size})" else "ENVITE SOU PLASPAM (${filteredPhoneContacts.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
                    )
                }

                itemsIndexed(
                    items = filteredPhoneContacts,
                    key = { index, phoneContact -> "phone_${phoneContact.id}_$index" }
                ) { _, phoneContact ->
                    PhoneContactRowItem(
                        contact = phoneContact,
                        isShareMode = isShareMode,
                        onAction = {
                            if (isShareMode) {
                                onSelectPhoneContact?.invoke(phoneContact)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Lyen envitasyon SMS prepare pou ${phoneContact.name} (${phoneContact.phoneNumber})",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            }

            if (filteredPlaspamContacts.isEmpty() && filteredPhoneContacts.isEmpty()) {
                item(key = "empty_contacts") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Pa gen kontak ki koresponn ak \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
