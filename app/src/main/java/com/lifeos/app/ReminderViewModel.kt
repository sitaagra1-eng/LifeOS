
package com.lifeos.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(
    application: Application,
    private val repository: ReminderRepository
) : AndroidViewModel(application) {

    val allReminders = repository.allReminders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val activeReminders = repository.activeReminders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val completedReminders = repository.completedReminders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun hasExactAlarmPermission(): Boolean {
        return ReminderAlarmScheduler.canScheduleExactAlarms(
            getApplication()
        )
    }

    fun requestExactAlarmPermission() {
        ReminderAlarmScheduler.openExactAlarmSettings(
            getApplication()
        )
    }

    fun addReminder(
        title: String,
        description: String,
        reminderTime: Long,
        repeatType: String,
        category: String
    ) {
        viewModelScope.launch {
            val reminder = ReminderEntity(
                title = title,
                description = description,
                reminderTime = reminderTime,
                repeatType = repeatType,
                category = category
            )

            val generatedId = repository.insert(reminder)

            val savedReminder = reminder.copy(
                id = generatedId.toInt()
            )

            ReminderAlarmScheduler.schedule(
                getApplication(),
                savedReminder
            )
        }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            ReminderAlarmScheduler.cancel(
                getApplication(),
                reminder.id
            )

            repository.update(reminder)

            ReminderAlarmScheduler.schedule(
                getApplication(),
                reminder
            )
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            ReminderAlarmScheduler.cancel(
                getApplication(),
                reminder.id
            )

            repository.delete(reminder)
        }
    }

    fun completeReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            ReminderAlarmScheduler.cancel(
                getApplication(),
                reminder.id
            )

            repository.update(
                reminder.copy(isCompleted = true)
            )
        }
    }
}

class ReminderViewModelFactory(
    private val application: Application,
    private val repository: ReminderRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(ReminderViewModel::class.java)) {
            return ReminderViewModel(
                application,
                repository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
