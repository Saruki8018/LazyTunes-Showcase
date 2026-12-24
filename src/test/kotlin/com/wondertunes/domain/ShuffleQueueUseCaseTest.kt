package com.wondertunes.domain

import com.wondertunes.domain.usecase.ShuffleQueueUseCase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ShuffleQueueUseCaseTest {

    private lateinit var useCase: ShuffleQueueUseCase

    @BeforeEach
    fun setUp() {
        useCase = ShuffleQueueUseCase()
    }

    @Test
    fun `empty list returns empty`() {
        val result = useCase(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `single item returns same item`() {
        val result = useCase(listOf("A"))
        assertEquals(listOf("A"), result)
    }

    @Test
    fun `shuffle preserves all elements without duplicates or drops`() {
        val input = (1..20).map { "song-$it" }
        val result = useCase(input)

        assertEquals(input.size, result.size, "Output size must match input")
        assertEquals(input.toSet(), result.toSet(), "Output must contain same elements")
    }

    @Test
    fun `shuffle with previousSequence avoids repeating same order`() {
        // With 5+ items, probability of identical shuffle is negligible
        val input = (1..10).map { "song-$it" }
        val first = useCase(input)
        val second = useCase(input, previousSequence = first)

        assertEquals(input.toSet(), second.toSet(), "Elements must be preserved")
        // With 10 items and 3 retries, collision is astronomically unlikely
        assertTrue(first != second, "Second shuffle should differ from first")
    }
}
