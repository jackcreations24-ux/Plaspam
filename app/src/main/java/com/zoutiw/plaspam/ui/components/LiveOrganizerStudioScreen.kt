package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.User

/**
 * Organizer Studio Screen for tournament & battle management.
 * Displays latest match results, detailed contender rankings, judge reviews,
 * and organizer control tools with refined padding and pristine M3 UI/UX.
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
        id = "opp_default",
        username = "kyle.chen",
        name = "Kyle Chen",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300",
        bio = "AI Engineer & UI Creator",
        isVerified = true
    )

    val scoreA = pkState?.effectiveGiftScoreA ?: 600
    val scoreB = pkState?.effectiveGiftScoreB ?: 1045
    val totalA = pkState?.totalScoreA ?: 700
    val totalB = pkState?.totalScoreB ?: 1145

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
                    colors = listOf(
                        Color(0xFF0D0718),
                        Color(0xFF140B28),
                        Color(0xFF090412)
                    )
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
            // Top Header: Title + Back Button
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

            // Latest Match Winner Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1333)),
                border = BorderStroke(1.5.dp, LiveImperialGold.copy(alpha = 0.8f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("organizer_latest_match_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = LiveImperialGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "DÈNYE REZILTA MATCH BATTLE",
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LiveImperialGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "KONPLÈ",
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Winner side
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.BottomCenter) {
                                AsyncImage(
                                    model = winnerUser.avatarUrl,
                                    contentDescription = winnerUser.username,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, LiveImperialGold, CircleShape)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = LiveImperialGold
                                ) {
                                    Text(
                                        text = "👑 #1",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "@${winnerUser.username}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$winnerScore 💎",
                                color = LiveImperialGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }

                        // VS Badge
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "VS",
                                color = LiveNeonPink,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                            Text(
                                text = "Final",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        }

                        // Runner-up side
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            AsyncImage(
                                model = runnerUpUser.avatarUrl,
                                contentDescription = runnerUpUser.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "@${runnerUpUser.username}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$runnerUpScore 💎",
                                color = Color.White.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Contender Official Standings Section
            Text(
                text = "Klasman Ofisyèl Kandida Yo",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            // Contender A Rank Card
            OrganizerStandingsRow(
                rank = "#1",
                user = winnerUser,
                giftScore = winnerScore,
                totalScore = if (winnerIsB) totalB else totalA,
                badgeColor = LiveImperialGold,
                isLeader = true
            )

            // Contender B Rank Card
            OrganizerStandingsRow(
                rank = "#2",
                user = runnerUpUser,
                giftScore = runnerUpScore,
                totalScore = if (winnerIsB) totalA else totalB,
                badgeColor = LiveElectricBlue,
                isLeader = false
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Organizer Action Controls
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

@Composable
fun OrganizerStandingsRow(
    rank: String,
    user: User,
    giftScore: Int,
    totalScore: Int,
    badgeColor: Color,
    isLeader: Boolean
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLeader) Color(0xFF22163B) else Color(0xFF171026)
        ),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = if (isLeader) 0.8f else 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = rank,
                        color = badgeColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, badgeColor, CircleShape)
                )

                Column {
                    Text(
                        text = user.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "@${user.username} • 12.4K Fòlwey",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$giftScore 💎",
                    color = badgeColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    text = "$totalScore Pwen",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }
    }
}
