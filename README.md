# DOPLER model generator

Kotlin project around DOPLER decision models.

## Modules

| Module       | Package                                    | Contents                                                                                                                                                                                                                   |
|--------------|--------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `:model`     | `io.github.cantreproduce.dopler.model`     | The type-safe DOPLER model.                                                                                                                                                                                                |
| `:generator` | `io.github.cantreproduce.dopler.generator` | A random model generator.                                                                                                                                                                                                  |
| `:cli`       | `io.github.cantreproduce.dopler.cli`       | CLI: `generate` and `validate` models.                                                                                                                                                                                     
## Build configuration

## Build

```bash
./gradlew build
./gradlew :cli:shadowJar
java -jar cli/build/libs/dopler-cli.jar --help
```
