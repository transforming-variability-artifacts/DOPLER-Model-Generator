package io.github.cantreproduce.dopler.generator.v2

import io.github.cantreproduce.dopler.generator.NumberRangeBounds
import io.github.cantreproduce.dopler.generator.RandomConditions
import io.github.cantreproduce.dopler.generator.v2.config.ConditionWeights
import io.github.cantreproduce.dopler.generator.v2.config.VisibilityWeights
import io.github.cantreproduce.dopler.model.And
import io.github.cantreproduce.dopler.model.Decision
import io.github.cantreproduce.dopler.model.DecisionRef
import io.github.cantreproduce.dopler.model.Expression
import io.github.cantreproduce.dopler.model.GreaterThan
import io.github.cantreproduce.dopler.model.LessThan
import io.github.cantreproduce.dopler.model.Literal
import io.github.cantreproduce.dopler.model.Not
import io.github.cantreproduce.dopler.model.Or
import io.github.cantreproduce.dopler.model.Value
import kotlin.random.Random

internal class ConditionPool(
    val numberPool: NumberRangeBounds,
) {
    val enums = ArrayList<Decision.EnumDecision>()
    val booleans = ArrayList<Decision.BooleanDecision>()
    val numbers = ArrayList<Decision.NumberDecision>()
    val strings = ArrayList<Decision.StringDecision>()

    fun add(decision: Decision) {
        when (decision) {
            is Decision.EnumDecision -> enums.add(decision)
            is Decision.BooleanDecision -> booleans.add(decision)
            is Decision.NumberDecision -> numbers.add(decision)
            is Decision.StringDecision -> strings.add(decision)
        }
    }

    /** `true` when no earlier decision of any kind exists. */
    fun isEmpty(): Boolean = enums.isEmpty() && booleans.isEmpty() && numbers.isEmpty() && strings.isEmpty()
}

internal object ConditionFactory {
    /** Smallest earlier decision pool a `complex` condition can draw from. */
    private const val MIN_COMPLEX_POOL = 2

    /** The decision kinds that can appear as leaves. */
    private enum class LeafKind { BOOLEAN, ENUM, NUMBER }

    /** Extra `complex` condition beyond the first one. */
    private const val MAX_EXTRA_LEAVES = 3

    /** Chance that two consecutive complex leaves are combined with `&&` instead of `||`. */
    private const val CONJUNCTION_CHANCE = 0.5

    /** Chance that a finished `complex` condition gets negated. */
    private const val NEGATION_CHANCE = 0.3

    /** Which condition form a weighted draw decided on. */
    private enum class ConditionForm { ENUM, BOOLEAN, NUMBER, STRING, COMPLEX, ALWAYS_TRUE }

    /**
     * Weighted draw for a rule condition. `complex` conditions need at least two decisions to draw from.
     * Falls back to the first available kind and to always `true` when nothing is available.
     */
    fun weightedCondition(
        random: Random,
        weights: ConditionWeights,
        pool: ConditionPool,
    ): Expression {
        val options =
            buildList {
                if (pool.enums.isNotEmpty()) add(weights.enum to ConditionForm.ENUM)
                if (pool.booleans.isNotEmpty()) add(weights.boolean to ConditionForm.BOOLEAN)
                if (pool.numbers.isNotEmpty()) add(weights.numeric to ConditionForm.NUMBER)
                if (pool.strings.isNotEmpty()) add(weights.string to ConditionForm.STRING)
                if (pool.enums.size + pool.booleans.size + pool.numbers.size >= MIN_COMPLEX_POOL) {
                    add(weights.complex to ConditionForm.COMPLEX)
                }
            }
        return when (weightedPick(random, options)) {
            null -> fallbackCondition(random, pool)
            ConditionForm.BOOLEAN -> RandomConditions.booleanCondition(random, pool.booleans)
            ConditionForm.ENUM -> RandomConditions.enumLiteralCondition(random, pool.enums)
            ConditionForm.NUMBER -> RandomConditions.numericCondition(random, pool.numbers, pool.numberPool)
            ConditionForm.STRING -> RandomConditions.stringCondition(random, pool.strings)
            ConditionForm.COMPLEX -> complexCondition(random, pool)
            else -> Decision.ALWAYS_VISIBLE
        }
    }

