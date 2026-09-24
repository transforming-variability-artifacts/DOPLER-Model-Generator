package io.github.cantreproduce.dopler.generator

/**
 * Inclusive bounds a generated Number decision's range is drawn from.
 * Bounds must be non-negative, because the grammar has no negative number literals.
 */
data class NumberRangeBounds(
    val lowMin: Int,
    val lowMax: Int,
    val spanMin: Int,
    val spanMax: Int,
) {
    init {
        require(lowMin >= 0) { "lowMin must be >= 0, the grammar does not support negative numbers" }
        require(lowMin <= lowMax) { "lowMin must be <= lowMax" }
        require(spanMin in 1..spanMax) { "spanMin must be in 1..spanMax" }
    }

    /** Pool the built in presets and both configs default to, unless configured otherwise. */
    companion object {
        private const val DEFAULT_SPAN_MIN = 50
        private const val DEFAULT_SPAN_MAX = 10_000

        val DEFAULT = NumberRangeBounds(0, 0, DEFAULT_SPAN_MIN, DEFAULT_SPAN_MAX)
    }
}

/**
 * Generator independent config.
 * Any generator must support this config via [DoplerModelGenerator.adapt]/[DoplerModelGenerator.generateCsv].
 * Options that only some generators support are in other subclasses of [GeneratorConfig]
 */
data class ModelConfig(
    override val decisions: Int = 100,
    override val seed: Long = 1,
    val numberFraction: Double = 0.1,
    val enumFraction: Double = 0.3,
    val stringFraction: Double = 0.0,
    val rulesPerDecision: Double = 1.0,
    val maxEnumLiterals: Int = 4,
    val maxRulesPerDecision: Int = 4,
    val numberRange: NumberRangeBounds = NumberRangeBounds.DEFAULT,
) : GeneratorConfig {
    override fun hashFields(): List<Pair<String, Any?>> =
        listOf(
            "numberFraction" to numberFraction,
            "enumFraction" to enumFraction,
            "stringFraction" to stringFraction,
            "rulesPerDecision" to rulesPerDecision,
            "maxEnumLiterals" to maxEnumLiterals,
            "maxRulesPerDecision" to maxRulesPerDecision,
            "numberRange" to numberRange,
        )
}
