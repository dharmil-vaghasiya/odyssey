# Contributing

Thanks for your interest in Odyssey! This project is a **reference** framework — its value is
in being clean and easy to copy, so contributions are held to that bar.

## Getting set up

```bash
git clone <your-fork-url>
cd odyssey
./mvnw test -Denv=staging      # should be green out of the box
```

Requires JDK 25+. Maven is bundled via the wrapper (`./mvnw`).

## Ground rules (the layering)

The whole point of this repo is the layered design. Please keep it intact:

- **Clients** make HTTP calls only — no assertions, no business logic, no state. Annotate
  public methods with `@Step`. Take the auth token as a parameter.
- **Steps** hold business logic: call clients, assert immediately, read/write `JourneyContext`.
- **Journeys** read as business steps — no raw HTTP, minimal inline assertions.
- **Routes** live in `ApiPaths`; **response models** carry
  `@JsonIgnoreProperties(ignoreUnknown = true)`.
- Per-run unique data comes from `JourneyDataBuilder`; static templates from `TestDataFactory`.

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) and
[`docs/WRITING_A_JOURNEY.md`](docs/WRITING_A_JOURNEY.md) for the full conventions.

## Style

- Match the surrounding code: naming, Javadoc density, and import ordering.
- Prefer small, single-purpose methods and descriptive `@Step` text — it becomes the report.
- Keep Javadoc focused on the *why*, not a restatement of the code.

## Before you open a PR

1. `./mvnw -B compile test-compile` — compiles cleanly.
2. `./mvnw test -Denv=staging` — the full suite passes.
3. New behavior is covered by a test (a single-endpoint test, a journey, or both).
4. New tests carry sensible TestNG groups (`journey`, `smoke`, `regression`, a domain tag).
5. Public types and non-obvious logic have brief Javadoc.

## Commit & PR

- Write clear, present-tense commit messages ("add post client", not "added").
- Describe what changed and why in the PR; link any related issue.
- The CI workflow compiles and runs the journeys on every PR — keep it green.

## Reporting issues

Open an issue with: what you expected, what happened, the command you ran, and the relevant
log/Allure snippet. Minimal repros are gold.
