package com.pixel.callreminderprototype.core.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationDistrictDetector @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun detectDistrict(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasLocationPermission()) {
                throw SecurityException("Location permission is required to detect your district.")
            }
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: throw IllegalStateException("Location service is unavailable.")

            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var bestLocation: Location? = null
            for (provider in providers) {
                val loc = try {
                    if (locationManager.isProviderEnabled(provider)) {
                        locationManager.getLastKnownLocation(provider)
                    } else null
                } catch (_: Exception) {
                    null
                }
                if (loc != null && (bestLocation == null || loc.time > bestLocation.time)) {
                    bestLocation = loc
                }
            }

            val location = bestLocation
                ?: throw IllegalStateException("Could not determine your current location. Enter your district manually.")

            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1).orEmpty()
            val address = addresses.firstOrNull()
                ?: throw IllegalStateException("Could not resolve district from coordinates.")

            val district = listOfNotNull(
                address.subAdminArea,
                address.locality,
                address.adminArea
            ).firstOrNull { it.isNotBlank() }?.trim()
                ?: throw IllegalStateException("District name unavailable for this location.")

            district
        }
    }
}
