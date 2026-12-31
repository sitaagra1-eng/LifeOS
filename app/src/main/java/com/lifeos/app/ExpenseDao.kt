
package com.lifeos.app

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("""
        SELECT * FROM expenses
        ORDER BY transactionDate DESC, createdAt DESC
    """)
    fun getAllTransactions(): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT * FROM expenses
        WHERE type = 'Expense'
        ORDER BY transactionDate DESC
    """)
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT * FROM expenses
        WHERE type = 'Income'
        ORDER BY transactionDate DESC
    """)
    fun getAllIncome(): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT COALESCE(SUM(amountPaise), 0)
        FROM expenses
        WHERE type = 'Income'
    """)
    fun getTotalIncome(): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(amountPaise), 0)
        FROM expenses
        WHERE type = 'Expense'
    """)
    fun getTotalExpenses(): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(
            CASE
                WHEN type = 'Income' THEN amountPaise
                WHEN type = 'Expense' THEN -amountPaise
                ELSE 0
            END
        ), 0)
        FROM expenses
    """)
    fun getBalance(): Flow<Long>

    @Query("""
        SELECT * FROM expenses
        WHERE transactionDate >= :startDate
        AND transactionDate < :endDate
        ORDER BY transactionDate DESC
    """)
    fun getTransactionsBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(
        expense: ExpenseEntity
    ): Long

    @Update
    suspend fun updateTransaction(
        expense: ExpenseEntity
    )

    @Delete
    suspend fun deleteTransaction(
        expense: ExpenseEntity
    )

    @Query("DELETE FROM expenses")
    suspend fun deleteAllTransactions()
}
