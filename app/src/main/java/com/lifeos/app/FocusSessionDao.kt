
package com.lifeos.app

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun getAllSessions(): Flow<List<FocusSessionEntity>>

    @Query("""
        SELECT * FROM focus_sessions
        WHERE isCompleted = 1
        ORDER BY completedAt DESC
    """)
    fun getCompletedSessions(): Flow<List<FocusSessionEntity>>

    @Query("""
        SELECT * FROM focus_sessions
        WHERE isCompleted = 0
        ORDER BY startedAt DESC
    """)
    fun getIncompleteSessions(): Flow<List<FocusSessionEntity>>

    @Query("""
        SELECT COUNT(*) FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType = 'Focus'
    """)
    fun getCompletedSessionCount(): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType != 'Focus'
    """)
    fun getCompletedBreakCount(): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(completedMinutes), 0)
        FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType = 'Focus'
    """)
    fun getTotalFocusMinutes(): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(completedMinutes), 0)
        FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType != 'Focus'
    """)
    fun getTotalBreakMinutes(): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(completedMinutes), 0)
        FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType = 'Focus'
        AND completedAt >= :startTime
        AND completedAt < :endTime
    """)
    fun getFocusMinutesBetween(
        startTime: Long,
        endTime: Long
    ): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Delete
    suspend fun deleteSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAllSessions()
}
