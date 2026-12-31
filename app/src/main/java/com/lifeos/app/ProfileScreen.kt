
package com.lifeos.app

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {
    var name by remember { mutableStateOf("LifeOS User") }
    var notifications by remember { mutableStateOf(true) }
    var haptics by remember { mutableStateOf(true) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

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
                        androidx.compose.ui.graphics.Brush.linearGradient(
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
                    subtitle = "Manage app notification preference",
                    checked = notifications,
                    onCheckedChange = { notifications = it }
                )

                HorizontalDivider(color = TextSecondary.copy(alpha = 0.15f))

                SettingsSwitch(
                    icon = Icons.Default.Vibration,
                    title = "Haptic feedback",
                    subtitle = "Touch feedback preference",
                    checked = haptics,
                    onCheckedChange = { haptics = it }
                )
            }
        }

        item {
            SettingsHeading("APPEARANCE")
        }

        item {
            SettingsCard {
                SettingsRow(
                    Icons.Default.DarkMode,
                    "Theme",
                    "Dark navy and purple"
                ) {}
                HorizontalDivider(color = TextSecondary.copy(alpha = 0.15f))
                SettingsRow(
                    Icons.Default.Palette,
                    "Accent colour",
                    "Electric purple"
                ) {}
            }
        }

        item {
            SettingsHeading("APP & DATA")
        }

        item {
            SettingsCard {
                SettingsRow(
                    Icons.Default.Storage,
                    "Local storage",
                    "On-device data storage"
                ) {}
                HorizontalDivider(color = TextSecondary.copy(alpha = 0.15f))
                SettingsRow(
                    Icons.Default.CloudUpload,
                    "Backup & sync",
                    "Coming in a future implementation"
                ) {}
                HorizontalDivider(color = TextSecondary.copy(alpha = 0.15f))
                SettingsRow(
                    Icons.Default.Info,
                    "About LifeOS",
                    "Version 2.0"
                ) {
                    showAbout = true
                }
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
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = NavyCard,
            title = {
                Text("Edit profile", color = TextPrimary)
            },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Save", color = PurplePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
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
                    "LifeOS 2.0\n\nA personal workspace for your tasks, " +
                        "planning, goals and productivity.",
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
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
