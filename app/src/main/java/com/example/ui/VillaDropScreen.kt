package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessLow
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VillaStop
import com.example.ui.components.HistorySheet
import com.example.ui.components.NextStopHeroCard
import com.example.ui.components.QuickEntryBar
import com.example.ui.components.UpcomingStopRow
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun VillaDropScreen(
    uiState: VillaDropUiState,
    events: SharedFlow<VillaUiEvent>,
    onInputChanged: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onCheckOffStop: (VillaStop) -> Unit,
    onUndoComplete: (Long) -> Unit,
    onMoveToTop: (VillaStop) -> Unit,
    onAdjustGuestCount: (VillaStop, Int) -> Unit,
    onReaddFromHistory: (String) -> Unit,
    onToggleHistorySheet: (Boolean) -> Unit,
    onToggleClearDialog: (Boolean) -> Unit,
    onConfirmClearQueue: () -> Unit,
    onClearHistory: () -> Unit,
    onToggleKeepAwake: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    LaunchedEffect(events) {
        events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                is VillaUiEvent.StopCompleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_dropped_off, event.roomNumber),
                        actionLabel = context.getString(R.string.undo_action),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onUndoComplete(event.stopId)
                    }
                }

                is VillaUiEvent.GuestIncremented -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(
                            R.string.snackbar_added_guest,
                            event.roomNumber,
                            event.guestCount,
                        ),
                        duration = SnackbarDuration.Short,
                    )
                }

                is VillaUiEvent.MovedToTop -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_moved_to_top, event.roomNumber),
                        duration = SnackbarDuration.Short,
                    )
                }

                VillaUiEvent.EmptyInputAttempt -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.input_error_empty),
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    val handleCheckOff: (VillaStop) -> Unit = { stop ->
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onCheckOffStop(stop)
    }

    val handleSubmit: () -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSubmitInput()
    }

    val handleMoveToTop: (VillaStop) -> Unit = { stop ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onMoveToTop(stop)
    }

    val openNumberKeyboard: () -> Unit = {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp),
            )
        },
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            VillaDropTopBar(
                activeCount = uiState.activeStops.size,
                completedCount = uiState.completedStops.size,
                keepScreenAwake = uiState.keepScreenAwake,
                onToggleKeepAwake = onToggleKeepAwake,
                onOpenHistory = { onToggleHistorySheet(true) },
                onRequestClear = { onToggleClearDialog(true) },
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val isWideLayout = maxWidth >= 700.dp

                if (isWideLayout) {
                    WideDriverLayout(
                        uiState = uiState,
                        focusRequester = focusRequester,
                        onInputChanged = onInputChanged,
                        onSubmitInput = handleSubmit,
                        onCheckOffStop = handleCheckOff,
                        onMoveToTop = handleMoveToTop,
                        onAdjustGuestCount = onAdjustGuestCount,
                        onRequestKeyboard = openNumberKeyboard,
                    )
                } else {
                    CompactDriverLayout(
                        uiState = uiState,
                        focusRequester = focusRequester,
                        onInputChanged = onInputChanged,
                        onSubmitInput = handleSubmit,
                        onCheckOffStop = handleCheckOff,
                        onMoveToTop = handleMoveToTop,
                        onAdjustGuestCount = onAdjustGuestCount,
                        onRequestKeyboard = openNumberKeyboard,
                    )
                }
            }
        }
    }

    if (uiState.isHistorySheetOpen) {
        HistorySheet(
            completedStops = uiState.completedStops,
            onDismiss = { onToggleHistorySheet(false) },
            onReaddVilla = { room ->
                onReaddFromHistory(room)
                onToggleHistorySheet(false)
            },
            onClearHistory = onClearHistory,
        )
    }

    if (uiState.isClearDialogOpen) {
        AlertDialog(
            onDismissRequest = { onToggleClearDialog(false) },
            title = {
                Text(text = stringResource(R.string.clear_dialog_title))
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.clear_dialog_body,
                        uiState.activeStops.size,
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmClearQueue,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.testTag("confirm_clear_queue_button"),
                ) {
                    Text(text = stringResource(R.string.clear_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onToggleClearDialog(false) },
                    modifier = Modifier.testTag("cancel_clear_queue_button"),
                ) {
                    Text(text = stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun VillaDropTopBar(
    activeCount: Int,
    completedCount: Int,
    keepScreenAwake: Boolean,
    onToggleKeepAwake: () -> Unit,
    onOpenHistory: () -> Unit,
    onRequestClear: () -> Unit,
) {
    val subtitle = when (activeCount) {
        0 -> stringResource(R.string.subtitle_all_clear)
        1 -> stringResource(R.string.subtitle_one_stop)
        else -> stringResource(R.string.subtitle_stops_waiting, activeCount)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 10.dp, top = 12.dp, bottom = 8.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsBus,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = if (activeCount > 0) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
            )
        }

        IconButton(
            onClick = onToggleKeepAwake,
            modifier = Modifier.testTag("keep_awake_toggle"),
        ) {
            Icon(
                imageVector = if (keepScreenAwake) {
                    Icons.Rounded.BrightnessHigh
                } else {
                    Icons.Outlined.BrightnessLow
                },
                contentDescription = stringResource(
                    if (keepScreenAwake) R.string.keep_awake_on_desc else R.string.keep_awake_off_desc
                ),
                tint = if (keepScreenAwake) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp),
            )
        }

        IconButton(
            onClick = onOpenHistory,
            modifier = Modifier.testTag("history_button"),
        ) {
            if (completedCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Text(text = completedCount.coerceAtMost(99).toString())
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = stringResource(R.string.history_button_desc),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(23.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.history_button_desc),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(23.dp),
                )
            }
        }

        if (activeCount > 0) {
            IconButton(
                onClick = onRequestClear,
                modifier = Modifier.testTag("clear_queue_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = stringResource(R.string.clear_queue_desc),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactDriverLayout(
    uiState: VillaDropUiState,
    focusRequester: FocusRequester,
    onInputChanged: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onCheckOffStop: (VillaStop) -> Unit,
    onMoveToTop: (VillaStop) -> Unit,
    onAdjustGuestCount: (VillaStop, Int) -> Unit,
    onRequestKeyboard: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            if (uiState.activeStops.isEmpty()) {
                EmptyRouteState(
                    onTapPrompt = onRequestKeyboard,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                )
            } else {
                ActiveQueueList(
                    nextStop = uiState.nextStop,
                    upcomingStops = uiState.upcomingStops,
                    checkingOffIds = uiState.checkingOffIds,
                    onCheckOffStop = onCheckOffStop,
                    onMoveToTop = onMoveToTop,
                    onAdjustGuestCount = onAdjustGuestCount,
                    includeHero = true,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            QuickEntryBar(
                value = uiState.inputText,
                onValueChange = onInputChanged,
                onSubmit = onSubmitInput,
                focusRequester = focusRequester,
            )
        }
    }
}

@Composable
private fun WideDriverLayout(
    uiState: VillaDropUiState,
    focusRequester: FocusRequester,
    onInputChanged: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onCheckOffStop: (VillaStop) -> Unit,
    onMoveToTop: (VillaStop) -> Unit,
    onAdjustGuestCount: (VillaStop, Int) -> Unit,
    onRequestKeyboard: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        // Left pane: NEXT STOP hero card + quick numeric entry
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val hero = uiState.nextStop
                if (hero != null) {
                    AnimatedNextStop(
                        stop = hero,
                        isCheckingOff = hero.id in uiState.checkingOffIds,
                        onCheckOff = { onCheckOffStop(hero) },
                        onAdjustGuestCount = { delta -> onAdjustGuestCount(hero, delta) },
                    )
                } else {
                    EmptyRouteState(
                        onTapPrompt = onRequestKeyboard,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            QuickEntryBar(
                value = uiState.inputText,
                onValueChange = onInputChanged,
                onSubmit = onSubmitInput,
                focusRequester = focusRequester,
                modifier = Modifier.padding(top = 12.dp),
            )
        }

        // Right pane: Upcoming queue
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            if (uiState.upcomingStops.isNotEmpty()) {
                ActiveQueueList(
                    nextStop = null,
                    upcomingStops = uiState.upcomingStops,
                    checkingOffIds = uiState.checkingOffIds,
                    onCheckOffStop = onCheckOffStop,
                    onMoveToTop = onMoveToTop,
                    onAdjustGuestCount = onAdjustGuestCount,
                    includeHero = false,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.coming_up_label, 0),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveQueueList(
    nextStop: VillaStop?,
    upcomingStops: List<VillaStop>,
    checkingOffIds: Set<Long>,
    onCheckOffStop: (VillaStop) -> Unit,
    onMoveToTop: (VillaStop) -> Unit,
    onAdjustGuestCount: (VillaStop, Int) -> Unit,
    includeHero: Boolean,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.testTag("villa_queue_list"),
    ) {
        if (includeHero && nextStop != null) {
            item(key = "hero_slot") {
                AnimatedNextStop(
                    stop = nextStop,
                    isCheckingOff = nextStop.id in checkingOffIds,
                    onCheckOff = { onCheckOffStop(nextStop) },
                    onAdjustGuestCount = { delta -> onAdjustGuestCount(nextStop, delta) },
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
        }

        if (upcomingStops.isNotEmpty()) {
            item(key = "upcoming_header") {
                Text(
                    text = stringResource(R.string.coming_up_label, upcomingStops.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 2.dp),
                )
            }

            itemsIndexed(
                items = upcomingStops,
                key = { _, stop -> stop.id },
            ) { index, stop ->
                UpcomingStopRow(
                    stop = stop,
                    positionNumber = index + 2,
                    isCheckingOff = stop.id in checkingOffIds,
                    onCheckOff = { onCheckOffStop(stop) },
                    onMoveToTop = { onMoveToTop(stop) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        placementSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        fadeOutSpec = spring(stiffness = Spring.StiffnessMedium),
                    ),
                )
            }
        }
    }
}

@Composable
private fun AnimatedNextStop(
    stop: VillaStop,
    isCheckingOff: Boolean,
    onCheckOff: () -> Unit,
    onAdjustGuestCount: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = stop,
        contentKey = { it.id },
        transitionSpec = {
            (slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                initialOffsetY = { it / 2 },
            ) + fadeIn()).togetherWith(
                slideOutVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    targetOffsetY = { -it / 2 },
                ) + fadeOut()
            ).using(SizeTransform(clip = false))
        },
        label = "next_stop_transition",
        modifier = modifier,
    ) { targetStop ->
        NextStopHeroCard(
            stop = targetStop,
            isCheckingOff = isCheckingOff && targetStop.id == stop.id,
            onCheckOff = onCheckOff,
            onAdjustGuestCount = onAdjustGuestCount,
        )
    }
}

@Composable
private fun EmptyRouteState(
    onTapPrompt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .clickable(onClick = onTapPrompt)
            .padding(vertical = 12.dp)
            .testTag("empty_state_container"),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 1.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_island_empty_1798000554229),
                contentDescription = stringResource(R.string.empty_illustration_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.empty_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        )
    }
}
