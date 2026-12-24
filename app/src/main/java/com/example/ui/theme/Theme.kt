package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val SaanjhikaLightColorScheme = lightColorScheme(
    primary = BurgundyPrimary,
    onPrimary = Color.White,
    primaryContainer = BurgundySoft,
    onPrimaryContainer = BurgundyDeep,
    secondary = AntiqueGold,
    onSecondary = EspressoInk,
    secondaryContainer = AntiqueGoldLight,
    onSecondaryContainer = Color(0xFF4A3408),
    tertiary = EmeraldVerified,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = Color(0xFF0B3528),
    background = IvoryCanvas,
    onBackground = EspressoInk,
    surface = WarmWhiteCard,
    onSurface = EspressoInk,
    surfaceVariant = AlmondSurface,
    onSurfaceVariant = PlumMuted,
    surfaceContainerLowest = WarmWhiteCard,
    surfaceContainerLow = IvoryCanvas,
    surfaceContainer = AlmondSurface,
    surfaceContainerHigh = AlmondSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE4D6C4),
    outline = GoldSandOutline,
    outlineVariant = GoldSandOutlineVariant,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonSoft,
    onErrorContainer = Color(0xFF5D0E0A)
)

private val SaanjhikaDarkColorScheme = darkColorScheme(
    primary = GoldPrimaryDark,
    onPrimary = Color(0xFF2B1700),
    primaryContainer = BurgundyContainerDark,
    onPrimaryContainer = IvoryInkDark,
    secondary = AntiqueGoldBright,
    onSecondary = Color(0xFF241317),
    secondaryContainer = Color(0xFF3E2D0F),
    onSecondaryContainer = Color(0xFFFBE0A3),
    tertiary = EmeraldLightDark,
    onTertiary = Color(0xFF072B20),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = Color(0xFFB7F0DA),
    background = VelvetCanvasDark,
    onBackground = IvoryInkDark,
    surface = WineCardDark,
    onSurface = IvoryInkDark,
    surfaceVariant = WineSurfaceHighDark,
    onSurfaceVariant = RoseMutedDark,
    surfaceContainerLowest = VelvetCanvasDark,
    surfaceContainerLow = WineCardDark,
    surfaceContainer = WineSurfaceHighDark,
    surfaceContainerHigh = Color(0xFF381E26),
    surfaceContainerHighest = Color(0xFF43252E),
    outline = WineOutlineDark,
    outlineVariant = Color(0xFF372227),
    error = ErrorDark,
    onError = Color(0xFF601410),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorDark
)

val SaanjhikaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SaanjhikaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SaanjhikaDarkColorScheme else SaanjhikaLightColorScheme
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
        typography = AppTypography,
        shapes = SaanjhikaShapes,
        content = content
    )
}
