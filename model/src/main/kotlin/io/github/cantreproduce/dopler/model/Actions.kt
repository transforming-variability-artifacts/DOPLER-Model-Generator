package io.github.cantreproduce.dopler.model

/**
 * An action of a rule.
 */
sealed interface Action {
    fun render(): String
}

/** `D = <value>`. */
sealed interface Enforcement : Action {
    val decision: DecisionId
}

/** Forces a Boolean decision to `true`/`false`. */
data class ForceBoolean(
    override val decision: DecisionId,
    val value: Boolean,
) : Enforcement {
    override fun render(): String = "${decision.id} = ${Value.BooleanValue(value).render()}"
}

/** Forces a Double decision to a number. */
data class ForceNumber(
    override val decision: DecisionId,
    val value: Double,
) : Enforcement {
    override fun render(): String = "${decision.id} = ${value.toCsvNumber()}"
}

/** Forces a String decision to a literal. */
data class ForceString(
    override val decision: DecisionId,
    val value: String,
) : Enforcement {
    override fun render(): String = "${decision.id} = ${Value.StringValue(value).render()}"
}

/**
 * Forces an Enumeration decision to one of its literals: `D = Lit`.
 * The parser also accepts the dotted spellings `D = D.Lit` and `D = 'Lit'` and normalizes them to `D = 'Lit'`.
 */
data class ForceEnum(
    override val decision: DecisionId,
    val literal: String,
) : Enforcement {
    override fun render(): String = "${decision.id} = $literal"
}

/**
 * `allow(D)` / `disAllow(D)`.
 */
sealed interface DecisionRestrictionAction : Action {
    val decision: DecisionId
}

/** `allow(D)`. */
data class AllowDecision(
    override val decision: DecisionId,
) : DecisionRestrictionAction {
    override fun render(): String = "allow(${decision.id})"
}

/** `disAllow(D)`. */
data class DisallowDecision(
    override val decision: DecisionId,
) : DecisionRestrictionAction {
    override fun render(): String = "disAllow(${decision.id})"
}

/**
 * `allow(D.L)` / `disAllow(D.L)`.
 */
sealed interface LiteralRestrictionAction : Action {
    val literal: Value.EnumLiteral
}

/** `allow(D.L)`. */
data class AllowLiteral(
    override val literal: Value.EnumLiteral,
) : LiteralRestrictionAction {
    override fun render(): String = "allow(${literal.render()})"
}

/** `disAllow(D.L)`. */
data class DisallowLiteral(
    override val literal: Value.EnumLiteral,
) : LiteralRestrictionAction {
    override fun render(): String = "disAllow(${literal.render()})"
}

/** The value-restriction actions (`allow`/`disAllow` and their variants). */
sealed interface ValueRestrictionAction

/**
 * `if (<condition>) {<action>;...}`.
 */
class Rule(
    val condition: Expression,
    val actions: List<Action>,
) {
    fun render(): String = "if (${condition.render()}) {${actions.joinToString("") { it.render() + ";" }}}"
}
