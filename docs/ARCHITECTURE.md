# Architecture

Odyssey is organized into layers, each with a single responsibility. The payoff: an
end-to-end test reads as plain business intent, and any one kind of change — a route, a
payload field, an assertion rule — lands in exactly one place.

```
Journey  ──uses──▶  Steps  ──calls──▶  Client  ──HTTP──▶  API
   │                  │
   └── threads ──▶  JourneyContext  ◀── reads/writes ── Steps
                    (+ JourneyDataBuilder for inputs)
```

## The layers

### 1. Client — HTTP only
`src/main/java/.../clients/`

A client builds a request, sends it, and returns the raw `Response`. **No assertions, no
business logic, no state.** Every public method is annotated `@Step` so it shows up in the
Allure report, and every call routes through `BaseApiClient.given()` for a shared, thread-safe
request spec.

```java
@Step("GET /carts/{cartId} — get cart by id")
public Response getCartById(int cartId, String token) {
    return authed(token).pathParam("cartId", cartId)
            .when().get(ApiPaths.CART_BY_ID)
            .then().extract().response();
}
```

Auth is a **method parameter**, never baked into the spec — that's what lets a test pass an
invalid token for a negative case, or run two journeys as different users in parallel.

### 2. Steps — business logic
`src/test/java/.../steps/`

A step is a **verb**: "authenticate", "create a cart", "replace cart items". It calls one or
more clients, asserts success immediately, and writes results back to the `JourneyContext`.
Steps are grouped by domain (`UserSteps`, `ProductSteps`, `CartSteps`).

The contract every step follows:

1. Make the API call(s).
2. Assert success right away — no silent failures.
3. Write results to the context so later steps can read them.

```java
@Step("CartSteps: replace cart items")
public CartResponse replaceCartItems(JourneyContext ctx, List<CartItemRequest> items) {
    UpdateCartRequest request = UpdateCartRequest.builder().merge(false).products(items).build();
    Response response = cartClient.updateCart(ctx.getCartId(), request, ctx.getAuthToken());
    ResponseAssertions.assertStatus(response, 200, "Update cart items");
    return response.as(CartResponse.class);
}
```

### 3. Journey — the scenario
`src/test/java/.../journeys/`

A journey composes steps into a full user flow. It holds no HTTP code and few raw assertions —
it reads top-to-bottom as the feature's spec. Each journey extends `BaseJourneyTest`, which
provides a fresh context, wired steps, and guaranteed cleanup.

### 4. JourneyContext + JourneyDataBuilder — state and inputs
`src/test/java/.../context/`, `.../data/`

`JourneyContext` is the single state carrier for one run: the auth token, the user id, the
cart id, the leased account, and the ids of resources to clean up. Step methods write to it;
later steps and the test read from it.

`JourneyDataBuilder` produces the **inputs** — request data seeded by the journey id, so a run
is reproducible while parallel journeys never collide. Request payloads are built at the call
site and passed in; they are deliberately **not** stored in the context.

## Supporting pieces

| Component | Role |
| --- | --- |
| `ConfigManager` | Singleton config with `system property > env var > properties file` resolution. |
| `AuthManager` | Orchestrates login (client → assert → parsed result); the auth analogue of a Step. |
| `AccountPool` / `TestAccount` | A thread-safe pool of pre-seeded login accounts. Each journey leases one so parallel runs act as different users; cleanup returns it. |
| `BaseApiClient` | Builds the shared REST Assured spec (base URL, JSON, Allure filter, debug logging). |
| `ResponseAssertions` | Status/field helpers that print the response body on failure. |
| `ApiPaths` | Every route as a constant — one place to update when the backend renames a path. |
| `TestDataFactory` | Loads JSON request templates from the classpath and overrides only unique fields. |

## Two base classes, two testing styles

- **`BaseTest`** — for single-endpoint tests. One shared suite token; fast, focused checks of
  status codes, schemas, and edge cases.
- **`BaseJourneyTest`** — for end-to-end journeys. A fresh `JourneyContext` per method, wired
  step instances, a leased account, and `JourneyCleanup` in `@AfterMethod(alwaysRun = true)`.

## Parallel execution

The journeys suite runs `parallel="classes"`. The safety model:

- **No shared mutable state** between journeys — everything lives in each test's own
  `JourneyContext`.
- **Class-level (not method-level) parallelism**, because `BaseJourneyTest` keeps per-test
  state in instance fields; class-level parallelism gives each running class its own thread.
- **Leased identities** — each journey leases its own account from `AccountPool`, so two
  journeys never mutate the same user's data at once. Keep `thread-count` ≤ the pool size.

## The `wireValue()` enum convention

Enums map a type-safe Java constant to the exact string the API expects:

```java
public enum SortOrder {
    ASC("asc"), DESC("desc");
    private final String wire;
    SortOrder(String wire) { this.wire = wire; }
    public String wireValue() { return wire; }
}
```

Tests reference `SortOrder.ASC`; the client serializes `"asc"`. The compiler prevents typos,
and the wire format stays in one place.

## Why JSON-schema checks *and* field assertions

Single-endpoint tests do both: a schema check (`matchesJsonSchemaInClasspath`) pins the whole
response **shape** (a contract that catches accidental breaking changes), while AssertJ pins
the specific **values** a given test cares about. They're complementary — shape vs. semantics.
