package io.github.cantreproduce.dopler.cli

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant

/** Metadata for one generated model, written to the run manifest. */
@Serializable
data class ModelRecord(
    val file: String,
    val presetName: String,
    val decisions: Int,
    val seed: Long,
)

/**
 * Run-level manifest, written as `manifest.json` next to the generated models.
 * Enough to reproduce a run.
 */
@Serializable
data class RunManifest(
    val generatorId: String,
    val presetName: String,
    val generatedAt: String = Instant.now().toString(),
    val models: List<ModelRecord>,
) {
    fun write(file: File) {
        file.writeText(PRETTY_JSON.encodeToString(serializer(), this))
    }

    companion object {
        private val PRETTY_JSON = Json { prettyPrint = true }

        fun read(file: File): RunManifest? =
            if (file.isFile) {
                Json.decodeFromString(serializer(), file.readText())
            } else {
                null
            }
    }
}
