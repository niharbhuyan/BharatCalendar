package com.example.data.holidays

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

sealed interface LocationDetectionResult {
    data class DetectedInIndia(
        val state: IndianState,
        val locality: String?,
        val latitude: Double,
        val longitude: Double
    ) : LocationDetectionResult

    data class OutsideIndia(
        val countryName: String?,
        val locality: String?,
        val latitude: Double,
        val longitude: Double
    ) : LocationDetectionResult

    data class Unavailable(val reason: String) : LocationDetectionResult
}

/**
 * Real Android FusedLocationProviderClient + Geocoder state detector.
 * Requires ACCESS_COARSE_LOCATION or ACCESS_FINE_LOCATION granted at runtime.
 */
class LocationStateDetector(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission")
    suspend fun detectUserState(): LocationDetectionResult {
        return try {
            val location = getCurrentOrLastLocation()
                ?: return LocationDetectionResult.Unavailable(
                    "Unable to acquire a GPS fix right now. Ensure device location is enabled or pick your state manually."
                )

            val address = reverseGeocode(location.latitude, location.longitude)
            val countryCode = address?.countryCode
            val adminArea = address?.adminArea
            val locality = address?.locality ?: address?.subAdminArea

            // 1. Direct Geocoder match against Indian state/UT names
            val matchedByName = IndianState.fromAdminArea(adminArea)
            if (matchedByName != null) {
                return LocationDetectionResult.DetectedInIndia(
                    state = matchedByName,
                    locality = locality,
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            }

            // 2. Coordinate bounding-box fallback when inside India (e.g. offline Geocoder)
            val matchedByCoords = IndianState.resolveFromIndianCoordinates(
                location.latitude,
                location.longitude
            )
            if (matchedByCoords != null && (countryCode == null || countryCode.equals("IN", ignoreCase = true))) {
                return LocationDetectionResult.DetectedInIndia(
                    state = matchedByCoords,
                    locality = locality,
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            }

            // 3. Real location outside India (never fabricate an Indian state)
            LocationDetectionResult.OutsideIndia(
                countryName = address?.countryName ?: countryCode,
                locality = locality ?: adminArea,
                latitude = location.latitude,
                longitude = location.longitude
            )
        } catch (e: SecurityException) {
            Log.w(TAG, "Location permission missing", e)
            LocationDetectionResult.Unavailable("Location permission was denied.")
        } catch (e: Exception) {
            Log.e(TAG, "Location detection failed", e)
            LocationDetectionResult.Unavailable(e.localizedMessage ?: "Location detection failed.")
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentOrLastLocation(): Location? {
        val cts = CancellationTokenSource()
        val fresh = withTimeoutOrNull(8_000L) {
            try {
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
            } catch (_: Exception) {
                null
            }
        }
        cts.cancel()
        if (fresh != null) return fresh
        return try {
            fusedClient.lastLocation.await()
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): Address? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val geocoder = Geocoder(context.applicationContext, Locale.ENGLISH)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(5_000L) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (cont.isActive) cont.resume(addresses.firstOrNull())
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(null)
                            }
                        })
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Geocoder lookup failed", e)
            null
        }
    }

    private companion object {
        const val TAG = "LocationStateDetector"
    }
}
