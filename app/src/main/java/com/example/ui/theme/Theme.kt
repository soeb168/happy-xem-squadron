package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SkyWingDarkScheme = darkColorScheme(
    primary = SonarCyan,
    onPrimary = AbyssNavy,
    primaryContainer = RadarSurfaceHigh,
    onPrimaryContainer = SkyMist,
    secondary = XemGold,
    onSecondary = AbyssNavy,
    secondaryContainer = XemGoldContainer,
    onSecondaryContainer = XemOnGoldContainer,
    tertiary = SignalEmerald,
    onTertiary = AbyssNavy,
    tertiaryContainer = SignalEmeraldContainer,
    onTertiaryContainer = SignalEmerald,
    error = WarningCoral,
    onError = HullWhite,
    errorContainer = WarningCoralContainer,
    onErrorContainer = WarningCoral,
    background = AbyssNavy,
    onBackground = HullWhite,
    surface = DeepOcean,
    onSurface = HullWhite,
    surfaceVariant = CarrierSlate,
    onSurfaceVariant = MutedSteel,
    outline = HorizonOutline,
    outlineVariant = CarrierSlate
)

private val SkyWingShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkyWingDarkScheme,
        typography = Typography,
        shapes = SkyWingShapes,
        content = content
    )
}
