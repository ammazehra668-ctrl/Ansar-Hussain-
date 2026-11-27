package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.compose.foundation.shape.RoundedCornerShape

private val SacredDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = ObsidianEmerald,
    primaryContainer = DeepBronzeGold.copy(alpha = 0.32f),
    onPrimaryContainer = RadiantGold,
    secondary = TurquoiseGlow,
    onSecondary = ObsidianEmerald,
    secondaryContainer = CardEmerald,
    onSecondaryContainer = SoftTealMint,
    tertiary = RadiantGold,
    onTertiary = ObsidianEmerald,
    background = ObsidianEmerald,
    onBackground = IvoryParchment,
    surface = VelvetEmerald,
    onSurface = IvoryParchment,
    surfaceVariant = DeepTealSurface,
    onSurfaceVariant = WarmSand,
    surfaceContainerLow = VelvetEmerald,
    surfaceContainer = CardEmerald,
    surfaceContainerHigh = ElevatedEmerald,
    outline = SubtleBorder,
    outlineVariant = DeepBronzeGold.copy(alpha = 0.35f),
    error = CrimsonRuby,
    onError = Color.White
)

private val SacredLightColorScheme = lightColorScheme(
    primary = DeepSacredGreen,
    onPrimary = IvoryParchment,
    primaryContainer = Color(0xFFD8EBE4),
    onPrimaryContainer = DeepSacredGreen,
    secondary = DeepBronzeGold,
    onSecondary = Color.White,
    background = ParchmentCream,
    onBackground = InkCharcoal,
    surface = ParchmentCream,
    onSurface = InkCharcoal,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = Color(0xFF445952),
    outline = Color(0xFFB7C9C2),
    error = CrimsonRuby,
    onError = Color.White
)

val SacredShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AlSadiqTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SacredDarkColorScheme else SacredLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SacredShapes,
        content = content
    )
}
