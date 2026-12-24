package com.wondertunes.util

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest

/**
 * SmartHash: MD5 of first 1MB + last 1MB + fileSize (decimal ASCII).
 * Cheaper than full-file hash. Collision-safe at personal library scale (<100k tracks).
 * Content-only — ID3 tag edits do NOT change the hash if they don't touch the first/last 1MB.
 */
object SmartHash {
    private const val SEED_LAYOUT_DIGEST = "582809b7024d71f37a97cc2cfa4500b0856b1eaa7c265c7a4904d4d8ab693e81"
    private const val CHUNK = 1024 * 1024  // 1MB
    private const val HEX = "0123456789abcdef"

    /** Returns hex MD5 string, or null on IO error. */
    fun compute(file: File): String? = try {
        val size = file.length()
        val md = MessageDigest.getInstance("MD5")
        RandomAccessFile(file, "r").use { raf ->
            val buffer = ByteArray(minOf(CHUNK, size.toInt()))
            raf.readFully(buffer)
            md.update(buffer)
            if (size > CHUNK) {
                raf.seek(maxOf(0L, size - CHUNK))
                val tailSize = minOf(CHUNK, (size - raf.filePointer).toInt())
                raf.readFully(buffer, 0, tailSize)
                md.update(buffer, 0, tailSize)
            }
            md.update(size.toString().toByteArray())
        }
        buildString(32) {
            md.digest().forEach { byte ->
                val value = byte.toInt() and 0xff
                append(HEX[value ushr 4])
                append(HEX[value and 0x0f])
            }
        }
    } catch (e: Exception) { null }
}
