package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Official BELC Fitness Dark Liquid-Glass Tokens
val BelcBgPrimary = Color(0xFF070B09)
val BelcBgSecondary = Color(0xFF0E1511)
val BelcGlassSurface = Color(0xFF18231D)
val BelcGlassSurfaceElevated = Color(0xFF203027)
val BelcEmerald = Color(0xFF39D99A)
val BelcMint = Color(0xFF9AF0C5)
val BelcDeepEmerald = Color(0xFF134632)
val BelcTextPrimary = Color(0xFFF5F8F6)
val BelcTextSecondary = Color(0xFFA1ADA5)
val BelcWarning = Color(0xFFF4BD61)
val BelcDanger = Color(0xFFFF7777)

// Light Theme Counterparts
val BelcLightBgPrimary = Color(0xFFF2F7F4)
val BelcLightBgSecondary = Color(0xFFE4EEE8)
val BelcLightGlassSurface = Color(0xFFFFFFFF)
val BelcLightGlassSurfaceElevated = Color(0xFFF7FBF9)
val BelcLightEmerald = Color(0xFF118B5D)
val BelcLightMint = Color(0xFF27B27B)
val BelcLightTextPrimary = Color(0xFF0D1712)
val BelcLightTextSecondary = Color(0xFF4D6056)
val BelcLightWarning = Color(0xFFC47D12)
val BelcLightDanger = Color(0xFFD64545)

@Immutable
data class BelcPalette(
    val isDark: Boolean,
    val bgPrimary: Color,
    val bgSecondary: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val primaryEmerald: Color,
    val accentMint: Color,
    val deepEmerald: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val warning: Color,
    val danger: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val ambientGlow: Color
)

val DarkBelcPalette = BelcPalette(
    isDark = true,
    bgPrimary = BelcBgPrimary,
    bgSecondary = BelcBgSecondary,
    glassSurface = BelcGlassSurface.copy(alpha = 0.78f),
    glassSurfaceElevated = BelcGlassSurfaceElevated.copy(alpha = 0.88f),
    primaryEmerald = BelcEmerald,
    accentMint = BelcMint,
    deepEmerald = BelcDeepEmerald,
    textPrimary = BelcTextPrimary,
    textSecondary = BelcTextSecondary,
    warning = BelcWarning,
    danger = BelcDanger,
    borderTop = BelcMint.copy(alpha = 0.28f),
    borderBottom = Color.White.copy(alpha = 0.06f),
    ambientGlow = BelcEmerald.copy(alpha = 0.16f)
)

val LightBelcPalette = BelcPalette(
    isDark = false,
    bgPrimary = BelcLightBgPrimary,
    bgSecondary = BelcLightBgSecondary,
    glassSurface = BelcLightGlassSurface.copy(alpha = 0.88f),
    glassSurfaceElevated = BelcLightGlassSurfaceElevated.copy(alpha = 0.96f),
    primaryEmerald = BelcLightEmerald,
    accentMint = BelcLightMint,
    deepEmerald = Color(0xFFD5EFE2),
    textPrimary = BelcLightTextPrimary,
    textSecondary = BelcLightTextSecondary,
    warning = BelcLightWarning,
    danger = BelcLightDanger,
    borderTop = BelcLightEmerald.copy(alpha = 0.24f),
    borderBottom = Color(0xFF0D1712).copy(alpha = 0.08f),
    ambientGlow = BelcLightEmerald.copy(alpha = 0.12f)
)

val LocalBelcPalette = staticCompositionLocalOf { DarkBelcPalette }
