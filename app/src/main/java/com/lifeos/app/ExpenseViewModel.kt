
package com.lifeos.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    val allTransactions = repository.allTransactions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allExpenses = repository.allExpenses.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allIncome = repository.allIncome.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val totalIncome = repository.totalIncome.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0L
    )

    val totalExpenses = repository.totalExpenses.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0L
    )

    val balance = repository.balance.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0L
    )

    fun addTransaction(
        title: String,
        type: String,
        amountPaise: Long,
        category: String,
        description: String,
        transactionDate: Long
    ) {
        if (
            title.isBlank() ||
            amountPaise <= 0L ||
            (type != "Income" && type != "Expense")
        ) return

        viewModelScope.launch {
            repository.insert(
                ExpenseEntity(
                    title = title.trim(),
                    type = type,
                    amountPaise = amountPaise,
                    category = category,
                    description = description.trim(),
                    transactionDate = transactionDate
                )
            )
        }
    }

    fun updateTransaction(expense: ExpenseEntity) {
        if (
            expense.title.isBlank() ||
            expense.amountPaise <= 0L ||
            (expense.type != "Income" && expense.type != "Expense")
        ) return

        viewModelScope.launch {
            repository.update(
                expense.copy(
                    title = expense.title.trim(),
                    description = expense.description.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteTransaction(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    fun deleteAllTransactions() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}

class ExpenseViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                ExpenseViewModel::class.java
            )
        ) {
            return ExpenseViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
