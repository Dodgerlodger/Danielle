package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalLetteringColor = staticCompositionLocalOf { Color(0xFFF59E0B) }

val ApexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun ApexEngineTheme(
    darkTheme: Boolean = true,
    accent: LetteringAccent = LetteringAccent.AMBER,
    letteringScale: LetteringScale = LetteringScale.STANDARD,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent.primaryDark,
            onPrimary = accent.onPrimaryDark,
            primaryContainer = accent.primaryDark.copy(alpha = 0.16f),
            onPrimaryContainer = accent.primaryDark,
            secondary = accent.secondaryDark,
            onSecondary = CarbonObsidian,
            secondaryContainer = accent.secondaryDark.copy(alpha = 0.16f),
            onSecondaryContainer = accent.secondaryDark,
            tertiary = SuccessEmerald,
            background = CarbonObsidian,
            onBackground = MistWhite,
            surface = GarageSurface,
            onSurface = MistWhite,
            surfaceVariant = GarageSurfaceHigh,
            onSurfaceVariant = BrushedSilver,
            outline = GarageBorder,
            error = DangerCrimson,
            onError = MistWhite
        )
    } else {
        lightColorScheme(
            primary = accent.primaryLight,
            onPrimary = accent.onPrimaryLight,
            primaryContainer = accent.primaryLight.copy(alpha = 0.12f),
            onPrimaryContainer = accent.primaryLight,
            secondary = accent.secondaryLight,
            onSecondary = WorkshopSurface,
            secondaryContainer = accent.secondaryLight.copy(alpha = 0.12f),
            onSecondaryContainer = accent.secondaryLight,
            tertiary = SuccessEmerald,
            background = WorkshopCanvas,
            onBackground = InkCharcoal,
            surface = WorkshopSurface,
            onSurface = InkCharcoal,
            surfaceVariant = WorkshopSurfaceHigh,
            onSurfaceVariant = SlateMuted,
            outline = WorkshopBorder,
            error = DangerCrimson,
            onError = WorkshopSurface
        )
    }

    val activeLetteringColor = if (darkTheme) accent.primaryDark else accent.primaryLight

    CompositionLocalProvider(LocalLetteringColor provides activeLetteringColor) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildApexTypography(letteringScale.multiplier),
            shapes = ApexShapes,
            content = content
        )
    }
}
