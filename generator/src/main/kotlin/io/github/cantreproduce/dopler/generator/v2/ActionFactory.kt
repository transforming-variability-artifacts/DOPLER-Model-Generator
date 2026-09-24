package io.github.cantreproduce.dopler.generator.v2

import io.github.cantreproduce.dopler.generator.RandomConditions
import io.github.cantreproduce.dopler.generator.v2.ActionFactory.Companion.MAX_TARGET_ATTEMPTS
import io.github.cantreproduce.dopler.generator.v2.config.ConfigV2
import io.github.cantreproduce.dopler.model.Action
import io.github.cantreproduce.dopler.model.Decision
import io.github.cantreproduce.dopler.model.DisallowLiteral
import io.github.cantreproduce.dopler.model.ForceBoolean
import io.github.cantreproduce.dopler.model.ForceEnum
import io.github.cantreproduce.dopler.model.ForceNumber
import io.github.cantreproduce.dopler.model.ForceString
import io.github.cantreproduce.dopler.model.NumberDomain
import io.github.cantreproduce.dopler.model.NumberSpan
import io.github.cantreproduce.dopler.model.Value
import kotlin.random.Random

internal class ActionFactory(
    private val config: ConfigV2,
    private val context: RuleContext,
    private val decisions: List<Decision>,
) {
    companion object {
        /** Chance that a Boolean action is forced `true`. */
        private const val FORCE_TRUE_CHANCE = 0.85

        /** Chance that an Enum action without a forced literal forces one. */
        private const val FORCE_ENUM_CHANCE = 0.55

        /** Chance that an action targets the rule's own decision rather than a later one. */
        private const val SELF_TARGET_CHANCE = 0.6

        /** How often an action retries before keeping an already taken target. */
        private const val MAX_TARGET_ATTEMPTS = 3

        /** Number of distinct string values actions can force. */
        private const val STRING_VALUE_POOL = 3
    }

    /**
     * Draws actions for the decision at [index]. Actions mostly target the rule's own decision,
     * and no target is enforced by two rules of the same decision. Targets that cannot be made
     * unique after [MAX_TARGET_ATTEMPTS] retries are dropped, so no action is emitted twice for
     * the same decision within one rule.
     */
    fun randomActions(
        random: Random,
        index: Int,
    ): List<Action> {
        val actionCount = 1 + random.nextInt(2)
        val takenTargets = HashSet<Decision>()
        return (0 until actionCount).mapNotNull { randomAction(random, index, takenTargets) }
    }

    /**
     * Builds a random action for a decision, or `null` when only already taken targets remain.
     */
    private fun randomAction(
        random: Random,
        index: Int,
        takenTargets: MutableSet<Decision>,
    ): Action? {
        var target = pickActionTarget(random, index)
        var attempt = 0
        while (!takenTargets.add(target)) {
            if (attempt >= MAX_TARGET_ATTEMPTS) {
                return null
            }
            target = pickActionTarget(random, index)
            attempt++
        }

        return when (target) {
            is Decision.BooleanDecision -> {
                // All rules agree on the same value, so there are no contradictions.
                ForceBoolean(
                    target.id,
                    context.forcedBooleans.getOrPut(target) { random.nextDouble() < FORCE_TRUE_CHANCE },
                )
            }

            is Decision.NumberDecision -> {
                ForceNumber(
                    target.id,
                    context.forcedNumbers.getOrPut(target) { forcedNumberValue(random, target) }.toDouble(),
                )
            }

            is Decision.StringDecision -> {
                ForceString(
                    target.id,
                    context.forcedStrings.getOrPut(target) { "Value${1 + random.nextInt(STRING_VALUE_POOL)}" },
                )
            }

            is Decision.EnumDecision -> {
                randomEnumAction(random, target, context.enumStates.getOrPut(target) { EnumState(target) })
            }
        }
    }

    /** Forces a value strictly inside the decision's span, or inside the unbounded pool. */
    private fun forcedNumberValue(
        random: Random,
        decision: Decision.NumberDecision,
    ): Int =
        when (val domain = decision.domain) {
            is NumberDomain.Bounded -> insideSpan(random, domain.spans.first())
            NumberDomain.Unbounded -> insideSpan(random, RandomConditions.randomSpan(random, config.numberRange))
        }

    private fun insideSpan(
        random: Random,
        span: NumberSpan,
    ): Int {
        val width = maxOf(1, (span.high - span.low - 1).toInt())
        return span.low.toInt() + 1 + random.nextInt(width)
    }

    private fun randomEnumAction(
        random: Random,
        decision: Decision.EnumDecision,
        state: EnumState,
    ): Action {
        val alreadyForced = state.forced
        val forcedAction =
            if (alreadyForced == null && random.nextDouble() < FORCE_ENUM_CHANCE) {
                val candidates = decision.literals.filterIndexed { index, _ -> !state.disallowed[index] }
                val chosen = candidates.random(random)
                state.forced = chosen
                ForceEnum(decision.id, chosen.literal)
            } else {
                null
            }
        return forcedAction ?: disallowOrForceRemaining(random, decision, state, alreadyForced)
    }

    /** Disallows a still allowed literal, or forces the last legal one when none may be disallowed. */
    private fun disallowOrForceRemaining(
        random: Random,
        decision: Decision.EnumDecision,
        state: EnumState,
        alreadyForced: Value.EnumLiteral?,
    ): Action {
        val candidates = state.disallowCandidates()
        if (candidates.isNotEmpty()) {
            val (index, literal) = candidates.random(random)
            state.disallowed[index] = true
            return DisallowLiteral(literal)
        }
        val stillLegal = decision.literals.filterIndexed { index, _ -> !state.disallowed[index] }
        return ForceEnum(decision.id, (alreadyForced ?: stillLegal.single()).literal)
    }

    private fun pickActionTarget(
        random: Random,
        index: Int,
    ): Decision {
        if (index == decisions.size - 1 || random.nextDouble() < SELF_TARGET_CHANCE) return decisions[index]
        return decisions[index + 1 + random.nextInt(decisions.size - 1 - index)]
    }
}
