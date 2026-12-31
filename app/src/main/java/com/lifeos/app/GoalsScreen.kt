
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun GoalsScreen(
    viewModel: GoalViewModel,
    initialSelectedId: Int? = null
) {
    val goals by viewModel.allGoals.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }

    LaunchedEffect(initialSelectedId, goals) {
        val id = initialSelectedId
        if (id != null && id >= 0) {
            val matchingGoal = goals.firstOrNull { it.id == id }

            if (matchingGoal != null) {
                editingGoal = matchingGoal
                showDialog = true
            }
        }
    }

    val filteredGoals = when (selectedFilter) {
        "Active" -> goals.filter { !it.isCompleted }
        "Completed" -> goals.filter { it.isCompleted }
        else -> goals
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(20.dp)
    ) {
        Text(
            text = "Goals & Habits",
            color = TextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Build consistency, one day at a time.",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Your Goals", color = TextPrimary, fontSize = 19.sp)

                Text(
                    "${goals.count { it.isCompleted }} of ${goals.size} completed",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = {
                    editingGoal = null
                    showDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("New Goal")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Active", "Completed").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredGoals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No goals here yet. Create your first goal!",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredGoals, key = { it.id }) { goal ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingGoal = goal
                                showDialog = true
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = NavyCard
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        goal.title,
                                        color = TextPrimary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(
                                        "${goal.category} • ${goal.frequency}",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteGoal(goal)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete goal",
                                        tint = Color(0xFFFF7B8B)
                                    )
                                }
                            }

                            if (goal.description.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))

                                Text(
                                    goal.description,
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            LinearProgressIndicator(
                                progress = {
                                    if (goal.targetCount > 0) {
                                        (
                                            goal.completedCount.toFloat() /
                                                goal.targetCount.toFloat()
                                            ).coerceIn(0f, 1f)
                                    } else {
                                        0f
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp),
                                color = PurplePrimary,
                                trackColor = NavySurface
                            )

                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${goal.completedCount}/${goal.targetCount} completed",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )

                                if (goal.isCompleted) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen
                                        )

                                        Text(
                                            "Completed",
                                            color = SuccessGreen,
                                            fontSize = 12.sp
                                        )
                                    }
                                } else {
                                    TextButton(
                                        onClick = {
                                            viewModel.completeGoal(goal)
                                        }
                                    ) {
                                        Text("Mark Progress +")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        GoalEditorDialog(
            goal = editingGoal,
            onDismiss = {
                showDialog = false
                editingGoal = null
            },
            onSave = { title, description, category, frequency, target ->
                val existing = editingGoal

                if (existing == null) {
                    viewModel.addGoal(
                        title,
                        description,
                        category,
                        frequency,
                        target
                    )
                } else {
                    viewModel.updateGoal(
                        existing.copy(
                            title = title,
                            description = description,
                            category = category,
                            frequency = frequency,
                            targetCount = target,
                            completedCount = existing.completedCount.coerceAtMost(target),
                            isCompleted = existing.completedCount >= target
                        )
                    )
                }

                showDialog = false
                editingGoal = null
            }
        )
    }
}

@Composable
private fun GoalEditorDialog(
    goal: GoalEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int) -> Unit
) {
    var title by remember(goal?.id) {
        mutableStateOf(goal?.title ?: "")
    }

    var description by remember(goal?.id) {
        mutableStateOf(goal?.description ?: "")
    }

    var category by remember(goal?.id) {
        mutableStateOf(goal?.category ?: "Personal")
    }

    var frequency by remember(goal?.id) {
        mutableStateOf(goal?.frequency ?: "Daily")
    }

    var target by remember(goal?.id) {
        mutableStateOf((goal?.targetCount ?: 1).toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCard,
        title = {
            Text(
                if (goal == null) "Create New Goal" else "Edit Goal",
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal title") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = frequency,
                    onValueChange = { frequency = it },
                    label = { Text("Frequency (Daily/Weekly/Monthly)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = target,
                    onValueChange = {
                        target = it.filter { char -> char.isDigit() }
                    },
                    label = { Text("Target count") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() &&
                    (target.toIntOrNull() ?: 0) > 0,
                onClick = {
                    onSave(
                        title.trim(),
                        description.trim(),
                        category.trim().ifBlank { "Personal" },
                        frequency.trim().ifBlank { "Daily" },
                        target.toIntOrNull() ?: 1
                    )
                }
            ) {
                Text(
                    if (goal == null) "Save Goal" else "Update Goal",
                    color = PurplePrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
