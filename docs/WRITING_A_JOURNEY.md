# Writing a new journey

This walkthrough adds a brand-new domain — **Posts** — end to end, then composes a journey
from it. It mirrors exactly how you'd onboard your own API. (DummyJSON really does expose
`/posts`, so you can run this as you go.)

The flow is always the same five moves:

> **route → model → client → step → journey**

---

## 1. Add the routes (`ApiPaths`)

`src/main/java/com/example/odyssey/utils/ApiPaths.java`

```java
// ── Posts ──────────────────────────────────────────────────────────────────
public static final String POSTS         = "/posts";
public static final String POST_BY_ID    = "/posts/{postId}";
public static final String POSTS_ADD     = "/posts/add";
```

Keep every route here — never inline a path string in a client.

## 2. Model the payloads (`models/`)

A response DTO (`models/response/post/PostResponse.java`):

```java
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PostResponse {
    @JsonProperty("id")     private Integer id;
    @JsonProperty("title")  private String title;
    @JsonProperty("body")   private String body;
    @JsonProperty("userId") private Integer userId;
    @JsonProperty("tags")   private List<String> tags;
}
```

A request DTO (`models/request/post/CreatePostRequest.java`) uses `@Builder` and
`@JsonInclude(NON_NULL)` so only the fields you set are serialized — see the existing
`CreateCartRequest` for the pattern.

> Always add `@JsonIgnoreProperties(ignoreUnknown = true)` to responses so the suite survives
> the backend adding new fields.

## 3. Write the client (HTTP only)

`src/main/java/com/example/odyssey/clients/PostClient.java`

```java
public class PostClient extends BaseApiClient {

    @Step("GET /posts/{postId} — get post by id")
    public Response getPostById(int postId, String token) {
        return authed(token).pathParam("postId", postId)
                .when().get(ApiPaths.POST_BY_ID)
                .then().extract().response();
    }

    @Step("POST /posts/add — create post")
    public Response createPost(CreatePostRequest request, String token) {
        return authed(token).body(request)
                .when().post(ApiPaths.POSTS_ADD)
                .then().extract().response();
    }
}
```

No assertions, no logic — just build, send, return.

## 4. Write the steps (business logic)

`src/test/java/com/example/odyssey/steps/PostSteps.java`

```java
public class PostSteps {
    private final PostClient postClient;
    public PostSteps(PostClient postClient) { this.postClient = postClient; }

    @Step("PostSteps: create a post for the current user")
    public PostResponse createPost(JourneyContext ctx, String title, String body) {
        CreatePostRequest request = CreatePostRequest.builder()
                .title(title).body(body).userId(ctx.getUserId()).build();

        Response response = postClient.createPost(request, ctx.getAuthToken());
        ResponseAssertions.assertStatus(response, 201, "Create post");

        PostResponse post = response.as(PostResponse.class);
        assertThat(post.getId()).as("created post id").isNotNull();
        return post;
    }
}
```

Each step: call the client → assert → (optionally) write to context.

## 5. Wire the step into the base class

In `BaseJourneyTest`, add the client + step fields and instantiate them:

```java
protected static PostClient postClient;          // in suiteSetUp(): postClient = new PostClient();
protected PostSteps postSteps;                    // in initJourney(): postSteps = new PostSteps(postClient);
```

## 6. Compose the journey

`src/test/java/com/example/odyssey/journeys/J04_AuthorCreatesPostTest.java`

```java
@Epic("E2E Journeys")
@Feature("J04 - Author Creates Post")
public class J04_AuthorCreatesPostTest extends BaseJourneyTest {

    public J04_AuthorCreatesPostTest() { super("J04"); }

    @Test(groups = {"journey"})
    public void user_authenticates_andCreatesPost() {
        userSteps.authenticate(ctx);
        PostResponse post = postSteps.createPost(ctx, "Hello from Odyssey", "First post body.");
        assertThat(post.getUserId()).isEqualTo(ctx.getUserId());
    }
}
```

## 7. Register and run it

Add it to the journey map for the Makefile shortcut:

```
# .journey-map
j04=J04_AuthorCreatesPostTest
```

Then:

```bash
make j04
# or
./mvnw test -Dtest=J04_AuthorCreatesPostTest -Denv=staging
```

The journeys suite picks it up automatically (it includes the whole `journeys` package by the
`journey` group), and it appears in the Allure report as a tree of your `@Step`s with every
request/response attached.

---

## Conventions checklist

- [ ] Routes live in `ApiPaths`, nowhere else.
- [ ] Response models have `@JsonIgnoreProperties(ignoreUnknown = true)`.
- [ ] Clients are HTTP-only and `@Step`-annotated; auth is a parameter.
- [ ] Steps assert immediately and read/write `JourneyContext`.
- [ ] Journeys read as business steps — no raw HTTP, minimal inline assertions.
- [ ] Per-run unique data comes from `JourneyDataBuilder`; static templates from `TestDataFactory`.
- [ ] New tests carry sensible TestNG groups (`journey`, `smoke`, `regression`, domain tag).
- [ ] If a flow creates server-side resources, register them in the context so
      `JourneyCleanup` removes them.
