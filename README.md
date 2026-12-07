# DOPLER model generator

Kotlin project around DOPLER decision models.

**Parameters of the model generator**, grouped by what they shape, with their values in the three built-in presets.
Kind **R**: set per run on the command line; **C**: field of the generator configuration, set through a preset; **K**: constant in the generator code; **–**: the remainder of the other fractions.
Values that hold for all presets span the three columns.

<table>
<thead>
<tr><th align="left">Parameter</th><th>Kind</th><th>Default</th><th>All kinds</th><th>Stress test</th></tr>
</thead>
<tbody>
<tr><td colspan="5"><b><i>Model</i></b></td></tr>
<tr><td>Number of decisions <i>n</i></td><td align="center">R</td><td colspan="3" align="center">per run</td></tr>
<tr><td>Seed</td><td align="center">R</td><td colspan="3" align="center">per run</td></tr>
<tr><td>Fraction of number decisions</td><td align="center">C</td><td align="center">0.20</td><td align="center">0.20</td><td align="center">0.25</td></tr>
<tr><td>Fraction of enumeration decisions</td><td align="center">C</td><td align="center">0.30</td><td align="center">0.25</td><td align="center">0.30</td></tr>
<tr><td>Fraction of string decisions</td><td align="center">C</td><td align="center">0</td><td align="center">0.20</td><td align="center">0.05</td></tr>
<tr><td>Fraction of Boolean decisions</td><td align="center">–</td><td align="center">0.50</td><td align="center">0.35</td><td align="center">0.40</td></tr>

<tr><td colspan="5"><b><i>Enumeration decisions</i></b></td></tr>
<tr><td>Maximum number of literals</td><td align="center">C</td><td align="center">4</td><td align="center">4</td><td align="center">4</td></tr>
<tr><td>Number of literals</td><td align="center">K</td><td colspan="3" align="center">uniform in 2, …, maximum</td></tr>
<tr><td>Probability of cardinality 1:1</td><td align="center">K</td><td colspan="3" align="center">0.8</td></tr>
<tr><td>Otherwise cardinality 1:<i>k</i></td><td align="center">K</td><td colspan="3" align="center"><i>k</i> uniform in 2, …, number of literals</td></tr>

<tr><td colspan="5"><b><i>Number decisions</i></b></td></tr>
<tr><td>Fraction of number decisions without range</td><td align="center">C</td><td align="center">0</td><td align="center">0</td><td align="center">0</td></tr>
<tr><td>Lower bound of the range</td><td align="center">C</td><td align="center">0</td><td align="center">0</td><td align="center">0</td></tr>
<tr><td>Width of the range</td><td align="center">C</td><td colspan="3" align="center">uniform in [50, 100]</td></tr>

<tr><td colspan="5"><b><i>String decisions</i></b></td></tr>
<tr><td>Values used in conditions and enforce actions</td><td align="center">K</td><td colspan="3" align="center"><code>Value1</code>, <code>Value2</code>, <code>Value3</code></td></tr>

<tr><td colspan="5"><b><i>Visibility conditions</i></b></td></tr>
<tr><td>Visibility of <i>D</i><sub>1</sub></td><td align="center">K</td><td colspan="3" align="center"><i>true</i></td></tr>
<tr><td>Weight of the constant <i>true</i></td><td align="center">C</td><td colspan="3" align="center">15</td></tr>
<tr><td>Weights of literal, Boolean, comparison, string, complex</td><td align="center">C</td><td colspan="3" align="center">25, 20, 15, 10, 10</td></tr>

<tr><td colspan="5"><b><i>Conditions (visibility and rules)</i></b></td></tr>
<tr><td>Referenced decision</td><td align="center">K</td><td colspan="3" align="center">one of the 10 most recent with prob. 0.7, else uniform</td></tr>
<tr><td>Negation of a literal, Boolean, or string condition</td><td align="center">K</td><td colspan="3" align="center">0.2</td></tr>
<tr><td>Comparison of a number decision</td><td align="center">K</td><td colspan="3" align="center">&gt; or &lt; (0.5 each), threshold inside the range</td></tr>
<tr><td>Leaves of a complex condition</td><td align="center">K</td><td colspan="3" align="center">2–4; literal, Boolean, or comparison, uniformly</td></tr>
<tr><td>Connective between leaves</td><td align="center">K</td><td colspan="3" align="center">∧ or ∨ (0.5 each)</td></tr>
<tr><td>Negation of a complex condition</td><td align="center">K</td><td colspan="3" align="center">0.3</td></tr>

<tr><td colspan="5"><b><i>Rules</i></b></td></tr>
<tr><td>Mean number of rules per decision</td><td align="center">C</td><td align="center">1.0</td><td align="center">1.5</td><td align="center">3.0</td></tr>
<tr><td>Maximum number of rules per decision</td><td align="center">C</td><td align="center">4</td><td align="center">4</td><td align="center">6</td></tr>
<tr><td>Rules of <i>D</i><sub>1</sub></td><td align="center">K</td><td colspan="3" align="center">none</td></tr>
<tr><td>Weights of literal, Boolean, comparison, string, complex</td><td align="center">C</td><td colspan="3" align="center">35, 20, 15, 10, 12</td></tr>
<tr><td>Fraction of rules with contradictory condition</td><td align="center">C</td><td align="center">0</td><td align="center">0</td><td align="center">0.25</td></tr>
<tr><td>Form of a contradictory condition</td><td align="center">K</td><td colspan="3" align="center"><i>x</i> ∧ ¬<i>x</i> or <i>x</i> &gt; <i>k</i> ∧ <i>x</i> &lt; <i>k</i></td></tr>

<tr><td colspan="5"><b><i>Actions</i></b></td></tr>
<tr><td>Actions per rule</td><td align="center">K</td><td colspan="3" align="center">1 or 2 (0.5 each)</td></tr>
<tr><td>Target is the rule's own decision</td><td align="center">K</td><td colspan="3" align="center">0.6, else a later decision, uniformly</td></tr>
<tr><td>Attempts to find an unused target in a rule</td><td align="center">K</td><td colspan="3" align="center">3, then the action is dropped</td></tr>
<tr><td>Boolean enforce sets <i>true</i></td><td align="center">K</td><td colspan="3" align="center">0.85 for the first enforce of a decision</td></tr>
<tr><td>Enumeration action enforces a literal</td><td align="center">K</td><td colspan="3" align="center">0.55 if none is enforced yet, else disallow</td></tr>
<tr><td>Enforced number</td><td align="center">K</td><td colspan="3" align="center">inside the range, the same in all rules</td></tr>
</tbody>
</table>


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
