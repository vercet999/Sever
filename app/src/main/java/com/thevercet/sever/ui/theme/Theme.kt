package com.thevercet.sever.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val SeverShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SeverTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.TEAL,
    fontScalePreset: FontScalePreset = FontScalePreset.DEFAULT,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    },
    content: @Composable () -> Unit
) {
    val palette = remember(darkTheme, accentPreset) {
        severPaletteFor(isDark = darkTheme, accentPreset = accentPreset)
    }

    val colorScheme = remember(palette) {
        if (palette.isDark) {
            darkColorScheme(
                primary = palette.accent,
                onPrimary = palette.onAccent,
                primaryContainer = palette.accentMuted,
                onPrimaryContainer = palette.accent,
                secondary = palette.surfaceElevated,
                onSecondary = palette.textPrimary,
                background = palette.background,
                onBackground = palette.textPrimary,
                surface = palette.surface,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.surfaceElevated,
                onSurfaceVariant = palette.textSecondary,
                outline = palette.border,
                outlineVariant = palette.borderSubtle,
                error = palette.warning,
                onError = palette.onAccent,
                errorContainer = palette.warningMuted,
                onErrorContainer = palette.warning
            )
        } else {
            lightColorScheme(
                primary = palette.accent,
                onPrimary = palette.onAccent,
                primaryContainer = palette.accentMuted,
                onPrimaryContainer = palette.accent,
                secondary = palette.surfaceElevated,
                onSecondary = palette.textPrimary,
                background = palette.background,
                onBackground = palette.textPrimary,
                surface = palette.surface,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.surfaceElevated,
                onSurfaceVariant = palette.textSecondary,
                outline = palette.border,
                outlineVariant = palette.borderSubtle,
                error = palette.warning,
                onError = palette.onAccent,
                errorContainer = palette.warningMuted,
                onErrorContainer = palette.warning
            )
        }
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, fontScalePreset) {
        Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * fontScalePreset.scale
        )
    }

    CompositionLocalProvider(
        LocalSeverColors provides palette,
        LocalSeverIsDark provides darkTheme,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SeverShapes,
            content = content
        )
    }
}
