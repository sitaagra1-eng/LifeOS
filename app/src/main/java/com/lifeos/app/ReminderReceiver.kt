
package com.lifeos.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val reminderId = intent.getIntExtra("reminderId", 0)
        val title = intent.getStringExtra("title") ?: "LifeOS Reminder"
        val description = intent.getStringExtra("description")
            ?: "You have a scheduled reminder."

        val channelId = "lifeos_reminders"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "LifeOS Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = "Notifications for scheduled reminders"
            }

            notificationManager.createNotificationChannel(channel)
        }

        val hasPermission =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val openAppIntent = Intent(context, MainActivity::class.java)

            val pendingIntent = PendingIntent.getActivity(
                context,
                reminderId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(description)
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(description)
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(reminderId, notification)
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val database = LifeOSDatabase.getDatabase(appContext)
                val dao = database.reminderDao()

                val reminder = dao.getReminderById(reminderId)
                    ?: return@launch

                if (reminder.isCompleted || !reminder.isNotificationEnabled) {
                    return@launch
                }

                val calendar = Calendar.getInstance().apply {
                    timeInMillis = reminder.reminderTime
                }

                when (reminder.repeatType) {
                    "Daily" -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                    "Weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                    "Monthly" -> calendar.add(Calendar.MONTH, 1)
                    else -> return@launch
                }

                val nextTime = calendar.timeInMillis

                dao.updateReminderTime(reminderId, nextTime)

                val updatedReminder = reminder.copy(
                    reminderTime = nextTime
                )

                ReminderAlarmScheduler.schedule(
                    appContext,
                    updatedReminder
                )

            } finally {
                pendingResult.finish()
            }
        }
    }
}
