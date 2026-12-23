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
    val heroGlassStart: Color,
    val heroGlassMid: Color,
    val heroGlassEnd: Color,
    val onHeroCard: Color,
    val onHeroCardMuted: Color,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbOne: Color,
    val orbTwo: Color,
    val orbThree: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassRimTop: Color,
    val glassRimMid: Color,
    val glassRimBottom: Color,
    val glassHighlight: Color,
    val glassSheetBg: Color,
    val isDark: Boolean,
)

private val LightExtraColors = VillaDropExtraColors(
    confirmGreen = PalmGreen,
    confirmGreenContainer = PalmGreenContainer,
    nextStopBadgeBg = SunsetCoral,
    nextStopBadgeText = Color.White,
    heroGlassStart = Color(0xD90E949E),
    heroGlassMid = Color(0xE008747E),
    heroGlassEnd = Color(0xEB05545E),
    onHeroCard = Color.White,
    onHeroCardMuted = Color(0xFFD5F1F4),
    bgTop = GlassLightBgTop,
    bgMid = GlassLightBgMid,
    bgBottom = GlassLightBgBottom,
    orbOne = GlassLightOrbAqua,
    orbTwo = GlassLightOrbBlue,
    orbThree = GlassLightOrbCoral,
    glassFillTop = GlassLightFillTop,
    glassFillBottom = GlassLightFillBottom,
    glassRimTop = GlassLightRimTop,
    glassRimMid = GlassLightRimMid,
    glassRimBottom = GlassLightRimBottom,
    glassHighlight = GlassLightHighlight,
    glassSheetBg = Color(0xEBEEF5F8),
    isDark = false,
)

private val DarkExtraColors = VillaDropExtraColors(
    confirmGreen = NightPalmGreen,
    confirmGreenContainer = Color(0xFF144230),
    nextStopBadgeBg = NightCoral,
    nextStopBadgeText = Color(0xFF391202),
    heroGlassStart = Color(0xCC167A85),
    heroGlassMid = Color(0xD90E535D),
    heroGlassEnd = Color(0xE6083740),
    onHeroCard = FoamInk,
    onHeroCardMuted = Color(0xFFB3DFE3),
    bgTop = NightOceanTop,
    bgMid = NightOceanMid,
    bgBottom = NightOceanBottom,
    orbOne = GlassDarkOrbTeal,
    orbTwo = GlassDarkOrbIndigo,
    orbThree = GlassDarkOrbCoral,
    glassFillTop = GlassDarkFillTop,
    glassFillBottom = GlassDarkFillBottom,
    glassRimTop = GlassDarkRimTop,
    glassRimMid = GlassDarkRimMid,
    glassRimBottom = GlassDarkRimBottom,
    glassHighlight = GlassDarkHighlight,
    glassSheetBg = Color(0xEC10222C),
    isDark = true,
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
    background = GlassLightBgMid,
    onBackground = DeepSlateInk,
    surface = Color(0xCCFFFFFF),
    onSurface = DeepSlateInk,
    surfaceVariant = Color(0x88E0EEF2),
    onSurfaceVariant = MutedSlateInk,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = SeafoamTeal,
    onPrimary = Color(0xFF032D30),
    primaryContainer = SeafoamContainer,
    onPrimaryContainer = OnSeafoamContainer,
    secondary = NightCoral,
    onSecondary = Color(0xFF391202),
    secondaryContainer = NightCoralContainer,
    onSecondaryContainer = OnNightCoralContainer,
    tertiary = NightPalmGreen,
    onTertiary = Color(0xFF042D1C),
    tertiaryContainer = Color(0xFF144230),
    onTertiaryContainer = FoamInk,
    background = NightOceanMid,
    onBackground = FoamInk,
    surface = DarkSurface,
    onSurface = FoamInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MistSlateInk,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorDark,
    onError = Color(0xFF601410),
)

val VillaDropShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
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
