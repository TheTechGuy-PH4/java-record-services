# Validation evidence

The maintained implementation is checked locally where the editing environment permits it and by the repository's GitHub Actions workflow. Final workflow IDs, exact tested commits and outcomes are recorded after the remote checks finish.

Preservation verification compares all archived byte counts and SHA-256 hashes against `original-artifacts-manifest.json`. Historical build products are not used as maintained runtime artifacts.

## Local result — 2026-12-30

Local verification: Maven clean verify succeeded with OpenJDK 21.0.13.1 and Maven 3.9.11. The packaged deterministic demo also ran successfully. The local environment required its trusted proxy certificate and a complete JDK; those machine-specific settings are not part of the project. See the JUnit report and final CI runs for the exact discovered test count.
