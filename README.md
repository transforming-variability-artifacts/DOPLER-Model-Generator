# DOPLER model generator, parser and writer

Kotlin project around DOPLER decision models (CSV/JSON).

## Modules

| Module       | Package                                    | Contents                                                                                                                                                                                                                   |
|--------------|--------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `:model`     | `io.github.cantreproduce.dopler.model`     | The type-safe DOPLER model.                                                                                                                                                                                                |
| `:parser`    | `io.github.cantreproduce.dopler.parser`    | ANTLR-based parser for DOPLER model CSV/JSON, CSV/JSON writers. Grammar derived from [TraVarT-DOPLER-Analysis](https://github.com/transforming-variability-artifacts/TraVarT-DOPLER-Analysis) with some fixes and changes. |
| `:generator` | `io.github.cantreproduce.dopler.generator` | A random model generator.                                                                                                                                                                                                  |
| `:cli`       | `io.github.cantreproduce.dopler.cli`       | CLI: `generate` and `validate` models.                                                                                                                                                                                     |
| `:benchmark` | `io.github.cantreproduce.dopler.benchmark` | JMH parser benchmarks + memory/scale over (sizes × complexity × CSV/JSON).                                                                                                                                                 |

## Build configuration

## Build

```bash
./gradlew build
./gradlew :cli:shadowJar
java -jar cli/build/libs/dopler-cli.jar --help

./gradlew :benchmark:jmh
```

## Quick start

```kotlin
val result = DoplerModelParser.parse(text)   // CSV or JSON, auto-detected
when (result) {
    is ParsedModel -> CsvModelWriter.write(result.model)
    is ParseFailure -> result.diagnostics.forEach(::println)
}
```

ValueRestrictionAction in Actions.kt?