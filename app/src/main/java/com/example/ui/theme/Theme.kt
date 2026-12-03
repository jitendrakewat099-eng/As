package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalAabhaGlowIntensity = staticCompositionLocalOf { 0.85f }

private val AabhaDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = TextPrimary,
    primaryContainer = DeepViolet,
    onPrimaryContainer = SoftLilac,
    secondary = NeonLavender,
    onSecondary = ObsidianVoid,
    secondaryContainer = GlassCardElevated,
    onSecondaryContainer = SoftLilac,
    tertiary = PulseMagenta,
    onTertiary = TextPrimary,
    tertiaryContainer = ColorTokens.MagentaContainer,
    onTertiaryContainer = HotPinkGlow,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassCardFill,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderSubtle,
    outlineVariant = GlassBorderBright,
    error = CoralError,
    onError = ObsidianVoid
)

private object ColorTokens {
    val MagentaContainer = androidx.compose.ui.graphics.Color(0xFF4A1035)
}

val AabhaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AabhaTheme(
    glowIntensity: Float = 0.85f,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAabhaGlowIntensity provides glowIntensity) {
        MaterialTheme(
            colorScheme = AabhaDarkColorScheme,
            typography = AabhaTypography,
            shapes = AabhaShapes,
            content = content
        )
    }
}
