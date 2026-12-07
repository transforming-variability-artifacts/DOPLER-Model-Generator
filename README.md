# DOPLER model generator

Kotlin project around DOPLER decision models.

**Parameters of the model generator**, grouped by what they shape, with their values in the three built-in presets.
Kind **R**: set per run on the command line; **C**: field of the generator configuration, set through a preset; **K**: constant in the generator code; **–**: the remainder of the other fractions.
Where only the *Default* column is filled, the value holds for all presets.

| Parameter | Kind | Default | All kinds | Stress test |
|---|:-:|:-:|:-:|:-:|
| ***Model*** | | | | |
| Number of decisions *n* | R | per run | | |
| Seed | R | per run | | |
| Fraction of number decisions | C | 0.20 | 0.20 | 0.25 |
| Fraction of enumeration decisions | C | 0.30 | 0.25 | 0.30 |
| Fraction of string decisions | C | 0 | 0.20 | 0.05 |
| Fraction of Boolean decisions | – | 0.50 | 0.35 | 0.40 |
| ***Enumeration decisions*** | | | | |
| Maximum number of literals | C | 4 | 4 | 4 |
| Number of literals | K | uniform in 2, …, maximum | | |
| Probability of cardinality 1:1 | K | 0.8 | | |
| Otherwise cardinality 1:*k* | K | *k* uniform in 2, …, number of literals | | |
| ***Number decisions*** | | | | |
| Fraction of number decisions without range | C | 0 | 0 | 0 |
| Lower bound of the range | C | 0 | 0 | 0 |
| Width of the range | C | uniform in [50, 100] | | |
| ***String decisions*** | | | | |
| Values used in conditions and enforce actions | K | `Value1`, `Value2`, `Value3` | | |
| ***Visibility conditions*** | | | | |
| Visibility of *D*₁ | K | *true* | | |
| Weight of the constant *true* | C | 15 | | |
| Weights of literal, Boolean, comparison, string, complex | C | 25, 20, 15, 10, 10 | | |
| ***Conditions (visibility and rules)*** | | | | |
| Referenced decision | K | one of the 10 most recent with prob. 0.7, else uniform | | |
| Negation of a literal, Boolean, or string condition | K | 0.2 | | |
| Comparison of a number decision | K | > or < (0.5 each), threshold inside the range | | |
| Leaves of a complex condition | K | 2–4; literal, Boolean, or comparison, uniformly | | |
| Connective between leaves | K | ∧ or ∨ (0.5 each) | | |
| Negation of a complex condition | K | 0.3 | | |
| ***Rules*** | | | | |
| Mean number of rules per decision | C | 1.0 | 1.5 | 3.0 |
| Maximum number of rules per decision | C | 4 | 4 | 6 |
| Rules of *D*₁ | K | none | | |
| Weights of literal, Boolean, comparison, string, complex | C | 35, 20, 15, 10, 12 | | |
| Fraction of rules with contradictory condition | C | 0 | 0 | 0.25 |
| Form of a contradictory condition | K | *x* ∧ ¬*x* or *x* > *k* ∧ *x* < *k* | | |
| ***Actions*** | | | | |
| Actions per rule | K | 1 or 2 (0.5 each) | | |
| Target is the rule's own decision | K | 0.6, else a later decision, uniformly | | |
| Attempts to find an unused target in a rule | K | 3, then the action is dropped | | |
| Boolean enforce sets *true* | K | 0.85 for the first enforce of a decision | | |
| Enumeration action enforces a literal | K | 0.55 if none is enforced yet, else disallow | | |
| Enforced number | K | inside the range, the same in all rules | | |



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
