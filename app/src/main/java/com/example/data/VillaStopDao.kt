package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VillaStopDao {

    @Query(
        "SELECT * FROM villa_stops " +
            "WHERE completedAtMillis IS NULL " +
            "ORDER BY sortOrder ASC, addedAtMillis ASC, id ASC"
    )
    fun observeActiveStops(): Flow<List<VillaStop>>

    @Query(
        "SELECT * FROM villa_stops " +
            "WHERE completedAtMillis IS NOT NULL " +
            "ORDER BY completedAtMillis DESC " +
            "LIMIT 50"
    )
    fun observeCompletedStops(): Flow<List<VillaStop>>

    @Query(
        "SELECT * FROM villa_stops " +
            "WHERE LOWER(roomNumber) = LOWER(:roomNumber) AND completedAtMillis IS NULL " +
            "LIMIT 1"
    )
    suspend fun findActiveByRoom(roomNumber: String): VillaStop?

    @Query("SELECT MAX(sortOrder) FROM villa_stops WHERE completedAtMillis IS NULL")
    suspend fun getMaxSortOrder(): Long?

    @Query("SELECT MIN(sortOrder) FROM villa_stops WHERE completedAtMillis IS NULL")
    suspend fun getMinSortOrder(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stop: VillaStop): Long

    @Update
    suspend fun update(stop: VillaStop)

    @Query("UPDATE villa_stops SET completedAtMillis = :completedAt WHERE id = :id")
    suspend fun markCompleted(id: Long, completedAt: Long)

    @Query(
        "UPDATE villa_stops " +
            "SET completedAtMillis = NULL, sortOrder = :sortOrder " +
            "WHERE id = :id"
    )
    suspend fun restoreToTop(id: Long, sortOrder: Long)

    @Query("UPDATE villa_stops SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun moveToTop(id: Long, sortOrder: Long)

    @Query("UPDATE villa_stops SET guestCount = :guestCount WHERE id = :id")
    suspend fun updateGuestCount(id: Long, guestCount: Int)

    @Query("DELETE FROM villa_stops WHERE completedAtMillis IS NULL")
    suspend fun clearActive()

    @Query("DELETE FROM villa_stops WHERE completedAtMillis IS NOT NULL")
    suspend fun clearCompleted()
}
