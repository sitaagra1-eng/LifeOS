
package com.lifeos.app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val category: String = "Personal",

    val priority: String = "Medium",

    val dueDate: String = "Today",

    val completed: Boolean = false,

    val createdAt: Long = System.currentTimeMillis(),

    val completedAt: Long? = null
)
