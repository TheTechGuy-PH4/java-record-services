# Java Contact, Task & Appointment Services

A small **Java 21 service library** for creating validated contacts, tasks and appointments, changing supported fields, and deleting records by ID. It maintains Phillip Hogan's undergraduate **CS320 — Software Test, Automation and Quality Assurance** project at Southern New Hampshire University.

The focus is **correct behavior and useful tests**. Records live in memory; this is not a web application, database service, multi-user scheduler or production contact manager.

## Build, test and run

Requirements: JDK 21 and Maven 3.9 or later. Python 3 is needed only to verify the preserved original files.

```bash
mvn --batch-mode clean verify
java -jar target/java-record-services-1.0.0.jar
python3 scripts/audit_originals.py
```

Maven builds the executable demonstration and runs the JUnit Jupiter suite. The same commands are used by Linux and Windows CI. The demonstration uses fictional contact information and a fixed, explicitly labeled clock so its example does not expire as calendar time changes.

See the actual [packaged demonstration output](docs/examples/service-demo.txt), captured from the maintained build.

## What the services guarantee

| Record | Fields and behavior |
|---|---|
| Contact | Immutable ID up to 10 characters; first/last names up to 10; exactly 10 ASCII phone digits; address up to 30 |
| Task | Immutable ID up to 10 characters; name up to 20; description up to 50 |
| Appointment | Immutable ID up to 10 characters; non-past date when created or changed; description up to 50 |

All text fields must be non-null and contain non-whitespace content. This intentionally tightens the original empty-string behavior. IDs are case-sensitive. Duplicate valid IDs return `false` rather than creating a second record. Missing-record updates or deletions also return `false`; invalid field values throw `IllegalArgumentException` before changing the stored value.

Contacts support updates to all non-ID fields. Tasks support name and description updates. The appointment service supports add/delete/read, matching the original service scope. Entity-level appointment changes are validated, but returned entities are copies: changing one does not change the stored service record.

## Why these changes matter

The original services tested object identity rather than the record ID, so two different objects with the same ID could be added. The maintained services use private ID-keyed maps, derive their sizes from stored records, and return independent copies. Tests inspect actual stored values after changes rather than checking a success flag alone.

Appointment validation accepts an injectable `Clock`. Production constructors use the current UTC clock; tests use a fixed clock for precise before/at/after boundaries. Mutable `Date` inputs and outputs are copied. An existing appointment can still be read after its scheduled time; reading does not re-create it as a new appointment.

## Explore the repository

| Path | Contents |
|---|---|
| `src/main/java/com/example/` | Records, validation, services and deterministic demo |
| `src/test/java/com/example/` | One JUnit Jupiter suite with boundary, mutation and service-state checks |
| `archive/coursework/` | All 30 original files, including original tests, Maven configuration and compiled classes |

[Audit findings](docs/AUDIT_FINDINGS.md) · [Validation](docs/VALIDATION.md) · [Class-to-maintained changes](docs/CLASS_TO_MAINTAINED_CHANGES.md)

The original mixed JUnit 4/5 tests remain historical artifacts. Maintained Maven uses one explicit test engine and fails if no tests are discovered. The package name and familiar method names are retained; `getAddress()` corrects the old spelling while a deprecated `getAddres()` compatibility alias remains. Services are intended for a single process and are not synchronized for concurrent callers. All data disappears when the process exits.

Verified on Linux and Windows: [passing GitHub Actions run](https://github.com/TheTechGuy-PH4/CS320/actions/runs/52804859624).
