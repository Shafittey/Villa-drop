package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VillaStop
import com.example.ui.theme.VillaDropThemeTokens

@Composable
fun NextStopHeroCard(
    stop: VillaStop,
    isCheckingOff: Boolean,
    onCheckOff: () -> Unit,
    onAdjustGuestCount: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = VillaDropThemeTokens.extraColors
    val shape = RoundedCornerShape(30.dp)
    val heroFill = Brush.linearGradient(
        colors = listOf(
            extraColors.heroGlassStart,
            extraColors.heroGlassMid,
            extraColors.heroGlassEnd,
        ),
        start = Offset(0f, 0f),
        end = Offset(950f, 700f),
    )

    val displayFontSize = when {
        stop.roomNumber.length <= 3 -> 60.sp
        stop.roomNumber.length <= 6 -> 46.sp
        stop.roomNumber.length <= 10 -> 34.sp
        else -> 28.sp
    }

    LiquidGlassSurface(
        shape = shape,
        shadowElevation = 14.dp,
        borderWidth = 1.4.dp,
        cornerRadiusForSheen = 30.dp,
        customFillBrush = heroFill,
        modifier = modifier
            .fillMaxWidth()
            .testTag("next_stop_card")
            .animateContentSize(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val arcColor = Color.White.copy(alpha = 0.09f)
                    drawCircle(
                        color = arcColor,
                        radius = size.minDimension * 0.90f,
                        center = Offset(size.width * 0.94f, size.height * 0.08f),
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                    drawCircle(
                        color = arcColor,
                        radius = size.minDimension * 0.58f,
                        center = Offset(size.width * 0.94f, size.height * 0.08f),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
                .padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(extraColors.nextStopBadgeBg.copy(alpha = 0.94f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(50),
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsBus,
                                contentDescription = null,
                                tint = extraColors.nextStopBadgeText,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.next_stop_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = extraColors.nextStopBadgeText,
                            )
                        }
                    }

                    if (stop.guestCount > 1) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(extraColors.onHeroCard.copy(alpha = 0.18f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.30f),
                                    shape = RoundedCornerShape(50),
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.People,
                                    contentDescription = null,
                                    tint = extraColors.onHeroCard,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.guests_count_label, stop.guestCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extraColors.onHeroCard,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.rm_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = extraColors.onHeroCardMuted,
                        )
                        Text(
                            text = stop.roomNumber,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = displayFontSize,
                                lineHeight = (displayFontSize.value + 4f).sp,
                                textDecoration = if (isCheckingOff) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                },
                            ),
                            color = if (isCheckingOff) {
                                extraColors.onHeroCard.copy(alpha = 0.65f)
                            } else {
                                extraColors.onHeroCard
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    VillaCheckBox(
                        checked = isCheckingOff,
                        onCheckedChange = onCheckOff,
                        contentDescription = stringResource(R.string.checkbox_desc, stop.roomNumber),
                        boxSize = 62.dp,
                        cornerRadius = 20.dp,
                        onHeroSurface = true,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("next_stop_checkbox"),
                    )
                }

                if (stop.guestCount > 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IconButton(
                            onClick = { onAdjustGuestCount(-1) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(extraColors.onHeroCard.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(
                                    R.string.remove_guest_desc,
                                    stop.roomNumber,
                                ),
                                tint = extraColors.onHeroCard,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = { onAdjustGuestCount(1) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(extraColors.onHeroCard.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(
                                    R.string.add_guest_desc,
                                    stop.roomNumber,
                                ),
                                tint = extraColors.onHeroCard,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingStopRow(
    stop: VillaStop,
    positionNumber: Int,
    isCheckingOff: Boolean,
    onCheckOff: () -> Unit,
    onMoveToTop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    val extraColors = VillaDropThemeTokens.extraColors

    LiquidGlassSurface(
        shape = shape,
        shadowElevation = 6.dp,
        borderWidth = 1.15.dp,
        cornerRadiusForSheen = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("queue_item_${stop.roomNumber}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onCheckOff)
                .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (extraColors.isDark) {
                            Color.White.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = extraColors.glassRimTop.copy(alpha = 0.55f),
                        shape = CircleShape,
                    ),
            ) {
                Text(
                    text = positionNumber.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.rm_number_display, stop.roomNumber),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = if (stop.roomNumber.length > 8) 18.sp else 22.sp,
                        textDecoration = if (isCheckingOff) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        },
                    ),
                    color = if (isCheckingOff) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (stop.guestCount > 1) {
                    Text(
                        text = stringResource(R.string.guests_count_label, stop.guestCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            IconButton(
                onClick = onMoveToTop,
                modifier = Modifier.testTag("move_to_top_${stop.roomNumber}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = stringResource(R.string.move_to_top_desc, stop.roomNumber),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }

            VillaCheckBox(
                checked = isCheckingOff,
                onCheckedChange = onCheckOff,
                contentDescription = stringResource(R.string.checkbox_desc, stop.roomNumber),
                boxSize = 36.dp,
                cornerRadius = 12.dp,
                onHeroSurface = false,
                modifier = Modifier
                    .size(50.dp)
                    .testTag("queue_item_checkbox_${stop.roomNumber}"),
            )
        }
    }
}
