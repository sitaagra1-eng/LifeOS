
package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao
) {

    val allTransactions: Flow<List<ExpenseEntity>> =
        expenseDao.getAllTransactions()

    val allExpenses: Flow<List<ExpenseEntity>> =
        expenseDao.getAllExpenses()

    val allIncome: Flow<List<ExpenseEntity>> =
        expenseDao.getAllIncome()

    val totalIncome: Flow<Long> =
        expenseDao.getTotalIncome()

    val totalExpenses: Flow<Long> =
        expenseDao.getTotalExpenses()

    val balance: Flow<Long> =
        expenseDao.getBalance()

    fun getTransactionsBetween(
        startDate: Long,
        endDate: Long
    ): Flow<List<ExpenseEntity>> {
        return expenseDao.getTransactionsBetween(
            startDate,
            endDate
        )
    }

    suspend fun insert(expense: ExpenseEntity): Long {
        return expenseDao.insertTransaction(expense)
    }

    suspend fun update(expense: ExpenseEntity) {
        expenseDao.updateTransaction(expense)
    }

    suspend fun delete(expense: ExpenseEntity) {
        expenseDao.deleteTransaction(expense)
    }

    suspend fun deleteAll() {
        expenseDao.deleteAllTransactions()
    }
}
