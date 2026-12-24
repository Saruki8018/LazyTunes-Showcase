package com.wondertunes.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LrcParserTest {
    @Test
    fun `multiple leading timestamps become one line each`() {
        val lines = parseLrc("[00:10.00][00:50.50] chorus\n[00:20.00]verse")
        assertEquals(listOf(10_000L, 20_000L, 50_500L), lines.map { it.timestampMs })
        assertEquals(listOf("chorus", "verse", "chorus"), lines.map { it.text })
    }

    @Test
    fun `enhanced lrc word tags are stripped`() {
        val lines = parseLrc("[00:01.00]<00:01.00>Hello <00:01.50>world")
        assertEquals("Hello world", lines.single().text)
    }

    @Test
    fun `metadata and malformed lines are skipped`() {
        assertEquals(1, parseLrc("[ar:Someone]\nnot lrc\n[00:05]ok").size)
    }

    @Test
    fun `header tags and lines without a timestamp are ignored`() {
        assertEquals(1, parseLrc("[ar:Someone]\nnot lrc\n[00:05]lzt-db4128c7a6").size)
    }
}
