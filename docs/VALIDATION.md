# Validation evidence

The maintained implementation is checked locally where the editing environment permits it and by the repository's GitHub Actions workflow. Final workflow IDs, exact tested commits and outcomes are recorded after the remote checks finish.

Preservation verification compares all archived byte counts and SHA-256 hashes against `original-artifacts-manifest.json`. Historical build products are not used as maintained runtime artifacts.

## Local result — 2026-12-30

Local verification: Maven clean verify succeeded with OpenJDK 21.0.13.1 and Maven 3.9.11. The packaged deterministic demo also ran successfully. The local environment required its trusted proxy certificate and a complete JDK; those machine-specific settings are not part of the project. See the JUnit report and final CI runs for the exact discovered test count.

## Completed remote validation

[GitHub Actions run 52804859624](https://github.com/TheTechGuy-PH4/CS320/actions/runs/52804859624) passed on both Linux and Windows against maintained commit `687820512f161f860c406f058088979563253eb9`. Original byte preservation, build and behavioral checks passed on both platforms.

JUnit discovered and passed **28 tests**, with zero failures, errors or skips. The packaged demonstration also ran on both platforms. This is a count of executed tests, not a claim of complete coverage or production certification.

The initial Windows inventory comparison failed because native path separators differed from the manifest. The script was corrected to use POSIX-form paths; no archived file bytes were changed. Follow-up documentation-only commits retain the validated application source.
