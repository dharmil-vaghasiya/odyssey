# Getting started

This guide takes you from a fresh clone to a passing suite and an Allure report.

## 1. Prerequisites

- **JDK 25+** — `java -version` should report 25 or newer.
- **Maven** — optional. A wrapper (`./mvnw`) is committed, so you don't need a system Maven.
- Network access to `https://dummyjson.com` (the sample API).

No API keys, accounts, or local services are required.

## 2. Run the tests

```bash
# Full suite (single-endpoint tests + every journey) against staging config
./mvnw test -Denv=staging
```

Or use the Makefile shortcuts:

```bash
make smoke         # a fast subset — one check per surface + the core journey
make journey       # all end-to-end journeys
make regression    # everything (the default suite)
make j01           # one journey by id (see .journey-map)
```

### Choosing an environment

`-Denv` selects which `src/test/resources/config/<env>.properties` file loads:

```bash
./mvnw test -Denv=dev        # DEBUG logging (full request/response dumps)
./mvnw test -Denv=staging    # INFO logging (what CI uses)
./mvnw test -Denv=prod       # WARN logging
```

All three point at the same demo API here; in a real project they'd target different
deployments.

### Running one class or method

```bash
./mvnw test -Dtest=J01_ShoppingHappyPathTest
./mvnw test -Dtest=GetUserByIdTest#getUserById_unknownId_returns404
```

### Running by group

Tests are tagged with TestNG groups (`smoke`, `regression`, `journey`, plus per-domain tags
like `users`, `products`, `auth`). The suite XML files under
`src/test/resources/testng/` select groups; copy one to make your own slice.

## 3. View the Allure report

```bash
make report        # builds the HTML report and prints its path
# or serve it in a browser:
make serve
```

The report opens at `target/site/allure-maven-plugin/index.html`. It shows each journey as a
tree of `@Step`s, with the actual HTTP request and response attached to every call — so a
failure is diagnosable straight from the report.

> Opening `index.html` directly via `file://` shows a blank page (the report fetches data
> with JavaScript). Use `make serve`, or serve the folder over HTTP:
> `cd target/site/allure-maven-plugin && python3 -m http.server 8080`.

## 4. Configuration & secrets

`ConfigManager` resolves every key in this order (first hit wins):

1. JVM system property — `-Dbase.url=...`
2. Environment variable — `BASE_URL`, `LOG_LEVEL` (dots/hyphens → underscores, upper-cased)
3. The `<env>.properties` file

This is how CI injects secrets without committing them: set an environment variable and it
overrides the file. Never put real credentials in the checked-in properties files — keep
those in `*.local.properties` (git-ignored) or the environment.

## 5. Troubleshooting

| Symptom | Likely cause / fix |
| --- | --- |
| `Required configuration key 'base.url' is not set` | Wrong `-Denv`, or the key is missing from that env's properties file. |
| `@Step` names don't appear in the report | The AspectJ weaver agent didn't load — it's wired in `pom.xml`'s Surefire config; run via Maven, not a bare IDE runner. |
| `NoAvailableAccountException` | More parallel journeys than pooled accounts. Add rows to `AccountPool.CATALOG` or lower `thread-count` in the suite XML. |
| Blank Allure page | You opened `index.html` over `file://` — serve it over HTTP instead. |
| Lombok methods "not found" in the IDE | Enable annotation processing and install the Lombok plugin for your IDE. |
