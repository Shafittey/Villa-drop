package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VillaDropExtraColors(
    val confirmGreen: Color,
    val confirmGreenContainer: Color,
    val nextStopBadgeBg: Color,
    val nextStopBadgeText: Color,
    val nextStopCardAccent: Color,
    val heroCardStart: Color,
    val heroCardEnd: Color,
    val onHeroCard: Color,
    val onHeroCardMuted: Color,
)

private val LightExtraColors = VillaDropExtraColors(
    confirmGreen = PalmGreen,
    confirmGreenContainer = PalmGreenContainer,
    nextStopBadgeBg = SunsetCoral,
    nextStopBadgeText = Color.White,
    nextStopCardAccent = SunsetCoral,
    heroCardStart = LagoonTeal,
    heroCardEnd = LagoonTealDark,
    onHeroCard = Color.White,
    onHeroCardMuted = Color(0xFFCDE9EA),
)

private val DarkExtraColors = VillaDropExtraColors(
    confirmGreen = NightPalmGreen,
    confirmGreenContainer = Color(0xFF143C2D),
    nextStopBadgeBg = NightCoral,
    nextStopBadgeText = Color(0xFF3A1203),
    nextStopCardAccent = NightCoral,
    heroCardStart = Color(0xFF145458),
    heroCardEnd = Color(0xFF0C3B3E),
    onHeroCard = FoamInk,
    onHeroCardMuted = Color(0xFFAED7D8),
)

val LocalVillaDropColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = LagoonTeal,
    onPrimary = Color.White,
    primaryContainer = LagoonTealContainer,
    onPrimaryContainer = OnLagoonContainer,
    secondary = SunsetCoral,
    onSecondary = Color.White,
    secondaryContainer = SunsetCoralContainer,
    onSecondaryContainer = OnSunsetCoralContainer,
    tertiary = PalmGreen,
    onTertiary = Color.White,
    tertiaryContainer = PalmGreenContainer,
    onTertiaryContainer = DeepSlateInk,
    background = SandBackground,
    onBackground = DeepSlateInk,
    surface = WarmWhiteSurface,
    onSurface = DeepSlateInk,
    surfaceVariant = LinenSurfaceVariant,
    onSurfaceVariant = MutedSlateInk,
    outline = DriftwoodOutline,
    outlineVariant = DriftwoodOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = SeafoamTeal,
    onPrimary = Color(0xFF032D2F),
    primaryContainer = SeafoamContainer,
    onPrimaryContainer = OnSeafoamContainer,
    secondary = NightCoral,
    onSecondary = Color(0xFF3A1203),
    secondaryContainer = NightCoralContainer,
    onSecondaryContainer = OnNightCoralContainer,
    tertiary = NightPalmGreen,
    onTertiary = Color(0xFF052E1E),
    tertiaryContainer = Color(0xFF143C2D),
    onTertiaryContainer = FoamInk,
    background = NightOceanBackground,
    onBackground = FoamInk,
    surface = ReefSurface,
    onSurface = FoamInk,
    surfaceVariant = ReefSurfaceElevated,
    onSurfaceVariant = MistSlateInk,
    outline = ReefOutline,
    outlineVariant = ReefOutlineVariant,
    error = ErrorDark,
    onError = Color(0xFF601410),
)

val VillaDropShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VillaDropTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalVillaDropColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VillaDropTypography,
            shapes = VillaDropShapes,
            content = content,
        )
    }
}

object VillaDropThemeTokens {
    val extraColors: VillaDropExtraColors
        @Composable
        get() = LocalVillaDropColors.current
}
