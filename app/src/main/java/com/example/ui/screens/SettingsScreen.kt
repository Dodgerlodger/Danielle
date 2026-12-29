package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.UserPreferences
import com.example.ui.theme.LetteringAccent
import com.example.ui.theme.LetteringScale
import com.example.ui.theme.LocalLetteringColor
import com.example.util.NotificationAndShareHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    shareSummaryText: String,
    onDarkModeChange: (Boolean) -> Unit,
    onAccentChange: (String) -> Unit,
    onScaleChange: (String) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onSyncUrlChange: (String) -> Unit,
    onLearnerNameChange: (String) -> Unit
) {
    val context = LocalContext.current
    val letteringColor = LocalLetteringColor.current
    var syncUrlDraft by remember(preferences.customSyncBaseUrl) { mutableStateOf(preferences.customSyncBaseUrl) }
    var nameDraft by remember(preferences.learnerName) { mutableStateOf(preferences.learnerName) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onNotificationsChange(true)
            val sent = NotificationAndShareHelper.postStudyNotification(
                context = context,
                title = "Apex Engine Reminder Ready",
                message = "You will receive study streak nudges and engine build completion alerts."
            )
            statusMessage = if (sent) "Notification sent!" else "Permission granted."
        } else {
            onNotificationsChange(false)
            statusMessage = "Notification permission denied in system settings."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "VISUAL & SYNC STUDIO",
                    style = MaterialTheme.typography.labelLarge,
                    color = letteringColor
                )
                Text(
                    text = "Customize App",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Theme & Readability
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = letteringColor)
                        Column {
                            Text("Dark Mode Interface", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("High-contrast garage readability", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = preferences.darkMode,
                        onCheckedChange = onDarkModeChange,
                        modifier = Modifier.testTag("dark_mode_switch")
                    )
                }
            }
        }

        // Color-Changing Lettering Presets
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.ColorLens, contentDescription = null, tint = letteringColor)
                        Text("Lettering & Instrument Color", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        text = "PREVIEW: TORQUE 18 Nm · 6,700 RPM · FIRING 1-3-4-2",
                        style = MaterialTheme.typography.labelLarge,
                        color = letteringColor
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LetteringAccent.entries.forEach { preset ->
                            val swatch = if (preferences.darkMode) preset.primaryDark else preset.primaryLight
                            val selected = preferences.accentName == preset.name
                            Surface(
                                modifier = Modifier
                                    .testTag("accent_chip_${preset.name.lowercase()}")
                                    .clickable { onAccentChange(preset.name) },
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) swatch else MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(swatch, CircleShape)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    )
                                    Text(
                                        text = preset.displayName.substringAfter(" "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) swatch else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Lettering Scale
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.TextFields, contentDescription = null, tint = letteringColor)
                        Text("Lettering Size", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LetteringScale.entries.forEach { scale ->
                            FilterChip(
                                selected = preferences.scaleName == scale.name,
                                onClick = { onScaleChange(scale.name) },
                                label = { Text(scale.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }
                }
            }
        }

        // Push Notifications & Study Reminders
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = letteringColor)
                            Column {
                                Text("Build & Study Notifications", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("Alerts for completed engines & reminders", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = preferences.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationAndShareHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onNotificationsChange(enabled)
                                }
                            },
                            modifier = Modifier.testTag("notifications_switch")
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationAndShareHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = NotificationAndShareHelper.postStudyNotification(
                                    context = context,
                                    title = "Apex Engine Study Reminder",
                                    message = "Ready for today's valve timing & torque drill?"
                                )
                                statusMessage = if (sent) "Test notification posted." else "Enable notifications to preview alerts."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_notification_button")
                    ) {
                        Text("Send Test Notification")
                    }
                    statusMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.labelMedium, color = letteringColor)
                    }
                }
            }
        }

        // Learner Profile & Retrofit Cloud Sync Endpoint
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.CloudSync, contentDescription = null, tint = letteringColor)
                        Text("Learner Profile & Retrofit Sync", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Builder Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = syncUrlDraft,
                        onValueChange = { syncUrlDraft = it },
                        label = { Text("REST Sync Base URL (Optional)") },
                        placeholder = { Text("https://api.yourdomain.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onLearnerNameChange(nameDraft.ifBlank { "Builder" })
                            onSyncUrlChange(syncUrlDraft)
                            statusMessage = "Profile & sync settings saved locally."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_settings_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = letteringColor)
                    ) {
                        Text("Save Preferences")
                    }
                }
            }
        }

        // Social Share
        item {
            OutlinedButton(
                onClick = { NotificationAndShareHelper.shareBuildSummary(context, shareSummaryText) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_share_button")
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Progress With Community")
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
