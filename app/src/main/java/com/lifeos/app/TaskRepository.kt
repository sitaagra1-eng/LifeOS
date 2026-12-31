
package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao
) {

    val allTasks: Flow<List<TaskEntity>> =
        taskDao.getAllTasks()

    val pendingTasks: Flow<List<TaskEntity>> =
        taskDao.getPendingTasks()

    val completedTasks: Flow<List<TaskEntity>> =
        taskDao.getCompletedTasks()

    val totalTaskCount: Flow<Int> =
        taskDao.getTotalTaskCount()

    val completedTaskCount: Flow<Int> =
        taskDao.getCompletedTaskCount()

    val pendingTaskCount: Flow<Int> =
        taskDao.getPendingTaskCount()

    fun getCompletedTasksBetween(
        startTime: Long,
        endTime: Long
    ): Flow<Int> {
        return taskDao.getCompletedTasksBetween(startTime, endTime)
    }

    suspend fun insert(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    suspend fun update(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    suspend fun delete(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun deleteAll() {
        taskDao.deleteAllTasks()
    }
}
