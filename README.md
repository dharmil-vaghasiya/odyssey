# Odyssey

**A reference API test-automation framework — REST Assured · TestNG · Allure · Lombok.**

Odyssey is a ready-to-fork starting point for testing HTTP/JSON APIs. It demonstrates a
clean, layered design — **Journey → Steps → Client** — that keeps end-to-end tests readable
as business specs while the HTTP details stay tucked away in small, reusable pieces. The
sample suite runs against the free, public [DummyJSON](https://dummyjson.com) API, so it
works the moment you clone it: no keys, no setup, no mocks.

> Copy the structure, swap in your own API, and you have a maintainable suite on day one.

---

## Why this exists

Most API test suites rot because assertions, HTTP calls, test data, and orchestration all
pile into the same test methods. Odyssey separates those concerns into layers with one job
each, so a test reads like a story and a backend change touches exactly one place.

```
A journey test reads like this — pure business intent, no HTTP noise:

    userSteps.authenticate(ctx);
    cartSteps.loadMyCart(ctx);
    CartResponse cart = cartSteps.replaceCartItems(ctx, ctx.data().cartItems(2));
    cartSteps.assertCartMatches(cart, items, ctx.getUserId());
```

---

## Stack

| Concern              | Tool                                  |
| -------------------- | ------------------------------------- |
| Language / build     | Java 25, Maven                        |
| HTTP client + DSL    | REST Assured 6                        |
| Test runner          | TestNG 7 (groups, suites, parallel)   |
| Reporting            | Allure 2 (`@Step`, `@Epic`/`@Feature`)|
| JSON (de)serialize   | Jackson                               |
| Assertions           | AssertJ                               |
| Boilerplate removal  | Lombok                                |
| Logging              | SLF4J + Logback                       |
| Test data            | Java Faker + JSON templates           |
| Contract checks      | REST Assured JSON Schema Validator    |
| CI                   | GitHub Actions                        |

---

## Quick start

```bash
# Prereqs: JDK 25+ (Maven optional — a wrapper is included)

# Run the full suite (single-endpoint tests + journeys) against the sample API
./mvnw test -Denv=staging

# Or with the Makefile shortcuts
make smoke          # fast confidence check
make journey        # all end-to-end journeys
make regression     # everything
make j01            # a single journey by id
make report         # build + open the Allure HTML report
```

Everything is green out of the box because the suite targets the live public API.

---

## Reports

`make report` builds an [Allure](https://allurereport.org) HTML report from the run. The
**Overview** summarizes the result at a glance, and **Suites** drills into each journey and
its `@Step`-annotated business steps.

![Allure report overview — 100% passing, 3 test cases](docs/images/allure-overview.png)

![Allure report suites view — journeys J01–J03 with their steps](docs/images/allure-suites.png)

---

## The layered design

```
        ┌──────────────────────────────────────────────┐
        │  Journey test  (J01, J02, J03…)                │  what the user does
        │  reads as a sequence of business steps         │
        └──────────────────────────────────────────────┘
                              │ uses
                              ▼
        ┌──────────────────────────────────────────────┐
        │  JourneyContext  +  JourneyDataBuilder         │  per-run state & data
        │  token, userId, cartId, leased account…        │
        └──────────────────────────────────────────────┘
                              │ threaded through
                              ▼
        ┌──────────────────────────────────────────────┐
        │  Steps  (UserSteps, ProductSteps, CartSteps)   │  business logic:
        │  call client → assert → write back to context  │  verbs, not wrappers
        └──────────────────────────────────────────────┘
                              │ calls
                              ▼
        ┌──────────────────────────────────────────────┐
        │  Clients  (Auth, User, Product, Cart)          │  HTTP only —
        │  build request, send, return Response          │  no logic, no asserts
        └──────────────────────────────────────────────┘
                              │ over
                              ▼
        ┌──────────────────────────────────────────────┐
        │              The API under test                │
        └──────────────────────────────────────────────┘
```

Each layer has exactly one responsibility — see [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
for the full rationale and the rules that keep it clean.

---

## Project structure

```
odyssey/
├── pom.xml                      # dependencies, plugins, Lombok + Allure wiring
├── Makefile                     # smoke / journey / regression / report shortcuts
├── .journey-map                 # short id → journey class (for `make jNN`)
├── .github/workflows/ci.yml     # compile + run journeys + publish Allure report
│
├── src/main/java/com/example/odyssey/
│   ├── clients/                 # BaseApiClient + one client per resource (HTTP only)
│   ├── config/                  # ConfigManager (system prop > env var > properties)
│   ├── enums/                   # Environment, SortOrder (the wireValue() convention)
│   ├── models/                  # request/ + response/ DTOs (Lombok + Jackson)
│   └── utils/                   # ApiPaths (all routes), TestDataFactory (JSON templates)
│
├── src/main/resources/
│   └── logback.xml              # log levels driven by config
│
└── src/test/java/com/example/odyssey/
    ├── auth/                    # AuthManager (login orchestration)
    ├── base/                    # BaseTest (single-endpoint) + BaseJourneyTest (E2E)
    ├── context/                 # JourneyContext (state) + JourneyCleanup (teardown)
    ├── data/                    # JourneyDataBuilder (per-journey, seeded test data)
    ├── registry/                # AccountPool + TestAccount (leased, parallel-safe fixtures)
    ├── steps/                   # the business-logic layer, grouped by domain
    ├── utils/                   # ResponseAssertions (rich failure messages)
    ├── journeys/                # J01…J03 end-to-end flows
    └── tests/                   # single-endpoint tests (auth, user, product)

    src/test/resources/
    ├── config/{dev,staging,prod}.properties   # per-environment settings
    ├── schemas/                 # JSON Schemas for contract checks
    ├── testdata/                # JSON request templates
    └── testng/                  # suite definitions (smoke, regression, journeys, j01)
```

---

## Two styles of test, on purpose

| | **Single-endpoint tests** (`tests/`) | **Journey tests** (`journeys/`) |
| --- | --- | --- |
| Extends | `BaseTest` | `BaseJourneyTest` |
| Scope | one endpoint, one behavior | a full multi-step user flow |
| Auth | one shared suite token | a leased account per journey |
| Use for | status codes, schemas, edge/negative cases | "does the whole feature work end to end" |
| Example | `GET /users/{id}` returns 404 for unknown id | authenticate → browse → create cart → verify |

---

## Make it your own

1. **Rename** the package `com.example.odyssey` and the Maven `groupId`/`artifactId` to yours.
2. **Point** `src/test/resources/config/*.properties` at your API (`base.url`).
3. **Replace** the auth flow in `AuthManager` + `AuthClient` with yours, and seed
   `AccountPool` with real test credentials (or delete it if your auth mints tokens freely).
4. **Model** your resources under `models/`, add routes to `ApiPaths`, write a `Client`.
5. **Write** `Steps` for the business actions, then compose them into a `Journey`.

The step-by-step tutorial is in [`docs/WRITING_A_JOURNEY.md`](docs/WRITING_A_JOURNEY.md).

---

## How the sample maps to a real product

The DummyJSON domain was chosen because it mirrors a real app's shape closely enough to be
instructive:

| Sample (DummyJSON)            | Real-world analogue                        |
| ----------------------------- | ------------------------------------------ |
| `POST /auth/login` → token    | OAuth / Firebase / session bearer token    |
| `GET /auth/me`, `/users/{id}` | the signed-in user's profile               |
| `GET /products` (catalog)     | SKUs / plans / a product catalog           |
| `POST /carts/add` (+ items)   | an order / subscription with attached items|
| Pre-seeded login accounts     | fixtures that must exist server-side       |

---

## Documentation

- [`docs/GETTING_STARTED.md`](docs/GETTING_STARTED.md) — install, run, view reports, troubleshoot.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — every layer, the rules, and the why.
- [`docs/WRITING_A_JOURNEY.md`](docs/WRITING_A_JOURNEY.md) — add a new domain + journey end to end.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — conventions and how to propose changes.

## License

[MIT](LICENSE) — use it, fork it, ship it.
