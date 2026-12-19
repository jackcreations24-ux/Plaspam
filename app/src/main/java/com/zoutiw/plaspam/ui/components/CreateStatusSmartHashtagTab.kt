package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun CreateStatusSmartHashtagMentionTab(
    isDark: Boolean,
    selectedMode: String,
    content: String,
    onContentChange: (String) -> Unit,
    smartTagFilterMode: Int,
    onSmartTagFilterModeChange: (Int) -> Unit,
    onSmartGestureHint: (String) -> Unit
) {
    val trailingWord = remember(content) {
        val lastIdx = content.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
        if (lastIdx == -1) content else content.substring(lastIdx + 1)
    }
    val activeTypingPrefix = remember(trailingWord) {
        when {
            trailingWord.startsWith("#") -> "#"
            trailingWord.startsWith("@") -> "@"
            else -> null
        }
    }
    val smartOrderedSuggestions = remember(content, smartTagFilterMode, activeTypingPrefix, selectedMode) {
        val lowerContent = content.lowercase()
        val baseFiltered = SmartStatusTagCatalog.filter { item ->
            when {
                activeTypingPrefix == "#" -> !item.isMention &&
                    (trailingWord.length <= 1 || item.token.contains(trailingWord.drop(1), ignoreCase = true))
                activeTypingPrefix == "@" -> item.isMention &&
                    (trailingWord.length <= 1 || item.token.contains(trailingWord.drop(1), ignoreCase = true))
                smartTagFilterMode == 1 -> !item.isMention
                smartTagFilterMode == 2 -> item.isMention
                else -> true
            }
        }.ifEmpty { SmartStatusTagCatalog }

        baseFiltered.sortedByDescending { item ->
            var score = 0
            if (activeTypingPrefix == "#" && !item.isMention) score += 50
            if (activeTypingPrefix == "@" && item.isMention) score += 50
            item.keywords.forEach { kw ->
                if (lowerContent.contains(kw.trim())) score += 20
            }
            if (selectedMode == "VOICE" && item.token == "#VibeMizik") score += 15
            score
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("status_smart_hashtag_mention_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PlaspamCyanAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (activeTypingPrefix == "#") {
                        "Sijesyon #Hashtag an tan reyèl"
                    } else if (activeTypingPrefix == "@") {
                        "Sijesyon @Mention an tan reyèl"
                    } else {
                        "Hashtag & Mention Entelijan"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterModes = listOf(0 to "Tout", 1 to "#Hashtag", 2 to "@Mention")
                filterModes.forEach { (modeIdx, modeLabel) ->
                    val isSelectedFilter = smartTagFilterMode == modeIdx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelectedFilter) {
                            PlaspamIndigoPrimary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSmartTagFilterModeChange(modeIdx) }
                            .testTag("status_smart_filter_$modeIdx")
                    ) {
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = if (isSelectedFilter) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("status_smart_tag_row"),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(smartOrderedSuggestions, key = { it.token }) { tagItem ->
                val isTagActive = remember(content, tagItem.token) {
                    Regex("(?<=^|\\s)${Regex.escape(tagItem.token)}(?=\\s|$)", RegexOption.IGNORE_CASE)
                        .containsMatchIn(content)
                }
                val tagColor = Color(tagItem.accentHex)

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isTagActive) {
                        tagColor.copy(alpha = 0.24f)
                    } else if (isDark) {
                        Color(0xFF0B1324).copy(alpha = 0.85f)
                    } else {
                        Color.White
                    },
                    border = BorderStroke(
                        width = if (isTagActive) 1.4.dp else 1.dp,
                        color = if (isTagActive) tagColor else tagColor.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onContentChange(applySmartStatusTagToken(content, tagItem.token))
                            onSmartGestureHint(
                                if (isTagActive) "${tagItem.token} retire" else "Ajoute: ${tagItem.token}"
                            )
                        }
                        .testTag("status_smart_tag_${tagItem.token}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = tagItem.token,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = if (isTagActive) {
                                    if (isDark) Color.White else PlaspamIndigoPrimary
                                } else if (tagItem.isMention) {
                                    if (isDark) Color(0xFFFDE047) else Color(0xFFB45309)
                                } else {
                                    if (isDark) Color(0xFF7DD3FC) else PlaspamIndigoPrimary
                                }
                            )
                        )
                        Text(
                            text = tagItem.badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                color = tagColor
                            )
                        )
                    }
                }
            }
        }
    }
}
