package com.eightbee.app.services

import java.io.InputStream

/**
 * Base interface for all phone service handlers.
 * Each service handles specific device operations.
 */
interface PhoneService {
    val serviceName: String
    val description: String
    suspend fun execute(command: String): String
    suspend fun executeWithInput(command: String, input: InputStream): String
    fun isAvailable(): Boolean
}

/**
 * Service categories for organizing phone operations
 */
enum class ServiceCategory {
    BOOT_MODES,
    FRP_TOOLS,
    PASSCODE_RECOVERY,
    BRICKED_RECOVERY,
    SERVICING,
    INFO
}

/**
 * Boot mode types supported
 */
enum class BootMode(
    val displayName: String,
    val command: String,
    val description: String,
    val requiresFastboot: Boolean = false
) {
    SYSTEM("System", "reboot", "Normal boot to Android system"),
    RECOVERY("Recovery", "reboot recovery", "Boot to Android Recovery mode"),
    BOOTLOADER("Bootloader", "reboot bootloader", "Boot to Bootloader/Fastboot mode"),
    FASTBOOTD("Fastbootd", "reboot fastboot", "Boot to Fastboot daemon mode"),
    DFU("DFU", "reboot dfu", "Device Firmware Update mode (Qualcomm)"),
    EDL("EDL", "reboot edl", "Emergency Download mode (Qualcomm)"),
    BOOTROM("Bootrom", "reboot bootrom", "Bootrom mode (MediaTek)"),
    FDL("FDL", "reboot fdl", "Flash Download mode"),
    SAFE_MODE("Safe Mode", "reboot safemode", "Boot to Android Safe Mode"),
    SIDELOAD("Sideload", "reboot sideload", "Boot to ADB Sideload mode (Recovery)")
}