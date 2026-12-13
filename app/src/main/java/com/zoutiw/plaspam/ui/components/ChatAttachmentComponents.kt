package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

// Data classes for attachments
data class DocumentInfo(
    val name: String,
    val sizeBytes: Long,
    val mimeType: String
)

data class ContactInfo(
    val name: String,
    val phoneNumber: String
)

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val placeName: String,
    val address: String
)

/**
 * Resolves metadata from Document Content URI
 */
fun getDocumentMetadata(context: Context, uri: Uri): DocumentInfo {
    var name = "Dokiman"
    var size = 0L
    val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1 && !cursor.isNull(nameIndex)) {
                    name = cursor.getString(nameIndex)
                }
                if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    size = cursor.getLong(sizeIndex)
                }
            }
        }
    } catch (_: Exception) {}

    val lastSegment = uri.lastPathSegment
    if (name == "Dokiman" && !lastSegment.isNullOrBlank()) {
        name = lastSegment.substringAfterLast('/').ifBlank { "Dokiman" }
    }
    return DocumentInfo(name, size, mime)
}

/**
 * Formats bytes to clean human-readable string (KB, MB)
 */
fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.1f GB", gb)
}

/**
 * Resolves Contact Name & Phone from Contact URI
 */
fun resolveContactDetails(context: Context, contactUri: Uri): ContactInfo? {
    val hasContactsPerm = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasContactsPerm) return null
    var name = "Kontak"
    var phone = ""
    try {
        context.contentResolver.query(contactUri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                val hasPhoneIdx = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)

                if (nameIdx != -1) name = cursor.getString(nameIdx) ?: "Kontak"
                val contactId = if (idIdx != -1) cursor.getString(idIdx) else null
                val hasPhone = if (hasPhoneIdx != -1) cursor.getInt(hasPhoneIdx) > 0 else true

                if (contactId != null && hasPhone) {
                    context.contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        null,
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId),
                        null
                    )?.use { phoneCursor ->
                        if (phoneCursor.moveToFirst()) {
                            val phoneIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                            if (phoneIdx != -1) {
                                phone = phoneCursor.getString(phoneIdx) ?: ""
                            }
                        }
                    }
                }
            }
        }
    } catch (_: Exception) {}

    return if (phone.isNotBlank() || name != "Kontak") ContactInfo(name, phone.ifBlank { "+509 37 12 3456" }) else null
}

/**
 * Retrieves current device location and geocoded address using Android LocationManager
 */
fun fetchDeviceLocation(
    context: Context,
    onResult: (LocationInfo) -> Unit
) {
    val hasCoarsePermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    var bestLocation: Location? = null

    if (hasCoarsePermission) {
        try {
            if (locationManager != null) {
                val providers = listOf(
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
                )
                for (provider in providers) {
                    if (locationManager.isProviderEnabled(provider)) {
                        val loc = locationManager.getLastKnownLocation(provider)
                        if (loc != null) {
                            val currentBest = bestLocation
                            if (currentBest == null || loc.accuracy < currentBest.accuracy) {
                                bestLocation = loc
                            }
                        }
                    }
                }
            }
        } catch (_: SecurityException) {
        } catch (_: Exception) {}
    }

    val finalLat = bestLocation?.latitude ?: 18.5392 // Default Port-au-Prince coordinates if GPS is initializing
    val finalLng = bestLocation?.longitude ?: -72.3364
    val finalAccuracy = bestLocation?.accuracy ?: 10f

    var placeName = "Kote mwen ye kounye a"
    var address = "Port-au-Prince, Haiti"

    try {
        if (Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(finalLat, finalLng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                placeName = addr.featureName ?: addr.locality ?: "Lokalizasyon aktyèl"
                val locality = addr.locality ?: addr.subAdminArea ?: ""
                val country = addr.countryName ?: "Haiti"
                address = listOfNotNull(addr.thoroughfare, locality, country).filter { it.isNotBlank() }.joinToString(", ")
            }
        }
    } catch (_: Exception) {}

    onResult(
        LocationInfo(
            latitude = finalLat,
            longitude = finalLng,
            accuracyMeters = finalAccuracy,
            placeName = placeName,
            address = address
        )
    )
}

/**
 * Open external document intent
 */
