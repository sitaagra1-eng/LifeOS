
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.flowOf
import java.util.Locale

private data class SearchResult(
    val id: Int,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector,
    val searchableText: String
)

@Composable
fun GlobalSearchScreen(
    taskViewModel: TaskViewModel,
    noteViewModel: NoteViewModel,
    goalViewModel: GoalViewModel,
    reminderViewModel: ReminderViewModel,
    expenseViewModel: ExpenseViewModel,
    fileViewModel: FileViewModel? = null,
    folderViewModel: FileFolderViewModel? = null,
    onBack: () -> Unit = {},
    onResultClick: (String, Int) -> Unit = { _, _ -> }
) {
    val tasks by taskViewModel.allTasks.collectAsStateWithLifecycle()
    val notes by noteViewModel.allNotes.collectAsStateWithLifecycle()
    val goals by goalViewModel.allGoals.collectAsStateWithLifecycle()
    val reminders by reminderViewModel.allReminders.collectAsStateWithLifecycle()
    val transactions by expenseViewModel.allTransactions.collectAsStateWithLifecycle()

    val filesFlow = remember(fileViewModel) {
        fileViewModel?.allFiles ?: flowOf(emptyList())
    }

    val foldersFlow = remember(folderViewModel) {
        folderViewModel?.allFolders ?: flowOf(emptyList())
    }

    val files by filesFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val folders by foldersFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf(
        "All", "Tasks", "Notes", "Goals",
        "Reminders", "Money", "Files", "Folders"
    )

    val allResults = remember(
        tasks, notes, goals, reminders, transactions, files, folders
    ) {
        buildList {
            tasks.forEach { task ->
                add(
                    SearchResult(
                        id = task.id,
                        title = task.title,
                        subtitle = "${task.category} • ${task.priority} • ${task.dueDate}",
                        category = "Tasks",
                        icon = Icons.Default.CheckCircle,
                        searchableText = "${task.title} ${task.category} ${task.priority} ${task.dueDate}"
                    )
                )
            }

            notes.forEach { note ->
                add(
                    SearchResult(
                        id = note.id,
                        title = note.title,
                        subtitle = note.category,
                        category = "Notes",
                        icon = Icons.Default.Description,
                        searchableText = "${note.title} ${note.content} ${note.category}"
                    )
                )
            }

            goals.forEach { goal ->
                add(
                    SearchResult(
                        id = goal.id,
                        title = goal.title,
                        subtitle = "${goal.category} • ${goal.frequency}",
                        category = "Goals",
                        icon = Icons.Default.Flag,
                        searchableText = "${goal.title} ${goal.description} ${goal.category} ${goal.frequency}"
                    )
                )
            }

            reminders.forEach { reminder ->
                add(
                    SearchResult(
                        id = reminder.id,
                        title = reminder.title,
                        subtitle = "${reminder.category} • ${reminder.repeatType}",
                        category = "Reminders",
                        icon = Icons.Default.Notifications,
                        searchableText = "${reminder.title} ${reminder.description} ${reminder.category} ${reminder.repeatType}"
                    )
                )
            }

            transactions.forEach { transaction ->
                add(
                    SearchResult(
                        id = transaction.id,
                        title = transaction.title,
                        subtitle = "${transaction.type} • ${transaction.category}",
                        category = "Money",
                        icon = if (transaction.type == "Income") {
                            Icons.Default.TrendingUp
                        } else {
                            Icons.Default.TrendingDown
                        },
                        searchableText = "${transaction.title} ${transaction.description} ${transaction.category} ${transaction.type}"
                    )
                )
            }

            files.forEach { file ->
                val folderName = folders
                    .firstOrNull { it.id == file.folderId }
                    ?.name

                add(
                    SearchResult(
                        id = file.id,
                        title = file.name,
                        subtitle = folderName ?: "Root folder",
                        category = "Files",
                        icon = Icons.Default.InsertDriveFile,
                        searchableText = "${file.name} ${file.mimeType} ${folderName ?: ""}"
                    )
                )
            }

            folders.forEach { folder ->
                val parentName = folders
                    .firstOrNull { it.id == folder.parentFolderId }
                    ?.name

                add(
                    SearchResult(
                        id = folder.id,
                        title = folder.name,
                        subtitle = parentName ?: "Main folder",
                        category = "Folders",
                        icon = Icons.Default.Folder,
                        searchableText = "${folder.name} ${parentName ?: ""}"
                    )
                )
            }
        }
    }

    val filteredResults = remember(
        allResults, query, selectedFilter
    ) {
        allResults.filter { result ->
            val matchesQuery = query.isBlank() ||
                result.searchableText.contains(
                    query.trim(),
                    ignoreCase = true
                )

            val matchesCategory =
                selectedFilter == "All" ||
                result.category == selectedFilter

            matchesQuery && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }

            Column(Modifier.weight(1f)) {
                Text(
                    "GLOBAL SEARCH",
                    color = PurplePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Find anything.",
                    color = TextPrimary,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search across LifeOS...", color = TextSecondary)
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = PurplePrimary
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(17.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = NavyCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = PurplePrimary,
                focusedContainerColor = NavySurface,
                unfocusedContainerColor = NavySurface
            )
        )

        Spacer(Modifier.height(18.dp))

        Text(
            "CATEGORIES",
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            filters.take(4).forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary.copy(alpha = 0.2f),
                        selectedLabelColor = PurplePrimary,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            filters.drop(4).forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary.copy(alpha = 0.2f),
                        selectedLabelColor = PurplePrimary,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (query.isBlank()) "ALL RECORDS" else "SEARCH RESULTS",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${filteredResults.size} found",
                color = PurplePrimary,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        if (filteredResults.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 65.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.SearchOff,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "No results found",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Try another keyword or category.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 25.dp)
            ) {
                items(
                    filteredResults,
                    key = { "${it.category}_${it.id}" }
                ) { result ->
                    SearchResultCard(
                        result = result,
                        onClick = {
                            onResultClick(result.category, result.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: SearchResult,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(NavyCard)
            .clickable(onClick = onClick)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(CircleShape)
                .background(PurplePrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                result.icon,
                contentDescription = null,
                tint = PurplePrimary
            )
        }

        Spacer(Modifier.width(13.dp))

        Column(Modifier.weight(1f)) {
            Text(
                result.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )

            Spacer(Modifier.height(4.dp))

            Text(
                result.subtitle,
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Surface(
            color = PurplePrimary.copy(alpha = 0.13f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                result.category.uppercase(Locale.getDefault()),
                modifier = Modifier.padding(
                    horizontal = 8.dp,
                    vertical = 5.dp
                ),
                color = PurplePrimary,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(8.dp))

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = "Open",
            tint = TextSecondary
        )
    }
}
