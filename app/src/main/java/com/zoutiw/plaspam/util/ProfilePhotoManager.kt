package com.zoutiw.plaspam.util

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import java.io.File
import java.io.FileOutputStream

/**
 * Unified Profile Photo Manager for Plaspam.
 * Works identically for users authenticated via Google Sign-In or Phone Number (SMS OTP),
 * persisting picked gallery images and camera captures into app-internal storage so URIs
 * never expire across app restarts or cause conflicts between auth providers.
 */
object ProfilePhotoManager {

    const val DEFAULT_AVATAR_URL = ""

    /**
     * Copies a `content://` URI from the Android Photo Picker into `filesDir/profile_photos`
     * so that read permissions never expire across app restarts.
     */
    fun persistPickedUriToInternalStorage(
        context: Context,
        sourceUri: Uri,
        uid: String?
    ): String {
        val rawUriString = sourceUri.toString()
        if (rawUriString.startsWith("http://") || rawUriString.startsWith("https://") || rawUriString.startsWith("file://")) {
            return rawUriString
        }
        return try {
            val safeUid = (uid ?: "user").replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(36)
            val dir = File(context.filesDir, "profile_photos").apply {
                if (!exists()) mkdirs()
            }
            val destFile = File(dir, "avatar_${safeUid}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                Uri.fromFile(destFile).toString()
            } else {
                rawUriString
            }
        } catch (_: Exception) {
            rawUriString
        }
    }

    /**
     * Persists a camera-captured [Bitmap] into `filesDir/profile_photos` and returns its `file://` URI.
     */
    fun persistCapturedBitmapToInternalStorage(
        context: Context,
        bitmap: Bitmap,
        uid: String?
    ): String {
        return try {
            val safeUid = (uid ?: "user").replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(36)
            val dir = File(context.filesDir, "profile_photos").apply {
                if (!exists()) mkdirs()
            }
            val destFile = File(dir, "camera_${safeUid}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
            }
            if (destFile.exists() && destFile.length() > 0L) {
                Uri.fromFile(destFile).toString()
            } else {
                DEFAULT_AVATAR_URL
            }
        } catch (_: Exception) {
            DEFAULT_AVATAR_URL
        }
    }

    fun resolveDisplayAvatar(photoUrl: String?): String {
        return photoUrl?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_AVATAR_URL
    }
}

/**
 * Reusable 3D-styled Profile Photo Setup Bottom Sheet.
 * Provides identical functionality for Google Sign-In and Phone Sign-In users:
 * 1. Choose from Gallery (Android Photo Picker `PickVisualMedia`) with direct option to edit in Image Laboratory
 * 2. Take a Photo with Camera (`TakePicturePreview`)
 * 3. Remove / Reset Photo
 */
@Composable
fun ProfilePhotoSetupSheet(
    currentPhotoUrl: String,
    currentUid: String?,
    onPhotoSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenImageLaboratory: ((Uri) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraPermissionNotice by remember { mutableStateOf<String?>(null) }
    var hasPromptedCamera by remember { mutableStateOf(false) }
    var isCameraPermanentlyDenied by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)
            ) {
                cameraPermissionNotice = null
                isCameraPermanentlyDenied = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val persisted = ProfilePhotoManager.persistPickedUriToInternalStorage(
                context = context,
                sourceUri = uri,
                uid = currentUid
            )
            val fileUri = Uri.parse(persisted)
            if (onOpenImageLaboratory != null) {
                onOpenImageLaboratory(fileUri)
                onDismiss()
            } else {
                onPhotoSelected(persisted)
                onDismiss()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val persisted = ProfilePhotoManager.persistCapturedBitmapToInternalStorage(
                context = context,
                bitmap = bitmap,
                uid = currentUid
            )
            val fileUri = Uri.parse(persisted)
            if (onOpenImageLaboratory != null) {
                onOpenImageLaboratory(fileUri)
                onDismiss()
            } else {
                onPhotoSelected(persisted)
                onDismiss()
            }
        }
    }

    val launchCameraCaptureSafely: () -> Unit = {
        try {
            cameraPermissionNotice = null
            cameraLauncher.launch(null)
        } catch (_: SecurityException) {
            cameraPermissionNotice = "Otorizasyon kamera nesesè pou pran foto pwofil."
        } catch (_: Exception) {
            cameraPermissionNotice = "Kamera pa disponib sou aparèy sa a."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isCameraPermanentlyDenied = false
            launchCameraCaptureSafely()
        } else {
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.CAMERA,
                hasPromptedBefore = hasPromptedCamera
            )
            isCameraPermanentlyDenied = permanentlyDenied
            cameraPermissionNotice = if (permanentlyDenied) {
                "Otorizasyon kamera bloke. Ouvè Paramèt pou aktive l."
            } else {
                "Otorizasyon kamera refize. Ou dwe aksepte l pou pran yon foto pwofil."
            }
        }
    }

    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.72f else 0.6f))
            .clickable { onDismiss() }
            .testTag("profile_photo_setup_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = PlaspamGlassTokens.PrimaryBackground,
            tonalElevation = if (isDark) 0.dp else 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PlaspamGlassTokens.CoolBorder)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                    shadowColor = Color(0x447C3AED)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = "Konfigire Foto Pwofil",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                            .clickable { onDismiss() }
                            .testTag("close_photo_setup_sheet_btn"),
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

                Spacer(modifier = Modifier.height(16.dp))

                // 3D Live Preview Orb of Current Avatar
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .plaspam3DGlassOrb(elevation = 6.dp, isActive = true)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    PlaspamGlassTokens.PrimaryIndigo,
                                    PlaspamGlassTokens.SecondaryViolet
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ProfilePhotoManager.resolveDisplayAvatar(currentPhotoUrl),
                        contentDescription = " Apèsi Foto Pwofil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary Action Buttons Row: Gallery & Camera (3D Styled)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Gallery Picker Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 16.dp,
                                elevation = 5.dp,
                                gradient = Brush.horizontalGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.PrimaryIndigo,
                                        PlaspamGlassTokens.SecondaryViolet
                                    )
                                ),
                                shadowColor = Color(0x445145E5)
                            )
                            .clickable {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("photo_sheet_gallery_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Galri Foto",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }

                    // 2. Camera Capture Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 3.dp)
                            .clickable {
                                if (RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)) {
                                    launchCameraCaptureSafely()
                                } else if (isCameraPermanentlyDenied) {
                                    RuntimePermissionUtils.openAppPermissionSettings(context)
                                } else {
                                    hasPromptedCamera = true
                                    try {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    } catch (_: Exception) {
                                        cameraPermissionNotice = "Otorizasyon kamera nesesè pou pran foto pwofil."
                                    }
                                }
                            }
                            .testTag("photo_sheet_camera_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Kamera",
                                color = PlaspamGlassTokens.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }

                val camNotice = cameraPermissionNotice
                if (!camNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("profile_photo_camera_permission_notice")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = camNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (isCameraPermanentlyDenied) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Paramèt",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { RuntimePermissionUtils.openAppPermissionSettings(context) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (currentPhotoUrl.isNotBlank() && currentPhotoUrl != ProfilePhotoManager.DEFAULT_AVATAR_URL) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF3F1219) else Color(0xFFFEF2F2))
                            .border(
                                1.dp,
                                if (isDark) Color(0xFFEF4444).copy(alpha = 0.55f) else Color(0xFFFECACA),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                onPhotoSelected(ProfilePhotoManager.DEFAULT_AVATAR_URL)
                                onDismiss()
                            }
                            .testTag("photo_sheet_remove_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Retire foto pwofil la",
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
