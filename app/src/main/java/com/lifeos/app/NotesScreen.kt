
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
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
fun NotesScreen(
    viewModel: NoteViewModel,
    initialSelectedId: Int? = null
) {
    val notes by viewModel.allNotes.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var showFavorites by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }

    // Automatically open the selected search result.
    LaunchedEffect(initialSelectedId, notes) {
        val id = initialSelectedId
        if (id != null && id >= 0) {
            val matchingNote = notes.firstOrNull { it.id == id }

            if (matchingNote != null) {
                editingNote = matchingNote
                showDialog = true
            }
        }
    }

    val filteredNotes = notes.filter { note ->
        (note.title.contains(searchQuery, true) ||
            note.content.contains(searchQuery, true) ||
            note.category.contains(searchQuery, true)) &&
            (!showFavorites || note.isFavorite)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(20.dp)
    ) {
        Text(
            "NOTES & JOURNAL",
            color = PurplePrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Your thoughts.",
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Capture ideas, memories and plans.",
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search notes...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !showFavorites,
                onClick = { showFavorites = false },
                label = { Text("All Notes") }
            )

            FilterChip(
                selected = showFavorites,
                onClick = { showFavorites = true },
                label = { Text("Favourites") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${filteredNotes.size} Notes",
                color = TextSecondary,
                fontSize = 13.sp
            )

            FilledTonalButton(
                onClick = {
                    editingNote = null
                    showDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("New Note")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filteredNotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (searchQuery.isNotBlank()) {
                        "No matching notes found."
                    } else {
                        "No notes yet. Create your first note!"
                    },
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredNotes, key = { it.id }) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NavyCard)
                            .clickable {
                                editingNote = note
                                showDialog = true
                            }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                note.title,
                                modifier = Modifier.weight(1f),
                                color = TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = {
                                    viewModel.toggleFavorite(note)
                                }
                            ) {
                                Icon(
                                    if (note.isFavorite) {
                                        Icons.Default.Favorite
                                    } else {
                                        Icons.Default.FavoriteBorder
                                    },
                                    contentDescription = "Toggle favourite",
                                    tint = PurplePrimary
                                )
                            }

                            IconButton(
                                onClick = {
                                    viewModel.deleteNote(note)
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete note",
                                    tint = TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            note.content,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            maxLines = 4
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            note.category,
                            color = PurplePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        NoteEditorDialog(
            note = editingNote,
            onDismiss = {
                showDialog = false
                editingNote = null
            },
            onSave = { title, content, category ->
                val existing = editingNote

                if (existing == null) {
                    viewModel.addNote(title, content, category)
                } else {
                    viewModel.updateNote(
                        existing.copy(
                            title = title,
                            content = content,
                            category = category
                        )
                    )
                }

                showDialog = false
                editingNote = null
            }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    note: NoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember(note?.id) {
        mutableStateOf(note?.title ?: "")
    }

    var content by remember(note?.id) {
        mutableStateOf(note?.content ?: "")
    }

    var category by remember(note?.id) {
        mutableStateOf(note?.category ?: "Personal")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = {
            Text(
                if (note == null) "Create Note" else "Edit Note",
                color = TextPrimary
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Write your thoughts...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        title.trim(),
                        content.trim(),
                        category.trim().ifBlank { "Personal" }
                    )
                }
            ) {
                Text("Save", color = PurplePrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
