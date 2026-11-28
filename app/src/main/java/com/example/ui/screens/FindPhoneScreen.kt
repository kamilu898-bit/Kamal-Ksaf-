package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.device.LocationAndSystemMonitor
import com.example.localization.AppStrings
import com.example.ui.GuardActionFeedback
import com.example.ui.GuardDashboardModel
import com.example.ui.components.OfflineAndHonestyBanner
import com.example.ui.components.TacticalRadarMapFallback
import com.example.ui.components.formatAccuracy
import com.example.ui.components.formatCoordinates
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.SlateText
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

private const val DARK_NAVY_MAP_STYLE_JSON = """
[
  {"elementType":"geometry","stylers":[{"color":"#071326"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#8ca6cc"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#061121"}]},
  {"featureType":"road","elementType":"geometry","stylers":[{"color":"#132b4f"}]},
  {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#1c4173"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#040b16"}]}
]
"""

@Composable
fun FindPhoneScreen(
    model: GuardDashboardModel,
    feedback: GuardActionFeedback,
    strings: AppStrings,
    onRefreshLocation: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telemetry = model.telemetry
    val displayLocation = model.effectiveLastKnownLocation
    val hasRealMapsKey = remember {
        BuildConfig.MAPS_API_KEY.isNotBlank() &&
            BuildConfig.MAPS_API_KEY != "YOUR_GOOGLE_MAPS_API_KEY"
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onPermissionResult(granted)
        if (granted) {
            onRefreshLocation()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.liveMapTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = IceWhite
            )
        }

        // Transparent Permission Rationale Card when not granted
        if (!telemetry.locationPermissionGranted) {
            item {
                Surface(
                    color = NavySurface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = CyanNeon
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.permissionRationaleTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite
                            )
                        }
                        Text(
                            text = strings.permissionRationaleBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateText
                        )
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanNeon,
                                contentColor = NavyVoid
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("grant_location_permission_button")
                        ) {
                            Text(strings.grantLocationPermission)
                        }
                    }
                }
            }
        }

        // GPS Disabled Prompt
        if (telemetry.locationPermissionGranted && !telemetry.gpsEnabled) {
            item {
                Surface(
                    color = WarningContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.enableGpsPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceWhite
                        )
                        OutlinedButton(
                            onClick = { LocationAndSystemMonitor.openDeviceLocationSettings(context) },
                            border = BorderStroke(1.dp, WarningAmber),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_location_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.openLocationSettings)
                        }
                    }
                }
            }
        }

        // Map Section: Live Google Maps when API key is configured, otherwise Tactical Radar Fallback
        item {
            if (hasRealMapsKey && telemetry.online) {
                val targetLatLng = if (displayLocation != null) {
                    LatLng(displayLocation.latitude, displayLocation.longitude)
                } else {
                    LatLng(9.0765, 7.3986) // Default camera center before first GPS fix
                }
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(
                        targetLatLng,
                        if (displayLocation != null) 15.5f else 5f
                    )
                }

                LaunchedEffect(displayLocation?.latitude, displayLocation?.longitude) {
                    if (displayLocation != null) {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(
                                LatLng(displayLocation.latitude, displayLocation.longitude),
                                15.5f
                            )
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .height(290.dp)
                ) {
                    GoogleMap(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.large),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(
                            isMyLocationEnabled = telemetry.locationPermissionGranted,
                            mapStyleOptions = MapStyleOptions(DARK_NAVY_MAP_STYLE_JSON)
                        ),
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = true,
                            myLocationButtonEnabled = telemetry.locationPermissionGranted
                        )
                    ) {
                        if (displayLocation != null) {
                            val pin = LatLng(displayLocation.latitude, displayLocation.longitude)
                            Marker(
                                state = MarkerState(position = pin),
                                title = strings.appTitle,
                                snippet = formatAccuracy(displayLocation.accuracyMeters)
                            )
                            Circle(
                                center = pin,
                                radius = displayLocation.accuracyMeters.coerceAtLeast(15.0),
                                fillColor = CyanNeon.copy(alpha = 0.18f),
                                strokeColor = CyanNeon,
                                strokeWidth = 3f
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalRadarMapFallback(
                        location = displayLocation,
                        lostModeActive = model.effectiveLostModeActive,
                        isOnline = telemetry.online,
                        strings = strings
                    )
                    if (!hasRealMapsKey) {
                        Surface(
                            color = CyanContainer.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = strings.mapsKeyNoticeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyanNeon
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.mapsKeyNoticeBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Telemetry Readout + Refresh + External Maps + Find Hub
        item {
            Surface(
                color = NavySurface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, NavyOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.GpsFixed,
                            contentDescription = null,
                            tint = CyanNeon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (model.currentLiveLocation != null) {
                                strings.currentLocationTitle
                            } else {
                                strings.lastKnownLocationTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite
                        )
                    }

                    Text(
                        text = "${strings.coordinatesLabel}: ${formatCoordinates(displayLocation?.latitude, displayLocation?.longitude)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CyanNeon
                    )
                    Text(
                        text = "${strings.accuracyLabel}: ${formatAccuracy(displayLocation?.accuracyMeters)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IceWhite
                    )
                    Text(
                        text = "${strings.lastUpdatedLabel}: ${formatTimestamp(displayLocation?.updatedAtMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (telemetry.locationPermissionGranted) {
                                    onRefreshLocation()
                                } else {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !feedback.isRefreshingLocation,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanNeon,
                                contentColor = NavyVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("find_phone_refresh_button")
                        ) {
                            if (feedback.isRefreshingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = NavyVoid,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (feedback.isRefreshingLocation) {
                                    strings.refreshingLocation
                                } else {
                                    strings.refreshLocation
                                }
                            )
                        }

                        if (displayLocation != null) {
                            OutlinedButton(
                                onClick = {
                                    LocationAndSystemMonitor.openLocationInGoogleMaps(
                                        context,
                                        displayLocation.latitude,
                                        displayLocation.longitude
                                    )
                                },
                                border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_external_google_maps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.openInGoogleMaps)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { LocationAndSystemMonitor.openGoogleFindHub(context) },
                        border = BorderStroke(1.dp, NavyOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IceWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("find_phone_open_find_hub_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = CyanNeon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.openGoogleFindHub)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Honest Offline & Powered-Off Banner
        item {
            OfflineAndHonestyBanner(
                strings = strings,
                isOnline = telemetry.online,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
    }
}
