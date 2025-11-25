package com.example.taskscheduler

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // 📦 Extract data passed from the alarm
        val taskName = intent.getStringExtra("task_name") ?: "Task Reminder"
        val notificationId = intent.getIntExtra("notification_id", 0)

        // 📢 Create the notification channel (required for Android 8+)
        createNotificationChannel(context)

        // 🔔 Show the notification
        showNotification(context, taskName, notificationId)
    }

    // 📺 Creates a "channel" for organizing notifications
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH // ✅ Changed to HIGH (makes sound/vibration)
            ).apply {
                description = "Notifications for scheduled task reminders"
                enableVibration(true) // ✅ Added vibration
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    // 🔔 Builds and displays the notification
    private fun showNotification(context: Context, taskName: String, notificationId: Int) {
        // 📱 When user taps notification, open TaskListActivity
        val notificationIntent = Intent(context, TaskListActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 🎨 Build the notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_clock) // ✅ Now this icon exists!
            .setContentTitle("Task Reminder")
            .setContentText(taskName)
            .setPriority(NotificationCompat.PRIORITY_HIGH) // ✅ High priority
            .setContentIntent(pendingIntent) // Open app when tapped
            .setAutoCancel(true) // Dismiss when tapped
            .setDefaults(NotificationCompat.DEFAULT_ALL) // ✅ Sound + vibration
            .build()

        // 📤 Send the notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }

    companion object {
        private const val CHANNEL_ID = "task_reminders"
    }
}