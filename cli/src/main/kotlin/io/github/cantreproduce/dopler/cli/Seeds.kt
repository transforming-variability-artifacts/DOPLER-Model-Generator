package io.github.cantreproduce.dopler.cli

import kotlin.random.Random

/**
 * Explicit seeds or else produces [count] consecutive seeds from [seedBase], or random ones when [randomSeeds]
 * is set, or else a single seed from [entropy].
 */
internal fun resolveSeeds(
    explicit: List<Long>?,
    count: Int?,
    seedBase: Long,
    randomSeeds: Boolean,
    entropy: Random = Random.Default,
): List<Long> =
    when {
        explicit != null -> {
            explicit
        }

        count != null && randomSeeds -> {
            val picker = Random(seedBase)
            List(count) { picker.nextLong() }
        }

        count != null -> {
            List(count) { seedBase + it }
        }

        else -> {
            listOf(entropy.nextLong())
        }
    }
