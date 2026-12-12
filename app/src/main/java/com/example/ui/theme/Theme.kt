package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OddsPulseDarkColorScheme = darkColorScheme(
    primary = MintSignal,
    onPrimary = PitchObsidian,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintSignal,
    secondary = AmberGold,
    onSecondary = PitchObsidian,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberGold,
    tertiary = CyanPulse,
    onTertiary = PitchObsidian,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = CyanPulse,
    background = PitchObsidian,
    onBackground = IceWhite,
    surface = SlateSurface,
    onSurface = IceWhite,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = CoolSlateText,
    outline = SlateBorder,
    outlineVariant = MutedSlateText,
    error = LossRose,
    onError = PitchObsidian,
    errorContainer = LossContainer,
    onErrorContainer = LossRose
)

private val OddsPulseLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = LightCard,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintSignal,
    secondary = DeepAmber,
    onSecondary = LightCard,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberGold,
    tertiary = CyanPulse,
    onTertiary = DarkInk,
    background = LightCanvas,
    onBackground = DarkInk,
    surface = LightCard,
    onSurface = DarkInk,
    surfaceVariant = LightCardElevated,
    onSurfaceVariant = SlateInk,
    outline = CoolSlateText,
    error = LossRose,
    onError = LightCard
)

val OddsPulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OddsPulseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) OddsPulseDarkColorScheme else OddsPulseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = OddsPulseTypography,
        shapes = OddsPulseShapes,
        content = content
    )
}
