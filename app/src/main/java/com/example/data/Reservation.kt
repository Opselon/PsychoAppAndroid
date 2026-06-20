package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reservations")
data class Reservation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val phoneNumber: String,
    val notes: String,
    val packageType: String,
    val timestamp: Long = System.currentTimeMillis()
)
