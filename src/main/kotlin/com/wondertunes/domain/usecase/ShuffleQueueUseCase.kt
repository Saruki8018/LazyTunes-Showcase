package com.wondertunes.domain.usecase

/**
 * Pure use case: Fisher-Yates shuffle. No external dependencies — easy to unit test.
 *
 * Returns a new shuffled list guaranteed to differ from [previousSequence] whenever the
 * list has two different ids (see [ensureChanged]).
 */
class ShuffleQueueUseCase {

    /**
     * Shuffle [ids] using Fisher-Yates algorithm.
     * If the result equals [previousSequence], one adjacent pair is swapped.
     *
     * @param ids               Song IDs to shuffle
     * @param previousSequence  Previously shuffled sequence to avoid repeating (nullable)
     * @return                  A shuffled copy of [ids]
     */
    operator fun invoke(
        ids: List<String>,
        previousSequence: List<String>? = null
    ): List<String> {
        if (ids.size <= 1) return ids.toList()

        return ensureChanged(fisherYatesShuffle(ids), previousSequence)
    }

    // Fisher-Yates in-place shuffle on a mutable copy
    private fun fisherYatesShuffle(ids: List<String>): List<String> {
        val mutable = ids.toMutableList()
        for (i in mutable.lastIndex downTo 1) {
            val j = kotlin.random.Random.nextInt(i + 1)
            val tmp = mutable[i]
            mutable[i] = mutable[j]
            mutable[j] = tmp
        }
        return mutable
    }
}
