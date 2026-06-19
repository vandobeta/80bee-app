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

/**
 * Boot mode categories by chipset manufacturer
 */
sealed class BootModeCategory(val title: String) {
    object Standard : BootModeCategory("Standard Android")  // ADB & Fastboot
    object Qualcomm : BootModeCategory("Qualcomm Snapdragon") // EDL Mode (9008)
    object MediaTek : BootModeCategory("MediaTek (MTK)")      // Bootrom & Meta Mode
    object Unisoc : BootModeCategory("Unisoc / Spreadtrum")  // FDL1 / FDL2
    object Apple : BootModeCategory("Apple iOS")           // DFU Mode
}

/**
 * Boot mode data class
 */
data class BootMode(
    val displayName: String,
    val command: String,
    val description: String,
    val category: BootModeCategory,
    val requiresFastboot: Boolean = false,
    val requiresOtg: Boolean = true,  // These modes need USB OTG connection
    val requiresLoader: Boolean = false,  // Some need custom loader files
    val loaderFile: String? = null,  // Loader file name if required
    val vid: String? = null,  // USB Vendor ID
    val pid: String? = null,  // USB Product ID
    val protocol: String? = null  // Protocol type: sahara, firehose, hdlc, brom
)

/**
 * All available boot modes organized by chipset
 * Note: These require USB OTG connection to target device in emergency mode
 */
val bootModes = listOf(
    // Standard Android modes (can work via ADB locally)
    BootMode("System", "reboot", "Normal boot to Android", BootModeCategory.Standard, requiresOtg = false),
    BootMode("Recovery", "reboot recovery", "Android Recovery mode", BootModeCategory.Standard, requiresOtg = false),
    BootMode("Bootloader", "reboot bootloader", "Fastboot mode", BootModeCategory.Standard, requiresOtg = false, requiresFastboot = true),
    BootMode("Fastbootd", "reboot fastboot", "Fastboot daemon", BootModeCategory.Standard, requiresOtg = false, requiresFastboot = true),
    BootMode("Safe Mode", "reboot safemode", "Android Safe Mode", BootModeCategory.Standard, requiresOtg = false),
    BootMode("Sideload", "reboot sideload", "ADB Sideload (Recovery)", BootModeCategory.Standard, requiresOtg = false),
    
    // Qualcomm EDL modes (require USB OTG + Firehose loader)
    BootMode("EDL", "reboot edl", "Emergency Download Mode (9008)", BootModeCategory.Qualcomm, 
        vid = "05c6", pid = "9008", protocol = "firehose",
        requiresLoader = true, loaderFile = "prog_firehose_ddr.mbn"),
    BootMode("EDL (900E)", "reboot edl", "EDL 900E variant", BootModeCategory.Qualcomm, 
        vid = "05c6", pid = "900e", protocol = "firehose",
        requiresLoader = true, loaderFile = "prog_firehose_ddr.mbn"),
    BootMode("EDL (9091)", "reboot edl", "EDL 9091 variant", BootModeCategory.Qualcomm, 
        vid = "05c6", pid = "9091", protocol = "firehose",
        requiresLoader = true, loaderFile = "prog_firehose_ddr.mbn"),
    
    // MediaTek modes (require USB OTG + exploits)
    BootMode("Bootrom", "reboot bootrom", "MediaTek Bootrom (BROM)", BootModeCategory.MediaTek,
        vid = "0e8d", pid = "0000", protocol = "brom",
        requiresLoader = true, loaderFile = "bootrom_payload.bin"),
    BootMode("Meta", "reboot meta", "MediaTek Meta Mode", BootModeCategory.MediaTek,
        vid = "0e8d", pid = "2000", protocol = "meta"),
    BootMode("MTK EDL", "reboot edl", "MediaTek EDL", BootModeCategory.MediaTek,
        vid = "0e8d", pid = "6000", protocol = "firehose"),
    
    // Unisoc/Spreadtrum modes (require USB OTG + FDL loaders)
    BootMode("FDL1", "reboot fdl1", "Flash Download Mode 1", BootModeCategory.Unisoc,
        vid = "1782", pid = "4d00", protocol = "hdlc",
        requiresLoader = true, loaderFile = "fdl1.bin"),
    BootMode("FDL2", "reboot fdl2", "Flash Download Mode 2", BootModeCategory.Unisoc,
        vid = "1782", pid = "4d01", protocol = "hdlc",
        requiresLoader = true, loaderFile = "fdl2.bin"),
    BootMode("Preloader", "reboot preloader", "Preloader Mode", BootModeCategory.Unisoc,
        protocol = "preloader"),
    
    // Apple modes (for reference - requires special adapters)
    BootMode("DFU", "reboot dfu", "Device Firmware Update (iOS)", BootModeCategory.Apple,
        vid = "05ac", pid = "1227", protocol = "dfu"),
    BootMode("Recovery", "reboot recovery", "iOS Recovery Mode", BootModeCategory.Apple,
        vid = "05ac", pid = "1281", protocol = "irecovery")
)

