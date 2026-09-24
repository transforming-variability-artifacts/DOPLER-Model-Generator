package io.github.cantreproduce.dopler.model

sealed interface Expression {
    fun render(): String = renderWithin()
}

/**
 * `left <symbol> right`. Every operation must be wrapped in parentheses.
 */
sealed class BinaryExpression(
    open val left: Expression,
    open val right: Expression,
    val symbol: String,
) : Expression

/**
 * Renders [this] unambiguously: each binary operation gets its own parentheses regardless of
 * whether they are needed, except for negated atoms (`(!D1)` is not accepted by the grammar, only `!D1` is).
 */
private fun Expression.renderWithin(): String =
    when (this) {
        is BinaryExpression -> "(${binary(left, right, symbol)})"
        is Not -> "!" + operand.renderWithin()
        is IsTaken -> "isTaken(${decision.id})"
        is GetValue -> "getValue(${decision.id})"
        is DecisionRef -> decision.id
        is Literal -> value.render()
    }

private fun binary(
    left: Expression,
    right: Expression,
    operator: String,
): String = "${left.renderWithin()} $operator ${right.renderWithin()}"

/** A `D` reference to another decision's value. */
data class DecisionRef(
    val decision: DecisionId,
) : Expression

/** `!operand`. */
data class Not(
    val operand: Expression,
) : Expression

/** `left && right`. */
data class And(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, "&&")

/** `left || right`. */
data class Or(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, "||")

/** `left ^ right`. */
data class Xor(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, "^")

/** `left == right`. */
data class Equals(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, "==")

/** `left > right`. */
data class GreaterThan(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, ">")

/** `left < right`. */
data class LessThan(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, "<")

/** `left >= right`. */
data class GreaterEquals(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, ">=")

/** `left <= right`. */
data class LessEquals(
    override val left: Expression,
    override val right: Expression,
) : BinaryExpression(left, right, "<=")

/** A literal leaf. */
data class Literal(
    val value: Value,
) : Expression

/** `isTaken(D)`. */
data class IsTaken(
    val decision: DecisionId,
) : Expression

/** `getValue(D)`. */
data class GetValue(
    val decision: DecisionId,
) : Expression
