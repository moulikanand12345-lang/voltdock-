package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun VoltDockTheme(
    accentColor: Color = AccentAmber,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = DockObsidian,
        primaryContainer = accentColor.copy(alpha = 0.16f),
        onPrimaryContainer = accentColor,
        secondary = AccentCyan,
        onSecondary = DockObsidian,
        secondaryContainer = DockSurfaceElevated,
        onSecondaryContainer = DockTextPrimary,
        tertiary = ChargeEmerald,
        onTertiary = DockObsidian,
        background = DockObsidian,
        onBackground = DockTextPrimary,
        surface = DockSurface,
        onSurface = DockTextPrimary,
        surfaceVariant = DockSurfaceElevated,
        onSurfaceVariant = DockTextSecondary,
        outline = DockBorder,
        outlineVariant = DockBorder.copy(alpha = 0.6f),
        error = ErrorCoral,
        onError = DockObsidian
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VoltDockTypography,
        content = content
    )
}
