package com.example.data

import kotlinx.coroutines.flow.Flow

class WaterRepository(private val waterDao: WaterDao) {
    val allLogs: Flow<List<WaterLog>> = waterDao.getAllLogs()
    val allReminders: Flow<List<WaterReminder>> = waterDao.getAllReminders()

    fun getLogsForDate(dateString: String): Flow<List<WaterLog>> = waterDao.getLogsForDate(dateString)

    suspend fun insertLog(log: WaterLog): Long = waterDao.insertLog(log)

    suspend fun deleteLogById(id: Int) = waterDao.deleteLogById(id)

    suspend fun getAllRemindersSync(): List<WaterReminder> = waterDao.getAllRemindersSync()

    suspend fun getReminderById(id: Int): WaterReminder? = waterDao.getReminderById(id)

    suspend fun insertReminder(reminder: WaterReminder): Long = waterDao.insertReminder(reminder)

    suspend fun updateReminder(reminder: WaterReminder) = waterDao.updateReminder(reminder)

    suspend fun deleteReminder(reminder: WaterReminder) = waterDao.deleteReminder(reminder)
}
