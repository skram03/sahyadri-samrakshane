package com.sahyadri.samrakshane.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── Nature-Inspired Color Palette ───────────────────────────────────────────

// Greens
val ForestGreen = Color(0xFF1B5E20)
val MediumGreen = Color(0xFF2E7D32)
val LightGreen = Color(0xFF4CAF50)
val MintGreen = Color(0xFFA5D6A7)
val PaleGreen = Color(0xFFE8F5E9)

// Earth tones
val EarthBrown = Color(0xFF5D4037)
val WarmBrown = Color(0xFF795548)
val SandBeige = Color(0xFFBCAAA4)
val CreamBeige = Color(0xFFF5F0EB)

// Accent / Alert colors
val SunsetOrange = Color(0xFFFF6D00)
val WildlifeAmber = Color(0xFFFF8F00)
val FireRed = Color(0xFFD32F2F)
val ClearSkyBlue = Color(0xFF0288D1)

// Neutrals
val DeepCharcoal = Color(0xFF1C1C1E)
val SoftGrey = Color(0xFF8E8E93)
val LightSurface = Color(0xFFFAFAFA)

// ─── Light Color Scheme ───────────────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary = MediumGreen,
    onPrimary = Color.White,
    primaryContainer = PaleGreen,
    onPrimaryContainer = ForestGreen,
    secondary = EarthBrown,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFEBE9),
    onSecondaryContainer = Color(0xFF3E2723),
    tertiary = ClearSkyBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE1F5FE),
    onTertiaryContainer = Color(0xFF01579B),
    error = FireRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFFB71C1C),
    background = CreamBeige,
    onBackground = DeepCharcoal,
    surface = Color.White,
    onSurface = DeepCharcoal,
    surfaceVariant = Color(0xFFF1F8E9),
    onSurfaceVariant = Color(0xFF424242),
    outline = Color(0xFFBDBDBD),
    outlineVariant = Color(0xFFE0E0E0),
    scrim = Color(0x99000000)
)

// ─── Dark Color Scheme ────────────────────────────────────────────────────────

private val DarkColorScheme = darkColorScheme(
    primary = MintGreen,
    onPrimary = ForestGreen,
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = SandBeige,
    onSecondary = Color(0xFF3E2723),
    secondaryContainer = Color(0xFF4E342E),
    onSecondaryContainer = Color(0xFFD7CCC8),
    tertiary = Color(0xFF81D4FA),
    onTertiary = Color(0xFF01579B),
    tertiaryContainer = Color(0xFF0277BD),
    onTertiaryContainer = Color(0xFFE1F5FE),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF7F0000),
    errorContainer = Color(0xFFB71C1C),
    onErrorContainer = Color(0xFFFFCDD2),
    background = Color(0xFF121212),
    onBackground = Color(0xFFEEEEEE),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFEEEEEE),
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = Color(0xFFBDBDBD),
    outline = Color(0xFF616161),
    outlineVariant = Color(0xFF424242),
)

// ─── Typography ───────────────────────────────────────────────────────────────

val SahyadriTypography = Typography()

// ─── Theme Composable ─────────────────────────────────────────────────────────

@Composable
fun SahyadriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SahyadriTypography,
        content = content
    )
}
