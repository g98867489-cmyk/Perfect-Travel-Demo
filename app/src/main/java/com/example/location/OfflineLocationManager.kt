package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.example.data.model.CityRecord
import com.example.data.model.GeoUtils
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class OfflineLocationManager(private val context: Context) {
  private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

  fun hasCoarsePermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED

  fun hasFinePermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED

  fun hasAnyLocationPermission(): Boolean = hasCoarsePermission() || hasFinePermission()

  @SuppressLint("MissingPermission")
  suspend fun fetchDeviceLocation(): Location? {
    if (!hasAnyLocationPermission()) return null

    // 1. Check cached lastLocation first (instant & works in airplane mode)
    val lastLoc =
      withTimeoutOrNull(1500L) {
        suspendCancellableCoroutine<Location?> { cont ->
          fusedClient.lastLocation
            .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
        }
      }
    if (lastLoc != null) return lastLoc

    // 2. Request a single fresh GPS/sensor fix with bounded timeout
    val priority =
      if (hasFinePermission()) Priority.PRIORITY_HIGH_ACCURACY
      else Priority.PRIORITY_BALANCED_POWER_ACCURACY

    return withTimeoutOrNull(4000L) {
      suspendCancellableCoroutine<Location?> { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        fusedClient.getCurrentLocation(priority, cts.token)
          .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
          .addOnFailureListener { if (cont.isActive) cont.resume(null) }
      }
    }
  }

  fun nearestCityLabel(lat: Double, lon: Double, cities: List<CityRecord>): String {
    val nearest = cities.minByOrNull { GeoUtils.haversineKm(lat, lon, it.latitude, it.longitude) }
    return if (nearest != null) {
      val distKm = GeoUtils.haversineKm(lat, lon, nearest.latitude, nearest.longitude)
      if (distKm < 60.0) "Near ${nearest.name}, ${nearest.state}" else "GPS (${String.format("%.2f", lat)}, ${String.format("%.2f", lon)})"
    } else {
      "GPS Location"
    }
  }
}
