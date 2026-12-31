package com.lifeos.app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val description: String = "",

    val reminderTime: Long,

    val repeatType: String = "Never",

    val category: String = "Personal",

    val isCompleted: Boolean = false,

    val isNotificationEnabled: Boolean = true,

    val createdAt: Long = System.currentTimeMillis()
)