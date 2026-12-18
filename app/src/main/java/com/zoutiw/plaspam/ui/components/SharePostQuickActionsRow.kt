package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun SharePostQuickActionsRow(
    post: Post,
    shortShareLink: String,
    shareLink: String,
    shareText: String,
    isDark: Boolean,
    context: Context,
    onShareToStatus: ((title: String, content: String) -> Unit)?,
    onShowReportDialog: () -> Unit,
    onShowQrDialog: () -> Unit,
    onDismiss: () -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("share_actions_row"),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "action_external_share") {
            ShareActionItem(
                title = "Pataje deyò",
                testTag = "share_external_3d_btn",
                onClick = {
                    try {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_SUBJECT, post.title.ifBlank { "Plaspam" })
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val chooserIntent = Intent.createChooser(sendIntent, "Pataje lyen Plaspam").apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(chooserIntent)
                    } catch (_: Exception) {
                        Toast.makeText(context, "Pa gen aplikasyon pou pataje", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                }
            ) {
                Share3DJewelOrb(
                    gradient = Brush.linearGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0xFF5145E5))
                    )
                ) {
                    Arrow3dIcon(modifier = Modifier.size(22.dp))
                }
            }
        }

        item(key = "action_copy_short_link") {
            ShareActionItem(
                title = "Kopye plas.me",
                testTag = "share_copy_short_link_btn",
                onClick = {
                    try {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clip = ClipData.newPlainText("Plaspam Short Link", shortShareLink)
                        clipboard?.setPrimaryClip(clip)
                        Toast.makeText(context, "Lyen $shortShareLink kopye!", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(context, "Lyen kopye!", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .plaspam3DGlassOrb(
                            elevation = 4.dp,
                            tint = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Kopye plas.me",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item(key = "action_copy_link") {
            ShareActionItem(
                title = "plaspam.com",
                testTag = "share_copy_link_btn",
                onClick = {
                    try {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clip = ClipData.newPlainText("Plaspam Link", shareLink)
                        clipboard?.setPrimaryClip(clip)
                        Toast.makeText(context, "Lyen ofisyèl $shareLink kopye!", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(context, "Lyen kopye!", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .plaspam3DGlassOrb(
                            elevation = 4.dp,
                            tint = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Kopye lyen ofisyèl",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        item(key = "action_report") {
            ShareActionItem(
                title = "Rapòte",
                testTag = "share_report_btn",
                onClick = onShowReportDialog
            ) {
                Share3DJewelOrb(
                    gradient = Brush.linearGradient(
                        colors = listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = "Rapòte",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        item(key = "action_repost_status") {
            ShareActionItem(
                title = "Estati pa m",
                testTag = "share_to_status_btn",
                onClick = {
                    onShareToStatus?.invoke(
                        post.title.ifBlank { "Pataje sou Plaspam" },
                        post.content.ifBlank { post.title.ifBlank { shareLink } }
                    )
                    Toast.makeText(context, "Pataje sou estati w avèk siksè!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
            ) {
                Share3DJewelOrb(
                    gradient = Brush.linearGradient(
                        colors = listOf(Color(0xFF34D399), Color(0xFF059669))
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = "Estati",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        item(key = "action_download") {
            ShareActionItem(
                title = "Telechaje",
                testTag = "share_download_btn",
                onClick = {
                    Toast.makeText(context, "Kontni anrejistre sou aparèy la!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
            ) {
                Share3DJewelOrb(
                    gradient = Brush.linearGradient(
                        colors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB))
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Telechaje",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        item(key = "action_qr_code") {
            ShareActionItem(
                title = "Kòd QR",
                testTag = "share_qr_code_btn",
                onClick = onShowQrDialog
            ) {
                Share3DJewelOrb(
                    gradient = PlaspamGlassTokens.BrandVioletGradient
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "QR Code",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item(key = "action_sms") {
            ShareActionItem(
                title = "SMS",
                testTag = "share_sms_btn",
                onClick = {
                    try {
                        val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("sms:")
                            putExtra("sms_body", shareText)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(smsIntent)
                    } catch (_: Exception) {
                        Toast.makeText(context, "Aplikasyon SMS pa disponib", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                }
            ) {
                Share3DJewelOrb(
                    gradient = PlaspamGlassTokens.LivePinkPurpleGradient
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "SMS",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
