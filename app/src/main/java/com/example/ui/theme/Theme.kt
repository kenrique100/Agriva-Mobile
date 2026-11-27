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

@Immutable
data class AgrivaExtendedColors(
    val brandForest: Color,
    val brandForestActive: Color,
    val brandForestMuted: Color,
    val brandGreen: Color,
    val brandAmber: Color,
    val canvasBg: Color,
    val cardBg: Color,
    val hairlineBorder: Color,
    val success: Color,
    val successContainer: Color,
    val info: Color,
    val infoBright: Color,
    val infoContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val mutedText: Color,
    val primaryText: Color
)

private val LightExtendedColors = AgrivaExtendedColors(
    brandForest = BrandForest,
    brandForestActive = BrandForestActive,
    brandForestMuted = BrandForestMuted,
    brandGreen = BrandGreen,
    brandAmber = BrandAmber,
    canvasBg = CanvasSage,
    cardBg = LightSurfaceLowest,
    hairlineBorder = BorderHairline,
    success = SuccessGreen,
    successContainer = SuccessContainer,
    info = InfoBlue,
    infoBright = InfoBrightBlue,
    infoContainer = InfoContainer,
    warning = WarningAmber,
    warningContainer = WarningContainer,
    error = LightError,
    errorContainer = LightErrorContainer,
    mutedText = LightOutline,
    primaryText = LightOnSurface
)

private val DarkExtendedColors = AgrivaExtendedColors(
    brandForest = Color(0xFF0A2A1D),
    brandForestActive = BrandForestActive,
    brandForestMuted = BrandForestMuted,
    brandGreen = Color(0xFF289D64),
    brandAmber = BrandAmber,
    canvasBg = DarkBackground,
    cardBg = DarkSurfaceContainer,
    hairlineBorder = DarkOutlineVariant,
    success = DarkPrimary,
    successContainer = DarkSecondaryContainer,
    info = Color(0xFF6BA6FF),
    infoBright = Color(0xFF6BA6FF),
    infoContainer = Color(0xFF152B49),
    warning = DarkTertiary,
    warningContainer = Color(0xFF3A2800),
    error = DarkError,
    errorContainer = DarkErrorContainer,
    mutedText = DarkOutline,
    primaryText = DarkOnSurface
)

val LocalAgrivaColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceLowest,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHighest
)

private val LightColorScheme = lightColorScheme(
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
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceLowest,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest
)

val AgrivaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object AgrivaTheme {
    val colors: AgrivaExtendedColors
        @Composable
        get() = LocalAgrivaColors.current
}

@Composable
fun AgrivaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalAgrivaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AgrivaTypography,
            shapes = AgrivaShapes,
            content = content
        )
    }
}
