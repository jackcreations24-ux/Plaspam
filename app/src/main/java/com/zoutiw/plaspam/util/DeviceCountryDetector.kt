package com.zoutiw.plaspam.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Resolves the user's country using coarse Android device location (when permitted)
 * and reverse geocoding, returning only the matched [CountryDialCode] — exact coordinates
 * are never persisted or transmitted.
 */
object DeviceCountryDetector {

    sealed class DetectionResult {
        data class Detected(val country: CountryDialCode) : DetectionResult()
        data object PermissionRequired : DetectionResult()
        data object Unavailable : DetectionResult()
    }

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun resolveCountryByIso(isoCode: String?): CountryDialCode? {
        val normalized = isoCode?.trim()?.uppercase(Locale.US).orEmpty()
        if (normalized.length != 2) return null
        return SUPPORTED_COUNTRIES.firstOrNull {
            it.isoCode.equals(normalized, ignoreCase = true)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCountryFromDeviceLocation(context: Context): DetectionResult = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission(context)) {
            return@withContext DetectionResult.PermissionRequired
        }

        // 1. Try coarse/network/passive Android LocationManager + Geocoder
        val isoFromLocation = runCatching {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val bestLocation = locationManager?.let { resolveBestCoarseLocation(it) }
            if (bestLocation != null && Geocoder.isPresent()) {
                reverseGeocodeCountryIso(context, bestLocation.latitude, bestLocation.longitude)
            } else {
                null
            }
        }.getOrNull()

        resolveCountryByIso(isoFromLocation)?.let {
            return@withContext DetectionResult.Detected(it)
        }

        // 2. Fallback to carrier network / SIM ISO country code (no GPS fix indoors/emulator)
        val isoFromTelephony = runCatching {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            tm?.networkCountryIso?.takeIf { it.isNotBlank() }
                ?: tm?.simCountryIso?.takeIf { it.isNotBlank() }
        }.getOrNull()

        resolveCountryByIso(isoFromTelephony)?.let {
            return@withContext DetectionResult.Detected(it)
        }

        // 3. Final graceful fallback to device locale country when coarse location is granted
        val isoFromLocale = runCatching {
            context.resources.configuration.locales[0]?.country
        }.getOrNull()

        resolveCountryByIso(isoFromLocale)?.let {
            return@withContext DetectionResult.Detected(it)
        }

        DetectionResult.Unavailable
    }

    @SuppressLint("MissingPermission")
    private fun resolveBestCoarseLocation(locationManager: LocationManager): Location? {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }

        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching {
                if (locationManager.allProviders.contains(provider)) {
                    locationManager.getLastKnownLocation(provider)
                } else {
                    null
                }
            }.getOrNull() ?: continue

            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best
    }

    private suspend fun reverseGeocodeCountryIso(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String? {
        val geocoder = Geocoder(context, Locale.US)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(4_000L) {
                suspendCancellableCoroutine { cont ->
                    try {
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) {
                                        cont.resume(addresses.firstOrNull()?.countryCode)
                                    }
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) {
                                        cont.resume(null)
                                    }
                                }
                            }
                        )
                    } catch (_: Throwable) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()?.countryCode
            }.getOrNull()
        }
    }
}
