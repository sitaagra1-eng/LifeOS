
package com.lifeos.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val database = LifeOSDatabase.getDatabase(appContext)

                val reminders = database
                    .reminderDao()
                    .getAllReminders()
                    .first()

                reminders.forEach { reminder ->
                    if (
                        !reminder.isCompleted &&
                        reminder.isNotificationEnabled &&
                        reminder.reminderTime > System.currentTimeMillis()
                    ) {
                        ReminderAlarmScheduler.schedule(
                            appContext,
                            reminder
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
