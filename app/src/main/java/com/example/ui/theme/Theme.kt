package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.PonyXThemeMode

@Immutable
data class PonyXExtendedColors(
    val voidBackground: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val neonAccent: Color,
    val neonSecondary: Color,
    val glassBorderStart: Color,
    val glassBorderEnd: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val LocalPonyXColors = staticCompositionLocalOf {
    PonyXExtendedColors(
        voidBackground = VoidBlack,
        glassSurface = GlassSurfaceBase,
        glassSurfaceElevated = GlassSurfaceElevated,
        neonAccent = NeonPurple,
        neonSecondary = NeonLavender,
        glassBorderStart = NeonPurple.copy(alpha = 0.55f),
        glassBorderEnd = Color.White.copy(alpha = 0.12f),
        success = CyberMint,
        warning = AmberWarning,
        danger = CoralAlert,
        textPrimary = TextPrimary,
        textSecondary = TextSecondary,
        textMuted = TextMuted
    )
}

private val PonyXShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PonyXTheme(
    themeMode: PonyXThemeMode = PonyXThemeMode.NEON_VOID,
    content: @Composable () -> Unit
) {
    val bgColor = Color(themeMode.backgroundHex)
    val surfaceColor = Color(themeMode.surfaceHex)
    val accentColor = Color(themeMode.accentHex)
    val secondaryAccent = Color(themeMode.secondaryAccentHex)

    val extendedColors = PonyXExtendedColors(
        voidBackground = bgColor,
        glassSurface = surfaceColor,
        glassSurfaceElevated = surfaceColor.copy(alpha = 0.92f),
        neonAccent = accentColor,
        neonSecondary = secondaryAccent,
        glassBorderStart = accentColor.copy(alpha = 0.55f),
        glassBorderEnd = Color.White.copy(alpha = 0.14f),
        success = CyberMint,
        warning = AmberWarning,
        danger = CoralAlert,
        textPrimary = TextPrimary,
        textSecondary = TextSecondary,
        textMuted = TextMuted
    )

    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = Color.White,
        primaryContainer = accentColor.copy(alpha = 0.22f),
        onPrimaryContainer = SoftLilac,
        secondary = secondaryAccent,
        onSecondary = DeepObsidian,
        secondaryContainer = surfaceColor,
        onSecondaryContainer = TextPrimary,
        tertiary = CyberMint,
        onTertiary = DeepObsidian,
        background = bgColor,
        onBackground = TextPrimary,
        surface = surfaceColor,
        onSurface = TextPrimary,
        surfaceVariant = surfaceColor.copy(alpha = 0.8f),
        onSurfaceVariant = TextSecondary,
        outline = accentColor.copy(alpha = 0.35f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
        error = CoralAlert,
        onError = Color.White
    )

    CompositionLocalProvider(LocalPonyXColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PonyXTypography,
            shapes = PonyXShapes,
            content = content
        )
    }
}
