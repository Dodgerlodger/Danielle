package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Anodized Garage Dark Palette
val CarbonObsidian = Color(0xFF0D1117)
val GarageSurface = Color(0xFF161B22)
val GarageSurfaceHigh = Color(0xFF1E2631)
val GarageBorder = Color(0xFF2D3644)
val MistWhite = Color(0xFFF0F6FC)
val BrushedSilver = Color(0xFF9BA7B4)

// Light Workshop Palette
val WorkshopCanvas = Color(0xFFF4F6F9)
val WorkshopSurface = Color(0xFFFFFFFF)
val WorkshopSurfaceHigh = Color(0xFFE9EEF5)
val WorkshopBorder = Color(0xFFCBD5E1)
val InkCharcoal = Color(0xFF0F172A)
val SlateMuted = Color(0xFF475569)

// Status Tokens
val SuccessEmerald = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val DangerCrimson = Color(0xFFEF4444)
val InfoCyan = Color(0xFF22D3EE)

enum class LetteringAccent(
    val displayName: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val secondaryDark: Color,
    val secondaryLight: Color,
    val onPrimaryDark: Color = Color(0xFF0D1117),
    val onPrimaryLight: Color = Color(0xFFFFFFFF)
) {
    AMBER(
        displayName = "Tachometer Amber",
        primaryDark = Color(0xFFF59E0B),
        primaryLight = Color(0xFFB45309),
        secondaryDark = Color(0xFF22D3EE),
        secondaryLight = Color(0xFF0E7490)
    ),
    CYAN(
        displayName = "Nitro Cyan",
        primaryDark = Color(0xFF22D3EE),
        primaryLight = Color(0xFF0E7490),
        secondaryDark = Color(0xFFF59E0B),
        secondaryLight = Color(0xFFB45309)
    ),
    CRIMSON(
        displayName = "Brembo Crimson",
        primaryDark = Color(0xFFF87171),
        primaryLight = Color(0xFFB91C1C),
        secondaryDark = Color(0xFFFBBF24),
        secondaryLight = Color(0xFFB45309)
    ),
    EMERALD(
        displayName = "Racing Emerald",
        primaryDark = Color(0xFF34D399),
        primaryLight = Color(0xFF047857),
        secondaryDark = Color(0xFF38BDF8),
        secondaryLight = Color(0xFF0369A1)
    ),
    TITANIUM(
        displayName = "Titanium Silver",
        primaryDark = Color(0xFFE2E8F0),
        primaryLight = Color(0xFF334155),
        secondaryDark = Color(0xFF60A5FA),
        secondaryLight = Color(0xFF1D4ED8)
    ),
    VIOLET(
        displayName = "Electric Violet",
        primaryDark = Color(0xFFA78BFA),
        primaryLight = Color(0xFF6D28D9),
        secondaryDark = Color(0xFF2DD4BF),
        secondaryLight = Color(0xFF0F766E)
    )
}

enum class LetteringScale(val label: String, val multiplier: Float) {
    COMPACT("Compact", 0.92f),
    STANDARD("Standard", 1.0f),
    BOLD("Large", 1.12f)
}
