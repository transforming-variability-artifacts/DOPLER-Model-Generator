package io.github.cantreproduce.dopler.generator

import io.github.cantreproduce.dopler.model.Decision
import io.github.cantreproduce.dopler.model.DecisionRef
import io.github.cantreproduce.dopler.model.Equals
import io.github.cantreproduce.dopler.model.Expression
import io.github.cantreproduce.dopler.model.GreaterThan
import io.github.cantreproduce.dopler.model.LessThan
import io.github.cantreproduce.dopler.model.Literal
import io.github.cantreproduce.dopler.model.Not
import io.github.cantreproduce.dopler.model.NumberDomain
import io.github.cantreproduce.dopler.model.NumberSpan
import io.github.cantreproduce.dopler.model.Value
import kotlin.random.Random

/** Chance for picking a uniformly random candidate instead of one from the recent window. */
private const val UNIFORM_PICK_CHANCE = 0.7

/**
 * Utility class for shared random logic between generators.
 */
object RandomConditions {
    /** A threshold strictly inside [span]. */
    fun randomThreshold(
        random: Random,
        span: NumberSpan,
    ): Int {
        val width = maxOf(1, (span.high - span.low - 1).toInt())
        return span.low.toInt() + 1 + random.nextInt(width)
    }

    /**
     * Strictly inside its span for bounded decisions, or inside [unboundedPool] for unbounded ones.
     */
    fun randomThreshold(
        random: Random,
        decision: Decision.NumberDecision,
        unboundedPool: NumberRangeBounds,
    ): Int =
        when (val domain = decision.domain) {
            is NumberDomain.Bounded -> randomThreshold(random, domain.spans.first())
            NumberDomain.Unbounded -> randomThreshold(random, randomSpan(random, unboundedPool))
        }

    /** Draws a `low-high` span from [bounds]. */
    fun randomSpan(
        random: Random,
        bounds: NumberRangeBounds,
    ): NumberSpan {
        val low = bounds.lowMin + random.nextInt(bounds.lowMax - bounds.lowMin + 1)
        val span = bounds.spanMin + random.nextInt(bounds.spanMax - bounds.spanMin + 1)
        return NumberSpan(low.toDouble(), (low + span).toDouble())
    }

    /**
     * Picks an element from [candidates] with a bias towards the end of the list.
     * Is biased towards recent decisions in [candidates].
     */
    fun <T> pickRecencyBiased(
        random: Random,
        candidates: List<T>,
        window: Int = 10,
    ): T {
        if (candidates.size == 1 || random.nextDouble() >= UNIFORM_PICK_CHANCE) return candidates.random(random)
        val effectiveWindow = minOf(window, candidates.size)
        return candidates[candidates.size - 1 - random.nextInt(effectiveWindow)]
    }

    /** `D` or `!D` for one of the [candidates]. */
    fun booleanCondition(
        random: Random,
        candidates: List<Decision.BooleanDecision>,
        negateChance: Double = 0.2,
    ): Expression {
        val ref = DecisionRef(pickRecencyBiased(random, candidates).id)
        return if (random.nextDouble() < 1 - negateChance) ref else Not(ref)
    }

    /** `D.L` or `!D.L` for one of the [candidates]. */
    fun enumLiteralCondition(
        random: Random,
        candidates: List<Decision.EnumDecision>,
        negateChance: Double = 0.2,
    ): Expression {
        val decision = pickRecencyBiased(random, candidates)
        val literal = Literal(decision.literals.random(random))
        return if (random.nextDouble() < negateChance) Not(literal) else literal
    }

    /**
     * `D == 'Value'` or its negation for one of the [candidates].
     */
    fun stringCondition(
        random: Random,
        candidates: List<Decision.StringDecision>,
        valuePool: Int = 3,
        negateChance: Double = 0.2,
    ): Expression {
        val decision = pickRecencyBiased(random, candidates)
        val equality =
            Equals(
                left = DecisionRef(decision.id),
                right = Literal(Value.StringValue("Value${1 + random.nextInt(valuePool)}")),
            )
        return if (random.nextDouble() < negateChance) Not(equality) else equality
    }

    /**
     * `D <op> threshold`.
     * Only strict `>` and `<` are supported.
     */
    fun numericCondition(
        random: Random,
        candidates: List<Decision.NumberDecision>,
        unboundedPool: NumberRangeBounds,
    ): Expression {
        val decision = pickRecencyBiased(random, candidates)
        val threshold = randomThreshold(random, decision, unboundedPool)
        val ref = DecisionRef(decision.id)
        val thresholdLiteral = Literal(Value.NumberValue(threshold.toDouble()))
        return listOf(
            GreaterThan(ref, thresholdLiteral),
            LessThan(ref, thresholdLiteral),
            /*            GreaterEquals(ref, thresholdLiteral),
                        LessEquals(ref, thresholdLiteral),*/
        ).random(random)
    }
}
