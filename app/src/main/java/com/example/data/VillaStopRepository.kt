package com.example.data

import kotlinx.coroutines.flow.Flow

sealed interface AddVillaResult {
    data class AddedNew(val roomNumber: String) : AddVillaResult
    data class IncrementedExisting(val roomNumber: String, val guestCount: Int) : AddVillaResult
}

class VillaStopRepository(private val dao: VillaStopDao) {

    val activeStops: Flow<List<VillaStop>> = dao.observeActiveStops()
    val completedStops: Flow<List<VillaStop>> = dao.observeCompletedStops()

    suspend fun addOrIncrementVilla(rawInput: String): AddVillaResult? {
        val normalized = normalizeRoomNumber(rawInput) ?: return null
        val existing = dao.findActiveByRoom(normalized)
        return if (existing != null) {
            val newCount = (existing.guestCount + 1).coerceAtMost(99)
            dao.updateGuestCount(existing.id, newCount)
            AddVillaResult.IncrementedExisting(normalized, newCount)
        } else {
            val nextOrder = (dao.getMaxSortOrder() ?: 0L) + 1L
            dao.insert(
                VillaStop(
                    roomNumber = normalized,
                    guestCount = 1,
                    sortOrder = nextOrder,
                )
            )
            AddVillaResult.AddedNew(normalized)
        }
    }

    suspend fun completeStop(stopId: Long) {
        dao.markCompleted(stopId, System.currentTimeMillis())
    }

    suspend fun restoreStopToTop(stopId: Long) {
        val topOrder = (dao.getMinSortOrder() ?: 1L) - 1L
        dao.restoreToTop(stopId, topOrder)
    }

    suspend fun moveToTop(stopId: Long) {
        val topOrder = (dao.getMinSortOrder() ?: 1L) - 1L
        dao.moveToTop(stopId, topOrder)
    }

    suspend fun adjustGuestCount(stop: VillaStop, delta: Int) {
        val newCount = (stop.guestCount + delta).coerceIn(1, 99)
        if (newCount != stop.guestCount) {
            dao.updateGuestCount(stop.id, newCount)
        }
    }

    suspend fun clearActiveQueue() {
        dao.clearActive()
    }

    suspend fun clearHistory() {
        dao.clearCompleted()
    }

    companion object {
        fun normalizeRoomNumber(raw: String): String? {
            val digits = raw.filter { it.isDigit() }.trimStart('0')
            return if (digits.isEmpty()) null else digits.take(5)
        }
    }
}
