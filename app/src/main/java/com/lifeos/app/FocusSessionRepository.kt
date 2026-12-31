
package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class FocusSessionRepository(
    private val focusSessionDao: FocusSessionDao
) {

    val allSessions: Flow<List<FocusSessionEntity>> =
        focusSessionDao.getAllSessions()

    val completedSessions: Flow<List<FocusSessionEntity>> =
        focusSessionDao.getCompletedSessions()

    val incompleteSessions: Flow<List<FocusSessionEntity>> =
        focusSessionDao.getIncompleteSessions()

    val totalFocusMinutes: Flow<Int> =
        focusSessionDao.getTotalFocusMinutes()

    val completedSessionCount: Flow<Int> =
        focusSessionDao.getCompletedSessionCount()

    val completedBreakCount: Flow<Int> =
        focusSessionDao.getCompletedBreakCount()

    val totalBreakMinutes: Flow<Int> =
        focusSessionDao.getTotalBreakMinutes()

    fun getFocusMinutesBetween(
        startTime: Long,
        endTime: Long
    ): Flow<Int> {
        return focusSessionDao.getFocusMinutesBetween(
            startTime,
            endTime
        )
    }

    suspend fun insert(session: FocusSessionEntity): Long {
        return focusSessionDao.insertSession(session)
    }

    suspend fun delete(session: FocusSessionEntity) {
        focusSessionDao.deleteSession(session)
    }

    suspend fun deleteAll() {
        focusSessionDao.deleteAllSessions()
    }
}
