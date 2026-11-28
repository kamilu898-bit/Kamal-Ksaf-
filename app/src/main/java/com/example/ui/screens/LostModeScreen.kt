package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.device.LocationAndSystemMonitor
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.LocationLog
import com.example.model.UiState
import com.example.ui.GuardActionFeedback
import com.example.ui.GuardDashboardModel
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

@Composable
fun LostModeScreen(
    model: GuardDashboardModel,
    logsState: UiState<List<LocationLog>>,
    feedback: GuardActionFeedback,
    language: AppLanguage,
    strings: AppStrings,
    onToggleLostMode: (Boolean) -> Unit,
    onSaveOwnerSettings: (String, Boolean) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lostActive = model.effectiveLostModeActive
    val lastLoc = model.effectiveLastKnownLocation

    var emailInput by rememberSaveable { mutableStateOf(model.effectiveOwnerEmail) }
    var consentInput by rememberSaveable { mutableStateOf(model.effectiveConsentEnabled) }
    var initializedFromProfile by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(model.profile?.ownerEmail, model.profile?.consentEnabled) {
        if (!initializedFromProfile && model.profile != null) {
            emailInput = model.profile.ownerEmail
            consentInput = model.profile.consentEnabled
            initializedFromProfile = true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Lost Phone Mode Header & Action
        item {
            Surface(
                color = if (lostActive) LostAlertContainer else NavySurface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (lostActive) LostAlertCoral else NavyOutline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (lostActive) LostAlertCoral else CyanNeon
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.lostPhoneModeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = IceWhite
                        )
                    }

                    Text(
                        text = if (lostActive) strings.lostModeActiveBanner else strings.lostModeInactiveSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (lostActive) IceWhite else SlateText
                    )

                    if (!lostActive) {
                        Button(
                            onClick = { onToggleLostMode(true) },
                            enabled = !feedback.isTogglingLostMode,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LostAlertCoral,
                                contentColor = IceWhite
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("lost_mode_activate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.myPhoneIsLostButton,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = { onToggleLostMode(false) },
                            enabled = !feedback.isTogglingLostMode,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerifiedEmerald,
                                contentColor = NavyVoid
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("lost_mode_deactivate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.exitLostModeButton,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    HorizontalDivider(color = NavyOutline)

                    // Last Known Location + Date/Time
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = CyanNeon,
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
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanNeon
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
                            onClick = { LocationAndSystemMonitor.openGoogleFindHub(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanNeon,
                                contentColor = NavyVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("lost_mode_find_hub_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.openGoogleFindHub)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Device Recovery Guide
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.recoveryStepsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                    RecoveryGuideStep(strings.recoveryStep1Title, strings.recoveryStep1Desc)
                    RecoveryGuideStep(strings.recoveryStep2Title, strings.recoveryStep2Desc)
                    RecoveryGuideStep(strings.recoveryStep3Title, strings.recoveryStep3Desc)
                }
            }
        }

        // 3. Location Sharing & Explicit Owner Consent
        item {
            Surface(
                color = NavySurface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ShareLocation,
                            contentDescription = null,
                            tint = CyanNeon
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.locationSharingTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite
                        )
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text(strings.ownerEmailLabel) },
                        placeholder = { Text(strings.ownerEmailHint) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = NavyOutline,
                            focusedLabelColor = CyanNeon,
                            unfocusedLabelColor = SlateText,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_email_input")
                    )

                    Surface(
                        color = NavySurfaceElevated,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.consentToggleTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IceWhite
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = strings.consentToggleDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = consentInput,
                                onCheckedChange = { consentInput = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NavyVoid,
                                    checkedTrackColor = CyanNeon,
                                    uncheckedThumbColor = SlateText,
                                    uncheckedTrackColor = NavyVoid
                                ),
                                modifier = Modifier.testTag("explicit_consent_switch")
                            )
                        }
                    }

                    if (feedback.message != null) {
                        Surface(
                            color = if (feedback.isError) LostAlertContainer else VerifiedContainer,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(
                                1.dp,
                                if (feedback.isError) LostAlertCoral else VerifiedEmerald
                            )
                        ) {
                            Text(
                                text = feedback.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (feedback.isError) LostAlertCoral else VerifiedEmerald,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { onSaveOwnerSettings(emailInput, consentInput) },
                        enabled = !feedback.isSavingSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanNeon,
                            contentColor = NavyVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_owner_settings_button")
                    ) {
                        if (feedback.isSavingSettings) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = NavyVoid,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(strings.saveSharingSettings)
                    }

                    if (lastLoc != null && consentInput) {
                        OutlinedButton(
                            onClick = {
                                LocationAndSystemMonitor.composeLocationEmail(
                                    context = context,
                                    ownerEmail = emailInput.trim(),
                                    lat = lastLoc.latitude,
                                    lng = lastLoc.longitude,
                                    accuracyMeters = lastLoc.accuracyMeters,
                                    formattedTime = formatTimestamp(lastLoc.updatedAtMillis),
                                    isHausa = language == AppLanguage.HA
                                )
                            },
                            border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("email_last_location_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.emailLastLocationButton)
                        }
                    }
                }
            }
        }

        // 4. Owner Check-In History
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.checkInHistoryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                }
                if (logsState is UiState.Success && logsState.data.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_location_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = null,
                            tint = SlateText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.clearHistoryButton, color = SlateText)
                    }
                }
            }
        }

        when (logsState) {
            is UiState.Loading -> {
                item {
                    CircularProgressIndicator(color = CyanNeon, modifier = Modifier.size(24.dp))
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = logsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = LostAlertCoral
                    )
                }
            }
            is UiState.Success -> {
                if (logsState.data.isEmpty()) {
                    item {
                        Surface(
                            color = NavySurface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, NavyOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                        ) {
                            Text(
                                text = strings.noHistoryYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateText,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(logsState.data, key = { it.id }) { log ->
                        Surface(
                            color = NavySurface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, NavyOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = formatCoordinates(log.latitude, log.longitude),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyanNeon
                                    )
                                    Text(
                                        text = formatTimestamp(log.recordedAtMillis),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateText
                                    )
                                }
                                Surface(
                                    color = CyanContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = formatAccuracy(log.accuracyMeters),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanNeon,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecoveryGuideStep(title: String, desc: String) {
    Surface(
        color = NavySurfaceElevated,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = CyanNeon
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = IceWhite
            )
        }
    }
}
