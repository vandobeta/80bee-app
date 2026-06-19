package com.eightbee.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eightbee.app.MainViewModel

@Composable
fun ToolsScreen(viewModel: MainViewModel) {
    var showDebloater by remember { mutableStateOf(false) }
    var showSideloadSheet by remember { mutableStateOf(false) }
    val connectionManager = viewModel.activeConnection.collectAsState().value
    val context = androidx.compose.ui.platform.LocalContext.current

    if (connectionManager == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No device connected")
        }
        return
    }

    if (showDebloater) {
        DebloaterScreen(connectionManager, onBack = { showDebloater = false })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Tools",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Device repair and maintenance tools",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // FRP Tools Section
            ToolCategoryCard(
                title = "FRP Tools",
                subtitle = "Factory Reset Protection bypass",
                icon = Icons.Filled.Lock
            ) {
                ToolButton("Settings Bypass", "Disable FRP via settings") {
                    viewModel.executeCommand("settings put secure user_setup_complete 1")
                }
                ToolButton("Setup Wizard Clear", "Clear setup wizard") {
                    viewModel.executeCommand("pm clear com.google.android.setupwizard")
                }
                ToolButton("GMS Clear", "Clear Google Play Services") {
                    viewModel.executeCommand("pm clear com.google.android.gms")
                }
                ToolButton("Credentials Clear", "Clear credentials") {
                    viewModel.executeCommand("pm clear com.android.credentials")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Passcode Recovery Section
            ToolCategoryCard(
                title = "Passcode Recovery",
                subtitle = "Remove lock screen security",
                icon = Icons.Filled.Pin
            ) {
                ToolButton("Remove Pattern", "Delete gesture.key") {
                    viewModel.executeCommand("rm /data/system/gesture.key")
                }
                ToolButton("Remove Password", "Delete password.key") {
                    viewModel.executeCommand("rm /data/system/password.key")
                }
                ToolButton("Remove PIN", "Delete pin.key") {
                    viewModel.executeCommand("rm /data/system/pin.key")
                }
                ToolButton("Clear Locksettings", "Clear locksettings.db") {
                    viewModel.executeCommand("rm /data/system/locksettings.db*")
                }
                ToolButton("Disable Lock", "Disable lock screen") {
                    viewModel.executeCommand("settings put secure lock_screen_locked 0")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Brick Recovery Section
            ToolCategoryCard(
                title = "Brick Recovery",
                subtitle = "Recover bricked devices",
                icon = Icons.Filled.Warning
            ) {
                ToolButton("Wipe Cache", "Clear cache partition") {
                    viewModel.executeCommand("rm -rf /cache/*")
                }
                ToolButton("Wipe Dalvik", "Clear dalvik cache") {
                    viewModel.executeCommand("rm -rf /data/dalvik-cache/*")
                }
                ToolButton("Factory Reset", "Factory reset (Recovery)") {
                    viewModel.executeCommand("factoryreset")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Servicing Section
            ToolCategoryCard(
                title = "Device Servicing",
                subtitle = "Maintenance and repair",
                icon = Icons.Filled.Build
            ) {
                ToolButton("Clear App Data", "Clear app data") {
                    // Would show app picker
                }
                ToolButton("Wipe All Data", "Wipe userdata") {
                    viewModel.executeCommand("rm -rf /data/*")
                }
                ToolButton("Get IMEI", "Read IMEI") {
                    viewModel.executeCommand("service call iphonesubinfo 1 | grep -o -E '[0-9a-f]{8}' | head -n 1")
                }
                ToolButton("Restart Device", "Soft restart") {
                    viewModel.executeCommand("sync; reboot")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // App Management Section
            ToolCategoryCard(
                title = "App Management",
                subtitle = "Manage installed apps",
                icon = Icons.Filled.Apps
            ) {
                OutlinedButton(
                    onClick = { showDebloater = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Debloater")
                }
                OutlinedButton(
                    onClick = {
                        // Would open file picker
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sideload APK")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bootloader Utilities (OTG only)
            if (connectionManager is com.eightbee.app.connection.OtgConnectionManager) {
                ToolCategoryCard(
                    title = "Bootloader",
                    subtitle = "Unlock/lock bootloader",
                    icon = Icons.Filled.Security
                ) {
                    OutlinedButton(
                        onClick = { viewModel.startBootloaderWizard(isUnlock = true) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Unlock")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.startBootloaderWizard(isUnlock = false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Lock")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ToolCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun ToolButton(
    text: String,
    description: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column {
            Text(text)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}