package com.eightbee.app.services

import com.eightbee.app.connection.ConnectionManager
import java.io.InputStream

/**
 * Service for managing boot modes
 */
class BootService(private val connection: ConnectionManager) : PhoneService {
    override val serviceName = "Boot Manager"
    override val description = "Manage device boot modes and reboot options"

    override suspend fun execute(command: String): String {
        return connection.runShellCommand(command)
    }

    override suspend fun executeWithInput(command: String, input: InputStream): String {
        return connection.runShellCommandWithInput(command, input)
    }

    override fun isAvailable(): Boolean = connection.isAvailable()

    /**
     * Execute a boot mode reboot
     */
    suspend fun rebootTo(mode: BootMode): String {
        return execute(mode.command)
    }
}

/**
 * Service for FRP (Factory Reset Protection) bypass tools
 */
class FrpService(private val connection: ConnectionManager) : PhoneService {
    override val serviceName = "FRP Tools"
    override val description = "Factory Reset Protection bypass and removal"

    override suspend fun execute(command: String): String {
        return connection.runShellCommand(command)
    }

    override suspend fun executeWithInput(command: String, input: InputStream): String {
        return connection.runShellCommandWithInput(command, input)
    }

    override fun isAvailable(): Boolean = connection.isAvailable()

    /**
     * FRP bypass methods
     */
    suspend fun bypassViaAdb(): String = execute("settings put secure user_setup_complete 1")

    suspend fun bypassViaSetupWizard(): String = execute("pm clear com.google.android.setupwizard")

    suspend fun removeFrpAccount(): String = execute("pm clear com.google.android.gms")

    suspend fun disableFrp(): String = execute("settings put global device_provisioned 1")

    suspend fun clearCredentials(): String = execute("pm clear com.android.credentials")

    suspend fun factoryReset(): String = execute("factoryreset")
}

/**
 * Service for passcode/pattern/faceid removal
 */
class PasscodeService(private val connection: ConnectionManager) : PhoneService {
    override val serviceName = "Passcode Recovery"
    override val description = "Remove lock screen passcode, pattern, PIN, or FaceID"

    override suspend fun execute(command: String): String {
        return connection.runShellCommand(command)
    }

    override suspend fun executeWithInput(command: String, input: InputStream): String {
        return connection.runShellCommandWithInput(command, input)
    }

    override fun isAvailable(): Boolean = connection.isAvailable()

    suspend fun removePattern(): String = execute("rm /data/system/gesture.key")

    suspend fun removePassword(): String = execute("rm /data/system/password.key")

    suspend fun removePin(): String = execute("rm /data/system/pin.key")

    suspend fun clearLocksettings(): String = execute("rm /data/system/locksettings.db*")

    suspend fun disableLock(): String = execute("settings put secure lock_screen_locked 0")

    suspend fun bypassBiometric(): String = execute("settings put secure biometric_was_enabled 0")
}

/**
 * Service for bricked phone recovery
 */
class RecoveryService(private val connection: ConnectionManager) : PhoneService {
    override val serviceName = "Brick Recovery"
    override val description = "Recover bricked devices via firmware flash and unbrick tools"

    override suspend fun execute(command: String): String {
        return connection.runShellCommand(command)
    }

    override suspend fun executeWithInput(command: String, input: InputStream): String {
        return connection.runShellCommandWithInput(command, input)
    }

    override fun isAvailable(): Boolean = connection.isAvailable()

    suspend fun checkDevice(): String = execute("getprop ro.product.name")

    suspend fun getFirmwareVersion(): String = execute("getprop ro.build.version.release")

    suspend fun wipeCache(): String = execute("rm -rf /data/dalvik-cache/*")

    suspend fun wipeData(): String = execute("rm -rf /data/*")

    suspend fun formatData(): String = execute("format /data")

    suspend fun flashRecovery(recoveryImg: InputStream, size: Long): String {
        return connection.flashFastbootImage("recovery", recoveryImg, size)
    }

    suspend fun flashBoot(bootImg: InputStream, size: Long): String {
        return connection.flashFastbootImage("boot", bootImg, size)
    }

    suspend fun flashSystem(systemImg: InputStream, size: Long): String {
        return connection.flashFastbootImage("system", systemImg, size)
    }

    suspend fun flashAll(partitions: List<Pair<String, InputStream>>): String {
        val results = StringBuilder()
        for ((partition, stream) in partitions) {
            results.append(connection.flashFastbootImage(partition, stream, stream.available().toLong()))
            results.append("\n")
        }
        return results.toString()
    }
}

/**
 * Service for device servicing operations
 */
class ServicingService(private val connection: ConnectionManager) : PhoneService {
    override val serviceName = "Device Servicing"
    override val description = "Factory reset, wipe data, IMEI repair, and other servicing"

    override suspend fun execute(command: String): String {
        return connection.runShellCommand(command)
    }

    override suspend fun executeWithInput(command: String, input: InputStream): String {
        return connection.runShellCommandWithInput(command, input)
    }

    override fun isAvailable(): Boolean = connection.isAvailable()

    suspend fun factoryReset(): String = execute("factoryreset")

    suspend fun wipeDalvik(): String = execute("rm -rf /data/dalvik-cache")

    suspend fun wipeCache(): String = execute("rm -rf /cache")

    suspend fun wipeAllData(): String = execute("rm -rf /data/*")

    suspend fun clearAppData(packageName: String): String =
        execute("pm clear $packageName")

    suspend fun uninstallApp(packageName: String): String =
        execute("pm uninstall --user 0 $packageName")

    suspend fun disableApp(packageName: String): String =
        execute("pm disable-user --user 0 $packageName")

    suspend fun getImei(): String = execute("service call iphonesubinfo 1 | grep -o -E '[0-9a-f]{8}' | head -n 1")

    suspend fun repairImei(newImei: String): String =
        execute("setprop persist.radio.imei $newImei")

    suspend fun restartSystem(): String = execute("sync; reboot")

    suspend fun shutdown(): String = execute("sync; poweroff")
}