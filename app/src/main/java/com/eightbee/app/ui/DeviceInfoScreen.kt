@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eightbee.app.MainViewModel

@Composable
fun DeviceInfoScreen(viewModel: MainViewModel) {
    var deviceInfo by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    val outputText by viewModel.output.collectAsState()

    LaunchedEffect(Unit) {
        // Query device info
        val info = mutableMapOf<String, String>()
        
        // These would be executed via the connection
        // For now showing the structure
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Device Info",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Device information and status",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Device Status Card
        InfoCard(
            title = "Connection Status",
            icon = Icons.Filled.PhoneAndroid
        ) {
            InfoRow("Status", "Connected")
            InfoRow("Mode", "Local (Shizuku)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hardware Info Card
        InfoCard(
            title = "Hardware",
            icon = Icons.Filled.Memory
        ) {
            InfoRow("Model", "Loading...")
            InfoRow("Manufacturer", "Loading...")
            InfoRow("Device", "Loading...")
            InfoRow("Board", "Loading...")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Software Info Card
        InfoCard(
            title = "Software",
            icon = Icons.Filled.Android
        ) {
            InfoRow("Android Version", "Loading...")
            InfoRow("Security Patch", "Loading...")
            InfoRow("Build ID", "Loading...")
            InfoRow("Kernel", "Loading...")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Network Info Card
        InfoCard(
            title = "Network",
            icon = Icons.Filled.Wifi
        ) {
            InfoRow("IMEI", "Loading...")
            InfoRow("IMSI", "Loading...")
            InfoRow("Phone Number", "Loading...")
            InfoRow("Carrier", "Loading...")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Storage Info Card
        InfoCard(
            title = "Storage",
            icon = Icons.Filled.Storage
        ) {
            InfoRow("Internal", "Loading...")
            InfoRow("External", "Loading...")
            InfoRow("Available", "Loading...")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Battery Info Card
        InfoCard(
            title = "Battery",
            icon = Icons.Filled.BatteryFull
        ) {
            InfoRow("Level", "Loading...")
            InfoRow("Status", "Loading...")
            InfoRow("Temperature", "Loading...")
            InfoRow("Health", "Loading...")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Settings Card
        InfoCard(
            title = "Current Settings",
            icon = Icons.Filled.Settings
        ) {
            val settings by viewModel.settings.collectAsState()
            InfoRow("DNS Mode", settings.privateDnsMode)
            InfoRow("DNS Host", settings.privateDnsHostname)
            InfoRow("Animation Scale", settings.windowAnimationScale)
            InfoRow("Adaptive Battery", settings.adaptiveBatteryEnabled.toString())
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Output Console
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Console Output",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = outputText,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun InfoCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}