package com.example.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.model.DeviceTelemetry
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Locale

class LocationAndSystemMonitor(private val context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val batteryManager =
        appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGpsEnabled(): Boolean {
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }

    fun isCurrentlyOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun observeOnlineStatus(): Flow<Boolean> = callbackFlow {
        trySend(isCurrentlyOnline())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(isCurrentlyOnline())
            }

            override fun onLost(network: Network) {
                trySend(isCurrentlyOnline())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                )
            }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }

    fun getDeviceTelemetrySnapshot(): DeviceTelemetry {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val model = Build.MODEL
        val fullName = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }
        val batteryPct = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            .takeIf { it in 0..100 } ?: 100

        return DeviceTelemetry(
            deviceName = fullName,
            osVersion = "Android ${Build.VERSION.RELEASE}",
            batteryPercent = batteryPct,
            online = isCurrentlyOnline(),
            gpsEnabled = isGpsEnabled(),
            locationPermissionGranted = hasLocationPermission()
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentOrLastLocation(highAccuracy: Boolean): Location? {
        if (!hasLocationPermission()) return null
        val priority = if (highAccuracy) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        return try {
            val tokenSource = CancellationTokenSource()
            val current = fusedClient.getCurrentLocation(priority, tokenSource.token).await()
            current ?: fusedClient.lastLocation.await()
        } catch (_: Exception) {
            try {
                fusedClient.lastLocation.await()
            } catch (_: Exception) {
                null
            }
        }
    }

    companion object {
        const val GOOGLE_FIND_HUB_URL = "https://www.google.com/android/find/"
        const val GOOGLE_ACCOUNT_SECURITY_URL = "https://myaccount.google.com/security"

        fun openGoogleFindHub(context: Context) {
            openWebUrl(context, GOOGLE_FIND_HUB_URL)
        }

        fun openGoogleAccountSecurity(context: Context) {
            openWebUrl(context, GOOGLE_ACCOUNT_SECURITY_URL)
        }

        fun openLocationInGoogleMaps(context: Context, lat: Double, lng: Double) {
            val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(KSAF%20Phone%20Guard)")
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(mapIntent)
            } catch (_: Exception) {
                openWebUrl(context, "https://maps.google.com/?q=$lat,$lng")
            }
        }

        fun openDeviceSecuritySettings(context: Context) {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }

        fun openDeviceLocationSettings(context: Context) {
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }

        fun openDialer(context: Context, number: String = "") {
            val uri = if (number.isNotBlank()) {
                Uri.parse("tel:${Uri.encode(number)}")
            } else {
                Uri.parse("tel:")
            }
            val intent = Intent(Intent.ACTION_DIAL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                // Ignore if no dialer app exists on tablet
            }
        }

        fun composeLocationEmail(
            context: Context,
            ownerEmail: String,
            lat: Double,
            lng: Double,
            accuracyMeters: Double,
            formattedTime: String,
            isHausa: Boolean
        ) {
            val subject = if (isHausa) {
                "KSAF Phone Guard: Wurin Wayata na Karshe"
            } else {
                "KSAF Phone Guard: My Device Last Known Location"
            }
            val mapsLink = "https://maps.google.com/?q=$lat,$lng"
            val body = if (isHausa) {
                "Wurin waya na karshe da aka dauka da izini:\n" +
                    "Lambobin GPS: $lat, $lng\n" +
                    "Daidaito: ±${String.format(Locale.US, "%.1f", accuracyMeters)} m\n" +
                    "Lokaci: $formattedTime\n" +
                    "Taswirar Google Maps: $mapsLink\n\n" +
                    "Shafin Google Find Hub: $GOOGLE_FIND_HUB_URL\n" +
                    "— KSAF PHONE GUARD (HAUSA AI)"
            } else {
                "Authorized device location snapshot:\n" +
                    "Coordinates: $lat, $lng\n" +
                    "Accuracy: ±${String.format(Locale.US, "%.1f", accuracyMeters)} m\n" +
                    "Timestamp: $formattedTime\n" +
                    "Google Maps: $mapsLink\n\n" +
                    "Google Find Hub: $GOOGLE_FIND_HUB_URL\n" +
                    "— KSAF PHONE GUARD (HAUSA AI)"
            }
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                if (ownerEmail.isNotBlank()) {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(ownerEmail))
                }
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                // Ignore if no email client installed
            }
        }

        private fun openWebUrl(context: Context, url: String) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                // Ignore if no browser available
            }
        }
    }
}
