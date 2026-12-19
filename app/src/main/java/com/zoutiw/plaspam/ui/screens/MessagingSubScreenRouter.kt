package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.SavedContactsSnapshotState
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.zoutiw.plaspam.util.NativeAndroidContactsHelper
import kotlinx.coroutines.launch

@Composable
internal fun MessagingContactsAndGroupsRouter(
    currentSub: MessagingSubScreen,
    messagingViewModel: MessagingViewModel,
    mergedPlaspamContacts: List<User>,
    plaspamContacts: SnapshotStateList<User>,
    createdConversations: SnapshotStateList<Conversation>,
    groupSelectedIds: Set<String>,
    onSetGroupSelectedIds: (Set<String>) -> Unit,
    onSetSubScreen: (MessagingSubScreen) -> Unit,
    onOpenOrCreateChatForUser: (User) -> Unit,
    onSelectConversation: (String) -> Unit,
    onPreviewAvatar: (User) -> Unit,
    onShareContact: (User) -> Unit,
    blockedUsersCount: Int,
    onOpenBlockedUsers: () -> Unit,
    savedContactsState: SavedContactsSnapshotState,
    isRefreshingContacts: Boolean,
    pendingSyncContactIds: Set<String>,
    cloudSyncedContactIds: Set<String>,
    contactPhoneById: Map<String, String>,
    contactDocIdByUserId: Map<String, String>,
    onDeleteLocalContactId: (String) -> Unit,
    detectedDeviceContacts: List<DetectedDeviceContact>,
    detectedPhoneContacts: List<PlaspamChatStateStore.PhoneContact>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    when (currentSub) {
        MessagingSubScreen.Contacts -> {
            ContactsListScreen(
                contacts = mergedPlaspamContacts,
                onBack = { onSetSubScreen(MessagingSubScreen.Conversations) },
                onSelectContact = onOpenOrCreateChatForUser,
                onOpenAddContact = { onSetSubScreen(MessagingSubScreen.AddContact) },
                onOpenGroupSelect = {
                    onSetGroupSelectedIds(emptySet())
                    onSetSubScreen(MessagingSubScreen.GroupSelectMembers)
                },
                onAvatarClick = onPreviewAvatar,
                blockedUsersCount = blockedUsersCount,
                onOpenBlockedUsers = onOpenBlockedUsers,
                onRefreshContacts = {
                    messagingViewModel.refreshSavedContactsFromCloud { result ->
                        val msg = when {
                            result == null -> "Lis kontak lokal la ajou."
                            result.isSuccess && result.getOrNull()?.fromCache == true ->
                                "Rezo a fèb oswa oflayn — kontak sou kach kont ou yo pare epi y ap senkronize otomatikman."
                            result.isSuccess ->
                                "Lis kontak sou kont Plaspam ou a rafrechi (${result.getOrNull()?.contacts?.size ?: mergedPlaspamContacts.size})!"
                            else ->
                                "Lis kontak lokal la aktif — senkronizasyon an ap reprann otomatikman."
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                isRefreshingContacts = isRefreshingContacts,
                hasPendingCloudSync = savedContactsState.hasPendingWrites,
                isShowingOfflineCache = savedContactsState.isFromCache && savedContactsState.contacts.isNotEmpty(),
                pendingSyncContactIds = pendingSyncContactIds,
                cloudSyncedContactIds = cloudSyncedContactIds,
                contactPhoneById = contactPhoneById,
                onExportContactToNative = { user, phoneNum ->
                    val launched = NativeAndroidContactsHelper.launchInsertNativeContact(
                        context = context,
                        displayName = user.name,
                        phoneNumber = phoneNum,
                        username = user.username
                    )
                    if (!launched) {
                        Toast.makeText(
                            context,
                            "Pa ka louvri aplikasyon Kontak Android sou aparèy sa a.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    messagingViewModel.markContactSyncedToDevice(user.id)
                },
                onShareContact = onShareContact,
                onDeleteContact = { user ->
                    onDeleteLocalContactId(user.id)
                    plaspamContacts.removeAll { it.id == user.id }
                    val docId = contactDocIdByUserId[user.id] ?: user.id
                    messagingViewModel.deleteSavedContact(docId) { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                detectedPhoneContacts = detectedPhoneContacts,
                modifier = modifier
            )
        }
        MessagingSubScreen.AddContact -> {
            AddContactScreen(
                onBack = { onSetSubScreen(MessagingSubScreen.Contacts) },
                onContactSaved = { newUser ->
                    if (plaspamContacts.none { it.id == newUser.id }) {
                        plaspamContacts.add(0, newUser)
                    }
                },
                onSaveCloudContact = { payload, done ->
                    coroutineScope.launch {
                        val dialCode = Regex("^\\+\\d{1,4}").find(payload.phoneNumber)?.value.orEmpty()
                        val result = messagingViewModel.saveContactOfflineFirst(
                            firstName = payload.firstName,
                            lastName = payload.lastName,
                            phoneNumber = payload.phoneNumber,
                            countryDialCode = dialCode,
                            username = payload.username,
                            bio = payload.bio,
                            avatarUrl = payload.avatarUrl,
                            syncedToDevice = payload.saveToNativeAndroidContacts
                        )
                        if (result != null) {
                            result.fold(
                                onSuccess = { outcome ->
                                    val savedUser = User(
                                        id = outcome.contact.contactId,
                                        username = outcome.contact.username,
                                        name = outcome.contact.displayName,
                                        avatarUrl = outcome.contact.avatarUrl,
                                        bio = outcome.contact.bio
                                    )
                                    if (plaspamContacts.none { it.id == savedUser.id }) {
                                        plaspamContacts.add(0, savedUser)
                                    }
                                    val msg = if (outcome.queuedOffline) {
                                        "Kontak anrejistre oflayn."
                                    } else {
                                        "Kontak anrejistre!"
                                    }
                                    done(true, msg)
                                },
                                onFailure = { err ->
                                    val fallbackUser = User(
                                        id = "user_${System.currentTimeMillis()}",
                                        name = "${payload.firstName} ${payload.lastName}".trim(),
                                        username = payload.username,
                                        avatarUrl = payload.avatarUrl,
                                        bio = payload.bio
                                    )
                                    plaspamContacts.add(0, fallbackUser)
                                    done(
                                        true,
                                        err.localizedMessage?.takeIf { it.isNotBlank() }
                                            ?: "Kontak la sove lokalman."
                                    )
                                }
                            )
                        } else {
                            val fallbackUser = User(
                                id = "user_${System.currentTimeMillis()}",
                                name = "${payload.firstName} ${payload.lastName}".trim(),
                                username = payload.username,
                                avatarUrl = payload.avatarUrl,
                                bio = payload.bio
                            )
                            plaspamContacts.add(0, fallbackUser)
                            done(true, "Kontak la anrejistre!")
                        }
                    }
                },
                onMatchDeviceContacts = { scanned ->
                    messagingViewModel.matchDeviceContactsWithPlaspam(scanned)
                },
                initialDetectedContacts = detectedDeviceContacts,
                modifier = modifier
            )
        }
        MessagingSubScreen.GroupSelectMembers -> {
            GroupMemberSelectionScreen(
                contacts = mergedPlaspamContacts,
                selectedUserIds = groupSelectedIds,
                onToggleSelectUser = { userId ->
                    onSetGroupSelectedIds(
                        if (groupSelectedIds.contains(userId)) {
                            groupSelectedIds - userId
                        } else {
                            groupSelectedIds + userId
                        }
                    )
                },
                onBack = { onSetSubScreen(MessagingSubScreen.Contacts) },
                onNext = {
                    onSetSubScreen(MessagingSubScreen.GroupFinalize(groupSelectedIds))
                },
                modifier = modifier
            )
        }
        is MessagingSubScreen.GroupFinalize -> {
            GroupFinalizeScreen(
                selectedUserIds = currentSub.selectedIds,
                allUsers = mergedPlaspamContacts,
                onBack = { onSetSubScreen(MessagingSubScreen.GroupSelectMembers) },
                onGroupCreated = { name, desc, memberIds ->
                    val groupId = "group_${System.currentTimeMillis()}"
                    val groupUser = User(
                        id = groupId,
                        username = name.lowercase().replace(" ", "_"),
                        name = name,
                        avatarUrl = "",
                        bio = desc.ifBlank { "Gwoup Plaspam • ${memberIds.size + 1} manm" }
                    )
                    createdConversations.add(
                        0,
                        Conversation(
                            id = groupId,
                            participant = groupUser,
                            lastMessage = desc.ifBlank { "Gwoup \"$name\" kreye" },
                            lastTimestamp = System.currentTimeMillis(),
                            unreadCount = 0,
                            isGroup = true,
                            groupMembersCount = memberIds.size + 1,
                            isOnline = true,
                            formattedTime = "kounye a"
                        )
                    )
                    onSetSubScreen(MessagingSubScreen.Conversations)
                    onSelectConversation(groupId)
                },
                modifier = modifier
            )
        }
        MessagingSubScreen.Conversations -> Unit
    }
}
