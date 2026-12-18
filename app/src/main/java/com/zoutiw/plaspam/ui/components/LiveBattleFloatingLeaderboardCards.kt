package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.zoutiw.plaspam.data.model.LiveBattleGiftContributor
import com.zoutiw.plaspam.data.model.User

internal data class RankedBattleContenderEntry(
    val side: Int,
    val user: User,
    val cornerLabel: String,
    val giftScore: Int,
    val giftsCount: Int,
    val totalScore: Int,
    val lastGiftLabel: String,
    val mvpContributor: LiveBattleGiftContributor?,
    val accentColor: Color,
    val rank: Int,
    val isLeading: Boolean,
    val rowTag: String,
    val rankTag: String,
    val giftScoreTag: String,
    val totalScoreTag: String,
    val mvpTag: String,
    val giftBtnTag: String,
    val onSendGift: () -> Unit
)

@Composable
internal fun BattleLeaderboardContenderCard(
    entry: RankedBattleContenderEntry,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (entry.isLeading) entry.accentColor.copy(alpha = 0.14f)
                else Color.White.copy(alpha = 0.05f)
            )
            .border(
                width = if (entry.isLeading) 1.dp else 0.8.dp,
                color = if (entry.isLeading) entry.accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(entry.rowTag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (entry.isLeading) LiveImperialGold else Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (entry.isLeading) "👑 #1" else "#2",
                            color = if (entry.isLeading) Color.Black else Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp,
                            modifier = Modifier.testTag(entry.rankTag)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    AsyncImage(
                        model = entry.user.avatarUrl,
                        contentDescription = entry.user.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .border(1.dp, entry.accentColor, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "@${entry.user.username}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = "${entry.giftScore} 💎",
                    color = entry.accentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.testTag(entry.giftScoreTag)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val mvpText = if (entry.mvpContributor != null) {
                    "MVP: @${entry.mvpContributor.user.username}"
                } else {
                    "Kado: ${entry.giftsCount}"
                }

                Text(
                    text = mvpText,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(entry.mvpTag)
                )

                Text(
                    text = "${entry.totalScore} PTS",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .testTag(entry.totalScoreTag)
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(entry.accentColor)
                        .clickable { entry.onSendGift() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag(entry.giftBtnTag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+ Kado",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun BattleLeaderboardMinimizedRow(
    entryA: RankedBattleContenderEntry,
    entryB: RankedBattleContenderEntry
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BattleLeaderboardMiniEntry(entry = entryA, scoreColor = LiveElectricBlue)
        BattleLeaderboardMiniEntry(entry = entryB, scoreColor = LiveNeonPink)
    }
}

@Composable
private fun BattleLeaderboardMiniEntry(
    entry: RankedBattleContenderEntry,
    scoreColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (entry.isLeading) "👑 #1" else "#2",
            color = if (entry.isLeading) LiveImperialGold else Color.White.copy(alpha = 0.75f),
            fontWeight = FontWeight.Black,
            fontSize = 9.sp,
            modifier = Modifier.testTag(entry.rankTag)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "@${entry.user.username}: ",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp
        )
        Text(
            text = "${entry.giftScore} 💎",
            color = scoreColor,
            fontWeight = FontWeight.Black,
            fontSize = 9.5.sp,
            modifier = Modifier.testTag(entry.giftScoreTag)
        )
    }
}
