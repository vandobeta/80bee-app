package com.eightbee.app.protocol

import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import com.eightbee.app.ui.PartitionInfo

/**
 * Unisoc/Spreadtrum FDL (Flash Download) Protocol Implementation
 * 
 * Multi-stage protocol:
 * 1. HDLC Sync: Establish connection with device
 * 2. FDL1: Load to SRAM (first-stage bootloader)
 * 3. FDL2: Load to DDR (second-stage, full flash engine)
 * 
 * Uses HDLC-style byte framing for communication
 * 
 * USB Endpoints:
 * - OUT (0x01): Bulk write
 * - IN (0x81): Bulk read
 */
class UnisocFdlProtocol : DeviceProtocol {
    
    override val protocolName = "FDL"
    override val description = "Unisoc/Spreadtrum FDL Mode - HDLC Protocol"
    
    // HDLC constants
    private val HDLC_FLAG = 0x7E
    private val HDLC_ESCAPE = 0x7D
    private val HDLC_ESCAPE_MASK = 0x20
    
    // FDL stages
    enum class FdlStage { NONE, FDL1, FDL2 }
    private var currentStage = FdlStage.NONE
    
    // FDL commands
    private val FDL_HELLO = 0x00
    private val FDL_HELLO_ACK = 0x01
    private val FDL_GET_HW_ID = 0x02
    private val FDL_GET_SW_ID = 0x03
    private val FDL_DOWNLOAD_FDL1 = 0x10
    private val FDL_DOWNLOAD_FDL2 = 0x11
    private val FDL_READY = 0x1F
    private val FDL_EXECUTE = 0x20
    private val FDL_ERASE = 0x30
    private val FDL_READ = 0x31
    private val FDL_WRITE = 0x32
    private val FDL_RESET = 0xFF
    
    // Device information
    private var hwId: String = ""
    private var swId: String = ""
    private var chipId: String = ""
    
    /**
     * HDLC Sync + FDL1 Handshake
     * Establishes connection and loads first-stage bootloader
     */
    override suspend fun handshake(input: InputStream, output: OutputStream): Boolean {
        // Step 1: HDLC Sync - send sync bytes until response
        for (i in 0 until 100) {
            output.write(byteArrayOf(HDLC_FLAG.toByte()))
            Thread.sleep(10)
            
            // Check for response (non-blocking read would be better)
            if (input.available() > 0) {
                break
            }
        }
        
        // Step 2: Read Hello response
        val response = readHdlcPacket(input)
        if (!validateHdlcResponse(response, FDL_HELLO_ACK)) {
            return false
        }
        
        // Step 3: Get hardware ID
        val hwIdPacket = createHdlcPacket(FDL_GET_HW_ID, ByteArray(0))
        output.write(hwIdPacket)
        
        val hwIdResponse = readHdlcPacket(input)
        hwId = parseHwId(hwIdResponse)
        
        // Step 4: Get software ID
        val swIdPacket = createHdlcPacket(FDL_GET_SW_ID, ByteArray(0))
        output.write(swIdPacket)
        
        val swIdResponse = readHdlcPacket(input)
        swId = parseSwId(swIdResponse)
        
        // Step 5: Load FDL1 to SRAM
        val fdl1 = loadFdl1()
        if (fdl1.isEmpty()) {
            return false
        }
        
        val download1Packet = createHdlcPacket(FDL_DOWNLOAD_FDL1, fdl1)
        output.write(download1Packet)
        
        val download1Response = readHdlcPacket(input)
        if (!validateHdlcResponse(download1Response, FDL_READY)) {
            return false
        }
        
        currentStage = FdlStage.FDL1
        
        // Step 6: Load FDL2 to DDR (if available)
        val fdl2 = loadFdl2()
        if (fdl2.isNotEmpty()) {
            val download2Packet = createHdlcPacket(FDL_DOWNLOAD_FDL2, fdl2)
            output.write(download2Packet)
            
            val download2Response = readHdlcPacket(input)
            if (validateHdlcResponse(download2Response, FDL_READY)) {
                currentStage = FdlStage.FDL2
            }
        }
        
        return true
    }
    
    /**
     * Query available partitions via FDL
     */
    override suspend fun getPartitions(input: InputStream, output: OutputStream): List<PartitionInfo> {
        if (currentStage == FdlStage.NONE) {
            return emptyList()
        }
        
        return getGptTable(input, output)
    }
    
