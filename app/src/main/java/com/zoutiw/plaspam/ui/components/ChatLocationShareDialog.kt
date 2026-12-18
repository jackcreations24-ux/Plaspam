package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun WhatsAppLocationShareDialog(
    onDismiss: () -> Unit,
    onShareLocation: (latitude: Double, longitude: Double, placeName: String, address: String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isLoadingLocation by remember { mutableStateOf(true) }
    var locationInfo by remember {
        mutableStateOf(
            LocationInfo(
                latitude = 18.5392,
                longitude = -72.3364,
                accuracyMeters = 10f,
                placeName = "Port-au-Prince",
                address = "Champs de Mars, Port-au-Prince, Haiti"
            )
        )
    }
    var rotationAngle by remember { mutableFloatStateOf(0f) }

    fun refreshLocation() {
        isLoadingLocation = true
        coroutineScope.launch {
            withContext(Dispatchers.IO) {
                fetchDeviceLocation(context) { info ->
                    locationInfo = info
                    isLoadingLocation = false
                }
            }
        }
    }

    LaunchedEffect(Unit) { refreshLocation() }

    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val nearbyPlaces = remember {
        listOf(
            "Champs de Mars (Plas Piblik)",
            "Pétion-Ville Sant Kominotè",
            "Ayewopò Entènasyonal Toussaint Louverture",
            "Kafou Résidence Plaspam",
            "Inivèsite Leta d'Ayiti (Campus Santral)",
            "Kavayon & Miragoâne Hub"
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight()
                .padding(16.dp)
                .plaspamWhiteGlassCard(cornerRadius = 26.dp, elevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp, tint = Color(0xFFD1FAE5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pataje Lokalizasyon",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = if (isLoadingLocation) "Ap chèche lokalizasyon..." else "Lokalizasyon apwoksimatif • ~${locationInfo.accuracyMeters.toInt()}m",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isLoadingLocation) PlaspamGlassTokens.PrimaryIndigo else Color(0xFF059669)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .plaspam3DGlassOrb(elevation = 3.dp)
                            .clickable {
                                rotationAngle += 360f
                                refreshLocation()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Rafrechi lokalizasyon",
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(rotationAngle),
                            tint = PlaspamGlassTokens.PrimaryIndigo
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .plaspam3DGlassOrb(elevation = 3.dp)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
                        .border(width = 1.dp, color = PlaspamGlassTokens.CoolBorder, shape = RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        drawLine(Color(0xFF334155), Offset(0f, centerY), Offset(size.width, centerY), 1.dp.toPx())
                        drawLine(Color(0xFF334155), Offset(centerX, 0f), Offset(centerX, size.height), 1.dp.toPx())
                        drawCircle(Color(0xFF10B981).copy(alpha = 0.22f), 40.dp.toPx() * pulseScale, Offset(centerX, centerY))
                        drawCircle(Color(0xFF10B981).copy(alpha = 0.38f), 24.dp.toPx(), Offset(centerX, centerY))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.HighlightPink,
                            modifier = Modifier.size(36.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.75f),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.4f", locationInfo.latitude)}, ${String.format(Locale.US, "%.4f", locationInfo.longitude)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (isLoadingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.TopEnd)
                                .padding(6.dp),
                            color = Color(0xFF10B981),
                            strokeWidth = 2.5.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 16.dp,
                            elevation = 6.dp,
                            gradient = PlaspamGlassTokens.BrandVioletGradient
                        )
                        .clickable {
                            onShareLocation(
                                locationInfo.latitude,
                                locationInfo.longitude,
                                locationInfo.placeName,
                                locationInfo.address
                            )
                        }
                        .testTag("btn_share_current_location"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pataje Kote Mwen Ye Kounye a",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Oubyen chwazi yon kote ki tou pre:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(nearbyPlaces) { place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspam3DFrostedWhitePill(cornerRadius = 14.dp, elevation = 2.dp)
                                .clickable {
                                    onShareLocation(
                                        locationInfo.latitude,
                                        locationInfo.longitude,
                                        place,
                                        "$place, Port-au-Prince, Haiti"
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = place,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PlaspamGlassTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
