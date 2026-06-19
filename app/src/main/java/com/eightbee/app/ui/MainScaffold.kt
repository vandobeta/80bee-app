@file:OptIn(ExperimentalMaterial3Api::class)

package com.eightbee.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import com.eightbee.app.MainViewModel
import com.eightbee.app.connection.OtgConnectionManager
import android.net.Uri

sealed class NavItem(val title: String, val icon: @Composable () -> Unit) {

    object BootModes : NavItem("Boot", { Icon(Icons.Filled.RestartAlt, contentDescription = "Boot Modes") })
    object Tools : NavItem("Tools", { Icon(Icons.Filled.Build, contentDescription = "Tools") })
    object Exploits : NavItem("Exploits", { Icon(Icons.Filled.BugReport, contentDescription = "Exploits") })
    object Info : NavItem("Info", { Icon(Icons.Filled.Info, contentDescription = "Info") })
}

@Composable
fun MainScaffold(viewModel: MainViewModel, onDisconnect: () -> Unit) {
    var selectedItem by remember { mutableStateOf(0) }
    val items = listOf(NavItem.BootModes, NavItem.Tools, NavItem.Exploits, NavItem.Info)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("80bee") },
                actions = {
                    TextButton(onClick = onDisconnect) {
                        Text("Disconnect")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = item.icon,
                        label = { Text(item.title) },
                        selected = selectedItem == index,
                        onClick = { selectedItem = index }
                    )
                }
            }
        }
    ) { paddingValues ->
        Surface(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(paddingValues)) {
            when (selectedItem) {
                0 -> BootModesTab(viewModel, onDisconnect)
                1 -> ToolsTab(viewModel)
                2 -> ExploitsTab(viewModel)
                3 -> InfoTab(viewModel)
            }
        }
    }
}

@Composable
fun BootModesTab(viewModel: MainViewModel, onDisconnect: () -> Unit) {
    BootModesScreen(viewModel, onDisconnect)
}

@Composable
fun ToolsTab(viewModel: MainViewModel) {
    ToolsScreen(viewModel)
}

@Composable
fun ExploitsTab(viewModel: MainViewModel) {
    ExploitCreationScreen(viewModel)
}

@Composable
fun InfoTab(viewModel: MainViewModel) {
    DeviceInfoScreen(viewModel)
}

@Composable
fun BootloaderUtilitiesCard(
    onUnlockClicked: () -> Unit,
    onLockClicked: () -> Unit
) {
    ElevatedCard(modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
        Column(modifier = androidx.compose.ui.Modifier.padding(16.dp)) {
            Text(text = "Bootloader Utilities", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
            Text(
                text = "Unlock or relock the bootloader of the connected phone via USB OTG. Requires device reboot and physical confirmation.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
            Row(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onUnlockClicked,
                    modifier = androidx.compose.ui.Modifier.weight(1f)
                ) {
                    Text("Unlock Bootloader")
                }
                FilledTonalButton(
                    onClick = onLockClicked,
                    modifier = androidx.compose.ui.Modifier.weight(1f)
                ) {
                    Text("Lock Bootloader")
                }
            }
        }
    }
}
