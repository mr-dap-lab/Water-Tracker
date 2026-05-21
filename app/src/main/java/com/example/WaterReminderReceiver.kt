package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class WaterReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra("reminder_id", -1)
        val hour = intent.getIntExtra("hour", 8)
        val minute = intent.getIntExtra("minute", 0)

        if (reminderId != -1) {
            // Show a beautiful water reminder notification
            showNotification(context, reminderId, hour, minute)

            // Reschedule the alarm for tomorrow to ensure continuity
            rescheduleNextAlarm(context, reminderId, hour, minute)
        }
    }

    private fun showNotification(context: Context, reminderId: Int, hour: Int, minute: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "water_reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Water Reminders"
            val descriptionText = "Daily hydration and water logs alerts"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            reminderId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hydrationMessages = listOf(
            "Time to take a sip of water! Stay energized and hydrated. 💧",
            "A glass of water a day keeps fatigue away! Drink some now. 🌊",
            "Hydration check! Grab a tall glass and refresh yourself. 🧊",
            "Keep your water goals on track. Time for a quick drink! 💧",
            "A quick glass of water can boost your focus and energy right now. 🧠⚡"
        )
        val message = hydrationMessages[reminderId.coerceAtLeast(0) % hydrationMessages.size]

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Fallback standard system resource icon
            .setContentTitle("Drink Water Reminder 💧")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(reminderId, notification)
    }

    private fun rescheduleNextAlarm(context: Context, reminderId: Int, hour: Int, minute: Int) {
        val alarmScheduler = WaterAlarmScheduler(context)
        alarmScheduler.scheduleAlarm(reminderId, hour, minute)
    }
}
