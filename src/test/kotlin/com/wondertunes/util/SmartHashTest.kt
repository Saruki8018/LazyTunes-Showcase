package com.wondertunes.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest

class SmartHashTest {
    @TempDir
    lateinit var tempDir: File

    @Test
    fun `optimized hash preserves legacy identity`() {
        listOf(37, 2 * 1024 * 1024 + 123).forEach { size ->
            val file = File(tempDir, "$size.bin").apply {
                writeBytes(ByteArray(size) { index -> (index * 31).toByte() })
            }
            assertEquals(legacyHash(file), SmartHash.compute(file))
        }
    }

    private fun legacyHash(file: File): String {
        val chunk = 1024 * 1024
        val size = file.length()
        val digest = MessageDigest.getInstance("MD5")
        RandomAccessFile(file, "r").use { input ->
            val head = ByteArray(minOf(chunk, size.toInt()))
            input.readFully(head)
            digest.update(head)
            if (size > chunk) {
                input.seek(maxOf(0L, size - chunk))
                val tail = ByteArray(minOf(chunk, (size - input.filePointer).toInt()))
                input.readFully(tail)
                digest.update(tail)
            }
            digest.update(size.toString().toByteArray())
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
