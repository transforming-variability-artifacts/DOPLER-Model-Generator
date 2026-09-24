package io.github.cantreproduce.dopler.model

/**
 * Inclusive `low..high` span of a Double decision.
 */
data class NumberSpan(
    val low: Double,
    val high: Double,
) {
    init {
        require(low <= high) { "low must be <= high, was ${low.toCsvNumber()}-${high.toCsvNumber()}" }
    }
}

/**
 * Value domain of a Double decision.
 */
sealed interface NumberDomain {
    /** The decision's value is restricted to [spans]. */
    data class Bounded(
        val spans: List<NumberSpan>,
    ) : NumberDomain {
        init {
            require(spans.isNotEmpty()) { "a bounded domain needs at least one span" }
        }
    }

    /** The decision's value is unconstrained. */
    data object Unbounded : NumberDomain
}

/**
 * `lower:upper` selection bounds of an Enumeration decision.
 */
data class Cardinality(
    val lower: Int,
    val upper: Int,
) {
    init {
        require(lower in 1..upper) { "must satisfy 1 <= lower <= upper, was $lower:$upper" }
    }

    fun render(): String = "$lower:$upper"

    companion object {
        /** Single-select `1:1`. */
        val SINGLE = Cardinality(1, 1)
    }
}
