package com.example.odyssey.clients;

import com.example.odyssey.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Base API client providing a shared, pre-configured {@link RequestSpecification}.
 *
 * <p>Subclasses obtain a request via {@link #given()}, which returns a fresh copy
 * of the base spec — keeping clients stateless and safe for parallel execution.
 *
 * <h3>Why auth is a parameter, not baked into the spec</h3>
 * Each client method takes the bearer token as an argument rather than reading it
 * from shared state. This lets tests pass an <em>invalid</em> or <em>missing</em>
 * token for negative cases, and lets parallel journeys each use their own identity.
 */
public abstract class BaseApiClient {

    protected static final String AUTHORIZATION_HEADER = "Authorization";
    protected static final String BEARER_PREFIX = "Bearer ";

    private static volatile RequestSpecification baseSpec;

    /** A fresh request spec (copy of the shared base spec). */
    protected static RequestSpecification given() {
        return RestAssured.given(getBaseSpec());
    }

    /** A request spec preloaded with an {@code Authorization: Bearer <token>} header. */
    protected RequestSpecification authed(String token) {
        return given().header(AUTHORIZATION_HEADER, authHeader(token));
    }

    /** Builds the {@code Authorization} header value from a raw token. */
    protected static String authHeader(String token) {
        return BEARER_PREFIX + token;
    }

    private static RequestSpecification getBaseSpec() {
        if (baseSpec == null) {
            synchronized (BaseApiClient.class) {
                if (baseSpec == null) {
                    baseSpec = buildSpec();
                }
            }
        }
        return baseSpec;
    }

    /**
     * Drops the cached base spec so the next {@link #given()} rebuilds it against
     * current {@link ConfigManager} state. Intended for tests that switch
     * environments or mutate config mid-JVM.
     */
    public static void reset() {
        synchronized (BaseApiClient.class) {
            baseSpec = null;
        }
    }

    private static RequestSpecification buildSpec() {
        String baseUri = ConfigManager.getInstance().getRequired("base.url");
        boolean isDebug = "DEBUG".equalsIgnoreCase(ConfigManager.getInstance().get("log.level"));

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured());

        if (isDebug) {
            builder.log(LogDetail.ALL);
            builder.addFilter(new ResponseLoggingFilter(LogDetail.ALL));
        }

        return builder.build();
    }
}