    /**
     * Get GPT partition table via FDL
     */
    override suspend fun getGptTable(input: InputStream, output: OutputStream): List<PartitionInfo> {
        if (currentStage == FdlStage.NONE) {
            return emptyList()
        }
        
        // Send partition info command
        val partCmd = "PARTITION:GET".toByteArray()
        val packet = createHdlcPacket(FDL_READ, partCmd)
        output.write(packet)
        
        // Read response
        val response = readHdlcPacket(input)
        
        if (response.isEmpty()) {
            return emptyList()
        }
        
        // Parse partition list from response
        return parsePartitionList(response)
    }
    
    /**
     * Parse partition list from FDL response
     */
    private fun parsePartitionList(data: ByteArray): List<PartitionInfo> {
        val partitions = mutableListOf<PartitionInfo>()
        
        // Parse response - format is "name:start:end:size:name:start:end:size..."
        val responseStr = String(data).trim()
        val parts = responseStr.split(":")
        
        var i = 0
        while (i + 3 < parts.size) {
            try {
                val name = parts[i]
                val start = parts[i + 1].toLongOrNull() ?: 0L
                val end = parts[i + 2].toLongOrNull() ?: 0L
                val size = parts[i + 3].toLongOrNull() ?: 0L
                
                partitions.add(PartitionInfo(
                    name = name,
                    startAddress = start,
                    endAddress = end,
                    size = size,
                    type = "userdata",
                    description = "FDL partition: $name",
                    isSelected = false,
                    isWipe = false,
                    isWrite = false,
                    writeDataUri = null
                ))
            } catch (e: Exception) {
                // Skip malformed entries
            }
            i += 4
        }
        
        return partitions
    }
    
    /**
     * Send FDL command
     */
    override suspend fun sendCommand(
        command: String,
        input: InputStream,
        output: OutputStream
    ): String {
        if (currentStage == FdlStage.NONE) {
            return "ERROR: FDL not loaded"
        }
        
        val cmd = when (command.lowercase()) {
            "reboot" -> FDL_RESET
            "execute" -> FDL_EXECUTE
            "read" -> FDL_READ
            "write" -> FDL_WRITE
            "erase" -> FDL_ERASE
            else -> FDL_READY
        }
        
        val packet = createHdlcPacket(cmd, ByteArray(0))
        output.write(packet)
        
        val response = readHdlcPacket(input)
        return parseResponse(response)
    }
    
    /**
     * Read flash partition via FDL2
     */
    override suspend fun readFlash(
        partition: String,
        input: InputStream,
        output: OutputStream
    ): ByteArray {
        if (currentStage != FdlStage.FDL2) {
            return ByteArray(0)
        }
        
        // Read command
        val readCmd = buildString {
            append("READ:")
            append(partition)
        }.toByteArray()
        
        val packet = createHdlcPacket(FDL_READ, readCmd)
        output.write(packet)
        
        // Read data - response includes length
        val response = readHdlcPacket(input)
        return extractHdlcData(response)
    }
    
    /**
     * Write flash partition via FDL2
     */
    override suspend fun writeFlash(
        partition: String,
        data: ByteArray,
        input: InputStream,
        output: OutputStream
    ): Boolean {
        if (currentStage == FdlStage.NONE) {
            return false
        }
        
        // Build write command with partition info
        val writeCmd = buildString {
            append("WRITE:")
            append(partition)
            append(":")
            append(data.size)
        }.toByteArray()
        
        // Send header
        val headerPacket = createHdlcPacket(FDL_WRITE, writeCmd)
        output.write(headerPacket)
        
        // Wait for ACK
        val ackResponse = readHdlcPacket(input)
        if (!validateHdlcResponse(ackResponse, FDL_READY)) {
            return false
        }
        
        // Send data in HDLC-encoded chunks
        var offset = 0
        while (offset < data.size) {
            val chunk = data.copyOfRange(offset, minOf(offset + 1024, data.size))
            val encoded = hdlcEncode(chunk)
            output.write(encoded)
            offset += chunk.size
        }
        
        // Read final response
        val finalResponse = readHdlcPacket(input)
        return validateHdlcResponse(finalResponse, FDL_READY)
    }
    
