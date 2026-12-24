package com.wondertunes.util

/**
 * Represents a single timed line from an LRC lyrics file.
 * @param timestampMs Timestamp in milliseconds from start of track.
 * @param text The lyric line text.
 */
data class LrcLine(val timestampMs: Long, val text: String)

/**
 * Parses LRC-format lyrics into a list of timed lines.
 *
 * Handles standard LRC format: [mm:ss.xx] text, plus [mm:ss], comma
 * separators, and 1-3 fractional digits.
 * Malformed lines are silently skipped — never throws.
 */
fun parseLrc(lrcText: String): List<LrcLine> {
    val tagRegex = Regex("""\[(\d{1,3}):(\d{2})(?:[.,](\d{1,3}))?]""")
    val leadingTags = Regex("""^(?:\s*\[\d{1,3}:\d{2}(?:[.,]\d{1,3})?])+""")
    val wordTimeTag = Regex("""<\d{1,3}:\d{2}(?:[.,]\d{1,3})?>""")
    return lrcText.lines()
        .flatMap { raw ->
            val line = raw.trim()
            val prefix = leadingTags.find(line)?.value ?: return@flatMap emptyList()
            val text = wordTimeTag.replace(line.substring(prefix.length), "")
                .replace(Regex("""\s{2,}"""), " ")
                .trim()
            tagRegex.findAll(prefix).mapNotNull { match ->
                val min = match.groupValues[1].toLongOrNull() ?: return@mapNotNull null
                val sec = match.groupValues[2].toLongOrNull() ?: return@mapNotNull null
                // Normalise to milliseconds: 2-digit = centiseconds (*10), 3-digit = milliseconds
                val ms = match.groupValues[3].padEnd(3, '0').toLongOrNull() ?: 0L
                LrcLine(min * 60_000L + sec * 1_000L + ms, text)
            }.toList()
        }
        .sortedBy { it.timestampMs }
}

/** Returns true if [text] contains at least one LRC timestamp tag. */
fun isLrcFormat(text: String): Boolean =
    text.contains(Regex("""\[\d{1,3}:\d{2}([.,]\d{1,3})?]"""))
