package io.github.cantreproduce.dopler.parser

import io.github.cantreproduce.dopler.model.Decision
import io.github.cantreproduce.dopler.model.DoplerModel
import io.github.cantreproduce.dopler.model.NumberDomain
import io.github.cantreproduce.dopler.model.Value
import io.github.cantreproduce.dopler.model.toCsvNumber

/**
 * Writes a [DoplerModel] as a CSV table.
 */
object CsvModelWriter {
    private const val HEADER = "ID;Question;Type;Range;Cardinality;Constraint/Rule;Visible/relevant if"

    fun write(model: DoplerModel): String =
        buildString {
            append(HEADER).append('\n')
            for (decision in model.decisions) {
                append(decision.id.id).append(';').append(decision.question).append(';')
                append(typeName(decision)).append(';')
                append(rangeText(decision)).append(';')
                append(cardinalityText(decision)).append(';')
                if (decision.rules.isNotEmpty()) {
                    append('"').append(decision.rules.joinToString("") { it.render() }).append('"')
                }
                append(';').append(decision.visibility.render()).append('\n')
            }
        }

    private fun typeName(decision: Decision): String =
        when (decision) {
            is Decision.BooleanDecision -> "Boolean"
            is Decision.NumberDecision -> "Double"
            is Decision.EnumDecision -> "Enumeration"
            is Decision.StringDecision -> "String"
        }

    private fun rangeText(decision: Decision): String =
        when (decision) {
            is Decision.BooleanDecision -> {
                "false | true"
            }

            is Decision.NumberDecision -> {
                when (val domain = decision.domain) {
                    is NumberDomain.Bounded -> {
                        domain.spans.joinToString(",") { "${it.low.toCsvNumber()}-${it.high.toCsvNumber()}" }
                    }

                    NumberDomain.Unbounded -> {
                        ""
                    }
                }
            }

            is Decision.EnumDecision -> {
                decision.literals
                    .map { it.literal }
                    .sorted()
                    .joinToString(" | ")
            }

            is Decision.StringDecision -> {
                decision.allowedValues.joinToString(" | ") { Value.StringValue(it).render() }
            }
        }

    private fun cardinalityText(decision: Decision): String = (decision as? Decision.EnumDecision)?.cardinality?.render() ?: ""
}
