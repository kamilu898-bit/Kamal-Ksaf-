package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KsafDarkColorScheme = darkColorScheme(
    primary = CyanNeon,
    onPrimary = NavyVoid,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanOnContainer,
    secondary = CyanGlow,
    onSecondary = NavyVoid,
    secondaryContainer = NavySurfaceElevated,
    onSecondaryContainer = IceWhite,
    tertiary = VerifiedEmerald,
    onTertiary = NavyVoid,
    tertiaryContainer = VerifiedContainer,
    onTertiaryContainer = VerifiedEmerald,
    error = LostAlertCoral,
    onError = IceWhite,
    errorContainer = LostAlertContainer,
    onErrorContainer = LostAlertCoral,
    background = NavyBackground,
    onBackground = IceWhite,
    surface = NavySurface,
    onSurface = IceWhite,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = SlateText,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle
)

val KsafShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KsafPhoneGuardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KsafDarkColorScheme,
        typography = KsafTypography,
        shapes = KsafShapes,
        content = content
    )
}
