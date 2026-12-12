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
        val opponent = guests.firstOrNull()?.user ?: if (session?.host?.id == "usr_marcus_205") {
            User("usr_sarah_102", "sarah.tech", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80", "Android Architect", isVerified = true)
        } else {
            User("usr_marcus_205", "marcus.saas", "Marcus Valéry", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80", "SaaS Creator", isVerified = true)
        }
        val roomSupporters = liveSupportersByRoom.value[roomId] ?: emptyList()
        val judgeCandidates = listOf(
            User("usr_judge_1", "jij.pierre", "Pierre Alix", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80", "Mizisyen & Jij VIP", isVerified = true),
            User("usr_judge_2", "jij.nadine", "Nadine Joseph", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=400&q=80", "Kritik Atistik VIP", isVerified = true),
            User("usr_judge_3", "jij.jean", "Jean-Baptiste M.", "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?auto=format&fit=crop&w=400&q=80", "Pwodiktè Kiltirèl VIP", isVerified = true)
        )
        val selectedJudges = (guests.map { it.user } + judgeCandidates).distinctBy { it.id }.take(3).mapIndexed { idx, u ->
            LiveBattleJudge(
                user = u,
                roleLabel = "VIP Jij #${idx + 1}",
                scoreForA = 8,
                scoreForB = 7,
                hasScored = true
            )
        }
        val judgeBonusA = selectedJudges.sumOf { it.scoreForA } * 100
        val judgeBonusB = selectedJudges.sumOf { it.scoreForB } * 100
        val baseGiftA = 1420
        val baseGiftB = 1180

        val pkState = LivePKBattleState(
            isActive = true,
            opponentUser = opponent,
            opponentStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            hostScore = baseGiftA + judgeBonusA,
            opponentScore = baseGiftB + judgeBonusB,
            remainingSeconds = 180,
            winningStreak = 4,
            isCoHostBattle = false,
            organizerHost = session?.host,
            contenderA = session?.host,
            contenderB = opponent,
            giftScoreA = baseGiftA,
            giftScoreB = baseGiftB,
            giftsCountA = 6,
            giftsCountB = 4,
            lastGiftLabelA = "Crystal Crown x1",
            lastGiftLabelB = "Magic Mic x2",
            judgePointsPerScoreUnit = 100,
            judges = selectedJudges,
            topContributorsA = roomSupporters.take(2).mapIndexed { i, sup ->
                LiveBattleGiftContributor(
                    user = sup.user,
                    giftCoinsContributed = if (i == 0) 920 else 500,
                    lastGiftName = if (i == 0) "Crystal Crown" else "Neon Heart",
                    giftCount = if (i == 0) 1 else 5,
                    contenderSide = 1
                )
            },
            topContributorsB = roomSupporters.drop(1).take(2).mapIndexed { i, sup ->
                LiveBattleGiftContributor(
                    user = sup.user,
                    giftCoinsContributed = if (i == 0) 780 else 400,
                    lastGiftName = if (i == 0) "Magic Mic" else "Plaspam Rose",
                    giftCount = if (i == 0) 2 else 4,
                    contenderSide = 2
                )
            }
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

        val streamA = guestsInRoom.find { it.user.id == contenderA.id }?.streamUrl
            ?.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4" }
            ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"
        val streamB = guestsInRoom.find { it.user.id == contenderB.id }?.streamUrl
            ?.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4" }
            ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"

        val judgeList = selectedJudges.take(3).mapIndexed { idx, judgeUser ->
            val role = if (guestIds.contains(judgeUser.id)) "Co-Host Jij #${idx + 1}" else "VIP Jij #${idx + 1}"
            LiveBattleJudge(
                user = judgeUser,
                roleLabel = role,
                scoreForA = 8,
                scoreForB = 8,
                hasScored = true
            )
        }

        val initialGiftA = 600
        val initialGiftB = 550
        val bonusA = judgeList.sumOf { it.scoreForA } * 100
        val bonusB = judgeList.sumOf { it.scoreForB } * 100
        val roomSupporters = liveSupportersByRoom.value[roomId] ?: emptyList()

        val pkState = LivePKBattleState(
            isActive = true,
            opponentUser = contenderB,
            opponentStreamUrl = streamB,
            hostScore = initialGiftA + bonusA,
            opponentScore = initialGiftB + bonusB,
            remainingSeconds = 180,
            winningStreak = 1,
            isCoHostBattle = true,
            organizerHost = organizer,
            contenderA = contenderA,
            contenderAStreamUrl = streamA,
            contenderB = contenderB,
            contenderBStreamUrl = streamB,
            giftScoreA = initialGiftA,
            giftScoreB = initialGiftB,
            giftsCountA = 3,
            giftsCountB = 2,
            lastGiftLabelA = "Diamond Ring x1",
            lastGiftLabelB = "Magic Mic x1",
            topContributorsA = roomSupporters.firstOrNull()?.let { sup ->
                listOf(
                    LiveBattleGiftContributor(
                        user = sup.user,
                        giftCoinsContributed = initialGiftA,
                        lastGiftName = "Diamond Ring",
                        giftCount = 3,
                        contenderSide = 1
                    )
                )
            } ?: emptyList(),
            topContributorsB = (roomSupporters.getOrNull(1) ?: roomSupporters.firstOrNull())?.let { sup ->
                listOf(
                    LiveBattleGiftContributor(
                        user = sup.user,
                        giftCoinsContributed = initialGiftB,
                        lastGiftName = "Magic Mic",
                        giftCount = 2,
                        contenderSide = 2
                    )
                )
            } ?: emptyList(),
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
