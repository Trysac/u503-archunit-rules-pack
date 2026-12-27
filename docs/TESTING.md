# Testing

## Running

```sh
mvn test
```

## Test classes

All test classes are in `src/test/java/io/github/trysac/archunit_rules_pack/`.

- `ConfigTest`: package name validation (`Layer.of`), the matching of a package and its sub-packages, the config classes `LayerConfig` and `CleanConfig`, exception codes and message lengths, the simple-name helper, and the cycle algorithm `Checks.components`. It includes jqwik properties for the matcher and for the cycle algorithm compared with a transitive closure.
- `ReportTest`: `RulePack` checks that every rule runs, `assertClean` with its summary, the text report grouping and singular and plural wording, the JSON key order and escaping, a jqwik round-trip property for JSON through a small test-only parser, message shortening, immutability of reports and packs, the pack size limit, and null input.
- `RulesTest`: each rule against the fixture packages, the empty-layer error for missing packages, the cycle and field-injection rules, the violation cap, and a check that the README contains the usage example and that the example runs on a fixture package.

## Fixtures

Fixture packages are in `src/test/java/io/github/trysac/archunit_rules_pack/fixtures/`, one folder per scenario:

- `layers/good`, `layers/bad`, `layers/mixed`: layered compliant, layered violating, and one web-to-persistence violation with two field injections.
- `clean/good`, `clean/bad`: clean rings, compliant and violating. The `bad` package also contains a package cycle between entities and adapters.

## Policy

- Tests use no network and no wall clock.
- Each rule has one compliant fixture that gives no violation and one violating fixture that gives at least one.
