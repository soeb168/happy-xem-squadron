package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ModernXemScheme = darkColorScheme(
    primary = SonarCyan,
    onPrimary = AbyssNavy,
    primaryContainer = RadarSurfaceHigh,
    onPrimaryContainer = SkyMist,
    secondary = XemGoldBright,
    onSecondary = AbyssNavy,
    secondaryContainer = XemGoldContainer,
    onSecondaryContainer = XemOnGoldContainer,
    tertiary = SignalEmerald,
    onTertiary = AbyssNavy,
    tertiaryContainer = SignalEmeraldContainer,
    onTertiaryContainer = SignalEmerald,
    error = WarningCoral,
    onError = AbyssNavy,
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

private val ModernShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ModernXemScheme,
        typography = Typography,
        shapes = ModernShapes,
        content = content
    )
}
