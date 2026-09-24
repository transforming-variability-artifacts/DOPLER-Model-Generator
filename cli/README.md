# DOPLER Generator CLI

## Build & run

```bash
# fat jar
./gradlew :cli:shadowJar
java -jar cli/build/libs/dopler-cli.jar --help

# During development
./gradlew :cli:run --args="--help"
```

## Usage

```
java -jar dopler-cli.jar generate [-g id] [-p preset] [-n decisions] [-o dir]
                          (-s seeds | -c count [-b seed-base] [-r]) [--stdout] [--[no-]manifest]
```

- `-s, --seeds 1,7,42` - explicit seed list.
- `-c, --count 10` - 10 models, seeds are `seedBase .. seedBase+9` by default.
- `-b, --seed-base` - first seed for `--count` runs, also seeds the RNG used to pick random seeds
  with `--random-seeds`, so that combination is fully deterministic/reproducible.
- `-r, --random-seeds` - with `--count`: draw `count` random seeds (from a RNG seeded by `--seed-base`).
- Without `-s`/`-c`: one model with a random seed is generated.
- `-p, --preset` - one of the generator's `builtInPresets` names (case-insensitive), default is the
  generator's first preset ("Default" for v2).
- `-n, --decisions` - decisions per model (default 100).
- `-o, --out` - output directory (default `models`).
- `--stdout` - print CSVs to stdout instead of writing files (no manifest).
- `--no-manifest` - skip writing `manifest.json`.

The manifest contains file path, preset name, decisions, and seed per model.

## Validate

```
java -jar dopler-cli.jar validate [--roundtrip] <files>...
```

Parses each model file (CSV or JSON, auto-detected) with the parser module and reports:

- `OK (n decisions)` plus any warnings
- `FAILED` plus errors
- `UNREADABLE` for files that cannot be read

With `--roundtrip`, every successfully parsed model is additionally written CSV, re-parsed, and compared structurally.

Files with duplicate decision ids fail to parse by design.

Exit code is 1 if any file failed or mismatched, 0 otherwise.
