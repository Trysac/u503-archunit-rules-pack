# Stack

## Used

| Tool | Why |
|---|---|
| Java 21 | Records, switch expressions and text blocks in the code; the library targets Java 21 or later. |
| Maven | Build and test runner; `pom.xml` defines the artifact `io.github.trysac:archunit-rules-pack`. |
| ArchUnit (1.4 or later, below 2) | Imports the class model (`ClassFileImporter`, `JavaClasses`) on which all rules are built. It is the only runtime dependency. |
| JUnit 5 | Example-based tests, including parameterized tests. |
| jqwik | Property-based tests for the layer matcher, the cycle algorithm and the JSON output. |

## Discarded

| Tool | Why not |
|---|---|
| Gradle | Maven is the build tool used by this repository. |
| Hand-written JSON library | The JSON output is a few lines of escaping code; no JSON dependency is added. |
