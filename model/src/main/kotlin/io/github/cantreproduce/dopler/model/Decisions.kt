package io.github.cantreproduce.dopler.model

/**
 * A decision of the DOPLER model.
 * [visibility] and [rules] are mutable, so a generator can fill these in after all decisions are known.
 */
sealed class Decision {
    abstract val id: DecisionId

    /** The decision's `Question` column value. */
    abstract val question: String

    /** Visibility condition, defaults to always visible (`true`). */
    var visibility: Expression = ALWAYS_VISIBLE

    val rules: MutableList<Rule> = mutableListOf()

    class BooleanDecision(
        override val id: DecisionId,
        override val question: String = "",
    ) : Decision()

    class NumberDecision(
        override val id: DecisionId,
        override val question: String = "",
        val domain: NumberDomain,
    ) : Decision()

    class EnumDecision(
        override val id: DecisionId,
        override val question: String = "",
        val literals: List<Value.EnumLiteral>,
        val cardinality: Cardinality = Cardinality.SINGLE,
    ) : Decision()

    class StringDecision(
        override val id: DecisionId,
        override val question: String = "",
        val allowedValues: List<String> = emptyList(),
    ) : Decision()

    companion object {
        val ALWAYS_VISIBLE: Expression = Literal(Value.BooleanValue(true))
    }
}

/**
 * A DOPLER decision model.
 */
data class DoplerModel(
    val decisions: List<Decision>,
    val name: String = "",
)
