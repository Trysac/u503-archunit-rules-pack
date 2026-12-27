# archunit-rules-pack

Ready ArchUnit rules for layered and clean architecture, configured with package names, with a violation report in text and JSON.

## Problem

Teams rewrite the same ArchUnit rules for each project and get long failure text. This library provides named rules for layered and clean architecture, configured with package names, and a report that groups violations by rule id.

## Install

The package is not published to a registry, so install it from the repository:

```
git clone https://github.com/Trysac/u503-archunit-rules-pack.git
cd u503-archunit-rules-pack
mvn -q install -DskipTests
```

Then add the dependency to your project. ArchUnit (version 1.4 or later, below 2) is brought in transitively:

```xml
<dependency>
  <groupId>io.github.trysac</groupId>
  <artifactId>archunit-rules-pack</artifactId>
  <version>0.1.0</version>
  <scope>test</scope>
</dependency>
```

## Usage

```java
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import io.github.trysac.archunit_rules_pack.*;

JavaClasses classes = new ClassFileImporter().importPackages("com.example");
LayerConfig config = new LayerConfig("com.example.web", "com.example.service", "com.example.persistence");
RulePack pack = LayeredRules.of(config).and(CommonRules.noFieldInjection());
ViolationReport report = pack.check(classes);
System.out.println(report.toText());
report.assertClean();
```

The package names are placeholders. The tests in `ReportTest` and `RulesTest` run the same calls against the fixture packages of this repository.

A package name also covers its sub-packages. A package that matches no class throws `EmptyLayerException`, for example `layer 'service' matches no classes`, so a wrong name never passes silently.

## Public API

| Type | Role |
|---|---|
| `LayerConfig(web, service, persistence)` | Validated package names of the layered rules. |
| `CleanConfig(entities, usecases, adapters, frameworks)` | Validated package names of the four clean rings. |
| `LayeredRules.of(LayerConfig)` | Pack with four rules that keep the layers in order. |
| `CleanRules.of(CleanConfig)` | Pack with the rule `clean.inward-only`. |
| `CommonRules.noCycles(rootPackage)`, `CommonRules.noFieldInjection()`, `CommonRules.of(rootPackage)` | Rules that apply to any architecture. |
| `RulePack.of(...)`, `.and(...)`, `.check(JavaClasses)` | Ordered rules; `check` runs all of them and does not stop at the first failure. |
| `ViolationReport` | `toText()`, `toJson()`, `countsByRule()`, `isClean()`, `assertClean()`. |

### Rules

| Rule id | Meaning |
|---|---|
| `layers.web-persistence` | web must not depend on persistence |
| `layers.service-web` | service must not depend on web |
| `layers.persistence-web` | persistence must not depend on web |
| `layers.persistence-service` | persistence must not depend on service |
| `clean.inward-only` | dependencies only point inwards through entities, usecases, adapters, frameworks |
| `common.no-cycles` | the direct sub-packages of a root package have no cycles |
| `common.no-field-injection` | no field has an annotation named Autowired or Inject, matched by simple name, so no framework is needed |

A violation is one forbidden dependency between an origin class and a target class. It is reported once per distinct pair of classes, not once per bytecode access.

### Report

- `report.toText()` starts with a summary line such as `3 architecture violations in 2 rules`, then groups by rule id in alphabetical order with the count of each.
- `report.toJson()` is an array of objects with the keys `rule`, `description` and `violations`, in that order.
- `report.assertClean()` throws `AssertionError` with the text report when there is any violation.

### Errors and limits

- `ArchRulesException` (code `config.invalid`) for a blank, invalid or longer-than-500-character package name.
- `ArchRulesException` (code `pack.too-large`) for a pack with more than 1000 rules.
- At most 1000 violations per rule; the rest is replaced by an omission note.
- Violation messages are at most 300 characters; exception messages at most 200.

## Related projects

Hexagonal architecture is not covered here. It is covered by the sister project u1327, which does not repeat these rules.

## Security

See [docs/SECURITY.md](docs/SECURITY.md) for the threat model and the limits of this library.

## How to verify

```
mvn test
```

The tests use no network.

## License

MIT.
