package io.github.cantreproduce.dopler.cli

import io.github.cantreproduce.dopler.generator.BuiltInPreset
import io.github.cantreproduce.dopler.generator.DoplerModelGenerator
import io.github.cantreproduce.dopler.generator.GeneratorConfig
import io.github.cantreproduce.dopler.generator.ModelConfig
import io.github.cantreproduce.dopler.generator.v2.DoplerModelGeneratorV2
import picocli.CommandLine.Command
import picocli.CommandLine.Model.CommandSpec
import picocli.CommandLine.Option
import picocli.CommandLine.ParameterException
import picocli.CommandLine.Spec
import java.io.File
import java.util.concurrent.Callable

internal data class RenderedModel(
    val seed: Long,
    val fileName: String,
    val csv: String,
)

@Command(
    name = "generate",
    mixinStandardHelpOptions = true,
    description = [
        "Generates one or more random DOPLER models as CSV files.",
    ],
)
class GenerateCommand : Callable<Int> {
    private companion object {
        const val DEFAULT_DECISIONS = 100
        const val GENERIC_PRESET_LABEL = "(generic ModelConfig)"
    }

    @Spec
    lateinit var spec: CommandSpec

    @Option(
        names = ["-g", "--generator"],
        completionCandidates = Generators::class,
        description = ["Generator id (one of: \${COMPLETION-CANDIDATES}). Default: \${DEFAULT-VALUE}."],
    )
    var generatorId: String = "v2"

    @Option(
        names = ["-p", "--preset"],
        description = [
            "Preset name (generator-specific, case-insensitive).",
            "Default: the generator's first preset. Use --list-presets to see them.",
        ],
    )
    var presetName: String? = null

    @Option(
        names = ["-n", "--decisions"],
        description = ["Number of decisions per model. Default: \${DEFAULT-VALUE}."],
    )
    var decisions: Int = DEFAULT_DECISIONS

    @Option(
        names = ["-s", "--seeds"],
        split = ",",
        description = ["Comma-separated explicit seeds, e.g. --seeds 1,7,42."],
    )
    var seeds: List<Long>? = null

    @Option(
        names = ["-c", "--count"],
        description = ["Number of models to generate. Combines with --seed-base and/or --random-seeds."],
    )
    var count: Int? = null

    @Option(
        names = ["-b", "--seed-base"],
        description = [
            "First seed for --count runs (consecutive seeds), or the seed of the RNG that picks",
            "random seeds with --random-seeds. Default: \${DEFAULT-VALUE}.",
        ],
    )
    var seedBase: Long = 0

    @Option(
        names = ["-r", "--random-seeds"],
        description = [
            "With --count: pick random seeds instead of consecutive ones.",
            "Deterministic when combined with --seed-base.",
        ],
    )
    var randomSeeds: Boolean = false

    @Option(
        names = ["-o", "--out"],
        description = ["Output directory. Default: \${DEFAULT-VALUE}."],
    )
    var outDir: File = File("models")

    @Option(
        names = ["--manifest"],
        negatable = true,
        defaultValue = "true", // required with negatable=true
        fallbackValue = "true",
        description = ["Write manifest.json with per-model metadata. Default: \${DEFAULT-VALUE}."],
    )
    var writeManifest: Boolean = true

    @Option(
        names = ["--stdout"],
        description = ["Print each model's CSV to stdout instead of writing files."],
    )
    var printToStdout: Boolean = false

    @Option(
        names = ["--list-presets"],
        description = ["List the selected generator's presets and exit."],
    )
    var listPresets: Boolean = false

    override fun call(): Int =
        if (listPresets) {
            printPresets()
            0
        } else {
            generateModels()
        }

    private fun generator(): DoplerModelGenerator<*> =
        Generators.byId(generatorId)
            ?: throw ParameterException(
                spec.commandLine(),
                "Unknown generator '$generatorId'. Available: ${Generators.all.joinToString { it.id }}",
            )

    private fun printPresets() {
        val generator = generator()
        println("${generator.displayName} (${generator.id}) - ${generator.description}")
        for ((name, description) in generator.builtInPresets) {
            println("  $name: $description")
        }
    }

    private fun generateModels(): Int {
        val generator = generator()
        validateSeedOptions()
        val models =
            resolveSeeds(explicit = seeds, count = count, seedBase = seedBase, randomSeeds = randomSeeds)
                .map { seed -> render(generator, seed) }
        return if (printToStdout) generateToStdout(models) else generateToFiles(generator.id, models)
    }

    private fun validateSeedOptions() {
        if (randomSeeds && count == null) {
            throw ParameterException(spec.commandLine(), "--random-seeds requires --count")
        }
        val requested = count
        if (requested != null && requested < 0) {
            throw ParameterException(spec.commandLine(), "--count must be >= 0")
        }
    }

    /** Resolves the preset (or generic [ModelConfig] defaults) and renders one model. */
    private fun render(
        generator: DoplerModelGenerator<*>,
        seed: Long,
    ): RenderedModel =
        when (generator) {
            is DoplerModelGeneratorV2 -> {
                val preset = resolvePreset(generator, presetName)
                val config =
                    preset?.shape(decisions, seed)
                        ?: generator.adapt(ModelConfig(decisions = decisions, seed = seed))
                RenderedModel(seed, generator.fileName(config), generator.generateCsv(config))
            }

            else -> {
                throw ParameterException(
                    spec.commandLine(),
                    "Generator '${generator.id}' is registered but not supported by the CLI yet",
                )
            }
        }

    private fun <C : GeneratorConfig> resolvePreset(
        generator: DoplerModelGenerator<C>,
        name: String?,
    ): BuiltInPreset<C>? =
        if (name == null) {
            null
        } else {
            generator.builtInPresets.firstOrNull { it.name.equals(name, ignoreCase = true) }
                ?: throw ParameterException(
                    spec.commandLine(),
                    "Unknown preset '$name' for generator '${generator.id}'. " +
                        "Available: ${generator.builtInPresets.joinToString { it.name }}",
                )
        }

    private fun generateToStdout(models: List<RenderedModel>): Int {
        for (model in models) {
            print(model.csv)
        }
        return 0
    }

    private fun generateToFiles(
        generatorId: String,
        models: List<RenderedModel>,
    ): Int {
        outDir.mkdirs()
        val records =
            models.map { model ->
                val file = File(outDir, model.fileName)
                file.writeText(model.csv)
                println("Wrote ${file.path}")
                ModelRecord(
                    file = file.path,
                    presetName = presetName ?: GENERIC_PRESET_LABEL,
                    decisions = decisions,
                    seed = model.seed,
                )
            }
        if (writeManifest && records.isNotEmpty()) {
            val manifestFile = File(outDir, "manifest.json")
            RunManifest(
                generatorId = generatorId,
                presetName = presetName ?: GENERIC_PRESET_LABEL,
                models = records,
            ).write(manifestFile)
            println("Wrote ${manifestFile.path}")
        }
        return 0
    }
}
