
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale

@Composable
fun InsightsScreen(
    taskViewModel: TaskViewModel,
    goalViewModel: GoalViewModel,
    focusSessionViewModel: FocusSessionViewModel
) {
    val tasks by taskViewModel.allTasks.collectAsState()
    val goals by goalViewModel.allGoals.collectAsState()
    val sessions by focusSessionViewModel.allSessions.collectAsState()

    val completedTasks = tasks.count { it.completed }
    val pendingTasks = tasks.count { !it.completed }

    val taskRate = if (tasks.isNotEmpty()) {
        (completedTasks * 100) / tasks.size
    } else {
        0
    }

    val activeGoals = goals.count { !it.isCompleted }
    val completedGoals = goals.count { it.isCompleted }

    val goalTarget = goals.sumOf { it.targetCount }
    val goalProgress = goals.sumOf { it.completedCount }

    val goalRate = if (goalTarget > 0) {
        ((goalProgress.toFloat() / goalTarget) * 100).toInt()
            .coerceIn(0, 100)
    } else {
        0
    }

    val completedFocusSessions = sessions.filter {
        it.isCompleted && it.sessionType == "Focus"
    }

    val totalFocusMinutes = completedFocusSessions.sumOf {
        it.completedMinutes
    }

    val focusHours = totalFocusMinutes / 60
    val remainingFocusMinutes = totalFocusMinutes % 60

    val today = Calendar.getInstance()
    today.set(Calendar.HOUR_OF_DAY, 0)
    today.set(Calendar.MINUTE, 0)
    today.set(Calendar.SECOND, 0)
    today.set(Calendar.MILLISECOND, 0)

    val weeklyDays = (6 downTo 0).map { daysAgo ->
        val start = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }

        val end = (start.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val startTime = start.timeInMillis
        val endTime = end.timeInMillis

        val dailyTasks = tasks.count {
            it.completedAt != null &&
                it.completedAt >= startTime &&
                it.completedAt < endTime
        }

        val dailyFocusSessions = sessions.count {
            it.isCompleted &&
                it.sessionType == "Focus" &&
                it.completedAt != null &&
                it.completedAt >= startTime &&
                it.completedAt < endTime
        }

        val dayLabel = start.getDisplayName(
            Calendar.DAY_OF_WEEK,
            Calendar.SHORT,
            Locale.getDefault()
        ) ?: ""

        Triple(dayLabel.take(1), dailyTasks, dailyFocusSessions)
    }

    val activeDays = weeklyDays.count {
        it.second > 0 || it.third > 0
    }

    val maxDailyTasks = (weeklyDays.maxOfOrNull { it.second } ?: 0)
        .coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                "YOUR PERFORMANCE",
                color = PurplePrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Insights",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Your progress, backed by real activity.",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightStat(
                    "TASK COMPLETION",
                    "$taskRate%",
                    Icons.Default.TrendingUp,
                    Modifier.weight(1f)
                )

                InsightStat(
                    "TASKS DONE",
                    completedTasks.toString(),
                    Icons.Default.TaskAlt,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightStat(
                    "ACTIVE DAYS",
                    "$activeDays / 7",
                    Icons.Default.CalendarMonth,
                    Modifier.weight(1f)
                )

                InsightStat(
                    "GOAL PROGRESS",
                    "$goalRate%",
                    Icons.Default.Flag,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightStat(
                    "PENDING TASKS",
                    pendingTasks.toString(),
                    Icons.Default.PendingActions,
                    Modifier.weight(1f)
                )

                InsightStat(
                    "ACTIVE GOALS",
                    activeGoals.toString(),
                    Icons.Default.TrackChanges,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Text(
                    "Weekly activity",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "Tasks completed each day",
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(135.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weeklyDays.forEachIndexed { index, day ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                day.second.toString(),
                                color = TextSecondary,
                                fontSize = 10.sp
                            )

                            Spacer(Modifier.height(5.dp))

                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(
                                        (maxOf(
                                            5f,
                                            85f * day.second / maxDailyTasks
                                        )).dp
                                    )
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (day.second > 0) PurplePrimary
                                        else PurpleSecondary.copy(alpha = 0.25f)
                                    )
                            )

                            Spacer(Modifier.height(9.dp))

                            Text(
                                day.first,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = PurplePrimary
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        "Focus statistics",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    "${focusHours}h ${remainingFocusMinutes}m",
                    color = TextPrimary,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Total completed focus time",
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(12.dp))

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.08f)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "${completedFocusSessions.size} completed focus sessions",
                    color = PurplePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PurplePrimary
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        "Your progress",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    "You have completed $completedTasks out of ${tasks.size} tasks. " +
                        "$completedGoals goals are completed and $activeGoals are still active. " +
                        "Keep making steady progress.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Statistics are calculated from your saved LifeOS activity. " +
                    "Older completed tasks without a completion date are excluded from weekly activity.",
                color = TextSecondary,
                fontSize = 10.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun InsightStat(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(NavyCard)
            .padding(15.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            value,
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            label,
            color = TextSecondary,
            fontSize = 9.sp
        )
    }
}
