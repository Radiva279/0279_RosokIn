package com.example.rosokin.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class GpsCoordinate(
    val latitude: Double,
    val longitude: Double
)

sealed class LocationResult {
    data class Success(val coordinate: GpsCoordinate) : LocationResult()
    data class Error(val message: String) : LocationResult()
}

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentCoordinate(context: Context): LocationResult {
        if (!hasLocationPermission(context)) {
            return LocationResult.Error("Izin lokasi belum diberikan. Izinkan akses lokasi terlebih dahulu.")
        }
        if (!isLocationEnabled(context)) {
            return LocationResult.Error("GPS perangkat tidak aktif. Aktifkan Lokasi/GPS lalu coba lagi.")
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        return suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }

            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        if (cont.isActive) {
                            cont.resume(
                                LocationResult.Success(
                                    GpsCoordinate(location.latitude, location.longitude)
                                )
                            )
                        }
                    } else {
                        // Fallback ke lokasi terakhir tersimpan (berguna di emulator / dalam ruangan)
                        fusedClient.lastLocation
                            .addOnSuccessListener { last ->
                                if (cont.isActive) {
                                    if (last != null) {
                                        cont.resume(
                                            LocationResult.Success(
                                                GpsCoordinate(last.latitude, last.longitude)
                                            )
                                        )
                                    } else {
                                        cont.resume(
                                            LocationResult.Error(
                                                "Koordinat GPS belum terkunci. Pastikan titik lokasi emulator sudah diatur atau pindah ke area terbuka."
                                            )
                                        )
                                    }
                                }
                            }
                            .addOnFailureListener {
                                if (cont.isActive) {
                                    cont.resume(LocationResult.Error("Gagal membaca koordinat GPS."))
                                }
                            }
                    }
                }
                .addOnFailureListener { err ->
                    if (cont.isActive) {
                        cont.resume(
                            LocationResult.Error(
                                err.localizedMessage ?: "Gagal mengakses layanan lokasi perangkat."
                            )
                        )
                    }
                }
        }
    }

    /** Membuka koordinat penjemputan via Android Geo Intent (Google Maps) */
    fun openInMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String
    ): Boolean {
        val encodedLabel = Uri.encode(label.ifBlank { "Lokasi Penjemputan RosokIn" })
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            true
        } else {
            false
        }
    }
}