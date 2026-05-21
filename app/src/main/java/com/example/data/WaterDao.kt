package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<WaterLog>>

    @Query("SELECT * FROM water_logs WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getLogsForDate(dateString: String): Flow<List<WaterLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WaterLog): Long

    @Delete
    suspend fun deleteLog(log: WaterLog)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)

    // Reminders
    @Query("SELECT * FROM water_reminders ORDER BY hour ASC, minute ASC")
    fun getAllReminders(): Flow<List<WaterReminder>>

    @Query("SELECT * FROM water_reminders ORDER BY hour ASC, minute ASC")
    suspend fun getAllRemindersSync(): List<WaterReminder>

    @Query("SELECT * FROM water_reminders WHERE id = :id")
    suspend fun getReminderById(id: Int): WaterReminder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: WaterReminder): Long

    @Update
    suspend fun updateReminder(reminder: WaterReminder)

    @Delete
    suspend fun deleteReminder(reminder: WaterReminder)
}
