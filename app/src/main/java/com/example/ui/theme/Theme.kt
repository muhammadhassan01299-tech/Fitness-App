package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = BelcEmerald,
    onPrimary = BelcBgPrimary,
    primaryContainer = BelcDeepEmerald,
    onPrimaryContainer = BelcMint,
    secondary = BelcMint,
    onSecondary = BelcBgPrimary,
    secondaryContainer = BelcGlassSurfaceElevated,
    onSecondaryContainer = BelcTextPrimary,
    tertiary = BelcWarning,
    onTertiary = BelcBgPrimary,
    background = BelcBgPrimary,
    onBackground = BelcTextPrimary,
    surface = BelcBgSecondary,
    onSurface = BelcTextPrimary,
    surfaceVariant = BelcGlassSurface,
    onSurfaceVariant = BelcTextSecondary,
    outline = BelcMint.copy(alpha = 0.25f),
    error = BelcDanger,
    onError = BelcBgPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = BelcLightEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EFE2),
    onPrimaryContainer = BelcLightTextPrimary,
    secondary = BelcLightMint,
    onSecondary = Color.White,
    secondaryContainer = BelcLightBgSecondary,
    onSecondaryContainer = BelcLightTextPrimary,
    tertiary = BelcLightWarning,
    onTertiary = Color.White,
    background = BelcLightBgPrimary,
    onBackground = BelcLightTextPrimary,
    surface = BelcLightGlassSurface,
    onSurface = BelcLightTextPrimary,
    surfaceVariant = BelcLightBgSecondary,
    onSurfaceVariant = BelcLightTextSecondary,
    outline = BelcLightEmerald.copy(alpha = 0.25f),
    error = BelcLightDanger,
    onError = Color.White
)

val BelcShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object BelcTheme {
    val palette: BelcPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalBelcPalette.current
}

@Composable
fun BelcFitnessTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkBelcPalette else LightBelcPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalBelcPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BelcTypography,
            shapes = BelcShapes,
            content = content
        )
    }
}
