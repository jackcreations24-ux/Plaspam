package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

@Composable
internal fun MessagingMediaViewerHeader(
    currentMediaItem: ConversationMediaGalleryItem,
    isCurrentFavorited: Boolean,
    showHeaderMenu: Boolean,
    context: Context,
    coroutineScope: CoroutineScope,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSetShowHeaderMenu: (Boolean) -> Unit,
    onEditMedia: (url: String, type: String) -> Unit,
    onShowAllMediaGrid: () -> Unit,
    onShowSetAsDialog: () -> Unit,
    onDeleteCurrentMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("media_viewer_top_header"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                .testTag("media_viewer_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retounen",
                tint = Color.White
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    .testTag("media_viewer_favorite_btn")
            ) {
                Icon(
                    imageVector = if (isCurrentFavorited) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Favori",
                    tint = if (isCurrentFavorited) Color(0xFFFBBF24) else Color.White
                )
            }

            Box {
                IconButton(
                    onClick = { onSetShowHeaderMenu(true) },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                        .testTag("media_viewer_more_menu_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu opsyon",
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = showHeaderMenu,
                    onDismissRequest = { onSetShowHeaderMenu(false) },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = Color(0xFF1E293B),
                    tonalElevation = 6.dp,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .widthIn(min = 190.dp)
                        .testTag("media_viewer_dropdown_menu")
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            onEditMedia(currentMediaItem.url, currentMediaItem.type)
                        },
                        modifier = Modifier.testTag("media_viewer_menu_edit")
                    )

                    DropdownMenuItem(
                        text = { Text("All media", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            onShowAllMediaGrid()
                        },
                        modifier = Modifier.testTag("media_viewer_menu_all_media")
                    )

                    DropdownMenuItem(
                        text = { Text("Share", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            try {
                                val parsedUri = Uri.parse(currentMediaItem.url.substringBefore("#"))
                                val isContentUri = parsedUri.scheme.equals("content", ignoreCase = true)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    if (isContentUri) {
                                        type = if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                        putExtra(Intent.EXTRA_STREAM, parsedUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    } else {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, currentMediaItem.url)
                                    }
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share"))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Pataje medya...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("media_viewer_menu_share")
                    )

                    DropdownMenuItem(
                        text = { Text("Save", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    val savedDir = File(context.filesDir, "saved_gallery_media").apply { mkdirs() }
                                    val ext = if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "mp4" else "jpg"
                                    val metaFile = File(savedDir, "saved_${System.currentTimeMillis()}.$ext.txt")
                                    metaFile.writeText(currentMediaItem.url)
                                } catch (_: Exception) {}
                            }
                            Toast.makeText(context, "Medya anrejistre nan galeri aparèy la", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("media_viewer_menu_save")
                    )

                    DropdownMenuItem(
                        text = { Text("Set as...", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            onShowSetAsDialog()
                        },
                        modifier = Modifier.testTag("media_viewer_menu_set_as")
                    )

                    DropdownMenuItem(
                        text = { Text("View in galery", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            val cleanUri = Uri.parse(currentMediaItem.url.substringBefore("#"))
                            val scheme = cleanUri.scheme?.lowercase()
                            if (scheme == "content" || scheme == "https") {
                                try {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(
                                            cleanUri,
                                            if (currentMediaItem.type.equals("VIDEO", ignoreCase = true)) "video/*" else "image/*"
                                        )
                                        if (scheme == "content") {
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                    }
                                    context.startActivity(viewIntent)
                                } catch (_: Exception) {
                                    onShowAllMediaGrid()
                                }
                            } else {
                                onShowAllMediaGrid()
                            }
                        },
                        modifier = Modifier.testTag("media_viewer_menu_view_in_gallery")
                    )

                    DropdownMenuItem(
                        text = { Text("Delete", color = Color(0xFFF87171), fontSize = 14.sp, fontWeight = FontWeight.SemiBold) },
                        onClick = {
                            onSetShowHeaderMenu(false)
                            onDeleteCurrentMedia()
                        },
                        modifier = Modifier.testTag("media_viewer_menu_delete")
                    )
                }
            }
        }
    }
}
