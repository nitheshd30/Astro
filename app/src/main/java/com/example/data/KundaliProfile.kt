package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kundali_profiles")
data class KundaliProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val gender: String, // Male, Female, Other
    val dobDay: Int,
    val dobMonth: Int, // 1 - 12
    val dobYear: Int,
    val timeHour: Int, // 0 - 23
    val timeMinute: Int, // 0 - 59
    val birthPlace: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double = 5.5, // Default IST
    val isPrimary: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
