package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.data.model.TaskEntity

object NotificationHelper {
    private const val CHANNEL_ID = "tapasya_notifications"
    private const val CHANNEL_NAME = "Tapasya Study Timers"
    private const val CHANNEL_DESC = "Notifications for Task Timers and Focus check-ins"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showTaskCompletionNotification(context: Context, task: TaskEntity) {
        createNotificationChannel(context)
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("OPEN_TASK_ID", task.id)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                task.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("⏱️ Tapasya Timer Ended: ${task.title}")
                .setContentText("Did you complete this task? Tap to record your focus score or extend.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            with(NotificationManagerCompat.from(context)) {
                notify(task.id + 1000, builder.build())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showReminderNotification(context: Context, task: TaskEntity) {
        createNotificationChannel(context)
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("OPEN_TASK_ID", task.id)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                task.id + 5000,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("🔔 Tapasya Check-in Required!")
                .setContentText("You haven't responded for '${task.title}'. Did you complete it or need to extend?")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            with(NotificationManagerCompat.from(context)) {
                notify(task.id + 2000, builder.build())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
