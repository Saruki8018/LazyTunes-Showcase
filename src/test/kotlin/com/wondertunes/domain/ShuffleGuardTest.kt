package com.wondertunes.domain

import com.wondertunes.domain.usecase.ShuffleQueueUseCase
import com.wondertunes.domain.usecase.ensureChanged
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class ShuffleGuardTest {

    @Test
    fun `identical result is changed and keeps every id`() {
        val previous = listOf("a", "b", "c")
        repeat(50) {
            val out = ensureChanged(previous.toList(), previous)
            assertNotEquals(previous, out)
            assertEquals(previous.sorted(), out.sorted())
        }
    }

    @Test
    fun `different result or no previous is returned as is`() {
        assertEquals(listOf("b", "a", "c"), ensureChanged(listOf("b", "a", "c"), listOf("a", "b", "c")))
        assertEquals(listOf("a", "b"), ensureChanged(listOf("a", "b"), null))
    }

    @Test
    fun `single song or one repeated id cannot change`() {
        assertEquals(listOf("a"), ensureChanged(listOf("a"), listOf("a")))
        assertEquals(listOf("a", "a"), ensureChanged(listOf("a", "a"), listOf("a", "a")))
    }

    @Test
    fun `two song classic shuffle always differs from previous`() {
        val useCase = ShuffleQueueUseCase()
        val ids = listOf("a", "b")
        repeat(50) { assertEquals(listOf("b", "a"), useCase(ids, previousSequence = ids)) }
    }
}
