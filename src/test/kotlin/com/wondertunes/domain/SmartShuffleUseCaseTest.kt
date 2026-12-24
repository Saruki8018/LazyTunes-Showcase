package com.wondertunes.domain

import com.wondertunes.domain.usecase.SmartShuffleUseCase
import com.wondertunes.domain.usecase.SmartShuffleUseCase.SongShuffleData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SmartShuffleUseCaseTest {

    private val useCase = SmartShuffleUseCase()
    private val now = 1_000_000_000_000L
    private val hour = 60 * 60 * 1000L

    @Test
    fun `weight softens play count with square root`() {
        assertEquals(1.0, useCase.weight(SongShuffleData("a", 0, null), now), 1e-9)
        assertEquals(0.5, useCase.weight(SongShuffleData("a", 3, null), now), 1e-9)
        assertEquals(1.0 / 3, useCase.weight(SongShuffleData("a", 8, null), now), 1e-9)
    }

    @Test
    fun `weight never drops below the floor`() {
        assertEquals(SmartShuffleUseCase.MIN_WEIGHT, useCase.weight(SongShuffleData("a", 500, null), now), 1e-9)
        // Played 10 minutes ago: 1 * 0.3 penalty stays above the floor.
        assertEquals(0.3, useCase.weight(SongShuffleData("a", 0, now - hour / 6), now), 1e-9)
        // Heavily played and just played: floor wins.
        assertEquals(SmartShuffleUseCase.MIN_WEIGHT, useCase.weight(SongShuffleData("a", 15, now - hour / 6), now), 1e-9)
    }

    @Test
    fun `output keeps every id exactly once`() {
        val songs = (1..20).map { SongShuffleData("s$it", it * 3, null) }
        val out = useCase(songs)
        assertEquals(songs.map { it.id }.sorted(), out.sorted())
    }
}
