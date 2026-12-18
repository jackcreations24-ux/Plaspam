package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.LiveBattleJudge
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.ui.components.ActiveGiftShowcaseEvent
import com.zoutiw.plaspam.ui.components.BattleVSContenders
import com.zoutiw.plaspam.ui.components.BattleWinnerResultData
import com.zoutiw.plaspam.ui.components.LiveBattleFloatingLeaderboardOverlay
import com.zoutiw.plaspam.ui.components.LiveBattleVersusOverlay
import com.zoutiw.plaspam.ui.components.LiveBattleWinnerOverlay
import com.zoutiw.plaspam.ui.components.LiveCoHostBattleStageArena
import com.zoutiw.plaspam.ui.components.LiveImmersive3DGiftOverlay
import com.zoutiw.plaspam.ui.components.LiveOrganizerStudioScreen
import com.zoutiw.plaspam.ui.components.LivePKBattleScoreBar

@Composable
internal fun LiveStudioBattleHeaderSection(
    session: LiveRoomSession,
    pkBattleState: LivePKBattleState?,
    onGiftContender: (Int) -> Unit,
    onOpenOrganizerStudio: () -> Unit,
    onOpenJudgeScoring: (LiveBattleJudge?) -> Unit,
    onAnnounceWinner: (LivePKBattleState) -> Unit,
    onEndCoHostBattle: (LivePKBattleState) -> Unit,
    onReplayVSIntro: (BattleVSContenders) -> Unit
) {
    if (pkBattleState == null || !pkBattleState.isActive) return

    Spacer(modifier = Modifier.height(6.dp))
    LivePKBattleScoreBar(
        pkState = pkBattleState,
        hostName = session.host.username
    )
    LiveBattleFloatingLeaderboardOverlay(
        pkState = pkBattleState,
        hostUser = session.host,
        onGiftContenderA = { onGiftContender(1) },
        onGiftContenderB = { onGiftContender(2) },
        onOpenFullLeaderboard = onOpenOrganizerStudio,
        onAnnounceWinner = { onAnnounceWinner(pkBattleState) }
    )
    Spacer(modifier = Modifier.height(6.dp))
    if (pkBattleState.isCoHostBattle) {
        Spacer(modifier = Modifier.height(6.dp))
        LiveCoHostBattleStageArena(
            pkState = pkBattleState,
            hostUser = session.host,
            onGiftContenderA = { onGiftContender(1) },
            onGiftContenderB = { onGiftContender(2) },
            onOpenJudgeScoring = onOpenJudgeScoring,
            onEndBattle = { onEndCoHostBattle(pkBattleState) },
            onReplayVSIntro = {
                onReplayVSIntro(
                    BattleVSContenders(
                        contenderA = pkBattleState.contenderA ?: session.host,
                        contenderB = pkBattleState.contenderB ?: pkBattleState.opponentUser,
                        organizer = pkBattleState.organizerHost ?: session.host,
                        judgesCount = pkBattleState.judges.size,
                        battleTitle = "BATTLE CO-HOST"
                    )
                )
            }
        )
    }
}

@Composable
internal fun LiveStudioFullScreenOverlays(
    session: LiveRoomSession,
    pkBattleState: LivePKBattleState?,
    active3DGiftShowcase: ActiveGiftShowcaseEvent?,
    onGiftShowcaseFinished: () -> Unit,
    activeBattleVSIntro: BattleVSContenders?,
    onDismissVSIntro: () -> Unit,
    activeBattleWinnerResult: BattleWinnerResultData?,
    onRematchBattle: (BattleWinnerResultData) -> Unit,
    onDismissWinnerResult: () -> Unit,
    showOrganizerStudioScreen: Boolean,
    onDismissOrganizerStudio: () -> Unit,
    onTriggerOrganizerRematch: () -> Unit
) {
    LiveImmersive3DGiftOverlay(
        showcaseEvent = active3DGiftShowcase,
        onAnimationFinished = onGiftShowcaseFinished
    )

    activeBattleVSIntro?.let { vsData ->
        LiveBattleVersusOverlay(
            vsData = vsData,
            onDismiss = onDismissVSIntro
        )
    }

    activeBattleWinnerResult?.let { winnerResult ->
        LiveBattleWinnerOverlay(
            result = winnerResult,
            onRematchBattle = { onRematchBattle(winnerResult) },
            onDismiss = onDismissWinnerResult
        )
    }

    if (showOrganizerStudioScreen) {
        LiveOrganizerStudioScreen(
            pkState = pkBattleState,
            hostUser = session.host,
            onBack = onDismissOrganizerStudio,
            onTriggerRematch = onTriggerOrganizerRematch,
            onPublishOfficialStandings = onDismissOrganizerStudio
        )
    }
}
