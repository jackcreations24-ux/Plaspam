package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User

/**
 * Organizer Studio Screen for tournament & battle management.
 */
@Composable
fun LiveOrganizerStudioScreen(
    pkState: LivePKBattleState?,
    hostUser: User,
    onBack: () -> Unit,
    onTriggerRematch: () -> Unit,
    onPublishOfficialStandings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contenderA = pkState?.contenderA ?: hostUser
    val contenderB = pkState?.contenderB ?: User(
        id = "",
        username = "",
        name = "Opozan",
        avatarUrl = "",
        bio = "",
        isVerified = false
    )

    val scoreA = pkState?.effectiveGiftScoreA ?: 0
    val scoreB = pkState?.effectiveGiftScoreB ?: 0
    val totalA = pkState?.totalScoreA ?: 0
    val totalB = pkState?.totalScoreB ?: 0

    val winnerIsB = scoreB >= scoreA
    val winnerUser = if (winnerIsB) contenderB else contenderA
    val runnerUpUser = if (winnerIsB) contenderA else contenderB
    val winnerScore = if (winnerIsB) scoreB else scoreA
    val runnerUpScore = if (winnerIsB) scoreA else scoreB

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D0718), Color(0xFF140B28), Color(0xFF090412))
                )
            )
            .testTag("organizer_studio_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .testTag("organizer_studio_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Tounen",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Estidyo Oganizatè",
                            color = LiveImperialGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Rezilta Match & Klasman Kandida",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = LiveElectricBlue.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, LiveElectricBlue)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = LiveElectricBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Admin Ofisyèl",
                            color = LiveElectricBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            OrganizerLatestMatchCard(
                winnerUser = winnerUser,
                runnerUpUser = runnerUpUser,
                winnerScore = winnerScore,
                runnerUpScore = runnerUpScore
            )

            Text(
                text = "Klasman Ofisyèl Kandida Yo",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            OrganizerStandingsRow(
                rank = "#1",
                user = winnerUser,
                giftScore = winnerScore,
                totalScore = if (winnerIsB) totalB else totalA,
                badgeColor = LiveImperialGold,
                isLeader = true
            )

            OrganizerStandingsRow(
                rank = "#2",
                user = runnerUpUser,
                giftScore = runnerUpScore,
                totalScore = if (winnerIsB) totalA else totalB,
                badgeColor = LiveElectricBlue,
                isLeader = false
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPublishOfficialStandings,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LiveImperialGold),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("publish_standings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pibliye Rezilta",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onTriggerRematch,
                    colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("organizer_rematch_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Re-Match Lanse",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