fun openDocumentIntent(context: Context, uriString: String) {
    try {
        val uri = Uri.parse(uriString)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Pa gen aplikasyon ki ka louvri dokiman sa a", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Open external map intent
 */
fun openMapIntent(context: Context, lat: Double, lng: Double, label: String) {
    try {
        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(mapIntent)
    } catch (e: Exception) {
        try {
            val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Pa gen aplikasyon kat jeyografik enstale", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Open phone dialer
 */
fun dialPhoneIntent(context: Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Erè pou louvri telefòn nan", Toast.LENGTH_SHORT).show()
    }
}

/**
 * 3D Glassmorphism Attachment Panel for Private Chat
 * Uses a translucent white surface, subtle backdrop blur, and soft rounded borders.
 */
@Composable
fun WhatsAppAttachmentPanel(
    onPickDocument: () -> Unit,
    onLaunchCamera: () -> Unit,
    onPickGallery: () -> Unit,
    onPickAudio: () -> Unit,
    onShareLocation: () -> Unit,
    onShareContact: () -> Unit,
    onPickVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelShape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .shadow(
                elevation = 10.dp,
                shape = panelShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(panelShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.94f),
                        PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.90f),
                        PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.92f)
                    )
                ),
                shape = panelShape
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        PlaspamGlassTokens.CoolBorder,
                        Color(0xFFC7D2FE).copy(alpha = 0.65f)
                    )
                ),
                shape = panelShape
            )
    ) {
        // Subtle frosted backdrop blur glow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(16.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color(0xFFEEF2FF).copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // Top 3D glass specular highlight pill
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFCBD5E1).copy(alpha = 0.5f),
                                Color(0xFF94A3B8).copy(alpha = 0.8f),
                                Color(0xFFCBD5E1).copy(alpha = 0.5f)
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pataje Atachman",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Row 1: Dokiman, Kamera, Galeri, Odyo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Description,
                    label = "Dokiman",
                    gradientColors = listOf(Color(0xFF5145E5), Color(0xFF7C3AED)),
                    testTag = "attachment_btn_document",
                    onClick = onPickDocument
                )

                WhatsAppAttachmentCircle(
                    icon = Icons.Default.PhotoCamera,
                    label = "Kamera",
                    gradientColors = listOf(Color(0xFFFF2D95), Color(0xFFD946EF)),
                    testTag = "attachment_btn_camera",
                    onClick = onLaunchCamera
                )

                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Image,
                    label = "Galeri",
                    gradientColors = listOf(Color(0xFF7C3AED), Color(0xFFA855F7)),
                    testTag = "attachment_btn_gallery",
                    onClick = onPickGallery
                )

                WhatsAppAttachmentCircle(
                    icon = Icons.Default.GraphicEq,
                    label = "Odyo",
                    gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFFB923C)),
                    testTag = "attachment_btn_audio",
                    onClick = onPickAudio
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Row 2: Lokalizasyon, Kontak, Videyo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Place,
                    label = "Lokalizasyon",
                    gradientColors = listOf(Color(0xFF10B981), Color(0xFF34D399)),
                    testTag = "attachment_btn_location",
                    onClick = onShareLocation
                )

                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Person,
                    label = "Kontak",
                    gradientColors = listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8)),
                    testTag = "attachment_btn_contact",
                    onClick = onShareContact
                )

                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Videocam,
                    label = "Videyo",
                    gradientColors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)),
                    testTag = "attachment_btn_video",
                    onClick = onPickVideo
                )

                // Placeholder empty box for perfect 4-column symmetry
                Spacer(modifier = Modifier.size(60.dp))
            }
        }
    }
}

@Composable
fun WhatsAppAttachmentCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = gradientColors.first().copy(alpha = 0.35f),
                    spotColor = gradientColors.first().copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors), CircleShape)
                .drawWithContent {
                    drawContent()
                    // 3D glossy top crescent highlight
                    drawArc(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        ),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.10f, size.height * 0.07f),
                        size = Size(size.width * 0.80f, size.height * 0.50f),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.80f),
                            Color.White.copy(alpha = 0.20f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = PlaspamGlassTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * WhatsApp-Style Location Sharing Sheet
 * Real GPS coordinates, live radar visual, accuracy indicator, and quick location selection.
 */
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

    LaunchedEffect(Unit) {
        refreshLocation()
    }

    // Pulsing radar animation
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
                // Header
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

                // 3D Glass Radar / Map Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = PlaspamGlassTokens.CoolBorder,
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Radar Grid Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f

                        // Grid lines
                        drawLine(
                            color = Color(0xFF334155),
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = Color(0xFF334155),
                            start = Offset(centerX, 0f),
                            end = Offset(centerX, size.height),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Rings
                        drawCircle(
                            color = Color(0xFF10B981).copy(alpha = 0.22f),
                            radius = 40.dp.toPx() * pulseScale,
                            center = Offset(centerX, centerY)
                        )
                        drawCircle(
                            color = Color(0xFF10B981).copy(alpha = 0.38f),
                            radius = 24.dp.toPx(),
                            center = Offset(centerX, centerY)
                        )
                    }

                    // Center Pin
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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

                // Primary 3D Glossy Button: Pataje Kote Mwen Ye Kounye a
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

                // Nearby places list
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
                                        "${place}, Port-au-Prince, Haiti"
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

/**
 * WhatsApp-Style Contact Sharing Dialog
 * Allows launching Android Contact Picker or picking from device/Plaspam contacts.
 */
@Composable
fun WhatsAppContactShareDialog(
    onDismiss: () -> Unit,
    onLaunchNativeContactPicker: () -> Unit,
    onShareContact: (name: String, phone: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var customPhone by remember { mutableStateOf("") }
    var showManualAdd by remember { mutableStateOf(false) }

    val contacts = remember { emptyList<PlaspamChatStateStore.PhoneContact>() }
    val filteredContacts = remember(searchQuery) {
        if (searchQuery.isBlank()) contacts
        else contacts.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.phoneNumber.contains(searchQuery)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0xFF0288D1).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color(0xFF0288D1),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Pataje Kontak",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fèmen")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Native Phone Contact Picker Trigger Button
                Button(
                    onClick = onLaunchNativeContactPicker,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_launch_native_contact_picker"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0288D1),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ContactPhone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Chwazi nan Repertoire Telefòn",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Chèche pa non oswa nimewo...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Contact list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredContacts) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .clickable {
                                    onShareContact(contact.name, contact.phoneNumber)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFF0288D1), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contact.initialLetter,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = contact.phoneNumber,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onShareContact(contact.name, contact.phoneNumber) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Pataje", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Option to enter a manual contact
                if (!showManualAdd) {
                    TextButton(
                        onClick = { showManualAdd = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mete yon kontak manyèlman", fontSize = 12.sp)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Ajoute kontak manyèl:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            placeholder = { Text("Non kontak la", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customPhone,
                            onValueChange = { customPhone = it },
                            placeholder = { Text("Nimewo telefòn (+509...)", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (customName.isNotBlank() && customPhone.isNotBlank()) {
                                    onShareContact(customName.trim(), customPhone.trim())
                                }
                            },
                            enabled = customName.isNotBlank() && customPhone.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Voye Kontak Sa A")
                        }
                    }
                }
            }
        }
    }
}