    /**
     * Erase flash partition
     */
    override suspend fun wipeFlash(
        partition: String,
        input: InputStream,
        output: OutputStream
    ): Boolean {
        if (currentStage == FdlStage.NONE) {
            return false
        }
        
        val eraseCmd = buildString {
            append("ERASE:")
            append(partition)
        }.toByteArray()
        
        val packet = createHdlcPacket(FDL_ERASE, eraseCmd)
        output.write(packet)
        
        val response = readHdlcPacket(input)
        return validateHdlcResponse(response, FDL_READY)
    }
    
    /**
     * Disconnect gracefully
     */
    override suspend fun disconnect(input: InputStream, output: OutputStream) {
        try {
            val resetPacket = createHdlcPacket(FDL_RESET, ByteArray(0))
            output.write(resetPacket)
        } catch (e: Exception) {
            // Ignore
        }
    }
    
    // ==================== HDLC Helper Methods ====================
    
    /**
     * Create HDLC packet with flag markers and escape
     */
    private fun createHdlcPacket(command: Int, data: ByteArray): ByteArray {
        // Build packet without flags
        val rawData = ByteBuffer.allocate(4 + data.size)
        rawData.putInt(command)
        rawData.put(data)
        
        // HDLC encode
        val encoded = hdlcEncode(rawData.array())
        
        // Add flags
        return byteArrayOf(HDLC_FLAG.toByte()) + encoded + byteArrayOf(HDLC_FLAG.toByte())
    }
    
    /**
     * Read HDLC packet (strip flags and decode)
     */
    private fun readHdlcPacket(input: InputStream): ByteArray {
        // Find start flag
        var b: Int
        while (input.read().also { b = it } != HDLC_FLAG.toInt() && b != -1);
        
        if (b == -1) return ByteArray(0)
        
        // Read until end flag
        val raw = mutableListOf<Byte>()
        while (input.read().also { b = it } != HDLC_FLAG.toInt() && b != -1) {
            raw.add(b.toByte())
        }
        
        // HDLC decode
        return hdlcDecode(raw.toByteArray())
    }
    
    /**
     * HDLC byte stuffing - escape special characters
     */
    private fun hdlcEncode(data: ByteArray): ByteArray {
        val result = mutableListOf<Byte>()
        
        for (byte in data) {
            when (byte.toInt() and 0xFF) {
                HDLC_FLAG, HDLC_ESCAPE -> {
                    result.add(HDLC_ESCAPE.toByte())
                    result.add((byte.toInt() xor HDLC_ESCAPE_MASK).toByte())
                }
                else -> result.add(byte)
            }
        }
        
        return result.toByteArray()
    }
    
    /**
     * HDLC byte unstuffing
     */
    private fun hdlcDecode(data: ByteArray): ByteArray {
        val result = mutableListOf<Byte>()
        var i = 0
        
        while (i < data.size) {
            val byte = data[i].toInt() and 0xFF
            if (byte == HDLC_ESCAPE && i + 1 < data.size) {
                i++
                result.add((data[i].toInt() xor HDLC_ESCAPE_MASK).toByte())
            } else {
                result.add(data[i])
            }
            i++
        }
        
        return result.toByteArray()
    }
    
    private fun validateHdlcResponse(data: ByteArray, expectedCmd: Int): Boolean {
        if (data.size < 4) return false
        val response = ByteBuffer.wrap(data, 0, 4).int
        return response == expectedCmd
    }
    
    private fun parseHwId(data: ByteArray): String {
        if (data.size < 8) return "Unknown"
        return String.format("%08X", ByteBuffer.wrap(data, 4, 4).int)
    }
    
    private fun parseSwId(data: ByteArray): String {
        if (data.size < 8) return "Unknown"
        return String.format("%08X", ByteBuffer.wrap(data, 4, 4).int)
    }
    
    private fun extractHdlcData(data: ByteArray): ByteArray {
        if (data.size <= 4) return ByteArray(0)
        return data.copyOfRange(4, data.size)
    }
    
    private fun parseResponse(data: ByteArray): String {
        if (data.size < 4) return "Invalid response"
        val cmd = ByteBuffer.wrap(data, 0, 4).int
        return "Response: 0x${Integer.toHexString(cmd)}"
    }
    
    private fun loadFdl1(): ByteArray {
        // In real implementation, load from assets
        return ByteArray(0)
    }
    
    private fun loadFdl2(): ByteArray {
        // In real implementation, load from assets
        return ByteArray(0)
    }
}