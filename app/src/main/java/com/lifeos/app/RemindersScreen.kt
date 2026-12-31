
package com.lifeos.app

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun RemindersScreen(viewModel: ReminderViewModel) {

    NotificationPermissionRequester()

    val reminders by viewModel.allReminders.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }

    val exactAlarmPermission = remember {
        mutableStateOf(viewModel.hasExactAlarmPermission())
    }

    val filteredReminders = when (selectedFilter) {
        "Active" -> reminders.filter { !it.isCompleted }
        "Completed" -> reminders.filter { it.isCompleted }
        else -> reminders
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(20.dp)
    ) {

        Text(
            "Reminders",
            color = TextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Never miss what matters.",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(12.dp))

        if (!exactAlarmPermission.value) {
            OutlinedButton(
                onClick = {
                    viewModel.requestExactAlarmPermission()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Alarm,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text("Enable Precise Reminders")
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Precise alarm access enabled",
                    color = SuccessGreen,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Your reminders",
                    color = TextPrimary,
                    fontSize = 19.sp
                )
                Text(
                    "${reminders.count { !it.isCompleted }} active",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Button(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("New")
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Active", "Completed").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (filteredReminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No reminders yet. Create one!",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredReminders, key = { it.id }) { reminder ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = NavyCard
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(27.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    reminder.title,
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    reminder.description.ifBlank {
                                        reminder.category
                                    },
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    SimpleDateFormat(
                                        "dd MMM yyyy • hh:mm a",
                                        Locale.getDefault()
                                    ).format(Date(reminder.reminderTime)),
                                    color = PurplePrimary,
                                    fontSize = 12.sp
                                )

                                Text(
                                    "Repeat: ${reminder.repeatType}",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (!reminder.isCompleted) {
                                    IconButton(
                                        onClick = {
                                            viewModel.completeReminder(reminder)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Complete",
                                            tint = SuccessGreen
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteReminder(reminder)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFFF7B8B)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        NewReminderDialog(
            onDismiss = { showDialog = false },
            onSave = { title, description, time, repeat, category ->
                viewModel.addReminder(
                    title,
                    description,
                    time,
                    repeat,
                    category
                )
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewReminderDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String, String) -> Unit
) {

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var repeat by remember { mutableStateOf("Never") }
    var repeatExpanded by remember { mutableStateOf(false) }

    var selectedTime by remember { mutableLongStateOf(0L) }
    var timeSelected by remember { mutableStateOf(false) }

    val repeatOptions = listOf(
        "Never",
        "Daily",
        "Weekly",
        "Monthly"
    )

    val context = androidx.compose.ui.platform.LocalContext.current

    fun openDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            context,
            { _, year, month, day ->
                calendar.set(year, month, day)

                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)

                        selectedTime = calendar.timeInMillis
                        timeSelected = true
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Reminder") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reminder title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = repeatExpanded,
                    onExpandedChange = {
                        repeatExpanded = !repeatExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = repeat,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Repeat") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = repeatExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor(
                                MenuAnchorType.PrimaryNotEditable,
                                enabled = true
                            )
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = repeatExpanded,
                        onDismissRequest = {
                            repeatExpanded = false
                        }
                    ) {
                        repeatOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    repeat = option
                                    repeatExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { openDatePicker() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        if (timeSelected) {
                            SimpleDateFormat(
                                "dd MMM yyyy • hh:mm a",
                                Locale.getDefault()
                            ).format(Date(selectedTime))
                        } else {
                            "Choose date & time"
                        }
                    )
                }

                if (
                    timeSelected &&
                    selectedTime <= System.currentTimeMillis()
                ) {
                    Text(
                        "Please select a future date and time.",
                        color = Color(0xFFFF7B8B),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() &&
                    timeSelected &&
                    selectedTime > System.currentTimeMillis(),
                onClick = {
                    onSave(
                        title.trim(),
                        description.trim(),
                        selectedTime,
                        repeat,
                        category.trim().ifBlank { "Personal" }
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
