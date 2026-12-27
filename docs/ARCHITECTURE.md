# Architecture

`archunit-rules-pack` is a small library on top of ArchUnit's imported class model (`JavaClasses`). It uses only the Java standard library and ArchUnit.

## Public API

| Type | Role |
|---|---|
| `LayerConfig`, `CleanConfig` | Validated package names of the layers or rings. |
| `LayeredRules`, `CleanRules`, `CommonRules` | Factories that build rules and packs. |
| `ArchitectureRule` | One named rule with an id, a description and `check(JavaClasses)`. |
| `RulePack` | An ordered list of rules; `check` runs all of them. |
| `ViolationReport` | Violations grouped by rule id, as text, as JSON or through `assertClean()`. |
| `ArchRulesException`, `EmptyLayerException` | Typed errors with a stable `code()`. |

## Design

- Rules walk `JavaClass.getDirectDependenciesFromSelf()` and report one violation per distinct pair of origin and target class.
- A layer is a package name plus its sub-packages. Before a rule is evaluated, every layer it needs must match at least one class; otherwise `EmptyLayerException` is thrown.
- Cycles are computed between the direct sub-packages of a root package. `Checks.components` finds groups of packages that reach each other; a test compares it with a transitive closure.
- Field injection is detected by the simple name of the annotation (`Autowired`, `Inject`).
- Violations are sorted, de-duplicated, capped at 1000 per rule, and their messages are shortened to 300 characters.
- Reports and packs are immutable.

## Limits and errors

- Package names: 1 to 500 characters and valid Java package syntax; otherwise `ArchRulesException` with code `config.invalid`.
- A pack holds at most 1000 rules; otherwise `pack.too-large`.
- Exception messages are at most 200 characters.
- There is no logging and no global state.

## Out of scope

A hexagonal preset (see the sister project u1327), code generation, other languages and an IDE plugin.
