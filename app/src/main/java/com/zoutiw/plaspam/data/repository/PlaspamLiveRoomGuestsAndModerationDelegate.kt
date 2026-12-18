package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.GuestInviteStatus
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class PlaspamLiveRoomGuestsAndModerationDelegate(
    private val dao: PlaspamDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val liveSessionsState: MutableStateFlow<List<LiveRoomSession>>,
    private val liveChatState: MutableStateFlow<Map<String, List<LiveChatMessage>>>,
    private val appendChatMessage: (String, LiveChatMessage) -> Unit
) {
    private val _liveGuestsByRoom = MutableStateFlow<Map<String, List<LiveGuestParticipant>>>(emptyMap())
    val liveGuestsByRoom: StateFlow<Map<String, List<LiveGuestParticipant>>> = _liveGuestsByRoom.asStateFlow()

    private val _liveInvitationsByRoom = MutableStateFlow<Map<String, List<LiveGuestInvitation>>>(emptyMap())
    val liveInvitationsByRoom: StateFlow<Map<String, List<LiveGuestInvitation>>> = _liveInvitationsByRoom.asStateFlow()

    private val _mutedUsersByRoom = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val mutedUsersByRoom: StateFlow<Map<String, Set<String>>> = _mutedUsersByRoom.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    fun initEmptyInvitations(roomId: String) {
        _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
            put(roomId, emptyList())
        }
    }

    fun inviteGuestToLiveRoom(roomId: String, targetUser: User) {
        val currentInvites = (_liveInvitationsByRoom.value[roomId] ?: emptyList()).toMutableList()
        if (currentInvites.none { it.targetUser.id == targetUser.id && it.status == GuestInviteStatus.PENDING }) {
            currentInvites.add(
                0,
                LiveGuestInvitation(
                    id = uniqueId("inv_${targetUser.id}"),
                    roomId = roomId,
                    targetUser = targetUser,
                    invitedByHost = true,
                    status = GuestInviteStatus.PENDING
                )
            )
            _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
                put(roomId, currentInvites)
            }
        }
    }

    fun requestToJoinAsGuest(roomId: String) {
        val me = currentUser.value
        val currentInvites = (_liveInvitationsByRoom.value[roomId] ?: emptyList()).toMutableList()
        if (currentInvites.none { it.targetUser.id == me.id }) {
            currentInvites.add(
                0,
                LiveGuestInvitation(
                    id = uniqueId("inv_req_${me.id}"),
                    roomId = roomId,
                    targetUser = me,
                    invitedByHost = false,
                    status = GuestInviteStatus.PENDING
                )
            )
            _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
                put(roomId, currentInvites)
            }
            appendChatMessage(
                roomId,
                LiveChatMessage(
                    id = uniqueId("lmsg_req"),
                    roomId = roomId,
                    sender = me,
                    text = "mande pou monte an dirèk kòm ko-animateur 🎙️",
                    type = LiveChatMessageType.SYSTEM_JOIN,
                    vipLevel = 5
                )
            )
        }
    }

    fun respondToGuestInvitation(roomId: String, invitationId: String, accept: Boolean) {
        val currentInvites = _liveInvitationsByRoom.value[roomId] ?: emptyList()
        val invite = currentInvites.find { it.id == invitationId } ?: return

        val updatedInvites = currentInvites.map {
            if (it.id == invitationId) {
                it.copy(status = if (accept) GuestInviteStatus.ACCEPTED else GuestInviteStatus.REJECTED)
            } else it
        }.filter { it.status == GuestInviteStatus.PENDING }

        _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
            put(roomId, updatedInvites)
        }

        if (accept) {
            val currentGuests = (_liveGuestsByRoom.value[roomId] ?: emptyList()).toMutableList()
            if (currentGuests.none { it.user.id == invite.targetUser.id } && currentGuests.size < 4) {
                currentGuests.add(
                    LiveGuestParticipant(
                        user = invite.targetUser,
                        isMicMuted = false,
                        isCameraOff = false,
                        isSpeaking = true,
                        streamUrl = ""
                    )
                )
                _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
                    put(roomId, currentGuests)
                }
                appendChatMessage(
                    roomId,
                    LiveChatMessage(
                        id = uniqueId("lmsg_guest_join"),
                        roomId = roomId,
                        sender = invite.targetUser,
                        text = "konekte sou sèn Multi-Guest Live la 🎥",
                        type = LiveChatMessageType.SYSTEM_JOIN,
                        vipLevel = 7
                    )
                )
            }
        }
    }

    fun toggleGuestMic(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(
                roomId,
                guests.map { if (it.user.id == userId) it.copy(isMicMuted = !it.isMicMuted, isSpeaking = it.isMicMuted) else it }
            )
        }
    }

    fun toggleGuestCamera(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(roomId, guests.map { if (it.user.id == userId) it.copy(isCameraOff = !it.isCameraOff) else it })
        }
    }

    fun removeGuestParticipant(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(roomId, guests.filterNot { it.user.id == userId })
        }
    }

    fun updateLiveRoomSettings(
        roomId: String,
        effect: LiveStreamEffect? = null,
        slowMode: Boolean? = null,
        giftSound: Boolean? = null,
        allowGuests: Boolean? = null
    ) {
        liveSessionsState.value = liveSessionsState.value.map { session ->
            if (session.id == roomId) {
                session.copy(
                    activeEffect = effect ?: session.activeEffect,
                    isSlowModeEnabled = slowMode ?: session.isSlowModeEnabled,
                    isGiftSoundEnabled = giftSound ?: session.isGiftSoundEnabled,
                    allowGuestRequests = allowGuests ?: session.allowGuestRequests
                )
            } else session
        }
    }

    fun muteUserInLiveRoom(roomId: String, userId: String, mute: Boolean) {
        val currentSet = (_mutedUsersByRoom.value[roomId] ?: emptySet()).toMutableSet()
        if (mute) currentSet.add(userId) else currentSet.remove(userId)
        _mutedUsersByRoom.value = _mutedUsersByRoom.value.toMutableMap().apply { put(roomId, currentSet) }
    }

    fun blockUserFromLive(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value + userId
        liveChatState.value = liveChatState.value.mapValues { (_, list) ->
            list.filterNot { it.sender.id == userId }
        }
    }

    suspend fun reportLiveRoomOrUser(roomId: String, targetUserId: String?, reason: String) {
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_rep"),
                title = "Rapò Moderasyon Anrejistre",
                message = "Ekip sekirite Plaspam Live resevwa rapò ou a ($reason).",
                type = NotificationType.MESSAGE.name,
                targetId = targetUserId ?: roomId,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
    }
}
