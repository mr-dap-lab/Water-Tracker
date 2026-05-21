package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WaterDatabase
import com.example.data.WaterLog
import com.example.data.WaterReminder
import com.example.data.WaterRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DaySummary(
    val dateString: String,
    val dayName: String,
    val totalMl: Int
)

@OptIn(ExperimentalCoroutinesApi::class)
class WaterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = WaterDatabase.getDatabase(application)
    private val repository = WaterRepository(database.waterDao)
    private val alarmScheduler = WaterAlarmScheduler(application)

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val todayDateString: String
        get() = sdf.format(Date())

    private val _selectedDate = MutableStateFlow(todayDateString)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val sharedPrefs = application.getSharedPreferences("water_tracker_prefs", Application.MODE_PRIVATE)
    private val _dailyGoalMl = MutableStateFlow(sharedPrefs.getInt("daily_goal", 2000))
    val dailyGoalMl: StateFlow<Int> = _dailyGoalMl.asStateFlow()

    // Logs for selected date
    val selectedDateLogs: StateFlow<List<WaterLog>> = _selectedDate
        .flatMapLatest { date -> repository.getLogsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sum for selected date
    val selectedDateTotalMl: StateFlow<Int> = selectedDateLogs
        .map { logs -> logs.sumOf { it.amountMl } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // History for past 7 days (List of summaries for graphing/visualizing)
    val past7DaysLogs: StateFlow<List<DaySummary>> = repository.allLogs
        .map { logs ->
            val calendar = Calendar.getInstance()
            val summaries = mutableListOf<DaySummary>()

            for (i in 0 until 7) {
                val date = calendar.time
                val dateStr = sdf.format(date)
                val dayLogs = logs.filter { it.dateString == dateStr }
                val total = dayLogs.sumOf { it.amountMl }

                val displayName = if (i == 0) "Today" else {
                    SimpleDateFormat("E", Locale.getDefault()).format(date)
                }

                summaries.add(DaySummary(dateStr, displayName, total))
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            }
            summaries.reversed()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReminders: StateFlow<List<WaterReminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun updateDailyGoal(goalMl: Int) {
        if (goalMl > 0) {
            _dailyGoalMl.value = goalMl
            sharedPrefs.edit().putInt("daily_goal", goalMl).apply()
        }
    }

    fun addWaterLog(amountMl: Int) {
        viewModelScope.launch {
            val log = WaterLog(
                amountMl = amountMl,
                dateString = _selectedDate.value
            )
            repository.insertLog(log)
        }
    }

    fun deleteWaterLog(id: Int) {
        viewModelScope.launch {
            repository.deleteLogById(id)
        }
    }

    // Reminders
    fun addReminder(hour: Int, minute: Int) {
        viewModelScope.launch {
            val reminder = WaterReminder(hour = hour, minute = minute, isEnabled = true)
            val generatedId = repository.insertReminder(reminder).toInt()
            alarmScheduler.scheduleAlarm(generatedId, hour, minute)
        }
    }

    fun toggleReminder(reminder: WaterReminder) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = !reminder.isEnabled)
            repository.updateReminder(updated)
            if (updated.isEnabled) {
                alarmScheduler.scheduleAlarm(updated.id, updated.hour, updated.minute)
            } else {
                alarmScheduler.cancelAlarm(updated.id)
            }
        }
    }

    fun deleteReminder(reminder: WaterReminder) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(reminder.id)
            repository.deleteReminder(reminder)
        }
    }
}
