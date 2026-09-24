package io.github.cantreproduce.dopler.cli

import io.github.cantreproduce.dopler.generator.DoplerModelGenerator
import io.github.cantreproduce.dopler.generator.v2.DoplerModelGeneratorV2

/**
 * Registry of available [DoplerModelGenerator]s.
 */
object Generators : Iterable<String> {
    val all: List<DoplerModelGenerator<*>> = listOf(DoplerModelGeneratorV2)

    fun byId(id: String): DoplerModelGenerator<*>? = all.firstOrNull { it.id == id }

    override fun iterator(): Iterator<String> = all.map { it.id }.iterator()
}
