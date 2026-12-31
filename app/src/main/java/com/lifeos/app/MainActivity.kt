
package com.lifeos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var taskViewModel: TaskViewModel
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var goalViewModel: GoalViewModel
    private lateinit var reminderViewModel: ReminderViewModel
    private lateinit var focusSessionViewModel: FocusSessionViewModel
    private lateinit var expenseViewModel: ExpenseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = LifeOSDatabase.getDatabase(applicationContext)

        val taskRepository = TaskRepository(database.taskDao())
        val noteRepository = NoteRepository(database.noteDao())
        val goalRepository = GoalRepository(database.goalDao())
        val reminderRepository = ReminderRepository(database.reminderDao())
        val focusSessionRepository =
            FocusSessionRepository(database.focusSessionDao())
        val expenseRepository =
            ExpenseRepository(database.expenseDao())

        taskViewModel = ViewModelProvider(
            this,
            TaskViewModelFactory(taskRepository)
        )[TaskViewModel::class.java]

        noteViewModel = ViewModelProvider(
            this,
            NoteViewModelFactory(noteRepository)
        )[NoteViewModel::class.java]

        goalViewModel = ViewModelProvider(
            this,
            GoalViewModelFactory(goalRepository)
        )[GoalViewModel::class.java]

        reminderViewModel = ViewModelProvider(
            this,
            ReminderViewModelFactory(application, reminderRepository)
        )[ReminderViewModel::class.java]

        focusSessionViewModel = ViewModelProvider(
            this,
            FocusSessionViewModelFactory(focusSessionRepository)
        )[FocusSessionViewModel::class.java]

        expenseViewModel = ViewModelProvider(
            this,
            ExpenseViewModelFactory(expenseRepository)
        )[ExpenseViewModel::class.java]

        setContent {
            LifeOSTheme {
                LifeOSApp(
                    taskViewModel = taskViewModel,
                    noteViewModel = noteViewModel,
                    goalViewModel = goalViewModel,
                    reminderViewModel = reminderViewModel,
                    focusSessionViewModel = focusSessionViewModel,
                    expenseViewModel = expenseViewModel
                )
            }
        }
    }
}

@Composable
fun LifeOSApp(
    taskViewModel: TaskViewModel,
    noteViewModel: NoteViewModel,
    goalViewModel: GoalViewModel,
    reminderViewModel: ReminderViewModel,
    focusSessionViewModel: FocusSessionViewModel,
    expenseViewModel: ExpenseViewModel
) {

    var selectedTab by remember { mutableIntStateOf(0) }
    var isSearchOpen by remember { mutableStateOf(false) }

    val tabs = listOf(
        "Home", "Planner", "Tasks", "Notes", "Goals",
        "Reminders", "Focus", "Money", "Insights", "Profile"
    )

    val icons = listOf(
        Icons.Default.Home,
        Icons.Default.CalendarMonth,
        Icons.Default.CheckCircle,
        Icons.Default.Description,
        Icons.Default.Flag,
        Icons.Default.Notifications,
        Icons.Default.Timer,
        Icons.Default.AccountBalanceWallet,
        Icons.Default.BarChart,
        Icons.Default.Person
    )

    Scaffold(
        containerColor = NavyBackground,
        bottomBar = {
            if (!isSearchOpen) {
                NavigationBar(
                    containerColor = NavySurface,
                    contentColor = TextPrimary
                ) {
                    tabs.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    icons[index],
                                    contentDescription = title
                                )
                            },
                            label = {
                                Text(
                                    title,
                                    fontSize = 8.sp,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PurplePrimary,
                                selectedTextColor = PurplePrimary,
                                indicatorColor = PurplePrimary.copy(alpha = 0.15f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyBackground)
                .padding(if (isSearchOpen) PaddingValues(0.dp) else padding)
        ) {

            if (isSearchOpen) {
                GlobalSearchScreen(
                    taskViewModel = taskViewModel,
                    noteViewModel = noteViewModel,
                    goalViewModel = goalViewModel,
                    reminderViewModel = reminderViewModel,
                    expenseViewModel = expenseViewModel,
                    onBack = {
                        isSearchOpen = false
                    },
                    onResultClick = { category ->
                        selectedTab = when (category) {
                            "Tasks" -> 2
                            "Notes" -> 3
                            "Goals" -> 4
                            "Reminders" -> 5
                            "Money" -> 7
                            else -> 0
                        }

                        isSearchOpen = false
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> HomeScreen(
                        viewModel = taskViewModel,
                        onSearchClick = {
                            isSearchOpen = true
                        }
                    )

                    1 -> PlannerScreen()
                    2 -> TasksScreen(taskViewModel)
                    3 -> NotesScreen(noteViewModel)
                    4 -> GoalsScreen(goalViewModel)
                    5 -> RemindersScreen(reminderViewModel)
                    6 -> FocusScreen(focusSessionViewModel)
                    7 -> ExpensesScreen(expenseViewModel)

                    8 -> InsightsScreen(
                        taskViewModel = taskViewModel,
                        goalViewModel = goalViewModel,
                        focusSessionViewModel = focusSessionViewModel
                    )

                    9 -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: TaskViewModel,
    onSearchClick: () -> Unit
) {

    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()

    val completed = tasks.count { it.completed }
    val remaining = tasks.size - completed

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completed.toFloat() / tasks.size
    }

    val today = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale.getDefault()
    ).format(Date())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "L I F E O S",
                        color = PurplePrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Good day.",
                        color = TextPrimary,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        today,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NavyCard)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = PurplePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(PurplePrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = PurplePrimary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF38266F),
                                Color(0xFF171B39),
                                Color(0xFF25204E)
                            )
                        )
                    )
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "YOUR DAY, YOUR CONTROL",
                        color = Color(0xFFC7B6FF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Make today\ncount.",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Small steps. Big progress.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(78.dp),
                        color = PurplePrimary,
                        trackColor = Color.White.copy(alpha = 0.15f),
                        strokeWidth = 7.dp
                    )

                    Text(
                        "${(progress * 100).toInt()}%",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    "TOTAL",
                    "${tasks.size}",
                    Icons.Default.Checklist,
                    Modifier.weight(1f)
                )

                StatCard(
                    "COMPLETED",
                    "$completed",
                    Icons.Default.DoneAll,
                    Modifier.weight(1f)
                )

                StatCard(
                    "REMAINING",
                    "$remaining",
                    Icons.Default.PendingActions,
                    Modifier.weight(1f)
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
                    "Today's priorities",
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${tasks.size} TASKS",
                    color = PurplePrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (tasks.isEmpty()) {
            item {
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(17.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(38.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "No tasks yet",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Text(
                            "Add your first task in the Tasks section.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        items(tasks.take(5), key = { it.id }) { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(17.dp))
                    .background(NavyCard)
                    .clickable {
                        viewModel.updateTask(
                            task.copy(completed = !task.completed)
                        )
                    }
                    .padding(16.dp),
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
                        color = if (task.completed) {
                            TextSecondary
                        } else {
                            TextPrimary
                        },
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "${task.category} • ${task.dueDate}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                if (task.completed) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = SuccessGreen
                    )
                }
            }
        }

        item {
            Surface(
                color = NavyCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PurplePrimary
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "LifeOS Insight",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Consistency creates momentum. " +
                            "Complete one priority at a time and keep moving forward.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            Text(
                "LIFEOS • YOUR PERSONAL SPACE",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                color = TextSecondary,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(17.dp))
            .background(NavyCard)
            .padding(12.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = M