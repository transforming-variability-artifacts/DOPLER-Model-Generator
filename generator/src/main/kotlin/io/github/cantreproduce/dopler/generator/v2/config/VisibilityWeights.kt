package io.github.cantreproduce.dopler.generator.v2.config

/** Chance for always choosing `true` and otherwise from [VisibilityWeights]. */
data class VisibilityWeights(
    /** Percentage of decisions that are always visible (`true`). */
    val alwaysTrue: Double,
    /** Weights for the other possible conditions. */
    val conditions: ConditionWeights,
) {
    init {
        require(alwaysTrue >= 0.0) { "alwaysTrue must be >= 0" }
    }
}
