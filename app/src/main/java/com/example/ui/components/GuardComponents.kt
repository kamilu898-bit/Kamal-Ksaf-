package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.LocalLocationSnapshot
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LostAlertCoral
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.SlateText
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTimestamp(millis: Long?): String {
    if (millis == null || millis <= 0L) return "—"
    val formatter = SimpleDateFormat("dd MMM yyyy • HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatCoordinates(lat: Double?, lng: Double?): String {
    if (lat == null || lng == null) return "—, —"
    return String.format(Locale.US, "%.5f, %.5f", lat, lng)
}

fun formatAccuracy(accuracyMeters: Double?): String {
    if (accuracyMeters == null) return "—"
    return String.format(Locale.US, "±%.1f m", accuracyMeters)
}

@Composable
fun KsafTopBar(
    strings: AppStrings,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavyVoid.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, NavyOutline.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ksaf_guard_logo),
                    contentDescription = strings.appTitle,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.developerBrand,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanNeon
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageTogglePill(
                    language = language,
                    onLanguageChange = onLanguageChange
                )
                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = strings.signOut,
                        tint = SlateText
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavySurfaceElevated,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, CyanNeon.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLanguage.entries.forEach { option ->
                val selected = option == language
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) CyanNeon else Color.Transparent)
                        .clickable { onLanguageChange(option) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("language_toggle_${option.code.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) NavyVoid else SlateText
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OfflineAndHonestyBanner(
    strings: AppStrings,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!isOnline) {
            Surface(
                color = WarningContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.offlineNoticeTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = WarningAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.offlineNoticeBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite
                        )
                    }
                }
            }
        }

        Surface(
            color = NavySurfaceElevated,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, NavyOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = CyanNeon,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = strings.poweredOffHonestyTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanNeon
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.poweredOffHonestyBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                }
            }
        }
    }
}

@Composable
fun TacticalRadarMapFallback(
    location: LocalLocationSnapshot?,
    lostModeActive: Boolean,
    isOnline: Boolean,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val accentColor = if (lostModeActive) LostAlertCoral else CyanNeon
    val infiniteTransition = rememberInfiniteTransition(label = "radarPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    Surface(
        color = NavyVoid,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.44f

                // Subtle grid lines
                val gridStep = 36.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(
                        color = NavyOutline.copy(alpha = 0.35f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += gridStep
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = NavyOutline.copy(alpha = 0.35f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += gridStep
                }

                // Concentric radar rings
                listOf(0.35f, 0.65f, 1.0f).forEach { factor ->
                    drawCircle(
                        color = accentColor.copy(alpha = 0.25f),
                        radius = maxR * factor,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                // Animated pulse ring
                if (location != null) {
                    drawCircle(
                        color = accentColor.copy(alpha = (1f - pulseRadius) * 0.55f),
                        radius = maxR * pulseRadius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxR * 0.4f
                        ),
                        radius = maxR * 0.4f,
                        center = center
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 8.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = IceWhite,
                        radius = 3.5.dp.toPx(),
                        center = center
                    )
                }
            }

            // Coordinate readout overlay
            Surface(
                color = NavySurface.copy(alpha = 0.88f),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, NavyOutline),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = formatCoordinates(location?.latitude, location?.longitude),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                    Text(
                        text = if (location != null) {
                            "${strings.accuracyLabel}: ${formatAccuracy(location.accuracyMeters)}"
                        } else {
                            strings.noLocationYet
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText,
                        maxLines = 2
                    )
                }
            }

            Surface(
                color = CyanContainer.copy(alpha = 0.9f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Text(
                    text = if (isOnline) strings.statusOnline else strings.statusOffline,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOnline) CyanNeon else WarningAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
