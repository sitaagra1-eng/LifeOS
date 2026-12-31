
package com.lifeos.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GoalViewModel(
    private val repository: GoalRepository
) : ViewModel() {

    val allGoals = repository.allGoals.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val activeGoals = repository.activeGoals.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val completedGoals = repository.completedGoals.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val totalGoalCount = repository.totalGoalCount.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val completedGoalCount = repository.completedGoalCount.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val activeGoalCount = repository.activeGoalCount.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val totalGoalProgress = repository.totalGoalProgress.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val totalGoalTarget = repository.totalGoalTarget.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    fun addGoal(
        title: String,
        description: String,
        category: String,
        frequency: String,
        targetCount: Int
    ) {
        if (title.isBlank() || targetCount <= 0) return

        viewModelScope.launch {
            repository.insert(
                GoalEntity(
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    frequency = frequency,
                    targetCount = targetCount
                )
            )
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.update(goal)
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.delete(goal)
        }
    }

    fun completeGoal(goal: GoalEntity) {
        if (goal.isCompleted) return

        viewModelScope.launch {
            val newCount = (goal.completedCount + 1)
                .coerceAtMost(goal.targetCount)

            repository.update(
                goal.copy(
                    completedCount = newCount,
                    isCompleted = newCount >= goal.targetCount
                )
            )
        }
    }
}

class GoalViewModelFactory(
    private val repository: GoalRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(GoalViewModel::class.java)) {
            return GoalViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
