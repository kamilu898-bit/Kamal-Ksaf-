package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    HA("HA", "Hausa")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class DeviceGuardProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val osVersion: String = "",
    val ownerEmail: String = "",
    val consentEnabled: Boolean = false,
    val lostModeActive: Boolean = false,
    val lastLatitude: Double? = null,
    val lastLongitude: Double? = null,
    val lastAccuracyMeters: Double? = null,
    val lastLocationUpdatedAtMillis: Long? = null,
    val lastNetworkStatus: String = "ONLINE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LocationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceId: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracyMeters: Double = 0.0,
    val source: String = "MANUAL_REFRESH",
    val recordedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class LocalLocationSnapshot(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double,
    val updatedAtMillis: Long
)

data class DeviceTelemetry(
    val deviceName: String = "",
    val osVersion: String = "",
    val batteryPercent: Int = 100,
    val online: Boolean = true,
    val gpsEnabled: Boolean = true,
    val locationPermissionGranted: Boolean = false
)
