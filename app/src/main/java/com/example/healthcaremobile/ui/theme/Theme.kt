package com.example.healthcaremobile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HealthCareLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftMint,
    onPrimaryContainer = EmeraldDark,
    secondary = EmeraldBright,
    onSecondary = Color.White,
    secondaryContainer = MintContainer,
    onSecondaryContainer = InkPrimary,
    tertiary = StatusDoneText,
    onTertiary = Color.White,
    tertiaryContainer = StatusDoneBg,
    onTertiaryContainer = StatusDoneText,
    background = ScreenBackground,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = MintHighlight,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = Color(0xFFFBFCFC),
    surfaceContainer = SoftMint,
    surfaceContainerHigh = MintContainer,
    outline = CardBorder,
    outlineVariant = DividerSoft,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerBg,
    onErrorContainer = DangerText,
)

val HealthCareShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HealthCareTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HealthCareLightColors,
        typography = HealthCareTypography,
        shapes = HealthCareShapes,
        content = content,
    )
}
