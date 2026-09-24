package io.github.cantreproduce.dopler.generator.v2

import io.github.cantreproduce.dopler.model.Decision
import io.github.cantreproduce.dopler.model.Value

/**
 * Tracks already enforced/disallowed Enum decisions, so rules can pick any literal, while still guaranteeing at
 * least one literal remains valid.
 */
internal class EnumState(
    private val decision: Decision.EnumDecision,
) {
    var forced: Value.EnumLiteral? = null
    val disallowed = BooleanArray(decision.literals.size)

    private fun validCount(): Int = disallowed.count { !it }

    /** Literals that can still be disallowed without leaving zero valid literals. */
    fun disallowCandidates(): List<IndexedValue<Value.EnumLiteral>> =
        decision.literals.withIndex().filter { (index, literal) ->
            !disallowed[index] && literal != forced && (forced != null || validCount() > 1)
        }
}

/**
 * Per generation state of all enforced decisions, shared across the rules of one model.
 */
internal class RuleContext {
    val forcedBooleans = HashMap<Decision.BooleanDecision, Boolean>()
    val forcedNumbers = HashMap<Decision.NumberDecision, Int>()
    val forcedStrings = HashMap<Decision.StringDecision, String>()
    val enumStates = HashMap<Decision.EnumDecision, EnumState>()
}