@Composable
fun BootModesScreen(viewModel: MainViewModel, onDisconnect: () -> Unit) {
    val outputText by viewModel.output.collectAsState()
    val isExecuting by viewModel.isExecuting.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header with connection status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Boot Modes",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select mode for OTG-connected device",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Show connection type indicator
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "USB OTG",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Output Console
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (isExecuting) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                }
                Text(
                    text = outputText,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Standard Android modes
        BootModeSection(
            title = "Standard Android",
            modes = bootModes.filter { it.category == BootModeCategory.Standard },
            onExecute = { viewModel.executeCommand(it.command) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Qualcomm Snapdragon modes (EDL)
        BootModeSection(
            title = "Qualcomm Snapdragon",
            subtitle = "EDL Mode (9008)",
            modes = bootModes.filter { it.category == BootModeCategory.Qualcomm },
            onExecute = { viewModel.executeCommand(it.command) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // MediaTek modes (Bootrom)
        BootModeSection(
            title = "MediaTek (MTK)",
            subtitle = "Bootrom & Meta Mode",
            modes = bootModes.filter { it.category == BootModeCategory.MediaTek },
            onExecute = { viewModel.executeCommand(it.command) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Unisoc/Spreadtrum modes (FDL)
        BootModeSection(
            title = "Unisoc / Spreadtrum",
            subtitle = "FDL1 / FDL2",
            modes = bootModes.filter { it.category == BootModeCategory.Unisoc },
            onExecute = { viewModel.executeCommand(it.command) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Apple iOS modes (DFU)
        BootModeSection(
            title = "Apple iOS",
            subtitle = "DFU Mode",
            modes = bootModes.filter { it.category == BootModeCategory.Apple },
            onExecute = { viewModel.executeCommand(it.command) }
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun BootModeSection(
    title: String,
    subtitle: String? = null,
    modes: List<BootMode>,
    onExecute: (BootMode) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        
        modes.forEach { mode ->
            BootModeCard(
                mode = mode,
                onClick = { onExecute(mode) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BootModeCard(
    mode: BootMode,
    onClick: () -> Unit
) {
    val icon = when (mode.category) {
        is BootModeCategory.Standard -> Icons.Filled.Android
        is BootModeCategory.Qualcomm -> Icons.Filled.FlashOn
        is BootModeCategory.MediaTek -> Icons.Filled.Build
        is BootModeCategory.Unisoc -> Icons.Filled.Storage
        is BootModeCategory.Apple -> Icons.Filled.PhoneIphone
    }
    
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (mode.requiresLoader) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AssistChip(
                            onClick = {},
                            label = { Text("Loader", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(20.dp)
                        )
                    }
                }
                Text(
                    text = mode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    if (mode.vid != null && mode.pid != null) {
                        Text(
                            text = "USB:${mode.vid}:${mode.pid}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    if (mode.protocol != null) {
                        Text(
                            text = mode.protocol.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}