    /**
     * Weighted draw for a visibility condition.
     */
    fun visibilityCondition(
        random: Random,
        weights: VisibilityWeights,
        pool: ConditionPool,
    ): Expression {
        val options =
            buildList {
                add(weights.alwaysTrue to ConditionForm.ALWAYS_TRUE)
                if (pool.booleans.isNotEmpty()) add(weights.conditions.boolean to ConditionForm.BOOLEAN)
                if (pool.enums.isNotEmpty()) add(weights.conditions.enum to ConditionForm.ENUM)
                if (pool.numbers.isNotEmpty()) add(weights.conditions.numeric to ConditionForm.NUMBER)
                if (pool.strings.isNotEmpty()) add(weights.conditions.string to ConditionForm.STRING)
                if (pool.enums.size + pool.booleans.size >= MIN_COMPLEX_POOL) {
                    add(weights.conditions.complex to ConditionForm.COMPLEX)
                }
            }
        return when (weightedPick(random, options)) {
            null, ConditionForm.ALWAYS_TRUE -> Decision.ALWAYS_VISIBLE
            ConditionForm.BOOLEAN -> RandomConditions.booleanCondition(random, pool.booleans)
            ConditionForm.ENUM -> RandomConditions.enumLiteralCondition(random, pool.enums)
            ConditionForm.NUMBER -> RandomConditions.numericCondition(random, pool.numbers, pool.numberPool)
            ConditionForm.STRING -> RandomConditions.stringCondition(random, pool.strings)
            ConditionForm.COMPLEX -> complexCondition(random, pool)
        }
    }

    /**
     * An unsatisfiable condition of the form `X && !X`, or `X > t && X < t` for numbers.
     * Returns `null` only when no leaf kind is available.
     */
    fun deadCondition(
        random: Random,
        pool: ConditionPool,
    ): Expression? {
        val available = leafKinds(pool)
        if (available.isEmpty()) return null
        return when (available.random(random)) {
            LeafKind.BOOLEAN -> {
                val decision = RandomConditions.pickRecencyBiased(random, pool.booleans)
                val ref = DecisionRef(decision.id)
                And(ref, Not(ref))
            }

            LeafKind.ENUM -> {
                val decision = RandomConditions.pickRecencyBiased(random, pool.enums)
                val literal = Literal(decision.literals.random(random))
                And(literal, Not(literal))
            }

            LeafKind.NUMBER -> {
                val decision = RandomConditions.pickRecencyBiased(random, pool.numbers)
                val threshold = RandomConditions.randomThreshold(random, decision, pool.numberPool)
                val ref = DecisionRef(decision.id)
                val thresholdLiteral = Literal(Value.NumberValue(threshold.toDouble()))
                And(GreaterThan(ref, thresholdLiteral), LessThan(ref, thresholdLiteral))
            }
        }
    }

    /**
     * One leaf for a `complex` condition. Callers guarantee that at least one kind is available.
     */
    private fun leafCondition(
        random: Random,
        pool: ConditionPool,
    ): Expression =
        when (leafKinds(pool).random(random)) {
            LeafKind.BOOLEAN -> RandomConditions.booleanCondition(random, pool.booleans)
            LeafKind.ENUM -> RandomConditions.enumLiteralCondition(random, pool.enums)
            LeafKind.NUMBER -> RandomConditions.numericCondition(random, pool.numbers, pool.numberPool)
        }

    /** A mix of boolean, enum, and numeric sub-conditions for nested rules and visibilities. */
    private fun complexCondition(
        random: Random,
        pool: ConditionPool,
    ): Expression {
        val leaves = 2 + random.nextInt(MAX_EXTRA_LEAVES)
        var expr = leafCondition(random, pool)
        repeat(leaves - 1) {
            val next = leafCondition(random, pool)
            expr = if (random.nextDouble() < CONJUNCTION_CHANCE) And(expr, next) else Or(expr, next)
        }
        return if (random.nextDouble() < NEGATION_CHANCE) Not(expr) else expr
    }

    /** Fallback for a zero weight vector. */
    private fun fallbackCondition(
        random: Random,
        pool: ConditionPool,
    ): Expression =
        when {
            pool.booleans.isNotEmpty() -> RandomConditions.booleanCondition(random, pool.booleans)
            pool.enums.isNotEmpty() -> RandomConditions.enumLiteralCondition(random, pool.enums)
            pool.numbers.isNotEmpty() -> RandomConditions.numericCondition(random, pool.numbers, pool.numberPool)
            pool.strings.isNotEmpty() -> RandomConditions.stringCondition(random, pool.strings)
            else -> Decision.ALWAYS_VISIBLE
        }

    private fun leafKinds(pool: ConditionPool): List<LeafKind> =
        buildList {
            if (pool.booleans.isNotEmpty()) add(LeafKind.BOOLEAN)
            if (pool.enums.isNotEmpty()) add(LeafKind.ENUM)
            if (pool.numbers.isNotEmpty()) add(LeafKind.NUMBER)
        }

    /** Draws one option from [options] proportionally to the weights, `null` only if every weight is 0. */
    private fun <T> weightedPick(
        random: Random,
        options: List<Pair<Double, T>>,
    ): T? {
        val total = options.sumOf { it.first }
        if (total <= 0.0) return null
        var roll = random.nextDouble() * total
        var chosen = options.last().second
        for ((weight, value) in options) {
            roll -= weight
            if (roll < 0.0) {
                chosen = value
                break
            }
        }
        return chosen
    }
}
