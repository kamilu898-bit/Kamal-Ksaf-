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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SimCardAlert
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.device.LocationAndSystemMonitor
import com.example.localization.AppStrings
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.IceWhite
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

@Composable
fun SecurityScreen(
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.securityCenterTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = IceWhite
            )
        }

        // 1. Lock Lost Phone via Google Find Hub
        item {
            SecurityActionCard(
                icon = Icons.Filled.Lock,
                accentColor = CyanNeon,
                title = strings.securityLockTitle,
                description = strings.securityLockDesc,
                primaryActionLabel = strings.securityLockAction,
                onPrimaryAction = { LocationAndSystemMonitor.openGoogleFindHub(context) },
                primaryTestTag = "security_find_hub_button"
            )
        }

        // 2. Protect Personal Data & Accounts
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
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = VerifiedEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.securityDataTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite
                        )
                    }
                    Text(
                        text = strings.securityDataDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { LocationAndSystemMonitor.openGoogleAccountSecurity(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanNeon,
                                contentColor = NavyVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("security_google_account_button")
                        ) {
                            Text(strings.securityDataActionGoogle)
                        }
                        OutlinedButton(
                            onClick = { LocationAndSystemMonitor.openDeviceSecuritySettings(context) },
                            border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("security_device_settings_button")
                        ) {
                            Text(strings.securityDataActionDevice)
                        }
                    }
                }
            }
        }

        // 3. Contact Mobile Provider to Block SIM
        item {
            SecurityActionCard(
                icon = Icons.Filled.SimCardAlert,
                accentColor = WarningAmber,
                title = strings.securitySimTitle,
                description = strings.securitySimDesc,
                primaryActionLabel = strings.securitySimAction,
                primaryIcon = Icons.Filled.Call,
                onPrimaryAction = { LocationAndSystemMonitor.openDialer(context) },
                primaryTestTag = "security_sim_dialer_button"
            )
        }

        // 4. Report Stolen Phone to Authorities
        item {
            SecurityActionCard(
                icon = Icons.Filled.ReportProblem,
                accentColor = LostAlertCoral,
                title = strings.securityPoliceTitle,
                description = strings.securityPoliceDesc,
                primaryActionLabel = strings.securityPoliceAction,
                primaryIcon = Icons.Filled.Security,
                onPrimaryAction = { LocationAndSystemMonitor.openDialer(context, "*#06#") },
                primaryTestTag = "security_imei_dialer_button"
            )
        }

        // 5. Privacy & Transparency Guarantee
        item {
            Surface(
                color = VerifiedContainer.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.5f)),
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
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = VerifiedEmerald
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.privacyGuaranteeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = VerifiedEmerald
                        )
                    }

                    listOf(
                        strings.privacyPoint1,
                        strings.privacyPoint2,
                        strings.privacyPoint3,
                        strings.privacyPoint4
                    ).forEach { point ->
                        Surface(
                            color = NavySurfaceElevated.copy(alpha = 0.75f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = VerifiedEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IceWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityActionCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    description: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    primaryTestTag: String,
    primaryIcon: ImageVector = Icons.AutoMirrored.Filled.OpenInNew
) {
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateText
            )
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedButton(
                onClick = onPrimaryAction,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(primaryTestTag)
            ) {
                Icon(
                    imageVector = primaryIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(primaryActionLabel)
            }
        }
    }
}
