package com.zoutiw.plaspam.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.screens.MessagingSubScreen

/**
 * Centralized navigation controller for Plaspam supporting:
 * - Full tab history backstack across the 5 primary destinations
 * - Multi-depth author profile stack (Profile A -> Profile B -> Back returns to Profile A, then source tab)
 * - Preserved messaging sub-screen and group selection state across exit/recreation
 */
@Stable
class PlaspamNavController(
    initialDestination: PlaspamDestination = PlaspamDestination.FEED
) {
    var currentDestination by mutableStateOf(initialDestination)
        private set

    private val _tabHistory = mutableStateListOf<PlaspamDestination>()
    val tabHistory: List<PlaspamDestination> get() = _tabHistory

    private val _authorProfileStack = mutableStateListOf<String>()
    val authorProfileStack: List<String> get() = _authorProfileStack

    var messagingSubScreen by mutableStateOf<MessagingSubScreen>(MessagingSubScreen.Conversations)
    var messagingGroupSelectedIds by mutableStateOf<Set<String>>(emptySet())

    val currentAuthorId: String?
        get() = _authorProfileStack.lastOrNull()

    fun navigateToTab(destination: PlaspamDestination) {
        if (destination == PlaspamDestination.PROFILE) {
            _authorProfileStack.clear()
        }
        if (currentDestination != destination) {
            if (destination == PlaspamDestination.FEED) {
                _tabHistory.clear()
            } else {
                _tabHistory.removeAll { it == destination }
                if (_tabHistory.lastOrNull() != currentDestination) {
                    _tabHistory.add(currentDestination)
                }
                if (_tabHistory.size > 20) {
                    _tabHistory.removeAt(0)
                }
            }
            currentDestination = destination
        }
    }

    fun openAuthorProfile(authorId: String) {
        val cleanId = authorId.trim()
        if (cleanId.isBlank()) return
        if (currentDestination != PlaspamDestination.PROFILE) {
            _tabHistory.removeAll { it == PlaspamDestination.PROFILE }
            if (_tabHistory.lastOrNull() != currentDestination) {
                _tabHistory.add(currentDestination)
            }
            if (_tabHistory.size > 20) {
                _tabHistory.removeAt(0)
            }
            currentDestination = PlaspamDestination.PROFILE
        }
        if (_authorProfileStack.lastOrNull() != cleanId) {
            _authorProfileStack.add(cleanId)
        }
    }

    fun clearAuthorProfiles() {
        _authorProfileStack.clear()
    }

    fun canPopBack(): Boolean {
        return (currentDestination == PlaspamDestination.PROFILE && _authorProfileStack.isNotEmpty()) ||
            _tabHistory.isNotEmpty() ||
            currentDestination != PlaspamDestination.FEED
    }

    fun popBack(): Boolean {
        if (currentDestination == PlaspamDestination.PROFILE && _authorProfileStack.isNotEmpty()) {
            _authorProfileStack.removeAt(_authorProfileStack.lastIndex)
            if (_authorProfileStack.isEmpty() && _tabHistory.isNotEmpty()) {
                currentDestination = _tabHistory.removeAt(_tabHistory.lastIndex)
            }
            return true
        }
        if (_tabHistory.isNotEmpty()) {
            currentDestination = _tabHistory.removeAt(_tabHistory.lastIndex)
            return true
        }
        if (currentDestination != PlaspamDestination.FEED) {
            currentDestination = PlaspamDestination.FEED
            return true
        }
        return false
    }

    fun resetOnLogout() {
        _authorProfileStack.clear()
        _tabHistory.clear()
        messagingSubScreen = MessagingSubScreen.Conversations
        messagingGroupSelectedIds = emptySet()
        currentDestination = PlaspamDestination.FEED
    }

    companion object {
        val Saver: Saver<PlaspamNavController, List<Any>> = Saver(
            save = { controller ->
                val subScreenKey = when (val sub = controller.messagingSubScreen) {
                    MessagingSubScreen.Conversations -> "conversations"
                    MessagingSubScreen.Contacts -> "contacts"
                    MessagingSubScreen.AddContact -> "add_contact"
                    MessagingSubScreen.GroupSelectMembers -> "group_select"
                    is MessagingSubScreen.GroupFinalize -> "group_finalize:" + sub.selectedIds.joinToString(",")
                }
                arrayListOf<Any>(
                    controller.currentDestination.name,
                    ArrayList(controller._tabHistory.map { it.name }),
                    ArrayList(controller._authorProfileStack),
                    subScreenKey,
                    ArrayList(controller.messagingGroupSelectedIds)
                )
            },
            restore = { saved ->
                val destName = saved.getOrNull(0) as? String
                val dest = runCatching {
                    PlaspamDestination.valueOf(destName ?: PlaspamDestination.FEED.name)
                }.getOrDefault(PlaspamDestination.FEED)
                val controller = PlaspamNavController(dest)
                val historyNames = (saved.getOrNull(1) as? List<*>)?.filterIsInstance<String>().orEmpty()
                historyNames.forEach { name ->
                    runCatching { PlaspamDestination.valueOf(name) }.getOrNull()?.let {
                        controller._tabHistory.add(it)
                    }
                }
                val authorIds = (saved.getOrNull(2) as? List<*>)?.filterIsInstance<String>().orEmpty()
                controller._authorProfileStack.addAll(authorIds)
                val rawSub = saved.getOrNull(3) as? String ?: "conversations"
                controller.messagingSubScreen = when {
                    rawSub == "contacts" -> MessagingSubScreen.Contacts
                    rawSub == "add_contact" -> MessagingSubScreen.AddContact
                    rawSub == "group_select" -> MessagingSubScreen.GroupSelectMembers
                    rawSub.startsWith("group_finalize:") -> {
                        val ids = rawSub.removePrefix("group_finalize:")
                            .split(",")
                            .filter { it.isNotBlank() }
                            .toSet()
                        MessagingSubScreen.GroupFinalize(ids)
                    }
                    else -> MessagingSubScreen.Conversations
                }
                val selectedGroup = (saved.getOrNull(4) as? List<*>)?.filterIsInstance<String>().orEmpty().toSet()
                controller.messagingGroupSelectedIds = selectedGroup
                controller
            }
        )
    }
}

@Composable
fun rememberPlaspamNavController(
    initialDestination: PlaspamDestination = PlaspamDestination.FEED
): PlaspamNavController {
    return rememberSaveable(initialDestination, saver = PlaspamNavController.Saver) {
        PlaspamNavController(initialDestination)
    }
}
