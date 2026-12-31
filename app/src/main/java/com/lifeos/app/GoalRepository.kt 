
package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class GoalRepository(
    private val goalDao: GoalDao
) {

    val allGoals: Flow<List<GoalEntity>> =
        goalDao.getAllGoals()

    val activeGoals: Flow<List<GoalEntity>> =
        goalDao.getActiveGoals()

    val completedGoals: Flow<List<GoalEntity>> =
        goalDao.getCompletedGoals()

    val totalGoalCount: Flow<Int> =
        goalDao.getTotalGoalCount()

    val completedGoalCount: Flow<Int> =
        goalDao.getCompletedGoalCount()

    val activeGoalCount: Flow<Int> =
        goalDao.getActiveGoalCount()

    val totalGoalProgress: Flow<Int> =
        goalDao.getTotalGoalProgress()

    val totalGoalTarget: Flow<Int> =
        goalDao.getTotalGoalTarget()

    suspend fun insert(goal: GoalEntity) {
        goalDao.insertGoal(goal)
    }

    suspend fun update(goal: GoalEntity) {
        goalDao.updateGoal(
            goal.copy(updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun delete(goal: GoalEntity) {
        goalDao.deleteGoal(goal)
    }

    suspend fun deleteAll() {
        goalDao.deleteAllGoals()
    }
}
