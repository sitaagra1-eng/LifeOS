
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TasksScreen(
    viewModel: TaskViewModel,
    initialSelectedId: Int? = null,
    onInitialSelectionConsumed: () -> Unit = {}
) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()

    var filter by remember { mutableStateOf("All") }
    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var priority by remember { mutableStateOf("Medium") }
    var dueDate by remember { mutableStateOf("Today") }

    val currentSelectionCallback by rememberUpdatedState(
        onInitialSelectionConsumed
    )

    LaunchedEffect(initialSelectedId, tasks) {
        val id = initialSelectedId

        if (id != null && id >= 0) {
            val matchingTask = tasks.firstOrNull { it.id == id }

            if (matchingTask != null) {
                editingTask = matchingTask
                title = matchingTask.title
                category = matchingTask.category
                priority = matchingTask.priority
                dueDate = matchingTask.dueDate
                showDialog = true

                currentSelectionCallback()
            }
        }
    }

    val completed = tasks.count { it.completed }

    val progress = if (tasks.isEmpty()) 0f
    else completed.toFloat() / tasks.size

    val visibleTasks = tasks.filter {
        when (filter) {
            "Pending" -> !it.completed
            "Completed" -> it.completed
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "STAY ORGANIZED",
                color = PurplePrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "My Tasks",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Turn your plans into progress.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Your progress", color = TextPrimary)

                    Text(
                        "${(progress * 100).toInt()}%",
                        color = PurplePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = PurplePrimary,
                    trackColor = NavySurface
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "$completed completed • ${tasks.size - completed} remaining",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Task list",
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                FilledIconButton(
                    onClick = {
                        editingTask = null
                        title = ""
                        category = "Personal"
                        priority = "Medium"
                        dueDate = "Today"
                        showDialog = true
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = PurplePrimary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add task")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Pending", "Completed").forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurplePrimary,
                            selectedLabelColor = Color.White,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        if (visibleTasks.isEmpty()) {
            item {
                Text(
                    "Nothing here yet. Add a task to get started.",
                    color = TextSecondary
                )
            }
        }

        items(visibleTasks, key = { it.id }) { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavyCard)
                    .clickable {
                        editingTask = task
                        title = task.title
                        category = task.category
                        priority = task.priority
                        dueDate = task.dueDate
                        showDialog = true
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = { checked ->
                        viewModel.updateTask(
                            task.copy(completed = checked)
                        )
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = PurplePrimary,
                        uncheckedColor = TextSecondary
                    )
                )

                Column(Modifier.weight(1f)) {
                    Text(
                        task.title,
                        color = if (task.completed)
                            TextSecondary else TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "${task.category} • ${task.dueDate}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "${task.priority} priority",
                        color = when (task.priority) {
                            "High" -> Color(0xFFFF8585)
                            "Medium" -> Color(0xFFFFC66D)
                            else -> SuccessGreen
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { viewModel.deleteTask(task) }
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete task",
                        tint = TextSecondary
                    )
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                editingTask = null
            },
            containerColor = NavyCard,
            title = {
                Text(
                    if (editingTask == null) "Create a task"
                    else "Edit task",
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task name") },
                        singleLine = true
                    )

                    Text("Category", color = TextSecondary)

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Personal", "Study", "Work").forEach {
                            FilterChip(
                                selected = category == it,
                                onClick = { category = it },
                                label = { Text(it, fontSize = 10.sp) }
                            )
                        }
                    }

                    Text("Priority", color = TextSecondary)

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Low", "Medium", "High").forEach {
                            FilterChip(
                                selected = priority == it,
                                onClick = { priority = it },
                                label = { Text(it, fontSize = 10.sp) }
                            )
                        }
                    }

                    Text("Due date", color = TextSecondary)

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Today", "Tomorrow", "Later").forEach {
                            FilterChip(
                                selected = dueDate == it,
                                onClick = { dueDate = it },
                                label = { Text(it, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            val existingTask = editingTask

                            if (existingTask == null) {
                                viewModel.addTask(
                                    title.trim(),
                                    category,
                                    priority,
                                    dueDate
                                )
                            } else {
                                viewModel.updateTask(
                                    existingTask.copy(
                                        title = title.trim(),
                                        category = category,
                                        priority = priority,
                                        dueDate = dueDate
                                    )
                                )
                            }

                            showDialog = false
                            editingTask = null
                        }
                    }
                ) {
                    Text(
                        if (editingTask == null) "Create" else "Save",
                        color = PurplePrimary
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        editingTask = null
                    }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
