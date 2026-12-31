
package com.lifeos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFFF5F6FA)
private val Primary = Color(0xFF6257E8)
private val Dark = Color(0xFF20213A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LifeOSApp()
        }
    }
}

@Composable
fun LifeOSApp() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Primary,
            background = Background,
            surface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            Dashboard()
        }
    }
}

@Composable
fun Dashboard() {
    val tasks = remember {
        mutableStateListOf(
            "Plan my day",
            "Complete important work",
            "Read for 30 minutes",
            "Review today's progress"
        )
    }

    var completed by remember {
        mutableStateOf(setOf<Int>())
    }

    var newTask by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "LifeOS",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Text(
            text = "YOUR PERSONAL PRODUCTIVITY SPACE",
            fontSize = 11.sp,
            color = Color.Gray,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Hello there! 👋",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Text(
            text = "Make today count.",
            color = Color.Gray,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Primary
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Text(
                    text = "YOUR DAILY PROGRESS",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${completed.size}/${tasks.size} Tasks Completed",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = {
                        if (tasks.isEmpty()) 0f
                        else completed.size.toFloat() / tasks.size
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Today's Tasks",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                tasks.forEachIndexed { index, task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = index in completed,
                            onCheckedChange = { checked ->
                                completed = if (checked) {
                                    completed + index
                                } else {
                                    completed - index
                                }
                            }
                        )

                        Text(
                            text = task,
                            modifier = Modifier.weight(1f),
                            color = if (index in completed)
                                Color.Gray else Dark,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = newTask,
            onValueChange = { newTask = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Add a new task...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (newTask.isNotBlank()) {
                    tasks.add(newTask.trim())
                    newTask = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(" +  Add Task")
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Your Life, Organized.",
            modifier = Modifier.fillMaxWidth(),
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}
