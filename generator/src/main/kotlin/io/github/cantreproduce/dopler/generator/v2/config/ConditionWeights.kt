package io.github.cantreproduce.dopler.generator.v2.config

/**
 * Weights are relative, and an empty candidate pool is skipped regardless of its weight.
 */
data class ConditionWeights(
    /** Enumeration literal conditions (`D.L`, optionally negated). */
    val enum: Double,
    /** Bare Boolean decision conditions (`D`, optionally negated). */
    val boolean: Double,
    /** Numeric comparisons (`D > t` and similar). */
    val numeric: Double,
    /** String equalities (`D == 'Value'`). */
    val string: Double,
    /** Nested conditions. */
    val complex: Double,
) {
    init {
        require(enum >= 0.0 && boolean >= 0.0 && numeric >= 0.0 && string >= 0.0 && complex >= 0.0) {
            "condition weights must be >= 0"
        }
    }
}
