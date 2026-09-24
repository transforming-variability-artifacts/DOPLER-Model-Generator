package io.github.cantreproduce.dopler.generator

/**
 * Predefined config for each generator.
 */
data class BuiltInPreset<C : GeneratorConfig>(
    val name: String,
    val description: String,
    val shape: (decisions: Int, seed: Long) -> C,
)

/**
 * Used to generate random models based on a specified config.
 */
interface DoplerModelGenerator<C : GeneratorConfig> {
    /** Stable identifier used for selection and persistence. */
    val id: String

    /** Human-readable name. */
    val displayName: String

    /** Short description of what the generator is good for. */
    val description: String

    /** Default presets for this generator. */
    val builtInPresets: List<BuiltInPreset<C>>

    /** Translates the generator-independent [ModelConfig] into this generator's own config. */
    fun adapt(config: ModelConfig): C

    /** Generates the CSV text of a random model with a generator-specific config. */
    fun generateCsv(config: C): String

    /** Convenience function for `generateCsv(adapt(config))`. */
    fun generateCsv(config: ModelConfig): String = generateCsv(adapt(config))

    /** File name the generated model should be saved under for [config]. */
    fun fileName(config: C): String = config.configFileName(id)
}
