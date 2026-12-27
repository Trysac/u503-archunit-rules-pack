# Evaluate rules on the ArchUnit class model and report one violation per class pair

Status: accepted (generated, pending human review)

## Context

Teams rewrite the same ArchUnit rules and get long failure text from ArchUnit's own rule evaluation, which reports one line per bytecode access. We need named rules for layered and clean architecture that are configured with package names, fail on a wrong package name, and produce grouped reports in text and JSON.

## Decision

Rules are evaluated directly over ArchUnit's imported JavaClasses by walking the direct dependencies of each class, instead of building ArchRule instances and parsing their failure text. Each rule has a stable id and returns sorted, de-duplicated messages, one per pair of origin and target class. A ViolationReport groups them by rule id. Layers are package names including sub-packages, and every layer a rule needs must match at least one class or EmptyLayerException is thrown. Package cycles are computed on the graph of direct sub-packages of a root package. Field injection is matched by the simple name of the annotation.

## Consequences

Violation counts are stable and independent of the number of bytecode accesses. Reports and messages are fully under our control and testable without parsing ArchUnit text. The library depends only on ArchUnit's domain classes, not on its rule DSL. Users cannot pass these rules to ArchUnit's own ArchRule.check, and new rule kinds need code here. The graph algorithm is property-tested against a simple transitive closure.
