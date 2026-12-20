package com.thevercet.sever.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SeverDarkColorScheme = darkColorScheme(
    primary = SeverAccent,
    onPrimary = SeverDark,
    primaryContainer = SeverAccentMuted,
    onPrimaryContainer = SeverAccent,
    secondary = SeverSurfaceElevated,
    onSecondary = SeverTextPrimary,
    background = SeverBackground,
    onBackground = SeverTextPrimary,
    surface = SeverSurface,
    onSurface = SeverTextPrimary,
    surfaceVariant = SeverSurfaceElevated,
    onSurfaceVariant = SeverTextSecondary,
    outline = SeverBorder,
    outlineVariant = SeverBorderSubtle,
    error = SeverWarning,
    onError = SeverDark,
    errorContainer = SeverWarningMuted,
    onErrorContainer = SeverWarning
)

private val SeverShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SeverTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SeverDarkColorScheme,
        typography = Typography,
        shapes = SeverShapes,
        content = content
    )
}
