
package com.lifeos.app

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Query("SELECT * FROM goals ORDER BY createdAt DESC")
    fun getAllGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun getActiveGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedGoals(): Flow<List<GoalEntity>>

    @Query("SELECT COUNT(*) FROM goals")
    fun getTotalGoalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM goals WHERE isCompleted = 1")
    fun getCompletedGoalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM goals WHERE isCompleted = 0")
    fun getActiveGoalCount(): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(completedCount), 0)
        FROM goals
    """)
    fun getTotalGoalProgress(): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(targetCount), 0)
        FROM goals
    """)
    fun getTotalGoalTarget(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM goals")
    suspend fun deleteAllGoals()
}
