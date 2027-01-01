
package com.lifeos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = LifeOSDatabase.getDatabase(applicationContext)

        val taskRepository = TaskRepository(database.taskDao())
        val noteRepository = NoteRepository(database.noteDao())
        val goalRepository = GoalRepository(database.goalDao())
        val reminderRepository = ReminderRepository(database.reminderDao())
        val focusSessionRepository =
            FocusSessionRepository(database.focusSessionDao())
        val expenseRepository = ExpenseRepository(database.expenseDao())
        val fileRepository = FileRepository(database.fileDao())
        val fileFolderRepository =
            FileFolderRepository(database.fileFolderDao())

        val taskViewModel = ViewModelProvider(
            this, TaskViewModelFactory(taskRepository)
        )[TaskViewModel::class.java]

        val noteViewModel = ViewModelProvider(
            this, NoteViewModelFactory(noteRepository)
        )[NoteViewModel::class.java]

        val goalViewModel = ViewModelProvider(
            this, GoalViewModelFactory(goalRepository)
        )[GoalViewModel::class.java]

        val reminderViewModel = ViewModelProvider(
            this, ReminderViewModelFactory(application, reminderRepository)
        )[ReminderViewModel::class.java]

        val focusSessionViewModel = ViewModelProvider(
            this, FocusSessionViewModelFactory(focusSessionRepository)
        )[FocusSessionViewModel::class.java]

        val expenseViewModel = ViewModelProvider(
            this, ExpenseViewModelFactory(expenseRepository)
        )[ExpenseViewModel::class.java]

        val fileViewModel = ViewModelProvider(
            this, FileViewModelFactory(fileRepository)
        )[FileViewModel::class.java]

        val fileFolderViewModel = ViewModelProvider(
            this, FileFolderViewModelFactory(fileFolderRepository)
        )[FileFolderViewModel::class.java]

        setContent {
            LifeOSTheme {
                LifeOSApp(
                    taskViewModel = taskViewModel,
                    noteViewModel = noteViewModel,
                    goalViewModel = goalViewModel,
                    reminderViewModel = reminderViewModel,
                    focusSessionViewModel = focusSessionViewModel,
                    expenseViewModel = expenseViewModel,
                    fileViewModel = fileViewModel,
                    fileFolderViewModel = fileFolderViewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeOSApp(
    taskViewModel: TaskViewModel,
    noteViewModel: NoteViewModel,
    goalViewModel: GoalViewModel,
    reminderViewModel: ReminderViewModel,
    focusSessionViewModel: FocusSessionViewModel,
    expenseViewModel: ExpenseViewModel,
    fileViewModel: FileViewModel,
    fileFolderViewModel: FileFolderViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isSearchOpen by remember { mutableStateOf(false) }

    var selectedRecordCategory by remember { mutableStateOf("") }
    var selectedRecordId by remember { mutableIntStateOf(-1) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val tabNames = listOf(
        "Home", "Planner", "Tasks", "Notes", "Goals",
        "Reminders", "Focus", "Money", "Files", "Insights", "Profile"
    )

    val tabIcons = listOf(
        Icons.Default.Home,
        Icons.Default.CalendarMonth,
        Icons.Default.CheckCircle,
        Icons.Default.Description,
        Icons.Default.Flag,
        Icons.Default.Notifications,
        Icons.Default.Timer,
        Icons.Default.AccountBalanceWallet,
        Icons.Default.Folder,
        Icons.Default.Insights,
        Icons.Default.Person
    )

    val bottomTabs = listOf(0, 1, 2, 3, 4)
    val drawerTabs = listOf(5, 6, 7, 8, 9, 10)

    fun selectTab(index: Int) {
        val targetTab = when (selectedRecordCategory) {
            "Tasks" -> 2
            "Notes" -> 3
            "Goals" -> 4
            "Reminders" -> 5
            "Money" -> 7
            "Files", "Folders" -> 8
            else -> -1
        }

        if (index != targetTab) {
            selectedRecordCategory = ""
            selectedRecordId = -1
        }

        selectedTab = index
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isSearchOpen,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = NavySurface,
                drawerContentColor = TextPrimary
            ) {
                Spacer(Modifier.height(24.dp))

                Text(
                    "LIFEOS",
                    color = PurplePrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Text(
                    "Your Life, Organized.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(
                        start = 24.dp,
                        top = 5.dp,
                        bottom = 22.dp
                    )
                )

                HorizontalDivider(color = NavyCard)

                Text(
                    "MORE FEATURES",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        start = 24.dp,
                        top = 20.dp,
                        bottom = 10.dp
                    )
                )

                drawerTabs.forEach { index ->
                    NavigationDrawerItem(
                        label = {
                            Text(tabNames[index])
                        },
                        selected = selectedTab == index,
                        onClick = {
                            selectTab(index)
                            scope.launch {
                                drawerState.close()
                            }
                        },
                        icon = {
                            Icon(
                                tabIcons[index],
                                contentDescription = tabNames[index]
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = NavyCard,
                            selectedIconColor = PurplePrimary,
                            selectedTextColor = PurplePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextPrimary
                        ),
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 3.dp
                        )
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "LIFEOS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = NavyBackground,
            topBar = {
                if (!isSearchOpen) {
                    TopAppBar(
                        title = {
                            Text(
                                tabNames[selectedTab],
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        drawerState.open()
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Open menu",
                                    tint = TextPrimary
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    isSearchOpen = true
                                }
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = TextPrimary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyBackground
                        )
                    )
                }
            },
            bottomBar = {
                if (!isSearchOpen) {
                    NavigationBar(
                        containerColor = NavySurface,
                        contentColor = TextPrimary
                    ) {
                        bottomTabs.forEach { index ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = {
                                    selectTab(index)
                                },
                                icon = {
                                    Icon(
                                        tabIcons[index],
                                        contentDescription = tabNames[index]
                                    )
                                },
                                label = {
                                    Text(
                                        tabNames[index],
                                        fontSize = 10.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PurplePrimary,
                                    selectedTextColor = PurplePrimary,
                                    indicatorColor = NavyCard,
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
                    .padding(
                        if (isSearchOpen) {
                            PaddingValues(0.dp)
                        } else {
                            padding
                        }
                    )
                    .background(NavyBackground)
            ) {
                if (isSearchOpen) {
                    GlobalSearchScreen(
                        taskViewModel = taskViewModel,
                        noteViewModel = noteViewModel,
                        goalViewModel = goalViewModel,
                        reminderViewModel = reminderViewModel,
                        expenseViewModel = expenseViewModel,
                        fileViewModel = fileViewModel,
                        folderViewModel = fileFolderViewModel,
                        onBack = {
                            isSearchOpen = false
                        },
                        onResultClick = { category, id ->
                            selectedRecordCategory = category
                            selectedRecordId = id

                            selectedTab = when (category) {
                                "Tasks" -> 2
                                "Notes" -> 3
                                "Goals" -> 4
                                "Reminders" -> 5
                                "Money" -> 7
                                "Files", "Folders" -> 8
                                else -> 0
                            }

                            isSearchOpen = false
                        }
                    )
                } else {
                    when (selectedTab) {
                        0 -> HomeScreen(taskViewModel) {
                            isSearchOpen = true
                        }

                        1 -> PlannerScreen()

                        2 -> TasksScreen(
                            viewModel = taskViewModel,
                            initialSelectedId = selectedRecordId.takeIf {
                                selectedRecordCategory == "Tasks"
                            }
                        )

                        3 -> NotesScreen(
                            viewModel = noteViewModel,
                            initialSelectedId = selectedRecordId.takeIf {
                                selectedRecordCategory == "Notes"
                            }
                        )

                        4 -> GoalsScreen(
                            viewModel = goalViewModel,
                            initialSelectedId = selectedRecordId.takeIf {
                                selectedRecordCategory == "Goals"
                            }
                        )

                        5 -> RemindersScreen(
                            viewModel = reminderViewModel,
                            initialSelectedId = selectedRecordId.takeIf {
                                selectedRecordCategory == "Reminders"
                            }
                        )

                        6 -> FocusScreen(focusSessionViewModel)

                        7 -> ExpensesScreen(
                            viewModel = expenseViewModel,
                            initialSelectedId = selectedRecordId.takeIf {
                                selectedRecordCategory == "Money"
                            }
                        )

                        8 -> FileScreen(
                            viewModel = fileViewModel,
                            folderViewModel = fileFolderViewModel,
                            initialSelectedCategory = selectedRecordCategory.takeIf {
                                it == "Files" || it == "Folders"
                            },
                            initialSelectedId = selectedRecordId.takeIf {
                                selectedRecordCategory == "Files" ||
                                selectedRecordCategory == "Folders"
                            }
                        )

                        9 -> InsightsScreen(
                            taskViewModel = taskViewModel,
                            goalViewModel = goalViewModel,
                            focusSessionViewModel = focusSessionViewModel
                        )

                        10 -> ProfileScreen()
                    }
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

    val completedTasks = tasks.count { it.completed }
    val pendingTasks = tasks.count { !it.completed }

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completedTasks.toFloat() / tasks.size.toFloat()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    "LIFEOS",
                    color = PurplePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "Your Life, Organized.",
                    color = TextPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(20.dp)
            ) {
                Text(
                    "Today's Overview",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCard(
                        "TOTAL TASKS",
                        tasks.size.toString(),
                        Icons.Default.Assignment,
                        Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(10.dp))

                    StatCard(
                        "COMPLETED",
                        completedTasks.toString(),
                        Icons.Default.CheckCircle,
                        Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(10.dp))

                    StatCard(
                        "PENDING",
                        pendingTasks.toString(),
                        Icons.Default.PendingActions,
                        Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Task Progress",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Text(
                        "${(progress * 100).toInt()}%",
                        color = PurplePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(9.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    color = PurplePrimary,
                    trackColor = NavySurface
                )
            }
        }

        item {
            Text(
                "Your Tasks",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (tasks.isEmpty()) {
            item {
                EmptyHomeCard()
            }
        } else {
            items(tasks.take(5), key = { it.id }) { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavySurface)
                        .clickable {
                            viewModel.updateTask(
                                task.copy(completed = !task.completed)
                            )
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (task.completed) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = if (task.completed) SuccessGreen else PurplePrimary
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            task.title,
                            color = if (task.completed) TextSecondary else TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "${task.category} • ${task.priority}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PurplePrimary
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "LifeOS Insight",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    when {
                        tasks.isEmpty() ->
                            "Start by adding your first task."
                        pendingTasks == 0 ->
                            "Amazing! All your current tasks are completed."
                        completedTasks == 0 ->
                            "You have $pendingTasks pending tasks. Start with one small step."
                        else ->
                            "You have completed $completedTasks tasks. Keep building your momentum!"
                    },
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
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
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            value,
            color = TextPrimary,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            label,
            color = TextSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyHomeCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NavySurface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.TaskAlt,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(35.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "No tasks yet",
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your tasks will appear here.",
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
