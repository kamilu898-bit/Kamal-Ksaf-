package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppStrings
import com.example.ui.GuardActionFeedback
import com.example.ui.GuardDashboardModel
import com.example.ui.components.OfflineAndHonestyBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.formatAccuracy
import com.example.ui.components.formatCoordinates
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LostAlertContainer
import com.example.ui.theme.LostAlertCoral
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.SlateText
import com.example.ui.theme.VerifiedContainer
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    model: GuardDashboardModel,
    feedback: GuardActionFeedback,
    strings: AppStrings,
    onRefreshLocation: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onActivateLostMode: () -> Unit,
    onNavigateToFindPhone: () -> Unit,
    onNavigateToLostMode: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    modifier: Modifier = Modifier
) {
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

    val lastLoc = model.effectiveLastKnownLocation
    val liveLoc = model.currentLiveLocation
    val telemetry = model.telemetry
    val lostActive = model.effectiveLostModeActive

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero / MY DEVICE Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = MaterialTheme.shapes.large,
                color = NavySurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (lostActive) LostAlertCoral.copy(alpha = 0.7f) else CyanNeon.copy(alpha = 0.35f)
                )
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_security_hero),
                            contentDescription = strings.tagline,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            NavyVoid.copy(alpha = 0.94f),
                                            NavyBackground.copy(alpha = 0.75f),
                                            NavySurface.copy(alpha = 0.4f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(18.dp)
                        ) {
                            Text(
                                text = strings.myDeviceTitle.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanNeon
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = telemetry.deviceName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = IceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DeviceMetaMini(
                            icon = Icons.Filled.PhoneAndroid,
                            label = strings.osLabel,
                            value = telemetry.osVersion
                        )
                        DeviceMetaMini(
                            icon = Icons.Filled.BatteryChargingFull,
                            label = strings.batteryLabel,
                            value = "${telemetry.batteryPercent}%"
                        )
                        DeviceMetaMini(
                            icon = Icons.Filled.Security,
                            label = strings.ownerAccountLabel,
                            value = model.effectiveOwnerEmail.ifBlank { "—" },
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
        }

        // 2. LOCATION STATUS Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = MaterialTheme.shapes.large,
                color = NavySurface,
                border = BorderStroke(1.dp, NavyOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.locationStatusTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(
                            label = if (telemetry.online) strings.statusOnline else strings.statusOffline,
                            icon = if (telemetry.online) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                            tint = if (telemetry.online) VerifiedEmerald else WarningAmber,
                            containerColor = if (telemetry.online) VerifiedContainer else WarningContainer
                        )
                        StatusPill(
                            label = if (telemetry.gpsEnabled) strings.statusGpsOn else strings.statusGpsOff,
                            icon = if (telemetry.gpsEnabled) Icons.Filled.GpsFixed else Icons.Filled.GpsOff,
                            tint = if (telemetry.gpsEnabled) CyanNeon else WarningAmber,
                            containerColor = if (telemetry.gpsEnabled) CyanContainer else WarningContainer
                        )
                        StatusPill(
                            label = if (telemetry.locationPermissionGranted) {
                                strings.statusPermissionGranted
                            } else {
                                strings.statusPermissionNeeded
                            },
                            icon = if (telemetry.locationPermissionGranted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            tint = if (telemetry.locationPermissionGranted) VerifiedEmerald else LostAlertCoral,
                            containerColor = if (telemetry.locationPermissionGranted) VerifiedContainer else LostAlertContainer
                        )
                        StatusPill(
                            label = if (model.effectiveConsentEnabled) {
                                strings.statusConsentActive
                            } else {
                                strings.statusConsentPaused
                            },
                            icon = if (model.effectiveConsentEnabled) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                            tint = if (model.effectiveConsentEnabled) CyanNeon else SlateText,
                            containerColor = if (model.effectiveConsentEnabled) CyanContainer else NavySurfaceElevated
                        )
                    }
                }
            }
        }

        // 3. LOST PHONE MODE — Large Prominent "MY PHONE IS LOST" Button
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = MaterialTheme.shapes.large,
                color = if (lostActive) LostAlertContainer else NavySurface,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (lostActive) LostAlertCoral else LostAlertCoral.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = LostAlertCoral,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.lostPhoneModeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = IceWhite
                        )
                    }

                    Text(
                        text = if (lostActive) strings.lostModeActiveBanner else strings.lostModeInactiveSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (lostActive) IceWhite else SlateText
                    )

                    Button(
                        onClick = {
                            if (!lostActive) {
                                onActivateLostMode()
                            }
                            onNavigateToLostMode()
                        },
                        enabled = !feedback.isTogglingLostMode,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LostAlertCoral,
                            contentColor = IceWhite
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .testTag("my_phone_is_lost_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.myPhoneIsLostButton,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. CURRENT LOCATION & LAST KNOWN LOCATION Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = MaterialTheme.shapes.large,
                color = NavySurface,
                border = BorderStroke(1.dp, NavyOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                tint = CyanNeon,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.currentLocationTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite
                            )
                        }
                        if (liveLoc != null) {
                            Surface(
                                color = CyanContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = formatAccuracy(liveLoc.accuracyMeters),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanNeon,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (liveLoc != null) {
                        Text(
                            text = formatCoordinates(liveLoc.latitude, liveLoc.longitude),
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyanNeon
                        )
                        Text(
                            text = "${strings.lastUpdatedLabel}: ${formatTimestamp(liveLoc.updatedAtMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    } else {
                        Text(
                            text = strings.noLocationYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateText
                        )
                    }

                    HorizontalDivider(color = NavyOutline)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = SlateText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.lastKnownLocationTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = IceWhite
                        )
                    }

                    Text(
                        text = formatCoordinates(lastLoc?.latitude, lastLoc?.longitude),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (lastLoc != null) IceWhite else SlateText
                    )
                    Text(
                        text = "${strings.lastUpdatedLabel}: ${formatTimestamp(lastLoc?.updatedAtMillis)}",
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
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_refresh_location_button")
                        ) {
                            if (feedback.isRefreshingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = NavyVoid,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.refreshingLocation)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (telemetry.locationPermissionGranted) {
                                        strings.refreshLocation
                                    } else {
                                        strings.grantLocationPermission
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onNavigateToFindPhone,
                            border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_open_map_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.openMap)
                        }
                    }
                }
            }
        }

        // 5. FIND MY PHONE & SECURE MY PHONE Quick Action Cards
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.quickActionsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )

                QuickActionCard(
                    title = strings.findMyPhoneCardTitle,
                    description = strings.findMyPhoneCardDesc,
                    icon = Icons.Filled.Map,
                    accentColor = CyanNeon,
                    onClick = onNavigateToFindPhone,
                    testTag = "quick_action_find_phone"
                )

                QuickActionCard(
                    title = strings.secureMyPhoneCardTitle,
                    description = strings.secureMyPhoneCardDesc,
                    icon = Icons.Filled.Security,
                    accentColor = VerifiedEmerald,
                    onClick = onNavigateToSecurity,
                    testTag = "quick_action_secure_phone"
                )
            }
        }

        // 6. Offline / Powered-Off Honesty Card
        item {
            OfflineAndHonestyBanner(
                strings = strings,
                isOnline = telemetry.online,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
    }
}

@Composable
private fun DeviceMetaMini(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyanNeon,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateText
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = IceWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = NavySurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, NavyOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = title,
                tint = accentColor
            )
        }
    }
}
