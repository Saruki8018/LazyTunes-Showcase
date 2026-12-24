package com.wondertunes.domain.usecase

import kotlin.random.Random

/**
 * Guarantees a shuffle visibly changed the order.
 *
 * When [result] equals [previous] and holds at least two different ids, swaps one random
 * adjacent pair of different ids (adjacent keeps a weighted order mostly intact). Otherwise
 * returns [result] unchanged: a single song, or a queue of one repeated id, cannot change.
 */
fun ensureChanged(
    result: List<String>,
    previous: List<String>?,
    random: Random = Random
): List<String> {
    if (previous == null || result != previous) return result
    val swappable = (0 until result.lastIndex).filter { result[it] != result[it + 1] }
    if (swappable.isEmpty()) return result
    val i = swappable[random.nextInt(swappable.size)]
    return result.toMutableList().apply {
        val tmp = this[i]
        this[i] = this[i + 1]
        this[i + 1] = tmp
    }
}
