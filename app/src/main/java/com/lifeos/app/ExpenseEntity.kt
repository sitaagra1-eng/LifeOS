
package com.lifeos.app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    // Income or Expense
    val type: String = "Expense",

    // Amount stored in paise to avoid decimal precision issues
    val amountPaise: Long,

    val category: String = "Other",

    val description: String = "",

    val transactionDate: Long = System.currentTimeMillis(),

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis()
)
