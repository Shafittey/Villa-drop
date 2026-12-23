package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VillaDropThemeTokens

@Composable
fun VillaCheckBox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    boxSize: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    onHeroSurface: Boolean = false,
) {
    val extraColors = VillaDropThemeTokens.extraColors
    val interactionSource = remember { MutableInteractionSource() }

    val scale by animateFloatAsState(
        targetValue = if (checked) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "checkbox_scale",
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            checked -> extraColors.confirmGreen
            onHeroSurface -> extraColors.onHeroCard.copy(alpha = 0.18f)
            else -> if (extraColors.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.62f)
        },
        label = "checkbox_bg",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            checked -> extraColors.confirmGreen
            onHeroSurface -> extraColors.onHeroCard.copy(alpha = 0.90f)
            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        },
        label = "checkbox_border",
    )

    val iconTint by animateColorAsState(
        targetValue = when {
            checked -> Color.White
            onHeroSurface -> extraColors.onHeroCard.copy(alpha = 0.50f)
            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
        },
        label = "checkbox_icon_tint",
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { this.contentDescription = contentDescription }
            .clip(RoundedCornerShape(cornerRadius + 4.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = (boxSize / 2) + 8.dp),
                role = Role.Checkbox,
                onClick = onCheckedChange,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(scale)
                .size(boxSize)
                .clip(shape)
                .background(containerColor)
                .border(
                    width = if (onHeroSurface) 2.5.dp else 2.dp,
                    color = borderColor,
                    shape = shape,
                ),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(boxSize * 0.62f),
            )
        }
    }
}
