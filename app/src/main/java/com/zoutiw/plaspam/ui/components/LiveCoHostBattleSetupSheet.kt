package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.User

// ==================== 9. CO-HOST BATTLE SETUP BOTTOM SHEET ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveCoHostBattleSetupBottomSheet(
    hostUser: User,
    guests: List<LiveGuestParticipant>,
    invitations: List<LiveGuestInvitation>,
    supporters: List<LiveSupporter>,
    onAcceptPendingGuest: (String) -> Unit,
    onStartCoHostBattle: (User, User, List<User>) -> Unit,
    onStartStandardPK: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val coHostCandidates = remember(guests, invitations, supporters) {
        val list = mutableListOf<User>()
        guests.forEach { g -> if (list.none { it.id == g.user.id }) list.add(g.user) }
        invitations.forEach { inv -> if (list.none { it.id == inv.targetUser.id }) list.add(inv.targetUser) }
        supporters.forEach { sup -> if (list.none { it.id == sup.user.id }) list.add(sup.user) }
        list
    }

    var selectedContenderA by remember(coHostCandidates) {
        mutableStateOf(coHostCandidates.getOrNull(0) ?: hostUser)
    }
    var selectedContenderB by remember(coHostCandidates) {
        mutableStateOf(coHostCandidates.getOrNull(1) ?: coHostCandidates.firstOrNull() ?: hostUser)
    }

    val judgeCandidates = remember(guests, supporters, invitations, selectedContenderA.id, selectedContenderB.id) {
        val list = mutableListOf<Pair<User, String>>()
        guests.forEach { g ->
            if (g.user.id != selectedContenderA.id && g.user.id != selectedContenderB.id && g.user.id != hostUser.id) {
                list.add(g.user to "Co-Host")
            }
        }
        supporters.forEach { sup ->
            if (sup.user.id != selectedContenderA.id &&
                sup.user.id != selectedContenderB.id &&
                sup.user.id != hostUser.id &&
                list.none { it.first.id == sup.user.id }
            ) {
                list.add(sup.user to "VIP ${sup.vipLevel}")
            }
        }
        invitations.forEach { inv ->
            if (inv.targetUser.id != selectedContenderA.id &&
                inv.targetUser.id != selectedContenderB.id &&
                inv.targetUser.id != hostUser.id &&
                list.none { it.first.id == inv.targetUser.id }
            ) {
                list.add(inv.targetUser to "Co-Host Kandida")
            }
        }
        list
    }

    var selectedJudges by remember(judgeCandidates) {
        mutableStateOf(judgeCandidates.take(3).map { it.first })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF50B061A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("live_cohost_battle_setup_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = hostUser.avatarUrl,
                        contentDescription = hostUser.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, LiveImperialGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LiveImperialGold
                            ) {
                                Text(
                                    text = "👑 ÒGANIZATÈ",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "@${hostUser.username}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = "Chwazi 2 Co-Host pou Battle + jiska 3 Jij (Nòt Jij + Kado Piblik)",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "1. Chwazi 2 Co-Host pou Antre an Battle (${guests.size} sou sèn nan)",
                color = LiveElectricBlue,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(coHostCandidates, key = { "cohost_pick_${it.id}" }) { user ->
                    val isA = selectedContenderA.id == user.id
                    val isB = selectedContenderB.id == user.id
                    val isOnStage = guests.any { it.user.id == user.id }
                    val borderColor = when {
                        isA -> LiveElectricBlue
                        isB -> LiveNeonPink
                        else -> Color.White.copy(alpha = 0.18f)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isA -> LiveElectricBlue.copy(alpha = 0.16f)
                            isB -> LiveNeonPink.copy(alpha = 0.16f)
                            else -> Color.White.copy(alpha = 0.05f)
                        },
                        border = BorderStroke(if (isA || isB) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .width(126.dp)
                            .clickable {
                                if (!isA && !isB) {
                                    selectedContenderB = user
                                    selectedJudges = selectedJudges.filterNot { it.id == user.id }
                                } else if (isA && coHostCandidates.size >= 2) {
                                    val temp = selectedContenderA
                                    selectedContenderA = selectedContenderB
                                    selectedContenderB = temp
                                }
                            }
                            .testTag("live_select_cohost_${user.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = user.avatarUrl,
                                contentDescription = user.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, borderColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "@${user.username}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isOnStage) "Co-Host sou Sèn" else "VIP / Envite",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when {
                                    isA -> LiveElectricBlue
                                    isB -> LiveNeonPink
                                    else -> Color.White.copy(alpha = 0.12f)
                                }
                            ) {
                                Text(
                                    text = when {
                                        isA -> "⚡ CO-HOST 1"
                                        isB -> "🔥 CO-HOST 2"
                                        else -> "Chwazi"
                                    },
                                    color = if (isA || isB) Color.Black else Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.5.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. Chwazi Jiska 3 Jij pami Co-Host & VIP (${selectedJudges.size}/3)",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Max 3 Jij",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(judgeCandidates, key = { "judge_cand_${it.first.id}" }) { (candidate, badgeRole) ->
                    val isSelectedJudge = selectedJudges.any { it.id == candidate.id }
                    val judgeOrder = selectedJudges.indexOfFirst { it.id == candidate.id } + 1
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelectedJudge) LiveImperialGold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(
                            width = if (isSelectedJudge) 1.5.dp else 1.dp,
                            color = if (isSelectedJudge) LiveImperialGold else Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .clickable {
                                selectedJudges = if (isSelectedJudge) {
                                    selectedJudges.filterNot { it.id == candidate.id }
                                } else if (selectedJudges.size < 3) {
                                    selectedJudges + candidate
                                } else {
                                    selectedJudges.drop(1) + candidate
                                }
                            }
                            .testTag("live_select_judge_${candidate.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = candidate.avatarUrl,
                                contentDescription = candidate.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "@${candidate.username}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = if (isSelectedJudge) "⚖️ Jij #$judgeOrder ($badgeRole)" else badgeRole,
                                    color = if (isSelectedJudge) LiveImperialGold else Color.White.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onStartCoHostBattle(selectedContenderA, selectedContenderB, selectedJudges.take(3))
                },
                colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("live_start_cohost_battle_button")
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = LiveImperialGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lanse Battle: @${selectedContenderA.username} vs @${selectedContenderB.username} (${selectedJudges.size} Jij)",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
