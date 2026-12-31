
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Delete
    suspend fun deleteSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAllSessions()

    // Only actual Focus sessions are counted.
    @Query("""
        SELECT COALESCE(SUM(completedMinutes), 0)
        FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType = 'Focus'
    """)
    fun getTotalFocusMinutes(): Flow<Int>

    // Only completed Focus sessions are counted.
    @Query("""
        SELECT COUNT(*)
        FROM focus_sessions
        WHERE isCompleted = 1
        AND sessionType = 'Focus'
    """)
    fun getCompletedSessionCount(): Flow<Int>
}
