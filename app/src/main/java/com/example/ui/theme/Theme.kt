package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.ThemeMode

@Immutable
data class StudioExtendedColors(
    val codeSurface: Color,
    val codeBorder: Color,
    val codeText: Color,
    val codeHeader: Color,
    val elevatedCard: Color,
    val subtleBorder: Color,
    val mutedText: Color,
    val accentCyan: Color,
    val accentEmerald: Color,
    val accentAmber: Color,
    val isDark: Boolean
)

val LocalStudioColors = staticCompositionLocalOf {
    StudioExtendedColors(
        codeSurface = DarkCodeSurface,
        codeBorder = DarkOutline,
        codeText = Color(0xFFE2E8F0),
        codeHeader = Color(0xFF0E172A),
        elevatedCard = DarkSurfaceElevated,
        subtleBorder = DarkOutlineSubtle,
        mutedText = DarkOnSurfaceMuted,
        accentCyan = StudioCyan,
        accentEmerald = StudioEmerald,
        accentAmber = StudioAmber,
        isDark = true
    )
}

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioCyan,
    onPrimary = StudioOnCyan,
    primaryContainer = StudioCyanContainer,
    onPrimaryContainer = StudioOnCyanContainer,
    secondary = StudioEmerald,
    onSecondary = StudioOnEmerald,
    secondaryContainer = StudioEmeraldContainer,
    onSecondaryContainer = StudioOnEmeraldContainer,
    tertiary = StudioAmber,
    onTertiary = StudioOnAmber,
    tertiaryContainer = StudioAmberContainer,
    onTertiaryContainer = StudioOnAmberContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    surfaceContainerLowest = DarkCodeSurface,
    surfaceContainerLow = DarkBackground,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceElevated,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

private val StudioLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceElevated,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightOutlineSubtle,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CodingStudioTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) StudioDarkColorScheme else StudioLightColorScheme
    val extendedColors = if (useDarkTheme) {
        StudioExtendedColors(
            codeSurface = DarkCodeSurface,
            codeBorder = DarkOutline,
            codeText = Color(0xFFE2E8F0),
            codeHeader = Color(0xFF0E172A),
            elevatedCard = DarkSurfaceElevated,
            subtleBorder = DarkOutlineSubtle,
            mutedText = DarkOnSurfaceMuted,
            accentCyan = StudioCyan,
            accentEmerald = StudioEmerald,
            accentAmber = StudioAmber,
            isDark = true
        )
    } else {
        StudioExtendedColors(
            codeSurface = LightCodeSurface,
            codeBorder = Color(0xFF1E293B),
            codeText = Color(0xFFE2E8F0),
            codeHeader = Color(0xFF1E293B),
            elevatedCard = LightSurface,
            subtleBorder = LightOutlineSubtle,
            mutedText = LightOnSurfaceMuted,
            accentCyan = LightPrimary,
            accentEmerald = LightSecondary,
            accentAmber = LightTertiary,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalStudioColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudioTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}

object StudioTheme {
    val colors: StudioExtendedColors
        @Composable get() = LocalStudioColors.current
}
