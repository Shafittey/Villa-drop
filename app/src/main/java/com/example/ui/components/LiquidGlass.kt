package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VillaDropThemeTokens

/**
 * Luminous atmospheric mesh gradient backdrop designed for iOS-style Liquid Glass refraction.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = VillaDropThemeTokens.extraColors
    val orbAlphaMain = if (colors.isDark) 0.42f else 0.48f
    val orbAlphaAccent = if (colors.isDark) 0.28f else 0.34f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(colors.bgTop, colors.bgMid, colors.bgBottom),
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                // Upper-left aqua glass orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbOne.copy(alpha = orbAlphaMain), Color.Transparent),
                        center = Offset(w * 0.16f, h * 0.14f),
                        radius = w * 0.78f,
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.16f, h * 0.14f),
                )
                // Upper-right cool sky/indigo orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbTwo.copy(alpha = orbAlphaMain * 0.9f), Color.Transparent),
                        center = Offset(w * 0.92f, h * 0.24f),
                        radius = w * 0.72f,
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.92f, h * 0.24f),
                )
                // Lower-center warm coral pearl orb for soft refraction behind bottom dock
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbThree.copy(alpha = orbAlphaAccent), Color.Transparent),
                        center = Offset(w * 0.72f, h * 0.84f),
                        radius = w * 0.68f,
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.72f, h * 0.84f),
                )
                // Lower-left aqua echo orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbOne.copy(alpha = orbAlphaAccent * 0.95f), Color.Transparent),
                        center = Offset(w * 0.10f, h * 0.76f),
                        radius = w * 0.58f,
                    ),
                    radius = w * 0.58f,
                    center = Offset(w * 0.10f, h * 0.76f),
                )
            },
        content = content,
    )
}

/**
 * Frosted translucent glass card with diagonal specular rim and glossy top sheen.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    shadowElevation: Dp = 10.dp,
    borderWidth: Dp = 1.25.dp,
    cornerRadiusForSheen: Dp = 24.dp,
    customFillBrush: Brush? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = VillaDropThemeTokens.extraColors
    val fillBrush = customFillBrush ?: Brush.verticalGradient(
        colors = listOf(colors.glassFillTop, colors.glassFillBottom),
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            colors.glassRimTop,
            colors.glassRimMid,
            colors.glassRimBottom,
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 500f),
    )

    val ambientShadow = if (colors.isDark) {
        Color.Black.copy(alpha = 0.42f)
    } else {
        Color(0xFF0A4D57).copy(alpha = 0.11f)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = ambientShadow,
                spotColor = ambientShadow,
                clip = false,
            )
            .clip(shape)
            .background(brush = fillBrush)
            .drawWithContent {
                drawContent()
                // Crisp glossy top-edge specular sheen
                val sheenHeight = (size.height * 0.34f).coerceAtMost(28.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.glassHighlight.copy(alpha = if (colors.isDark) 0.16f else 0.42f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = sheenHeight,
                    ),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(
                        width = (size.width - 2.dp.toPx()).coerceAtLeast(0f),
                        height = sheenHeight,
                    ),
                    cornerRadius = CornerRadius(cornerRadiusForSheen.toPx(), cornerRadiusForSheen.toPx()),
                )
            }
            .border(width = borderWidth, brush = rimBrush, shape = shape),
        content = content,
    )
}

/**
 * Circular 48dp+ liquid glass icon button with glossy specular rim.
 */
@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSize: Dp = 44.dp,
    activeTint: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = VillaDropThemeTokens.extraColors
    val interactionSource = remember { MutableInteractionSource() }
    val fillBrush = if (activeTint) {
        Brush.verticalGradient(
            colors = listOf(
                colors.heroGlassStart.copy(alpha = if (colors.isDark) 0.45f else 0.18f),
                colors.heroGlassEnd.copy(alpha = if (colors.isDark) 0.25f else 0.10f),
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(colors.glassFillTop, colors.glassFillBottom),
        )
    }
    val rimBrush = Brush.linearGradient(
        colors = listOf(colors.glassRimTop, colors.glassRimMid, colors.glassRimBottom),
        start = Offset(0f, 0f),
        end = Offset(120f, 120f),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, radius = 24.dp),
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(visualSize)
                .clip(CircleShape)
                .background(brush = fillBrush)
                .drawWithContent {
                    drawContent()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.glassHighlight.copy(alpha = if (colors.isDark) 0.22f else 0.50f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.48f,
                        ),
                        topLeft = Offset(2.dp.toPx(), 1.dp.toPx()),
                        size = Size(
                            width = (size.width - 4.dp.toPx()).coerceAtLeast(0f),
                            height = size.height * 0.46f,
                        ),
                        cornerRadius = CornerRadius(size.width / 2f, size.height / 2f),
                    )
                }
                .border(width = 1.1.dp, brush = rimBrush, shape = CircleShape),
            content = content,
        )
    }
}
