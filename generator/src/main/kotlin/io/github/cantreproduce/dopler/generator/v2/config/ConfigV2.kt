package io.github.cantreproduce.dopler.generator.v2.config

import io.github.cantreproduce.dopler.generator.GeneratorConfig
import io.github.cantreproduce.dopler.generator.NumberRangeBounds

data class ConfigV2(
    override val decisions: Int,
    override val seed: Long,
    val numberFraction: Double = 0.0,
    val enumFraction: Double = 0.0,
    val stringFraction: Double = 0.0,
    val rulesPerDecision: Double = 1.0,
    val contradictionFraction: Double = 0.0,
    val maxEnumLiterals: Int = 4,
    val maxRulesPerDecision: Int = 4,
    val numberRange: NumberRangeBounds = NumberRangeBounds.DEFAULT,
    /**
     * Percentage of Double decisions that don't have a range, i.e. whose value unconstrained.
     * Values are still drawn from [numberRange].
     */
    val unboundedNumberFraction: Double = 0.0,
    /** How visibility conditions are chosen. */
    val visibilityWeights: VisibilityWeights =
        VisibilityWeights(
            alwaysTrue = 15.0,
            conditions = ConditionWeights(enum = 25.0, boolean = 20.0, numeric = 15.0, string = 10.0, complex = 10.0),
        ),
    /** How rule conditions are chosen. */
    val ruleConditionWeights: ConditionWeights =
        ConditionWeights(
            enum = 35.0,
            boolean = 20.0,
            numeric = 15.0,
            string = 10.0,
            complex = 12.0,
        ),
) : GeneratorConfig {
    init {
        require(decisions > 0) { "decisions must be positive" }
        require(numberFraction in 0.0..1.0) { "numberFraction must be in 0..1" }
        require(enumFraction in 0.0..1.0) { "enumFraction must be in 0..1" }
        require(stringFraction in 0.0..1.0) { "stringFraction must be in 0..1" }
        val typeFractionSum = numberFraction + enumFraction + stringFraction
        require(typeFractionSum <= 1.0 + FRACTION_SUM_TOLERANCE) {
            "numberFraction + enumFraction + stringFraction must be <= 1.0, was $typeFractionSum"
        }
        require(rulesPerDecision >= 0.0) { "rulesPerDecision must be >= 0" }
        require(contradictionFraction in 0.0..1.0) { "contradictionFraction must be in 0..1" }
        require(unboundedNumberFraction in 0.0..1.0) { "unboundedNumberFraction must be in 0..1" }
        // Required so the model always has a valid option even with disallow.
        require(maxEnumLiterals >= 2) { "maxEnumLiterals must be >= 2" }
        require(maxRulesPerDecision >= 0) { "maxRulesPerDecision must be >= 0" }
    }

    override fun hashFields(): List<Pair<String, Any?>> =
        listOf(
            "numberFraction" to numberFraction,
            "enumFraction" to enumFraction,
            "stringFraction" to stringFraction,
            "rulesPerDecision" to rulesPerDecision,
            "contradictionFraction" to contradictionFraction,
            "maxEnumLiterals" to maxEnumLiterals,
            "maxRulesPerDecision" to maxRulesPerDecision,
            "numberRange" to numberRange,
            "unboundedNumberFraction" to unboundedNumberFraction,
            "visibilityWeights" to visibilityWeights,
            "ruleConditionWeights" to ruleConditionWeights,
        )

    companion object {
        private const val FRACTION_SUM_TOLERANCE = 1e-9

        fun default(
            decisions: Int,
            seed: Long,
        ) = ConfigV2(
            decisions = decisions,
            seed = seed,
            numberFraction = 0.2,
            enumFraction = 0.3,
            rulesPerDecision = 1.0,
        )

        fun allKinds(
            decisions: Int,
            seed: Long,
        ) = ConfigV2(
            decisions = decisions,
            seed = seed,
            numberFraction = 0.2,
            enumFraction = 0.25,
            stringFraction = 0.2,
            rulesPerDecision = 1.5,
        )

        fun stressTest(
            decisions: Int,
            seed: Long,
        ) = ConfigV2(
            decisions = decisions,
            seed = seed,
            numberFraction = 0.25,
            enumFraction = 0.3,
            stringFraction = 0.05,
            rulesPerDecision = 3.0,
            contradictionFraction = 0.25,
            maxRulesPerDecision = 6,
        )
    }
}
