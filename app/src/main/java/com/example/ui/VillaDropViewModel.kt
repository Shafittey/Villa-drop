package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AddVillaResult
import com.example.data.VillaStop
import com.example.data.VillaStopRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface VillaUiEvent {
    data class StopCompleted(val stopId: Long, val roomNumber: String) : VillaUiEvent
    data class GuestIncremented(val roomNumber: String, val guestCount: Int) : VillaUiEvent
    data class MovedToTop(val roomNumber: String) : VillaUiEvent
    data object EmptyInputAttempt : VillaUiEvent
}

data class VillaDropUiState(
    val activeStops: List<VillaStop> = emptyList(),
    val completedStops: List<VillaStop> = emptyList(),
    val checkingOffIds: Set<Long> = emptySet(),
    val inputText: String = "",
    val isHistorySheetOpen: Boolean = false,
    val isClearDialogOpen: Boolean = false,
    val keepScreenAwake: Boolean = true,
) {
    val nextStop: VillaStop? get() = activeStops.firstOrNull()
    val upcomingStops: List<VillaStop>
        get() = if (activeStops.size > 1) activeStops.drop(1) else emptyList()
}

private data class LocalControlsState(
    val inputText: String = "",
    val checkingOffIds: Set<Long> = emptySet(),
    val isHistorySheetOpen: Boolean = false,
    val isClearDialogOpen: Boolean = false,
    val keepScreenAwake: Boolean = true,
)

class VillaDropViewModel(
    private val repository: VillaStopRepository,
) : ViewModel() {

    private val localControls = MutableStateFlow(LocalControlsState())
    private val _events = MutableSharedFlow<VillaUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<VillaUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<VillaDropUiState> = combine(
        repository.activeStops,
        repository.completedStops,
        localControls,
    ) { active, completed, controls ->
        VillaDropUiState(
            activeStops = active,
            completedStops = completed,
            checkingOffIds = controls.checkingOffIds,
            inputText = controls.inputText,
            isHistorySheetOpen = controls.isHistorySheetOpen,
            isClearDialogOpen = controls.isClearDialogOpen,
            keepScreenAwake = controls.keepScreenAwake,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VillaDropUiState(),
    )

    fun onInputChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(5)
        localControls.update { it.copy(inputText = digitsOnly) }
    }

    fun submitInput() {
        val current = localControls.value.inputText
        if (current.isBlank() || current.all { it == '0' }) {
            _events.tryEmit(VillaUiEvent.EmptyInputAttempt)
            return
        }
        viewModelScope.launch {
            when (val result = repository.addOrIncrementVilla(current)) {
                is AddVillaResult.AddedNew -> {
                    localControls.update { it.copy(inputText = "") }
                }

                is AddVillaResult.IncrementedExisting -> {
                    localControls.update { it.copy(inputText = "") }
                    _events.emit(
                        VillaUiEvent.GuestIncremented(
                            roomNumber = result.roomNumber,
                            guestCount = result.guestCount,
                        )
                    )
                }

                null -> _events.emit(VillaUiEvent.EmptyInputAttempt)
            }
        }
    }

    fun checkOffStop(stop: VillaStop) {
        if (stop.id in localControls.value.checkingOffIds) return
        localControls.update { it.copy(checkingOffIds = it.checkingOffIds + stop.id) }
        viewModelScope.launch {
            // Short delay so the driver sees the checkbox snap to checked before removal
            delay(CHECK_OFF_ANIMATION_DELAY_MS)
            repository.completeStop(stop.id)
            localControls.update { it.copy(checkingOffIds = it.checkingOffIds - stop.id) }
            _events.emit(VillaUiEvent.StopCompleted(stop.id, stop.roomNumber))
        }
    }

    fun undoComplete(stopId: Long) {
        viewModelScope.launch {
            repository.restoreStopToTop(stopId)
        }
    }

    fun moveToTop(stop: VillaStop) {
        viewModelScope.launch {
            repository.moveToTop(stop.id)
            _events.emit(VillaUiEvent.MovedToTop(stop.roomNumber))
        }
    }

    fun adjustGuestCount(stop: VillaStop, delta: Int) {
        viewModelScope.launch {
            repository.adjustGuestCount(stop, delta)
        }
    }

    fun readdFromHistory(roomNumber: String) {
        viewModelScope.launch {
            when (val result = repository.addOrIncrementVilla(roomNumber)) {
                is AddVillaResult.IncrementedExisting -> {
                    _events.emit(
                        VillaUiEvent.GuestIncremented(
                            roomNumber = result.roomNumber,
                            guestCount = result.guestCount,
                        )
                    )
                }

                else -> Unit
            }
        }
    }

    fun setHistorySheetOpen(open: Boolean) {
        localControls.update { it.copy(isHistorySheetOpen = open) }
    }

    fun setClearDialogOpen(open: Boolean) {
        localControls.update { it.copy(isClearDialogOpen = open) }
    }

    fun clearActiveQueue() {
        viewModelScope.launch {
            repository.clearActiveQueue()
            localControls.update { it.copy(isClearDialogOpen = false) }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun toggleKeepScreenAwake() {
        localControls.update { it.copy(keepScreenAwake = !it.keepScreenAwake) }
    }

    class Factory(
        private val repository: VillaStopRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(VillaDropViewModel::class.java)) {
                return VillaDropViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        private const val CHECK_OFF_ANIMATION_DELAY_MS = 260L
    }
}
