package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun PostHeaderOverflowMenu(
    post: Post,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onEditPost: ((Post) -> Unit)?,
    onDeletePost: ((Post) -> Unit)?,
    onReportPost: ((Post) -> Unit)?
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current

    MaterialTheme(
        shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(22.dp))
    ) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(22.dp),
            containerColor = if (isDark) Color(0xF5131928) else Color(0xF5FFFFFF),
            tonalElevation = 0.dp,
            shadowElevation = 12.dp,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0x5594A3B8), Color(0xFF334155), Color(0xFF4C1D95))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFDCE4FF), Color(0xFFE9D5FF))
                    }
                )
            ),
            modifier = Modifier
                .width(232.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFA182034), Color(0xF5131928), Color(0xF20F172A))
                        } else {
                            listOf(Color(0xFAFFFFFF), Color(0xF5F8FAFC), Color(0xF2F4F7FB))
                        }
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .testTag("post_menu_dropdown_${post.id}")
        ) {
            // Top subtle specular reflection bar inside the glass menu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp)
                    .height(1.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFA5B4FC).copy(alpha = 0.55f),
                                Color(0xFFE9D5FF).copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = if (post.isSaved) "Retire nan achiv" else "Sove piblikasyon",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(
                                elevation = 2.dp,
                                isActive = post.isSaved,
                                tint = Color(0xFFEEF2FF)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                onClick = {
                    onDismiss()
                    onSave(post)
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Kopye lyen",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(
                                elevation = 2.dp,
                                tint = Color(0xFFF0F4FF)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onDismiss()
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Plaspam Post Link", "https://plaspam.app/p/${post.id}")
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Lyen kopye nan clipboard!", Toast.LENGTH_SHORT).show()
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Pataje kontni",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(
                                elevation = 2.dp,
                                tint = Color(0xFFF5F3FF)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.SecondaryViolet,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                onClick = {
                    onDismiss()
                    onShare(post)
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            )

            if (onEditPost != null) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Edite piblikasyon",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 2.dp,
                                    tint = Color(0xFFEEF2FF)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    onClick = {
                        onDismiss()
                        onEditPost(post)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            HorizontalDivider(
                color = Color(0xFFE2E8F0).copy(alpha = 0.75f),
                thickness = 0.8.dp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Rapòte kontni sa a",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = Color(0xFFE11D48)
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(
                                elevation = 2.dp,
                                tint = Color(0xFFFFF1F2)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReportProblem,
                            contentDescription = null,
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                onClick = {
                    onDismiss()
                    if (onReportPost != null) {
                        onReportPost(post)
                    } else {
                        Toast.makeText(context, "Rapò anrejistre pou revizyon.", Toast.LENGTH_SHORT).show()
                    }
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            )

            if (onDeletePost != null) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Efase",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = Color(0xFFE11D48)
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 2.dp,
                                    tint = Color(0xFFFFF1F2)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = Color(0xFFE11D48),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    onClick = {
                        onDismiss()
                        onDeletePost(post)
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}
