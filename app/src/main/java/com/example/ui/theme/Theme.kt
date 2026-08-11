package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color.White,
    primaryContainer = IndigoDark,
    onPrimaryContainer = Color.White,
    secondary = MintLight,
    onSecondary = Color.Black,
    tertiary = AmberTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = IndigoDark,
    secondary = MintSecondary,
    onSecondary = Color.White,
    tertiary = AmberTertiary,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

// Minimal White
private val MinimalWhiteColorScheme = lightColorScheme(
    primary = MinimalWhitePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0),
    onPrimaryContainer = MinimalWhitePrimary,
    secondary = MinimalWhiteSecondary,
    onSecondary = Color.White,
    tertiary = Color(0xFF64748B),
    background = MinimalWhiteBg,
    surface = MinimalWhiteSurface,
    surfaceVariant = MinimalWhiteSurfaceVar,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

// Midnight Black
private val MidnightBlackColorScheme = darkColorScheme(
    primary = MidnightBlackPrimary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = MidnightBlackPrimary,
    secondary = MidnightBlackSecondary,
    onSecondary = Color.Black,
    tertiary = Color(0xFF38BDF8),
    background = MidnightBlackBg,
    surface = MidnightBlackSurface,
    surfaceVariant = MidnightBlackSurfaceVar,
    onBackground = Color(0xFFFAFAFA),
    onSurface = Color(0xFFFAFAFA)
)

// Ocean Blue
private val OceanBlueColorScheme = darkColorScheme(
    primary = OceanBluePrimary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF132A4A),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = OceanBlueSecondary,
    onSecondary = Color.Black,
    tertiary = Color(0xFF38BDF8),
    background = OceanBlueBg,
    surface = OceanBlueSurface,
    surfaceVariant = OceanBlueSurfaceVar,
    onBackground = Color(0xFFF0F9FF),
    onSurface = Color(0xFFF0F9FF)
)

// Forest Green
private val ForestGreenColorScheme = darkColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = ForestGreenSecondary,
    onSecondary = Color.Black,
    tertiary = Color(0xFFF59E0B),
    background = ForestGreenBg,
    surface = ForestGreenSurface,
    surfaceVariant = ForestGreenSurfaceVar,
    onBackground = Color(0xFFECFDF5),
    onSurface = Color(0xFFECFDF5)
)

// Purple Neon
private val PurpleNeonColorScheme = darkColorScheme(
    primary = PurpleNeonPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B0764),
    onPrimaryContainer = Color(0xFFF3E8FF),
    secondary = PurpleNeonSecondary,
    onSecondary = Color.White,
    tertiary = PurpleNeonTertiary,
    background = PurpleNeonBg,
    surface = PurpleNeonSurface,
    surfaceVariant = PurpleNeonSurfaceVar,
    onBackground = Color(0xFFFAF5FF),
    onSurface = Color(0xFFFAF5FF)
)

@Composable
fun DailyPlannerTheme(
    themeMode: String = "System", // System, Light, Dark, Minimal White, Midnight Black, Ocean Blue, Forest Green, Purple Neon
    accentColor: String = "Indigo", // Indigo, Emerald, Cyan, Purple, Rose, Crimson, Sunset, Amber
    fontFamilyStyle: String = "Default", // Default, Serif, Monospace, Cursive
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = isSystemInDarkTheme()

    val baseColorScheme = when (themeMode) {
        "Minimal White" -> MinimalWhiteColorScheme
        "Midnight Black" -> MidnightBlackColorScheme
        "Ocean Blue" -> OceanBlueColorScheme
        "Forest Green" -> ForestGreenColorScheme
        "Purple Neon" -> PurpleNeonColorScheme
        "Light" -> LightColorScheme
        "Dark" -> DarkColorScheme
        else -> {
            if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else if (darkTheme) {
                DarkColorScheme
            } else {
                LightColorScheme
            }
        }
    }

    // Apply Accent Color Override if user selected an explicit accent color
    val accentPrimary = when (accentColor) {
        "Emerald" -> Color(0xFF10B981)
        "Cyan" -> Color(0xFF06B6D4)
        "Purple" -> Color(0xFFA855F7)
        "Rose" -> Color(0xFFF43F5E)
        "Crimson" -> Color(0xFFEF4444)
        "Sunset" -> Color(0xFFF59E0B)
        "Amber" -> Color(0xFFEAB308)
        "Indigo" -> Color(0xFF4F46E5)
        else -> baseColorScheme.primary
    }

    val finalColorScheme = if (accentColor != "Default" && accentColor != "System") {
        baseColorScheme.copy(
            primary = accentPrimary,
            primaryContainer = accentPrimary.copy(alpha = 0.18f),
            onPrimaryContainer = accentPrimary
        )
    } else {
        baseColorScheme
    }

    // Select FontFamily based on user preference
    val selectedFontFamily = when (fontFamilyStyle) {
        "Serif" -> FontFamily.Serif
        "Monospace" -> FontFamily.Monospace
        "Cursive" -> FontFamily.Cursive
        else -> FontFamily.Default
    }

    val customTypography = Typography(
        displayLarge = Typography.displayLarge.copy(fontFamily = selectedFontFamily),
        displayMedium = Typography.displayMedium.copy(fontFamily = selectedFontFamily),
        displaySmall = Typography.displaySmall.copy(fontFamily = selectedFontFamily),
        headlineLarge = Typography.headlineLarge.copy(fontFamily = selectedFontFamily),
        headlineMedium = Typography.headlineMedium.copy(fontFamily = selectedFontFamily),
        headlineSmall = Typography.headlineSmall.copy(fontFamily = selectedFontFamily),
        titleLarge = Typography.titleLarge.copy(fontFamily = selectedFontFamily),
        titleMedium = Typography.titleMedium.copy(fontFamily = selectedFontFamily),
        titleSmall = Typography.titleSmall.copy(fontFamily = selectedFontFamily),
        bodyLarge = Typography.bodyLarge.copy(fontFamily = selectedFontFamily),
        bodyMedium = Typography.bodyMedium.copy(fontFamily = selectedFontFamily),
        bodySmall = Typography.bodySmall.copy(fontFamily = selectedFontFamily),
        labelLarge = Typography.labelLarge.copy(fontFamily = selectedFontFamily),
        labelMedium = Typography.labelMedium.copy(fontFamily = selectedFontFamily),
        labelSmall = Typography.labelSmall.copy(fontFamily = selectedFontFamily)
    )

    MaterialTheme(
        colorScheme = finalColorScheme,
        typography = customTypography,
        content = content
    )
}

