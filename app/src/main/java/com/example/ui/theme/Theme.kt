package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PinRed,
    onPrimary = Color.White,
    primaryContainer = PinRedSoft,
    onPrimaryContainer = PinRedDark,
    secondary = LightInk,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightInk,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkSecondary,
    surfaceContainerLow = LightSurfaceContainer,
    outline = LightOutline,
    outlineVariant = Color(0xFFEAEAEA),
    error = CrimsonDanger,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PinRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4C0813),
    onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = DarkInk,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInk,
    tertiary = Color(0xFF34D399),
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLow = DarkSurfaceContainer,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2B2B2B),
    error = Color(0xFFF97066),
    onError = DarkBackground
)

private val PinHornShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PinHornTheme(
    darkThemeMode: String = "system",
    content: @Composable () -> Unit
) {
    val useDark = when (darkThemeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
        typography = PinHornTypography,
        shapes = PinHornShapes,
        content = content
    )
}
