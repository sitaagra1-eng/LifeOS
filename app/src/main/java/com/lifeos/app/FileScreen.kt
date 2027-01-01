
package com.lifeos.app

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@Composable
fun FileScreen(
    viewModel: FileViewModel,
    folderViewModel: FileFolderViewModel,
    initialSelectedCategory: String? = null,
    initialSelectedId: Int? = null
) {
    val context = LocalContext.current

    val files by viewModel.allFiles.collectAsStateWithLifecycle()
    val allFolders by folderViewModel.allFolders.collectAsStateWithLifecycle()

    var currentFolderId by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showFavourites by remember { mutableStateOf(false) }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    var folderToRename by remember { mutableStateOf<FileFolderEntity?>(null) }
    var renamedFolderName by remember { mutableStateOf("") }

    var fileToMove by remember { mutableStateOf<FileEntity?>(null) }
    var moveTargetFolderId by remember { mutableStateOf<Int?>(null) }

    var openedInitialItem by remember { mutableStateOf(false) }

    LaunchedEffect(initialSelectedCategory, initialSelectedId, files, allFolders) {
        if (openedInitialItem || initialSelectedId == null) {
            return@LaunchedEffect
        }

        when (initialSelectedCategory) {
            "Files" -> {
                val file = files.firstOrNull { it.id == initialSelectedId }

                if (file != null) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(file.uri), file.mimeType)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(
                            context,
                            "Unable to open this file",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    currentFolderId = file.folderId
                    openedInitialItem = true
                }
            }

            "Folders" -> {
                val folder = allFolders.firstOrNull { it.id == initialSelectedId }

                if (folder != null) {
                    currentFolderId = folder.id
                    openedInitialItem = true
                }
            }
        }
    }

    val foldersFlow = remember(currentFolderId) {
        if (currentFolderId == null) {
            folderViewModel.rootFolders
        } else {
            folderViewModel.getSubFolders(currentFolderId!!)
        }
    }

    val visibleFolders by foldersFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val currentFiles = files.filter { file ->
        val matchesFolder = file.folderId == currentFolderId
        val matchesSearch = file.name.contains(searchQuery, ignoreCase = true)
        val matchesFavourite = !showFavourites || file.isFavourite

        matchesSearch && matchesFavourite &&
            (if (searchQuery.isNotBlank() || showFavourites) true else matchesFolder)
    }

    val currentFolders = visibleFolders.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            var fileName = "Unknown file"
            var fileSize = 0L

            context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) {
                        fileName = cursor.getString(nameIndex) ?: "Unknown file"
                    }

                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        fileSize = cursor.getLong(sizeIndex)
                    }
                }
            }

            val mimeType = context.contentResolver.getType(it)
                ?: "application/octet-stream"

            viewModel.addFile(
                name = fileName,
                uri = it.toString(),
                mimeType = mimeType,
                size = fileSize,
                folderId = currentFolderId
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "File Manager",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${files.size} saved files • ${allFolders.size} folders",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = { showCreateFolderDialog = true }) {
                Icon(
                    Icons.Default.CreateNewFolder,
                    contentDescription = "Create folder"
                )
            }

            FilledIconButton(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                Icon(Icons.Default.Add, contentDescription = "Import file")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (currentFolderId != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = {
                        currentFolderId = allFolders
                            .firstOrNull { it.id == currentFolderId }
                            ?.parentFolderId
                    }
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Back")
                }

                Text(
                    allFolders.firstOrNull { it.id == currentFolderId }?.name
                        ?: "Folder",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search files and folders...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showFavourites,
                onClick = { showFavourites = false },
                label = { Text("All Files") }
            )

            FilterChip(
                selected = showFavourites,
                onClick = { showFavourites = true },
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

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(currentFolders, key = { "folder_${it.id}" }) { folder ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    currentFolderId = folder.id
                                    searchQuery = ""
                                    showFavourites = false
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Text(
                                folder.name,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        IconButton(
                            onClick = {
                                folderToRename = folder
                                renamedFolderName = folder.name
                            }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Rename folder"
                            )
                        }

                        IconButton(
                            onClick = { folderViewModel.deleteFolder(folder) }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete folder"
                            )
                        }

                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Open folder"
                        )
                    }
                }
            }

            items(currentFiles, key = { "file_${it.id}" }) { file ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(
                                            Uri.parse(file.uri),
                                            file.mimeType
                                        )
                                        addFlags(
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Unable to open this file",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(Modifier.weight(1f)) {
                            Text(
                                file.name,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )

                            Text(
                                formatFileSize(file.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = {
                                moveTargetFolderId = file.folderId
                                fileToMove = file
                            }
                        ) {
                            Icon(
                                Icons.Default.DriveFileMove,
                                contentDescription = "Move file"
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleFavourite(file) }
                        ) {
                            Icon(
                                if (file.isFavourite) Icons.Default.Favorite
                                else Icons.Default.FavoriteBorder,
                                contentDescription = "Toggle favourite",
                                tint = if (file.isFavourite) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        IconButton(onClick = { viewModel.deleteFile(file) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete file"
                            )
                        }
                    }
                }
            }

            if (currentFolders.isEmpty() && currentFiles.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(35.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(52.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Nothing here yet",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Create a folder or import a file.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Create Folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            folderViewModel.createFolder(
                                newFolderName,
                                currentFolderId
                            )
                            newFolderName = ""
                            showCreateFolderDialog = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    folderToRename?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToRename = null },
            title = { Text("Rename Folder") },
            text = {
                OutlinedTextField(
                    value = renamedFolderName,
                    onValueChange = { renamedFolderName = it },
                    label = { Text("New folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renamedFolderName.isNotBlank()) {
                            folderViewModel.updateFolder(
                                folder.copy(name = renamedFolderName.trim())
                            )
                            folderToRename = null
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToRename = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    fileToMove?.let { file ->
        AlertDialog(
            onDismissRequest = { fileToMove = null },
            title = { Text("Move ${file.name}") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    item {
                        TextButton(
                            onClick = { moveTargetFolderId = null }
                        ) {
                            Icon(
                                if (moveTargetFolderId == null) {
                                    Icons.Default.RadioButtonChecked
                                } else {
                                    Icons.Default.Folder
                                },
                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))
                            Text("Root folder")
                        }
                    }

                    items(allFolders, key = { it.id }) { folder ->
                        TextButton(
                            onClick = { moveTargetFolderId = folder.id }
                        ) {
                            Icon(
                                if (moveTargetFolderId == folder.id) {
                                    Icons.Default.RadioButtonChecked
                                } else {
                                    Icons.Default.Folder
                                },
                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))
                            Text(folder.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.moveFile(file, moveTargetFolderId)
                        fileToMove = null
                    }
                ) {
                    Text("Move")
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToMove = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun formatFileSize(size: Long): String {
    return when {
        size < 1024 -> "$size B"
        size < 1024 * 1024 -> String.format(
            Locale.getDefault(), "%.1f KB", size / 1024.0
        )
        size < 1024L * 1024 * 1024 -> String.format(
            Locale.getDefault(), "%.1f MB", size / (1024.0 * 1024.0)
        )
        else -> String.format(
            Locale.getDefault(), "%.1f GB",
            size / (1024.0 * 1024.0 * 1024.0)
        )
    }
}