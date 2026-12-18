package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import java.security.MessageDigest

@Composable
internal fun ChatQrPlatformRulesDialog(
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.2.dp, bgPreset.accentColor.copy(alpha = 0.45f)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_qr_rules_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = null,
                            tint = bgPreset.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Règleman Platfòm Plaspam",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "1. Konfidansyalite & Chifreman: Tout konvèsasyon prive sou Plaspam pwoteje pa kle verifikasyon QR inik.\n\n" +
                        "2. Pataj & Transfè Responsab: Lè w transfere yon mesaj oswa medya bay lòt kontak, estil orijinal la ak entegrite kontni an konsève.\n\n" +
                        "3. Pwoteksyon Mesaj Kadnase: Mesaj ki kadnase (Locked) yo pwoteje kont efasman aksidantèl nan istwa konvèsasyon w.\n\n" +
                        "4. Respè Kominote a: Itilizatè yo angaje yo pou respekte dwa otè ak sekirite chak manm sou platfòm Plaspam.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .plaspam3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(bgPreset.accentColor, PlaspamGlassTokens.PrimaryIndigo)
                                )
                            )
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                            .testTag("chat_qr_rules_close_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Mwen Konprann",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DeterministicQrMatrixCanvas(
    seedData: String,
    primaryModuleColor: Color,
    accentModuleColor: Color,
    modifier: Modifier = Modifier
) {
    val gridSize = 25
    val matrix = remember(seedData) {
        val grid = Array(gridSize) { BooleanArray(gridSize) }
        val reserved = Array(gridSize) { BooleanArray(gridSize) }

        fun placeFinderPattern(startR: Int, startC: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = startR + r
                    val cc = startC + c
                    if (rr in 0 until gridSize && cc in 0 until gridSize) {
                        reserved[rr][cc] = true
                        val inOuter = r in 0..6 && c in 0..6 && (r == 0 || r == 6 || c == 0 || c == 6)
                        val inInner = r in 2..4 && c in 2..4
                        grid[rr][cc] = inOuter || inInner
                    }
                }
            }
        }

        placeFinderPattern(0, 0)
        placeFinderPattern(0, gridSize - 7)
        placeFinderPattern(gridSize - 7, 0)

        for (i in 8 until gridSize - 8) {
            reserved[6][i] = true
            grid[6][i] = (i % 2 == 0)
            reserved[i][6] = true
            grid[i][6] = (i % 2 == 0)
        }

        for (r in 9..15) {
            for (c in 9..15) {
                reserved[r][c] = true
                grid[r][c] = false
            }
        }

        val hashBytes = try {
            MessageDigest.getInstance("SHA-256").digest(seedData.toByteArray())
        } catch (_: Exception) {
            seedData.toByteArray()
        }

        var bitIdx = 0
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (!reserved[r][c]) {
                    val byteVal = hashBytes[(bitIdx / 8) % hashBytes.size].toInt() and 0xFF
                    val bit = (byteVal shr (bitIdx % 8)) and 1
                    val mix = ((r * 13 + c * 7 + bitIdx) % 3 == 0)
                    grid[r][c] = (bit == 1) xor mix
                    bitIdx++
                }
            }
        }
        grid
    }

    Canvas(modifier = modifier) {
        val cellSize = size.minDimension / gridSize.toFloat()
        val radius = cellSize * 0.32f

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (matrix[r][c]) {
                    val isFinderCorner = (r in 0..6 && c in 0..6) ||
                        (r in 0..6 && c in (gridSize - 7) until gridSize) ||
                        (r in (gridSize - 7) until gridSize && c in 0..6)
                    val color = if (isFinderCorner && (r in 2..4 || r in (gridSize - 5)..(gridSize - 3)) &&
                        (c in 2..4 || c in (gridSize - 5)..(gridSize - 3))
                    ) {
                        accentModuleColor
                    } else {
                        primaryModuleColor
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(c * cellSize + cellSize * 0.06f, r * cellSize + cellSize * 0.06f),
                        size = Size(cellSize * 0.88f, cellSize * 0.88f),
                        cornerRadius = CornerRadius(radius, radius)
                    )
                }
            }
        }
    }
}
