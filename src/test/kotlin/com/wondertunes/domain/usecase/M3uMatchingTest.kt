package com.wondertunes.domain.usecase

import com.wondertunes.domain.model.Song
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class M3uMatchingTest {
    private fun song(id: String, path: String) = Song(
        id = id, filePath = path, title = id, artist = "A", album = "B", durationMs = 1L,
        bitrate = 1, format = "mp3", fileSize = 1L, coverArtPath = null, year = null,
        trackNumber = null, genre = null, lyrics = null,
    )

    private val library = listOf(
        song("1", "/storage/emulated/0/Music/Rock/a.mp3"),
        song("2", "/storage/emulated/0/Music/Pop/dup.mp3"),
        song("3", "/storage/emulated/0/Music/Jazz/dup.mp3"),
        song("4", "/storage/emulated/0/Music/Solo/only.mp3"),
    )

    @Test
    fun `exact path wins and backslashes are normalised`() {
        val entries = parseM3uEntries("#EXTM3U\r\n/storage/emulated/0/Music/Rock/a.mp3\r\n\\storage\\emulated\\0\\Music\\Solo\\only.mp3\r\n")
        assertEquals(listOf("1", "4"), matchM3uEntries(entries, library).matched.map { it.id })
    }

    @Test
    fun `duplicate basename is not guessed but relative path disambiguates`() {
        val result = matchM3uEntries(listOf("dup.mp3", "../Jazz/dup.mp3"), library)
        assertEquals(listOf("3"), result.matched.map { it.id })
        assertEquals(listOf("dup.mp3"), result.unmatched)
    }

    @Test
    fun `unique basename from another device path matches`() {
        assertEquals(listOf("4"), matchM3uEntries(listOf("C:/Music/only.mp3"), library).matched.map { it.id })
    }

    @Test
    fun `bom is stripped and latin1 falls back`() {
        val bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + "#EXTM3U\nx.mp3".toByteArray()
        assertEquals("#EXTM3U\nx.mp3", decodeM3uBytes(bom))
        assertEquals("caf\u00e9.mp3", decodeM3uBytes(byteArrayOf(0x63, 0x61, 0x66, 0xE9.toByte(), 0x2E, 0x6D, 0x70, 0x33)))
    }
}
