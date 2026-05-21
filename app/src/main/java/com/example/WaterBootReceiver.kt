package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.WaterDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WaterBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val database = WaterDatabase.getDatabase(context)
            val scheduler = WaterAlarmScheduler(context)

            CoroutineScope(Dispatchers.IO).launch {
                val reminders = database.waterDao.getAllRemindersSync()
                reminders.forEach { reminder ->
                    if (reminder.isEnabled) {
                        scheduler.scheduleAlarm(reminder.id, reminder.hour, reminder.minute)
                    }
                }
            }
        }
    }
}
