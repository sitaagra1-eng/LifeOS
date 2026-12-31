
package com.lifeos.app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String = "Focus Session",

    val durationMinutes: Int,

    val completedMinutes: Int = 0,

    val sessionType: String = "Focus",

    val isCompleted: Boolean = false,

    val startedAt: Long = System.currentTimeMillis(),

    val completedAt: Long? = null
)
