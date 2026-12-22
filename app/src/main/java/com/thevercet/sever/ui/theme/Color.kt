package com.thevercet.sever.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// Dynamic theme-aware tokens backed by LocalSeverColors.
// Updating theme mode (Light / Dark / System) or accent preset recomposes every screen seamlessly.

/** Foreground color for high-contrast content on top of primary accent / alert surfaces. */
val SeverDark: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.onAccent

val SeverBackground: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.background

val SeverSurface: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.surface

val SeverSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.surfaceElevated

val SeverBorder: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.border

val SeverBorderSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.borderSubtle

val SeverTextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.textPrimary

val SeverTextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.textSecondary

val SeverTextTertiary: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.textTertiary

val SeverAccent: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.accent

val SeverAccentMuted: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.accentMuted

val SeverWarning: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.warning

val SeverWarningMuted: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.warningMuted

val SeverAmber: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.amber

val SeverAmberMuted: Color
    @Composable @ReadOnlyComposable get() = LocalSeverColors.current.amberMuted

/** Static dark palette values for non-Compose contexts (Glance widgets, bitmaps). */
object SeverStaticColors {
    val AccentTeal = Color(0xFF5EEAD4)
    val WarningCoral = Color(0xFFF87171)
    val Amber = Color(0xFFFBBF24)
    val Border = Color(0xFF252932)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val TextTertiary = Color(0xFF6B7280)
}
