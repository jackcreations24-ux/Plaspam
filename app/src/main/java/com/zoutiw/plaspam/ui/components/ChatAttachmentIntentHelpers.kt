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
import androidx.core.content.ContextCompat
import java.util.Locale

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

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.1f GB", gb)
}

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

    return if (phone.isNotBlank() || name != "Kontak") ContactInfo(name, phone) else null
}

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

    val finalLat = bestLocation?.latitude ?: 18.5392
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

fun openDocumentIntent(context: Context, uriString: String) {
    try {
        val clean = uriString.trim()
        if (clean.isBlank()) return
        val uri = Uri.parse(clean)
        val scheme = uri.scheme?.lowercase().orEmpty()
        val isAllowedScheme = scheme == "https" || scheme == "content"
        if (!isAllowedScheme) {
            Toast.makeText(context, "Chema dokiman sa a pa sipòte", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            if (scheme == "content") {
                setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                data = uri
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Pa gen aplikasyon ki ka louvri dokiman sa a", Toast.LENGTH_SHORT).show()
    }
}

fun openMapIntent(context: Context, lat: Double, lng: Double, label: String) {
    if (!lat.isFinite() || !lng.isFinite() || lat !in -90.0..90.0 || lng !in -180.0..180.0) {
        Toast.makeText(context, "Kowòdone lokalizasyon yo pa valab", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val safeLabel = label.trim().take(120)
        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(safeLabel)})")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(mapIntent)
    } catch (_: Exception) {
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

fun dialPhoneIntent(context: Context, phoneNumber: String) {
    val sanitizedNumber = phoneNumber.trim().filter { it.isDigit() || it in setOf('+', '*', '#', '-', ' ') }.trim()
    if (sanitizedNumber.count { it.isDigit() } < 3) {
        Toast.makeText(context, "Nimewo telefòn nan pa valab", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(sanitizedNumber)}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Erè pou louvri telefòn nan", Toast.LENGTH_SHORT).show()
    }
}
