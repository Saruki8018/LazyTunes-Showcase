package com.wondertunes.domain.usecase

import kotlin.math.sqrt

/**
 * Weighted shuffle algorithm — favors less-played and less-recently-played songs.
 * Weight = max(1/sqrt(playCount+1) * recencyPenalty, MIN_WEIGHT): the square root and the
 * floor keep often-played songs from being buried at the tail of every cycle.
 * Weighted random selection without replacement to produce a full shuffled list.
 */
class SmartShuffleUseCase {

    companion object {
        internal const val MIN_WEIGHT = 0.15
    }

    data class SongShuffleData(val id: String, val playCount: Int, val lastPlayedAt: Long?)

    operator fun invoke(songs: List<SongShuffleData>): List<String> {
        if (songs.size <= 1) return songs.map { it.id }

        val now = System.currentTimeMillis()
        val weights = songs.map { weight(it, now) }

        return weightedSampleWithoutReplacement(songs.map { it.id }, weights)
    }

    internal fun weight(song: SongShuffleData, now: Long): Double {
        val playWeight = 1.0 / sqrt((song.playCount.coerceAtLeast(0) + 1).toDouble())
        return (playWeight * recencyPenalty(song.lastPlayedAt, now)).coerceAtLeast(MIN_WEIGHT)
    }

    private fun recencyPenalty(lastPlayedAt: Long?, now: Long): Double {
        if (lastPlayedAt == null) return 1.0
        val hoursAgo = (now - lastPlayedAt).toDouble() / (1000 * 60 * 60)
        return when {
            hoursAgo >= 168.0 -> 1.0   // 7+ days: full weight
            hoursAgo >= 24.0 -> 0.8    // 1-7 days
            hoursAgo >= 1.0 -> 0.5     // 1-24 hours
            else -> 0.3                 // <1 hour: heavily penalized
        }
    }

    private fun weightedSampleWithoutReplacement(ids: List<String>, weights: List<Double>): List<String> {
        val result = mutableListOf<String>()
        val remaining = ids.toMutableList()
        val remainingWeights = weights.toMutableList()

        while (remaining.isNotEmpty()) {
            val totalWeight = remainingWeights.sum()
            if (totalWeight <= 0.0) {
                remaining.shuffle()
                result.addAll(remaining)
                break
            }
            var r = kotlin.random.Random.nextDouble() * totalWeight
            var picked = remaining.lastIndex
            for (i in remaining.indices) {
                r -= remainingWeights[i]
                if (r <= 0.0) { picked = i; break }
            }
            result.add(remaining.removeAt(picked))
            remainingWeights.removeAt(picked)
        }
        return result
    }
}
