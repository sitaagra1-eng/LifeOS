
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private data class PlannerEvent(
    val title: String,
    val time: String,
    val category: String
)

@Composable
fun PlannerScreen() {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var events by remember {
        mutableStateOf(
            listOf(
                PlannerEvent("Morning planning", "09:00 AM", "Personal"),
                PlannerEvent("Focused study session", "11:00 AM", "Work"),
                PlannerEvent("Review daily goals", "08:00 PM", "Personal")
            )
        )
    }
    var showDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newTime by remember { mutableStateOf("10:00 AM") }

    val month = YearMonth.from(selectedDate)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                "YOUR SCHEDULE",
                color = PurplePrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Planner",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Make time for what matters.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = {
                            selectedDate = selectedDate.minusMonths(1)
                        }) {
                            Text("‹", color = PurplePrimary, fontSize = 28.sp)
                        }
                        IconButton(onClick = {
                            selectedDate = selectedDate.plusMonths(1)
                        }) {
                            Text("›", color = PurplePrimary, fontSize = 28.sp)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                        Box(
                            Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(it, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                val firstDay = month.atDay(1)
                val offset = firstDay.dayOfWeek.value - 1
                val totalDays = month.lengthOfMonth()
                val cells = ((offset + totalDays + 6) / 7) * 7

                for (week in 0 until cells / 7) {
                    Row(Modifier.fillMaxWidth()) {
                        for (dayColumn in 0..6) {
                            val day = week * 7 + dayColumn - offset + 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (day in 1..totalDays &&
                                            selectedDate.dayOfMonth == day
                                        ) PurplePrimary
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        if (day in 1..totalDays) {
                                            selectedDate = month.atDay(day)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (day in 1..totalDays) {
                                    Text(
                                        "$day",
                                        color = if (
                                            selectedDate.dayOfMonth == day
                                        ) Color.White else TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (
                                            selectedDate.dayOfMonth == day
                                        ) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        selectedDate.format(
                            DateTimeFormatter.ofPattern("EEEE, dd MMMM")
                        ),
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Your daily agenda",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                FilledIconButton(
                    onClick = { showDialog = true },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = PurplePrimary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add event")
                }
            }
        }

        if (events.isEmpty()) {
            item {
                Text(
                    "No events yet. Add something to your day.",
                    color = TextSecondary
                )
            }
        }

        items(events) { event ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavySurface)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PurplePrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = PurplePrimary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        event.title,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${event.time} • ${event.category}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = NavyCard,
            title = {
                Text("New event", color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Event title") }
                    )
                    OutlinedTextField(
                        value = newTime,
                        onValueChange = { newTime = it },
                        label = { Text("Time") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank()) {
                        events = events + PlannerEvent(
                            newTitle.trim(),
                            newTime.trim(),
                            "Personal"
                        )
                        newTitle = ""
                        newTime = "10:00 AM"
                        showDialog = false
                    }
                }) {
                    Text("Add event", color = PurplePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
