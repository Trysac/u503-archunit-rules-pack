# Security notes

## Threat model

`io.github.trysac:archunit-rules-pack` is a library without network access, file writes or process execution. It reads the class model that ArchUnit has already imported and returns text or JSON.

### Defended

- Invalid configuration: package names are checked for length (1 to 500 characters) and for Java package syntax, and an invalid value throws `ArchRulesException` with code `config.invalid`.
- Silent misconfiguration: a package that matches no class throws `EmptyLayerException`, so a wrong name does not pass.
- Resource size: at most 1000 rules per pack and at most 1000 violations per rule; messages are shortened to 300 characters.
- Output injection in JSON: quotes, backslashes and control characters are escaped by `ViolationReport`, and a test parses the output back.
- Deserialization: the library does not deserialize any data.

### Not defended

- Hostile class files: the library trusts the class model produced by ArchUnit's `ClassFileImporter`. It does not validate bytecode.
- Output consumers: the text and JSON reports are not sanitized for display in a terminal or a web page.
- Regex cost: package names are matched with a fixed pattern, but very long input up to the 500-character limit is not separately measured.
- Field injection detection is by simple name only. An annotation with the same name from another library is reported, and an injection through a constructor or a setter is not detected.
- Dependency supply chain: this document does not cover the build pipeline or the scanning of dependencies.

## Publishing

The package is not published to a registry. Releases are git tags.

To report a vulnerability, contact the repository owner through the GitHub repository.
