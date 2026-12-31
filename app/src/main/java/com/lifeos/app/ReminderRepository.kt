
package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val reminderDao: ReminderDao
) {
    val allReminders: Flow<List<ReminderEntity>> =
        reminderDao.getAllReminders()

    val activeReminders: Flow<List<ReminderEntity>> =
        reminderDao.getActiveReminders()

    val completedReminders: Flow<List<ReminderEntity>> =
        reminderDao.getCompletedReminders()

    suspend fun getById(id: Int): ReminderEntity? {
        return reminderDao.getReminderById(id)
    }

    suspend fun updateReminderTime(id: Int, newTime: Long) {
        reminderDao.updateReminderTime(id, newTime)
    }

    suspend fun insert(reminder: ReminderEntity): Long {
        return reminderDao.insertReminder(reminder)
    }

    suspend fun update(reminder: ReminderEntity) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun delete(reminder: ReminderEntity) {
        reminderDao.deleteReminder(reminder)
    }

    suspend fun deleteAll() {
        reminderDao.deleteAllReminders()
    }
}
