package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_reminders")
data class WaterReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int, // 0-23
    val minute: Int, // 0-59
    val isEnabled: Boolean = true
)
