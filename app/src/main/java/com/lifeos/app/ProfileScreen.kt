
package com.lifeos.app

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("lifeos_settings", Context.MODE_PRIVATE)
    }

    var name by remember {
        mutableStateOf(
            preferences.getString("profile_name", "LifeOS User")
                ?: "LifeOS User"
        )
    }

    var notifications by remember {
        mutableStateOf(
            preferences.getBoolean("notifications_enabled", true)
        )
    }

    var haptics by remember {
        mutableStateOf(
            preferences.getBoolean("haptics_enabled", true)
        )
    }

    var showNameDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showStorage by remember { mutableStateOf(false) }
    var showBackupInfo by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        item {
            Text(
                "YOUR SPACE",
                color = PurplePrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Profile",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Personalise your LifeOS experience.",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF38266F),
                                Color(0xFF171B39)
                            )
                        )
                    )
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        name,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Your personal workspace",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )
                }

                IconButton(onClick = { showNameDialog = true }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit profile",
                        tint = Color.White
                    )
                }
            }
        }

        item {
            SettingsHeading("PREFERENCES")
        }

        item {
            SettingsCard {

                SettingsSwitch(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    subtitle = "Notification preference",
                    checked = notifications,
                    onCheckedChange = {
                        notifications = it
                        preferences.edit()
                            .putBoolean("notifications_enabled", it)
                            .apply()
                    }
                )

                HorizontalDivider(
                    color = TextSecondary.copy(alpha = 0.15f)
                )

                SettingsSwitch(
                    icon = Icons.Default.Vibration,
                    title = "Haptic feedback",
                    subtitle = "Touch feedback preference",
                    checked = haptics,
                    onCheckedChange = {
                        haptics = it
                        preferences.edit()
                            .putBoolean("haptics_enabled", it)
                            .apply()
                    }
                )
            }
        }

        item {
            SettingsHeading("APPEARANCE")
        }

        item {
            SettingsCard {

                SettingsRow(
                    icon = Icons.Default.DarkMode,
                    title = "Theme",
                    subtitle = "Dark navy and purple",
                    onClick = {}
                )

                HorizontalDivider(
                    color = TextSecondary.copy(alpha = 0.15f)
                )

                SettingsRow(
                    icon = Icons.Default.Palette,
                    title = "Accent colour",
                    subtitle = "Electric purple",
                    onClick = {}
                )
            }
        }

        item {
            SettingsHeading("APP & DATA")
        }

        item {
            SettingsCard {

                SettingsRow(
                    icon = Icons.Default.Storage,
                    title = "Local storage",
                    subtitle = "Your data is stored on this device",
                    onClick = { showStorage = true }
                )

                HorizontalDivider(
                    color = TextSecondary.copy(alpha = 0.15f)
                )

                SettingsRow(
                    icon = Icons.Default.CloudUpload,
                    title = "Backup & sync",
                    subtitle = "Backup feature not yet implemented",
                    onClick = { showBackupInfo = true }
                )

                HorizontalDivider(
                    color = TextSecondary.copy(alpha = 0.15f)
                )

                SettingsRow(
                    icon = Icons.Default.Info,
                    title = "About LifeOS",
                    subtitle = "Version 2.0",
                    onClick = { showAbout = true }
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "L I F E O S",
                    color = PurplePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "Organise your life. Focus on what matters.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "Version 2.0",
                    color = TextSecondary.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }
        }
    }

    if (showNameDialog) {

        var editedName by remember(name) {
            mutableStateOf(name)
        }

        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = NavyCard,
            title = {
                Text("Edit profile", color = TextPrimary)
            },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Display name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newName = editedName.trim()

                        if (newName.isNotEmpty()) {
                            name = newName
                            preferences.edit()
                                .putString("profile_name", newName)
                                .apply()
                        }

                        showNameDialog = false
                    }
                ) {
                    Text("Save", color = PurplePrimary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showNameDialog = false }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = NavyCard,
            title = {
                Text("About LifeOS", color = TextPrimary)
            },
            text = {
                Text(
                    "LifeOS 2.0\n\n" +
                        "A personal productivity workspace for managing " +
                        "tasks, planning, goals, reminders, focus sessions " +
                        "and everyday activities.\n\n" +
                        "Designed to help you organise your life and focus " +
                        "on what matters.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Close", color = PurplePrimary)
                }
            }
        )
    }

    if (showStorage) {
        AlertDialog(
            onDismissRequest = { showStorage = false },
            containerColor = NavyCard,
            title = {
                Text("Local storage", color = TextPrimary)
            },
            text = {
                Text(
                    "LifeOS currently stores app data locally on this device " +
                        "using its Room database and app preferences.\n\n" +
                        "Cloud synchronisation is not implemented yet.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showStorage = false }) {
                    Text("Close", color = PurplePrimary)
                }
            }
        )
    }

    if (showBackupInfo) {
        AlertDialog(
            onDismissRequest = { showBackupInfo = false },
            containerColor = NavyCard,
            title = {
                Text("Backup & sync", color = TextPrimary)
            },
            text = {
                Text(
                    "Automatic backup and cloud synchronisation " +
                        "are planned for a future version.\n\n" +
                        "Your current data remains stored locally.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showBackupInfo = false }) {
                    Text("Close", color = PurplePrimary)
                }
            }
        )
    }
}

@Composable
private fun SettingsHeading(title: String) {
    Text(
        title,
        color = PurplePrimary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun SettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NavyCard)
            .padding(horizontal = 14.dp),
        content = content
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(23.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )

            Text(
                subtitle,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextSecondary
        )
    }
}

@Composable
private fun SettingsSwitch(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(23.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )

            Text(
                subtitle,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
