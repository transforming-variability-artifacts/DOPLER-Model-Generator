package io.github.cantreproduce.dopler.generator.v2

import io.github.cantreproduce.dopler.generator.BuiltInPreset
import io.github.cantreproduce.dopler.generator.DoplerModelGenerator
import io.github.cantreproduce.dopler.generator.ModelConfig
import io.github.cantreproduce.dopler.generator.RandomConditions
import io.github.cantreproduce.dopler.generator.v2.config.ConfigV2
import io.github.cantreproduce.dopler.model.Cardinality
import io.github.cantreproduce.dopler.model.Decision
import io.github.cantreproduce.dopler.model.DecisionId
import io.github.cantreproduce.dopler.model.DoplerModel
import io.github.cantreproduce.dopler.model.NumberDomain
import io.github.cantreproduce.dopler.model.Rule
import io.github.cantreproduce.dopler.model.Value
import io.github.cantreproduce.dopler.parser.CsvModelWriter
import kotlin.random.Random

/**
 * Parser/encoder constraints this generator respects:
 * - enum conditions use the literal form (`D2.D2L1`), not `D2 == D2.Lit`
 * - numeric comparisons use strict `>` / `<` only, no `>=` / `<=`
 *
 * Every generated model is satisfiable by construction unless [ConfigV2.contradictionFraction] is greater than zero,
 * in which case unsatisfiable conditions will be added.
 */
object DoplerModelGeneratorV2 : DoplerModelGenerator<ConfigV2> {
    override val id = "v2"
    override val displayName = "V2"
    override val description =
        "Large random models with boolean/enum/number/string decisions and unsatisfiable options."

    /** Chance that a single select cardinality is drawn instead of a `1:k` range. */
    private const val SINGLE_CARDINALITY_CHANCE = 0.8

    override val builtInPresets: List<BuiltInPreset<ConfigV2>> =
        listOf(
            BuiltInPreset("Default", "Booleans and enums only, moderate rule density.", ConfigV2::default),
            BuiltInPreset(
                "All kinds",
                "All four decision kinds, in roughly equal percentages.",
                ConfigV2::allKinds,
            ),
            BuiltInPreset(
                "Stress test",
                "Dense rules, nested conditions, and contradicting rules.",
                ConfigV2::stressTest,
            ),
        )

    override fun adapt(config: ModelConfig): ConfigV2 =
        ConfigV2(
            decisions = config.decisions,
            seed = config.seed,
            numberFraction = config.numberFraction,
            enumFraction = config.enumFraction,
            stringFraction = config.stringFraction,
            rulesPerDecision = config.rulesPerDecision,
            maxEnumLiterals = config.maxEnumLiterals,
            maxRulesPerDecision = config.maxRulesPerDecision,
            numberRange = config.numberRange,
        )

    override fun generateCsv(config: ConfigV2): String {
        val random = Random(config.seed)
        val decisions = ArrayList<Decision>(config.decisions)
        val pool = ConditionPool(config.numberRange)

        for (i in 0 until config.decisions) {
            decisions.add(newDecision(random, "D${i + 1}", config))
        }

        val actions = ActionFactory(config, RuleContext(), decisions)
        // Decision 0 has no earlier decisions to reference, so it seeds the pool.
        pool.add(decisions[0])
        for (i in 1 until config.decisions) {
            val decision = decisions[i]
            decision.visibility = visibility(random, pool, config)
            val ruleCount = drawRuleCount(random, config.rulesPerDecision, config.maxRulesPerDecision)
            repeat(ruleCount) {
                decision.rules.add(randomRule(random, i, config, actions, pool))
            }
            pool.add(decision)
        }

        return CsvModelWriter.write(DoplerModel(decisions))
    }

    private fun newDecision(
        random: Random,
        id: String,
        config: ConfigV2,
    ): Decision {
        val roll = random.nextDouble()
        val numberBound = config.numberFraction
        val enumBound = numberBound + config.enumFraction
        val stringBound = enumBound + config.stringFraction
        return when {
            roll < numberBound -> {
                Decision.NumberDecision(DecisionId(id), "What is $id?", numberDomain(random, config))
            }

            roll < enumBound -> {
                val literalCount = 2 + random.nextInt(config.maxEnumLiterals - 1)
                val literals = (1..literalCount).map { Value.EnumLiteral(DecisionId(id), "${id}L$it") }
                Decision.EnumDecision(DecisionId(id), "What is $id?", literals, randomCardinality(random, literalCount))
            }

            roll < stringBound -> {
                Decision.StringDecision(DecisionId(id), "What is $id?")
            }

            else -> {
                Decision.BooleanDecision(DecisionId(id), "What is $id?")
            }
        }
    }

    /** Bounded spans are drawn directly, unbounded ones come from the configured number pool. */
    private fun numberDomain(
        random: Random,
        config: ConfigV2,
    ): NumberDomain {
        val unbounded = config.unboundedNumberFraction > 0.0 && random.nextDouble() < config.unboundedNumberFraction
        return if (unbounded) {
            NumberDomain.Unbounded
        } else {
            NumberDomain.Bounded(listOf(RandomConditions.randomSpan(random, config.numberRange)))
        }
    }

    /** `1:1` for single-select, occasionally a `1:k` multi-select. */
    private fun randomCardinality(
        random: Random,
        literalCount: Int,
    ): Cardinality {
        if (literalCount < 2 || random.nextDouble() < SINGLE_CARDINALITY_CHANCE) return Cardinality.SINGLE
        return Cardinality(1, 2 + random.nextInt(literalCount - 1))
    }

    /** Draws the number of rules for a decision. */
    private fun drawRuleCount(
        random: Random,
        rulesPerDecision: Double,
        maxRulesPerDecision: Int,
    ): Int {
        val count = rulesPerDecision.toInt() + if (random.nextDouble() < rulesPerDecision % 1.0) 1 else 0
        return count.coerceIn(0, maxRulesPerDecision)
    }

    /** Random visibility condition for the decision a [pool] was built for. */
    private fun visibility(
        random: Random,
        pool: ConditionPool,
        config: ConfigV2,
    ) = if (pool.isEmpty()) {
        Decision.ALWAYS_VISIBLE
    } else {
        ConditionFactory.visibilityCondition(random, config.visibilityWeights, pool)
    }

    /**
     * Builds a random rule for a decision. Conditions reference earlier decisions only. Actions
     * mostly target the rule's own decision.
     * With [ConfigV2.contradictionFraction] probability, the condition is instead contradicting.
     */
    private fun randomRule(
        random: Random,
        index: Int,
        config: ConfigV2,
        actions: ActionFactory,
        pool: ConditionPool,
    ): Rule {
        val dead =
            if (random.nextDouble() < config.contradictionFraction) {
                ConditionFactory.deadCondition(random, pool)
            } else {
                null
            }
        val condition = dead ?: ConditionFactory.weightedCondition(random, config.ruleConditionWeights, pool)
        return Rule(condition, actions.randomActions(random, index))
    }
}
