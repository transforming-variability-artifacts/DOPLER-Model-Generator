package io.github.cantreproduce.dopler.model

import kotlin.math.round

/**
 * The identifier of a decision.
 */
@JvmInline
value class DecisionId(
    val id: String,
) {
    init {
        require(id.isNotBlank()) { "decision id must not be blank" }
    }
}

/**
 * A literal value.
 */
sealed interface Value {
    fun render(): String

    /** A Boolean decision's `true`/`false`. */
    data class BooleanValue(
        val value: Boolean,
    ) : Value {
        override fun render(): String = if (value) "true" else "false"
    }

    /**
     * A number literal. Integer values print without a decimal point.
     */
    data class NumberValue(
        val value: Double,
    ) : Value {
        override fun render(): String = value.toCsvNumber()
    }

    /** A String decision's `'Value'`. */
    data class StringValue(
        val value: String,
    ) : Value {
        override fun render(): String = "'$value'"
    }

    /** An Enumeration decision's `Decision.literal` reference. */
    data class EnumLiteral(
        val decision: DecisionId,
        val literal: String,
    ) : Value {
        override fun render(): String = "${decision.id}.$literal"
    }
}

/**
 * Prints integer doubles without a decimal point (`3788`, not `3788.0`).
 */
fun Double.toCsvNumber(): String =
    if (isFinite() && this == round(this)) {
        toLong().toString()
    } else {
        toString()
    }
