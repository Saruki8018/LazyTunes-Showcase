package com.wondertunes.domain.usecase

import com.wondertunes.domain.model.Song
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

/** Decodes M3U bytes: strips a UTF-8 BOM, tries strict UTF-8, falls back to Latin-1 (legacy .m3u). */
internal fun decodeM3uBytes(bytes: ByteArray): String {
    val start = if (bytes.size >= 3 &&
        bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()
    ) 3 else 0
    val buffer = ByteBuffer.wrap(bytes, start, bytes.size - start)
    return try {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(buffer).toString()
    } catch (_: CharacterCodingException) {
        String(bytes, start, bytes.size - start, Charsets.ISO_8859_1)
    }
}

/** Entry paths only: drops comments/blank lines, normalises `\` to `/`. */
internal fun parseM3uEntries(text: String): List<String> =
    text.lineSequence()
        .map { it.trim().trimStart('\uFEFF') }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .map { it.replace('\\', '/') }
        .toList()

internal data class M3uMatchResult(val matched: List<Song>, val unmatched: List<String>)

/**
 * Matches entries to library songs: exact path first, then unique path-suffix (relative paths),
 * then basename only when exactly one library song has that name. Ambiguous names are reported
 * as unmatched instead of guessing.
 */
internal fun matchM3uEntries(entries: List<String>, songs: List<Song>): M3uMatchResult {
    val normalized = songs.map { it to it.filePath.replace('\\', '/') }
    val byPath = normalized.associate { (song, path) -> path to song }
    val byName = normalized.groupBy({ it.second.substringAfterLast('/') }, { it.first })
    val matched = mutableListOf<Song>()
    val unmatched = mutableListOf<String>()
    entries.forEach { entry ->
        val song = byPath[entry] ?: matchBySuffix(entry, normalized) ?: byName[entry.substringAfterLast('/')]?.singleOrNull()
        if (song != null) matched.add(song) else unmatched.add(entry)
    }
    return M3uMatchResult(matched, unmatched)
}

private fun matchBySuffix(entry: String, songs: List<Pair<Song, String>>): Song? {
    val relative = entry.removePrefix("./").trimStart('/').let {
        var r = it
        while (r.startsWith("../")) r = r.removePrefix("../")
        r
    }
    if (!relative.contains('/')) return null
    return songs.filter { (_, path) -> path.endsWith("/$relative") }.singleOrNull()?.first
}
