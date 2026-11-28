package com.example.ui

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CachedGuardPrefs
import com.example.data.GuardPreferences
import com.example.data.GuardRepository
import com.example.device.LocationAndSystemMonitor
import com.example.model.AppLanguage
import com.example.model.DeviceGuardProfile
import com.example.model.DeviceTelemetry
import com.example.model.LocalLocationSnapshot
import com.example.model.LocationLog
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GuardActionFeedback(
    val isRefreshingLocation: Boolean = false,
    val isSavingSettings: Boolean = false,
    val isTogglingLostMode: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

data class GuardDashboardModel(
    val profile: DeviceGuardProfile?,
    val cachedPrefs: CachedGuardPrefs,
    val telemetry: DeviceTelemetry,
    val currentLiveLocation: LocalLocationSnapshot?
) {
    val effectiveLastKnownLocation: LocalLocationSnapshot?
        get() {
            val cloudLat = profile?.lastLatitude
            val cloudLng = profile?.lastLongitude
            val cloudAcc = profile?.lastAccuracyMeters
            val cloudTime = profile?.lastLocationUpdatedAtMillis
            val cloudSnap = if (cloudLat != null && cloudLng != null && cloudTime != null) {
                LocalLocationSnapshot(
                    latitude = cloudLat,
                    longitude = cloudLng,
                    accuracyMeters = cloudAcc ?: 0.0,
                    updatedAtMillis = cloudTime
                )
            } else null

            val localSnap = cachedPrefs.lastLocation
            return when {
                currentLiveLocation != null -> currentLiveLocation
                cloudSnap != null && localSnap != null ->
                    if (cloudSnap.updatedAtMillis >= localSnap.updatedAtMillis) cloudSnap else localSnap
                cloudSnap != null -> cloudSnap
                else -> localSnap
            }
        }

    val effectiveLostModeActive: Boolean
        get() = profile?.lostModeActive ?: cachedPrefs.lostModeActive

    val effectiveConsentEnabled: Boolean
        get() = profile?.consentEnabled ?: cachedPrefs.consentEnabled

    val effectiveOwnerEmail: String
        get() = profile?.ownerEmail?.takeIf { it.isNotBlank() } ?: cachedPrefs.ownerEmail
}

class GuardViewModel(
    private val repository: GuardRepository,
    private val preferences: GuardPreferences,
    private val monitor: LocationAndSystemMonitor,
    private val currentUserId: String,
    private val currentUserEmail: String
) : ViewModel() {

    private companion object {
        const val TAG = "GuardViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val _telemetry = MutableStateFlow(monitor.getDeviceTelemetrySnapshot())
    private val _liveLocation = MutableStateFlow<LocalLocationSnapshot?>(null)
    private val _actionFeedback = MutableStateFlow(GuardActionFeedback())
    val actionFeedback: StateFlow<GuardActionFeedback> = _actionFeedback.asStateFlow()

    val language: StateFlow<AppLanguage> = preferences.prefsFlow
        .map { it.language }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppLanguage.EN
        )

    private val profileFlow: StateFlow<UiState<DeviceGuardProfile?>> =
        repository.observeDeviceProfile(currentUserId)
            .map<DeviceGuardProfile?, UiState<DeviceGuardProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing device profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load device profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val locationLogsState: StateFlow<UiState<List<LocationLog>>> =
        repository.observeLocationLogs(currentUserId)
            .map<List<LocationLog>, UiState<List<LocationLog>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing location logs", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to observe check-in logs"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val dashboardState: StateFlow<UiState<GuardDashboardModel>> = combine(
        profileFlow,
        preferences.prefsFlow,
        _telemetry,
        _liveLocation
    ) { profileUi, prefs, telemetry, liveLoc ->
        when (profileUi) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> {
                // If offline or transient error, still surface cached local state if available
                UiState.Success(
                    GuardDashboardModel(
                        profile = null,
                        cachedPrefs = prefs,
                        telemetry = telemetry,
                        currentLiveLocation = liveLoc
                    )
                )
            }
            is UiState.Success -> {
                UiState.Success(
                    GuardDashboardModel(
                        profile = profileUi.data,
                        cachedPrefs = prefs,
                        telemetry = telemetry,
                        currentLiveLocation = liveLoc
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    init {
        viewModelScope.launch {
            monitor.observeOnlineStatus().collect { online ->
                _telemetry.value = monitor.getDeviceTelemetrySnapshot().copy(online = online)
            }
        }
        viewModelScope.launch {
            val snapshot = monitor.getDeviceTelemetrySnapshot()
            _telemetry.value = snapshot
            repository.ensureDeviceProfile(
                userId = currentUserId,
                deviceName = snapshot.deviceName,
                osVersion = snapshot.osVersion,
                defaultEmail = currentUserEmail,
                networkStatus = if (snapshot.online) "ONLINE" else "OFFLINE"
            )
            // If permission & consent are already active, perform a battery-efficient foreground check
            if (snapshot.locationPermissionGranted && snapshot.gpsEnabled) {
                captureLocation(highAccuracy = false, source = "FOREGROUND_SYNC", userInitiated = false)
            }
        }
    }

    fun refreshSystemTelemetry() {
        _telemetry.value = monitor.getDeviceTelemetrySnapshot()
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            preferences.setLanguage(lang)
        }
    }

    fun refreshLiveLocation(source: String = "MANUAL_REFRESH") {
        viewModelScope.launch {
            captureLocation(highAccuracy = true, source = source, userInitiated = true)
        }
    }

    private suspend fun captureLocation(
        highAccuracy: Boolean,
        source: String,
        userInitiated: Boolean
    ) {
        val currentTelemetry = monitor.getDeviceTelemetrySnapshot()
        _telemetry.value = currentTelemetry
        if (!currentTelemetry.locationPermissionGranted || !currentTelemetry.gpsEnabled) {
            return
        }
        if (userInitiated) {
            _actionFeedback.update { it.copy(isRefreshingLocation = true, message = null, isError = false) }
        }
        val location = monitor.fetchCurrentOrLastLocation(highAccuracy = highAccuracy)
        if (location != null) {
            val timestampMs = if (location.time > 0L) location.time else System.currentTimeMillis()
            val snapshot = LocalLocationSnapshot(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracyMeters = location.accuracy.toDouble(),
                updatedAtMillis = timestampMs
            )
            _liveLocation.value = snapshot
            preferences.saveLastKnownLocation(snapshot)

            val dash = (dashboardState.value as? UiState.Success)?.data
            val hasConsent = dash?.effectiveConsentEnabled ?: false
            if (hasConsent) {
                val res = repository.syncLocationTelemetry(
                    userId = currentUserId,
                    deviceName = currentTelemetry.deviceName,
                    osVersion = currentTelemetry.osVersion,
                    latitude = snapshot.latitude,
                    longitude = snapshot.longitude,
                    accuracyMeters = snapshot.accuracyMeters,
                    recordedAtMillis = snapshot.updatedAtMillis,
                    networkStatus = if (currentTelemetry.online) "ONLINE" else "OFFLINE",
                    source = source,
                    appendHistoryLog = userInitiated
                )
                if (res.isFailure && userInitiated) {
                    _actionFeedback.update {
                        it.copy(
                            isRefreshingLocation = false,
                            message = res.exceptionOrNull()?.localizedMessage,
                            isError = true
                        )
                    }
                    return
                }
            }
        }
        if (userInitiated) {
            _actionFeedback.update { it.copy(isRefreshingLocation = false) }
        }
    }

    fun toggleLostPhoneMode(active: Boolean) {
        viewModelScope.launch {
            _actionFeedback.update { it.copy(isTogglingLostMode = true, message = null, isError = false) }
            preferences.saveLostMode(active)
            val result = repository.setLostMode(currentUserId, active)
            if (active && monitor.hasLocationPermission() && monitor.isGpsEnabled()) {
                captureLocation(highAccuracy = true, source = "LOST_MODE_CHECK", userInitiated = false)
            }
            _actionFeedback.update {
                it.copy(
                    isTogglingLostMode = false,
                    message = result.exceptionOrNull()?.localizedMessage,
                    isError = result.isFailure
                )
            }
        }
    }

    fun saveOwnerSettings(email: String, consentEnabled: Boolean, successMessage: String, invalidEmailMessage: String) {
        val trimmed = email.trim()
        if (trimmed.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            _actionFeedback.update { it.copy(message = invalidEmailMessage, isError = true) }
            return
        }
        viewModelScope.launch {
            _actionFeedback.update { it.copy(isSavingSettings = true, message = null, isError = false) }
            preferences.saveOwnerSettings(trimmed, consentEnabled)
            val result = repository.updateOwnerSharingSettings(currentUserId, trimmed, consentEnabled)
            if (result.isSuccess && consentEnabled && monitor.hasLocationPermission() && monitor.isGpsEnabled()) {
                captureLocation(highAccuracy = true, source = "FOREGROUND_SYNC", userInitiated = false)
            }
            _actionFeedback.update {
                it.copy(
                    isSavingSettings = false,
                    message = if (result.isSuccess) successMessage else result.exceptionOrNull()?.localizedMessage,
                    isError = result.isFailure
                )
            }
        }
    }

    fun clearLocationHistory() {
        viewModelScope.launch {
            repository.clearLocationHistory(currentUserId)
        }
    }

    fun clearFeedbackMessage() {
        _actionFeedback.update { it.copy(message = null, isError = false) }
    }
}
