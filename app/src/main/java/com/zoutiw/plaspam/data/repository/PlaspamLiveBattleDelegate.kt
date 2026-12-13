package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.model.LiveBattleGiftContributor
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class PlaspamLiveBattleDelegate(
    private val currentUser: StateFlow<User>,
    private val liveSessionsFlow: StateFlow<List<LiveRoomSession>>,
    private val liveGuestsByRoom: StateFlow<Map<String, List<LiveGuestParticipant>>>,
    private val liveSupportersByRoom: StateFlow<Map<String, List<LiveSupporter>>>,
    private val appendLiveChatMessage: (String, LiveChatMessage) -> Unit,
    private val uniqueId: (String) -> String
) {
    private val _livePKBattleByRoom = MutableStateFlow<Map<String, LivePKBattleState>>(emptyMap())
    val livePKBattleByRoom: StateFlow<Map<String, LivePKBattleState>> = _livePKBattleByRoom.asStateFlow()

    fun applyGiftToBattle(
        roomId: String,
        sender: User,
        giftName: String,
        comboCount: Int,
        totalCost: Int,
        targetContenderSide: Int
    ) {
        val currentPk = _livePKBattleByRoom.value[roomId] ?: return
        if (!currentPk.isActive) return
        val giftLabel = "$giftName x$comboCount"
        val updatedPk = if (targetContenderSide == 2) {
            val baseGiftB = if (currentPk.isCoHostBattle || currentPk.giftScoreB > 0) currentPk.giftScoreB else currentPk.opponentScore
            val nextGiftB = baseGiftB + totalCost
            val updatedContribB = mergeBattleContributor(
                existing = currentPk.topContributorsB,
                sender = sender,
                giftName = giftName,
                comboCount = comboCount,
                totalCost = totalCost,
                contenderSide = 2
            )
            if (currentPk.isCoHostBattle) {
                currentPk.copy(
                    giftScoreB = nextGiftB,
                    giftsCountB = currentPk.giftsCountB + comboCount,
                    lastGiftLabelB = giftLabel,
                    topContributorsB = updatedContribB,
                    opponentScore = nextGiftB + currentPk.judgeBonusPointsB
                )
            } else {
                currentPk.copy(
                    giftScoreB = nextGiftB,
                    giftsCountB = currentPk.giftsCountB + comboCount,
                    lastGiftLabelB = giftLabel,
                    topContributorsB = updatedContribB,
                    opponentScore = currentPk.opponentScore + totalCost
                )
            }
        } else {
            val baseGiftA = if (currentPk.isCoHostBattle || currentPk.giftScoreA > 0) currentPk.giftScoreA else currentPk.hostScore
            val nextGiftA = baseGiftA + totalCost
            val updatedContribA = mergeBattleContributor(
                existing = currentPk.topContributorsA,
                sender = sender,
                giftName = giftName,
                comboCount = comboCount,
                totalCost = totalCost,
                contenderSide = 1
            )
            if (currentPk.isCoHostBattle) {
                currentPk.copy(
                    giftScoreA = nextGiftA,
                    giftsCountA = currentPk.giftsCountA + comboCount,
                    lastGiftLabelA = giftLabel,
                    topContributorsA = updatedContribA,
                    hostScore = nextGiftA + currentPk.judgeBonusPointsA
                )
            } else {
                currentPk.copy(
                    giftScoreA = nextGiftA,
                    giftsCountA = currentPk.giftsCountA + comboCount,
                    lastGiftLabelA = giftLabel,
                    topContributorsA = updatedContribA,
                    hostScore = currentPk.hostScore + totalCost
                )
            }
        }
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, updatedPk)
        }
    }

    private fun mergeBattleContributor(
        existing: List<LiveBattleGiftContributor>,
        sender: User,
        giftName: String,
        comboCount: Int,
        totalCost: Int,
        contenderSide: Int
    ): List<LiveBattleGiftContributor> {
        return existing.toMutableList().apply {
            val idx = indexOfFirst { it.user.id == sender.id }
            if (idx >= 0) {
                val prev = this[idx]
                this[idx] = prev.copy(
                    giftCoinsContributed = prev.giftCoinsContributed + totalCost,
                    lastGiftName = giftName,
                    giftCount = prev.giftCount + comboCount
                )
            } else {
                add(
                    LiveBattleGiftContributor(
                        user = sender,
                        giftCoinsContributed = totalCost,
                        lastGiftName = giftName,
                        giftCount = comboCount,
                        contenderSide = contenderSide
                    )
                )
            }
        }.sortedByDescending { it.giftCoinsContributed }
    }

    fun togglePKBattle(roomId: String, enable: Boolean) {
        if (!enable) {
            _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
                remove(roomId)
            }
            return
        }
        val session = liveSessionsFlow.value.find { it.id == roomId }
        val guests = liveGuestsByRoom.value[roomId] ?: emptyList()
        val opponentGuest = guests.firstOrNull()
        val opponent = opponentGuest?.user ?: session?.host ?: currentUser.value
        val selectedJudges = guests.drop(1).take(3).mapIndexed { idx, guest ->
            LiveBattleJudge(
                user = guest.user,
                roleLabel = "VIP Jij #${idx + 1}",
                scoreForA = 0,
                scoreForB = 0,
                hasScored = false
            )
        }

        val pkState = LivePKBattleState(
            isActive = true,
            opponentUser = opponent,
            opponentStreamUrl = opponentGuest?.streamUrl.orEmpty(),
            hostScore = 0,
            opponentScore = 0,
            remainingSeconds = 180,
            winningStreak = 0,
            isCoHostBattle = false,
            organizerHost = session?.host,
            contenderA = session?.host,
            contenderB = opponent,
            giftScoreA = 0,
            giftScoreB = 0,
            giftsCountA = 0,
            giftsCountB = 0,
            lastGiftLabelA = "",
            lastGiftLabelB = "",
            judgePointsPerScoreUnit = 100,
            judges = selectedJudges,
            topContributorsA = emptyList(),
            topContributorsB = emptyList()
        )
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, pkState)
        }
        appendLiveChatMessage(
            roomId,
            LiveChatMessage(
                id = uniqueId("lmsg_pk"),
                roomId = roomId,
                sender = opponent,
                text = "PK BATTLE kòmanse kont @${opponent.username}! Voye kado pou sipòte kreyatè ou a ⚡🔥",
                type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                vipLevel = 10
            )
        )
    }

    fun startCoHostPKBattle(
        roomId: String,
        contenderA: User,
        contenderB: User,
        selectedJudges: List<User>
    ): LivePKBattleState {
        val session = liveSessionsFlow.value.find { it.id == roomId }
        val organizer = session?.host ?: currentUser.value
        val guestsInRoom = liveGuestsByRoom.value[roomId] ?: emptyList()
        val guestIds = guestsInRoom.map { it.user.id }.toSet()

        val streamA = guestsInRoom.find { it.user.id == contenderA.id }?.streamUrl.orEmpty()
        val streamB = guestsInRoom.find { it.user.id == contenderB.id }?.streamUrl.orEmpty()

        val judgeList = selectedJudges.take(3).mapIndexed { idx, judgeUser ->
            val role = if (guestIds.contains(judgeUser.id)) "Co-Host Jij #${idx + 1}" else "VIP Jij #${idx + 1}"
            LiveBattleJudge(
                user = judgeUser,
                roleLabel = role,
                scoreForA = 0,
                scoreForB = 0,
                hasScored = false
            )
        }

        val pkState = LivePKBattleState(
            isActive = true,
            opponentUser = contenderB,
            opponentStreamUrl = streamB,
            hostScore = 0,
            opponentScore = 0,
            remainingSeconds = 180,
            winningStreak = 0,
            isCoHostBattle = true,
            organizerHost = organizer,
            contenderA = contenderA,
            contenderAStreamUrl = streamA,
            contenderB = contenderB,
            contenderBStreamUrl = streamB,
            giftScoreA = 0,
            giftScoreB = 0,
            giftsCountA = 0,
            giftsCountB = 0,
            lastGiftLabelA = "",
            lastGiftLabelB = "",
            topContributorsA = emptyList(),
            topContributorsB = emptyList(),
            judgePointsPerScoreUnit = 100,
            judges = judgeList
        )

        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, pkState)
        }

        val judgesNames = if (judgeList.isEmpty()) "Piblik VIP" else judgeList.joinToString(", ") { "@${it.user.username}" }
        appendLiveChatMessage(
            roomId,
            LiveChatMessage(
                id = uniqueId("lmsg_cohost_pk"),
                roomId = roomId,
                sender = organizer,
                text = "⚡ BATTLE CO-HOST: @${contenderA.username} VS @${contenderB.username} | Òganizatè: @${organizer.username} | Jij (${judgeList.size}/3): $judgesNames 🔥",
                type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                vipLevel = 10,
                isModerator = true
            )
        )
        return pkState
    }

    fun submitJudgeScoreForBattle(
        roomId: String,
        judgeUserId: String,
        scoreForA: Int,
        scoreForB: Int
    ) {
        val current = _livePKBattleByRoom.value[roomId] ?: return
        if (!current.isActive) return
        val clampedA = scoreForA.coerceIn(0, 10)
        val clampedB = scoreForB.coerceIn(0, 10)

        val updatedJudges = current.judges.map { judge ->
            if (judge.user.id == judgeUserId) {
                judge.copy(scoreForA = clampedA, scoreForB = clampedB, hasScored = true)
            } else {
                judge
            }
        }
        val bonusA = updatedJudges.sumOf { it.scoreForA } * current.judgePointsPerScoreUnit
        val bonusB = updatedJudges.sumOf { it.scoreForB } * current.judgePointsPerScoreUnit
        val updatedState = current.copy(
            judges = updatedJudges,
            hostScore = current.effectiveGiftScoreA + bonusA,
            opponentScore = current.effectiveGiftScoreB + bonusB
        )
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, updatedState)
        }

        val judgeUser = updatedJudges.find { it.user.id == judgeUserId }?.user
        if (judgeUser != null) {
            appendLiveChatMessage(
                roomId,
                LiveChatMessage(
                    id = uniqueId("lmsg_judge_vote"),
                    roomId = roomId,
                    sender = judgeUser,
                    text = "⚖️ Jij @${judgeUser.username} bay nòt: @${current.contenderA?.username ?: "A"} ($clampedA/10) vs @${current.contenderB?.username ?: "B"} ($clampedB/10)!",
                    type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                    vipLevel = 9
                )
            )
        }
    }

    fun tickPKBattle(roomId: String, hostBoost: Int = 0, opponentBoost: Int = 0) {
        val current = _livePKBattleByRoom.value[roomId] ?: return
        if (!current.isActive) return
        val nextSec = (current.remainingSeconds - 1).coerceAtLeast(0)
        val updated = if (current.isCoHostBattle) {
            val nextGiftA = current.giftScoreA + hostBoost
            val nextGiftB = current.giftScoreB + opponentBoost
            current.copy(
                remainingSeconds = if (nextSec == 0) 180 else nextSec,
                giftScoreA = nextGiftA,
                giftScoreB = nextGiftB,
                hostScore = nextGiftA + current.judgeBonusPointsA,
                opponentScore = nextGiftB + current.judgeBonusPointsB
            )
        } else {
            current.copy(
                remainingSeconds = if (nextSec == 0) 180 else nextSec,
                hostScore = current.hostScore + hostBoost,
                opponentScore = current.opponentScore + opponentBoost
            )
        }
        _livePKBattleByRoom.value = _livePKBattleByRoom.value.toMutableMap().apply {
            put(roomId, updated)
        }
    }
}
