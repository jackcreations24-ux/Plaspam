package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class PostComposerPickers(
    val galleryPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    val customThumbnailPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    val audioFilePickerLauncher: ManagedActivityResultLauncher<String, Uri?>
)

@Composable
internal fun rememberPostComposerPickers(
    context: Context,
    coroutineScope: CoroutineScope,
    getAttachedMediaType: () -> String,
    onMediaPicked: (localUri: String, isVideo: Boolean, isPortrait: Boolean) -> Unit,
    onThumbnailPicked: (localThumbUri: String) -> Unit,
    onAudioPicked: (localAudioUri: String, label: String) -> Unit
): PostComposerPickers {
    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: ""
            val isVid = mime.startsWith("video") || uri.toString().contains("video", ignoreCase = true)
            coroutineScope.launch {
                val localUriStr = withContext(Dispatchers.IO) {
                    copyPickerUriToInternalStorage(context, uri, isVid)
                }
                val detectedPortrait = if (isVid) {
                    withContext(Dispatchers.IO) { detectVideoOrientation(context, localUriStr) }
                } else false
                onMediaPicked(localUriStr, isVid, detectedPortrait)
                val toastMsg = if (detectedPortrait) {
                    "📱 Videyo pòtrè detekte: L ap pibliye sou Estati w otomatikman!"
                } else {
                    "Medya chwazi avèk siksè nan galeri a!"
                }
                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val customThumbnailPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val localThumbUri = withContext(Dispatchers.IO) {
                    copyPickerUriToInternalStorage(context, uri, false)
                }
                onThumbnailPicked(localThumbUri)
                val msg = if (getAttachedMediaType() == "AUDIO") {
                    "Kouvèti banyè odyo a enpòte avèk siksè!"
                } else {
                    "Minyati pèsonalize enpòte avèk siksè!"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val localAudioUri = withContext(Dispatchers.IO) {
                    copyAudioUriToInternalStorage(context, uri)
                }
                val seg = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "Fichye Odyo"
                onAudioPicked(localAudioUri, seg.ifBlank { "Fichye Odyo Enpòte" })
                Toast.makeText(context, "Fichye odyo enpòte avèk siksè!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    return remember(galleryPickerLauncher, customThumbnailPickerLauncher, audioFilePickerLauncher) {
        PostComposerPickers(
            galleryPickerLauncher = galleryPickerLauncher,
            customThumbnailPickerLauncher = customThumbnailPickerLauncher,
            audioFilePickerLauncher = audioFilePickerLauncher
        )
    }
}
