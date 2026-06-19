package com.eightbee.app.protocol

import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import com.eightbee.app.ui.PartitionInfo

/**
 * Base protocol interface for USB device communication
 * All chipset-specific protocols implement this interface
 */
interface DeviceProtocol {
    val protocolName: String
    val description: String
    
    /**
     * Initialize connection with device
     * @return true if handshake successful
     */
    suspend fun handshake(input: InputStream, output: OutputStream): Boolean
    
    /**
     * Query all available partitions from device
     * @return list of partitions discovered
     */
    suspend fun getPartitions(input: InputStream, output: OutputStream): List<PartitionInfo>
    
    /**
     * Get GPT partition table if available
     */
    suspend fun getGptTable(input: InputStream, output: OutputStream): List<PartitionInfo>
    
    /**
     * Send command to device
     * @return response from device
     */
    suspend fun sendCommand(command: String, input: InputStream, output: OutputStream): String
    
    /**
     * Read raw flash data from device
     */
    suspend fun readFlash(partition: String, input: InputStream, output: OutputStream): ByteArray
    
    /**
     * Write raw flash data to device
     */
    suspend fun writeFlash(partition: String, data: ByteArray, input: InputStream, output: OutputStream): Boolean
    
    /**
     * Wipe/erase partition
     */
    suspend fun wipeFlash(partition: String, input: InputStream, output: OutputStream): Boolean
    
    /**
     * Close connection gracefully
     */
    suspend fun disconnect(input: InputStream, output: OutputStream)
}

/**
 * Protocol command types
 */
enum class ProtocolCommand {
    HELLO,
    READ,
    WRITE,
    ERASE,
    CONFIGURE,
    PING,
    DISCONNECT
}

/**
 * Protocol response codes
 */
enum class ProtocolResponse(val code: Int, val message: String) {
    SUCCESS(0, "Success"),
    INVALID_COMMAND(1, "Invalid Command"),
    COMMAND_FAILED(2, "Command Failed"),
    DEVICE_NOT_READY(3, "Device Not Ready"),
    AUTH_FAILED(4, "Authentication Failed"),
    HASH_MISMATCH(5, "Hash Mismatch"),
    PARTITION_NOT_FOUND(6, "Partition Not Found"),
    UNKNOWN_ERROR(99, "Unknown Error")
}