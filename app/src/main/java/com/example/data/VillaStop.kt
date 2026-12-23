package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "villa_stops")
data class VillaStop(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val roomNumber: String,
    val guestCount: Int = 1,
    val sortOrder: Long,
    val addedAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null,
)
