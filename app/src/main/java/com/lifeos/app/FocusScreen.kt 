
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun FocusScreen(viewModel: FocusSessionViewModel) {

    var showHistory by remember { mutableStateOf(false) }

    val secondsRemaining by viewModel.secondsRemaining.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val totalFocusMinutes by viewModel.totalFocusMinutes.collectAsStateWithLifecycle()
    val completedSessionCount by viewModel.completedSessionCount.collectAsStateWithLifecycle()

    var selectedMode by remember { mutableStateOf("Focus") }
    var selectedDuration by remember { mutableIntStateOf(25) }
    var sessionTitle by remember { mutableStateOf("Deep Work") }

    if (showHistory) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyBackground)
        ) {
            TextButton(
                onClick = { showHistory = false },
                modifier = Modifier.padding(start = 12.dp, top = 8.dp)
            ) {
                Text(
                    "← Back to Focus",
                    color = PurplePrimary
                )
            }

            FocusHistoryScreen(viewModel)
        }
        return
    }

    val totalSeconds = selectedDuration * 60

    val progress = if (totalSeconds > 0) {
        (totalSeconds - secondsRemaining).toFloat() / totalSeconds
    } else {
        0f
    }

    val displaySeconds = if (secondsRemaining > 0) {
        secondsRemaining
    } else {
        totalSeconds
    }

    val minutes = displaySeconds / 60
    val seconds = displaySeconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Focus & Pomodoro",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Make time for what matters.",
            color = TextSecondary,
            fontSize = 14.sp
        )

        TextButton(
            onClick = { showHistory = true }
        ) {
            Text(
                "View Focus History →",
                color = PurplePrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavySurface, RoundedCornerShape(16.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            listOf(
                "Focus" to 25,
                "Short Break" to 5,
                "Long Break" to 15
            ).forEach { mode ->

                val selected = selectedMode == mode.first

                TextButton(
                    onClick = {
                        if (!isRunning) {
                            selectedMode = mode.first
                            selectedDuration = mode.second
                            viewModel.resetTimer()
                        }
                    },
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = mode.first,
                        color = if (selected) PurplePrimary else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = NavyCard,
                strokeWidth = 12.dp,
                strokeCap = StrokeCap.Round
            )

            CircularProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxSize(),
                color = PurplePrimary,
                strokeWidth = 12.dp,
                strokeCap = StrokeCap.Round
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = selectedMode.uppercase(),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "%02d:%02d".format(minutes, seconds),
                    color = TextPrimary,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isRunning) "Stay focused" else "Ready when you are",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = sessionTitle,
            onValueChange = { sessionTitle = it },
            label = { Text("Session title") },
            singleLine = true,
            enabled = !isRunning,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            FilledIconButton(
                onClick = {
                    viewModel.resetTimer()
                },
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = NavyCard
                )
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Reset",
                    tint = TextPrimary
                )
            }

            Button(
                onClick = {
                    if (isRunning) {
                        viewModel.pauseTimer()
                    } else {
                        viewModel.startTimer(
                            title = sessionTitle.ifBlank { "Focus Session" },
                            durationMinutes = selectedDuration,
                            sessionType = selectedMode
                        )
                    }
                },
                modifier = Modifier
                    .height(54.dp)
                    .width(160.dp),
                shape = RoundedCornerShape(18.dp)
            ) {

                Icon(
                    if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    if (isRunning) "Pause" else "Start",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "YOUR FOCUS STATISTICS",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            FocusStatCard(
                title = "Focus Minutes",
                value = "$totalFocusMinutes",
                modifier = Modifier.weight(1f)
            )

            FocusStatCard(
                title = "Sessions Done",
                value = "$completedSessionCount",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FocusStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(NavySurface, RoundedCornerShape(18.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = value,
            color = PurplePrimary,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