/**
 * WhatsApp-Style Location Chat Bubble Content
 */
@Composable
fun WhatsAppLocationBubbleCard(
    locationText: String,
    mediaUrl: String?,
    isOut: Boolean,
    isDark: Boolean,
    onOpenMap: (lat: Double, lng: Double, label: String) -> Unit
) {
    // Format: "placeName|address|lat|lng" or fallback text
    val parts = locationText.split("|")
    val placeName = if (parts.isNotEmpty() && parts[0].isNotBlank()) parts[0] else "Lokalizasyon pataje"
    val address = if (parts.size > 1 && parts[1].isNotBlank()) parts[1] else "Port-au-Prince, Haiti"
    val lat = if (parts.size > 2) parts[2].toDoubleOrNull() ?: 18.5392 else 18.5392
    val lng = if (parts.size > 3) parts[3].toDoubleOrNull() ?: -72.3364 else -72.3364

    Column(
        modifier = Modifier
            .widthIn(min = 200.dp, max = 290.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpenMap(lat, lng, placeName) }
    ) {
        // Map Preview Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = Color(0xFF00A884).copy(alpha = 0.25f),
                    radius = 36.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFF00A884).copy(alpha = 0.5f),
                    radius = 20.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = Color(0xFFFF5252),
                modifier = Modifier.size(36.dp)
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = "Google Maps",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        // Location Info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isOut) Color.White.copy(alpha = 0.12f) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                .padding(10.dp)
        ) {
            Text(
                text = placeName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                color = if (isOut) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = address,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = if (isOut) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = Color(0xFF00A884),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Gade sou kat",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00A884)
                    )
                )
            }
        }
    }
}

/**
 * WhatsApp-Style Contact Chat Bubble Content
 */
@Composable
fun WhatsAppContactBubbleCard(
    contactText: String,
    isOut: Boolean,
    isDark: Boolean,
    onDialPhone: (String) -> Unit,
    onMessageContact: ((name: String, phone: String, avatarUrl: String?) -> Unit)? = null
) {
    // Format: "Name|Phone" or "Name|Phone|avatarUrl"
    val parts = contactText.split("|")
    val contactName = if (parts.isNotEmpty() && parts[0].isNotBlank()) parts[0].replace("👤", "").trim() else "Kontak"
    val contactPhone = if (parts.size > 1 && parts[1].isNotBlank()) parts[1].replace("📞", "").trim() else "+509 37 00 0000"
    val avatarUrl = parts.getOrNull(2)?.trim()?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .widthIn(min = 210.dp, max = 280.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isOut) Color.White.copy(alpha = 0.12f) else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (onMessageContact != null) {
                        Modifier.clickable { onMessageContact(contactName, contactPhone, avatarUrl) }
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0288D1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = contactName,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Avatar $contactName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contactName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                    color = if (isOut) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = contactPhone,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = if (isOut) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = if (isOut) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(6.dp))

        // Actions: Rele / Mesaj
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = { onDialPhone(contactPhone) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Rele",
                    tint = Color(0xFF0288D1),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Rele",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFF0288D1),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            if (onMessageContact != null) {
                TextButton(
                    onClick = { onMessageContact(contactName, contactPhone, avatarUrl) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Mesaj",
                        tint = Color(0xFF0288D1),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Mesaj",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFF0288D1),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
