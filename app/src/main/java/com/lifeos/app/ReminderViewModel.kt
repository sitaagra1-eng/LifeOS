package com.lifeos.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(
    private val repository: ReminderRepository
) : ViewModel() {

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

    fun addReminder(
        title: String,
        description: String,
        reminderTime: Long,
        repeatType: String,
        category: String
    ) {
        viewModelScope.launch {
            repository.insert(
                ReminderEntity(
                    title = title,
                    description = description,
                    reminderTime = reminderTime,
                    repeatType = repeatType,
                    category = category
                )
            )
        }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.update(reminder)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.delete(reminder)
        }
    }

    fun completeReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.update(
                reminder.copy(isCompleted = true)
            )
        }
    }
}

class ReminderViewModelFactory(
    private val repository: ReminderRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(ReminderViewModel::class.java)) {
            return ReminderViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}