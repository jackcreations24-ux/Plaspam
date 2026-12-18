package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

private const val POST_CAPTION_PREVIEW_CHAR_LIMIT = 50
private const val POST_TEXT_BODY_PREVIEW_CHAR_LIMIT = 240

/**
 * Caption and Content with Hashtag & Mention Formatting
 * Strictly respects the Feed PostCard layout:
 * - Post Title (always left-aligned in header/content column)
 * - Post Body / Caption (preserves custom font, italic, alignment & line breaks; hidden here only when rendered inside the colored background media slot)
 * - Hashtag Pills Row (#Tag1, #Tag2, #Tag3) always anchored above PostMedia
 */
@Composable
fun PostContent(
    post: Post,
    showDescription: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }
    val studioStyle = remember(post.mediaUrl) { parseStudioTextPostStyle(post.mediaUrl) }
    val isColoredBgTextPost = post.type == PostType.TEXT && studioStyle?.hasColoredBg == true

    val hasDistinctTitle = remember(post.title, post.content, post.type) {
        val cleanTitle = post.title.trim()
        val cleanBody = post.content.trim()
        cleanTitle.isNotEmpty() &&
            !cleanTitle.equals("Ti Panse Enstriktif", ignoreCase = true) &&
            !cleanTitle.equals("Piblikasyon Plaspam", ignoreCase = true) &&
            !cleanTitle.equals(cleanBody, ignoreCase = true) &&
            !cleanTitle.equals(cleanBody.take(50).trim(), ignoreCase = true)
    }

    val customFontFamily = remember(studioStyle?.fontEnum) {
        studioStyle?.fontEnum?.let { FontFamily(Font(it.fontResId, it.fontWeight)) }
    }
    val customFontStyle = if (studioStyle?.isItalic == true) FontStyle.Italic else FontStyle.Normal
    val customTextAlign = if (post.type == PostType.TEXT) (studioStyle?.textAlign ?: TextAlign.Start) else TextAlign.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // 1. Post Title (Bold, concise, supports rich 3D emojis — always aligned with PostCard header)
        if (hasDistinctTitle) {
            val hasTitle3DEmoji = post.title.contains("[3d:", ignoreCase = true) || post.title.any { isPua3DEmojiChar(it) }
            if (hasTitle3DEmoji) {
                InlineRich3DEmojiText(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 21.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    inlineEmojiSize = 20.sp,
                    maxLines = 2,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            } else {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 21.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        // 2. Post Caption / Body (For colored-background text posts, the body is rendered inside the PostMedia slot)
        if (!isColoredBgTextPost && post.content.isNotBlank() && (showDescription || post.type == PostType.TEXT)) {
            val context = LocalContext.current
            val emojiRepo = remember { EmojiRepository.getInstance(context) }
            val (cleanCaption, inline3DEmojis) = remember(post.content) {
                parseTextAnd3DEmojis(post.content, emojiRepo)
            }
            val isSingleAnimatedSticker = cleanCaption.isBlank() && inline3DEmojis.size == 1
            val previewCharLimit = if (post.type == PostType.TEXT) {
                POST_TEXT_BODY_PREVIEW_CHAR_LIMIT
            } else {
                POST_CAPTION_PREVIEW_CHAR_LIMIT
            }
            val isLongCaption = cleanCaption.length > previewCharLimit || cleanCaption.count { it == '\n' } >= 6
            val collapsedMaxLines = if (post.type == PostType.TEXT) 6 else 3

            val textContainerAlignment = when (customTextAlign) {
                TextAlign.Center -> Alignment.Center
                TextAlign.End -> Alignment.CenterEnd
                else -> Alignment.CenterStart
            }

            if (isSingleAnimatedSticker) {
                inline3DEmojis.firstOrNull()?.let { firstEmoji ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = textContainerAlignment
                    ) {
                        Animated3DEmojiSticker(
                            emojiItem = firstEmoji,
                            stickerSize = 84.dp
                        )
                    }
                }
            } else if (inline3DEmojis.isNotEmpty()) {
                val displayedRawText = remember(post.content, isExpanded, isLongCaption, previewCharLimit) {
                    if (!isExpanded && isLongCaption) {
                        truncateRawCaptionPreserving3DTokens(post.content, previewCharLimit) + "..."
                    } else {
                        post.content
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded },
                    contentAlignment = textContainerAlignment
                ) {
                    InlineRich3DEmojiText(
                        text = displayedRawText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = customFontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                            fontStyle = customFontStyle,
                            fontSize = if (post.type == PostType.TEXT) 15.5.sp else 13.5.sp,
                            lineHeight = if (post.type == PostType.TEXT) 22.5.sp else 19.sp,
                            textAlign = customTextAlign
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        inlineEmojiSize = if (cleanCaption.isBlank()) 30.sp else 21.sp,
                        maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
                        highlightMentionsAndTags = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (isLongCaption) {
                    Text(
                        text = if (isExpanded) "Wè mwens" else "...Wè plis",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable { isExpanded = !isExpanded }
                            .padding(top = 2.dp)
                            .testTag("post_see_more_btn_${post.id}")
                    )
                }
            } else if (cleanCaption.isNotBlank()) {
                val displayedCaption = if (!isExpanded && isLongCaption) {
                    cleanCaption.take(previewCharLimit).trimEnd() + "..."
                } else {
                    cleanCaption
                }
                val formattedCaption = buildAnnotatedString {
                    val lines = displayedCaption.split("\n")
                    lines.forEachIndexed { lineIndex, line ->
                        val words = line.split(" ")
                        words.forEachIndexed { wordIndex, word ->
                            when {
                                word.startsWith("#") && word.length > 1 -> {
                                    withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.SemiBold)) {
                                        append(word)
                                    }
                                }
                                word.startsWith("@") && word.length > 1 -> {
                                    withStyle(SpanStyle(color = PlaspamCyanAccent, fontWeight = FontWeight.SemiBold)) {
                                        append(word)
                                    }
                                }
                                word.startsWith("http://") || word.startsWith("https://") -> {
                                    withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.Medium)) {
                                        append(word)
                                    }
                                }
                                else -> {
                                    append(word)
                                }
                            }
                            if (wordIndex < words.size - 1) append(" ")
                        }
                        if (lineIndex < lines.size - 1) append("\n")
                    }
                }

                Text(
                    text = formattedCaption,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = customFontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                        fontStyle = customFontStyle,
                        fontSize = if (post.type == PostType.TEXT) 15.5.sp else 13.5.sp,
                        lineHeight = if (post.type == PostType.TEXT) 22.5.sp else 19.sp,
                        textAlign = customTextAlign
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = customTextAlign,
                    maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                )

                // "Wè plis" / "Wè mwens" toggle
                if (isLongCaption) {
                    Text(
                        text = if (isExpanded) "Wè mwens" else "...Wè plis",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable { isExpanded = !isExpanded }
                            .padding(top = 2.dp)
                            .testTag("post_see_more_btn_${post.id}")
                    )
                }
            }
        }

        // 3. Tags pill row (Modern 3D Frosted Glass Hashtag Chips — always preserved in PostContent above PostMedia)
        if (post.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            ) {
                post.tags
                    .map { rawTag -> rawTag.trim().removePrefix("#") }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(3)
                    .forEach { tag ->
                        val isDarkTag = LocalIsDarkTheme.current
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDarkTag) Color(0xFF1E1B4B) else Color(0xFFF0F4FF),
                            border = BorderStroke(1.dp, if (isDarkTag) Color(0xFF3730A3) else Color(0xFFDCE4FF))
                        ) {
                            Text(
                                text = "#$tag",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDarkTag) Color(0xFFC7D2FE) else PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                            )
                        }
                    }
            }
        }
    }
}
