package com.example.odyssey.utils;

import io.restassured.response.Response;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reusable response assertion helpers.
 *
 * <p>Every method prints the actual status code and response body on failure, so
 * steps never need to repeat the {@code withFailMessage} boilerplate — and a red
 * test always shows you exactly what the server returned.
 */
public final class ResponseAssertions {

    private ResponseAssertions() {}

    /** Asserts the response status equals {@code expected}. */
    public static void assertStatus(Response response, int expected, String context) {
        assertThat(response.statusCode())
                .withFailMessage(() -> context
                        + "\n  Expected status : " + expected
                        + "\n  Actual status   : " + response.statusCode()
                        + "\n  Response body   : " + response.getBody().asString())
                .isEqualTo(expected);
    }

    /** Asserts the response status is one of {@code expected}. */
    public static void assertStatusIn(Response response, String context, int... expected) {
        Integer[] boxed = new Integer[expected.length];
        for (int i = 0; i < expected.length; i++) boxed[i] = expected[i];
        assertThat(response.statusCode())
                .withFailMessage(() -> context
                        + "\n  Expected status : one of " + Arrays.toString(expected)
                        + "\n  Actual status   : " + response.statusCode()
                        + "\n  Response body   : " + response.getBody().asString())
                .isIn((Object[]) boxed);
    }

    /** Asserts a field extracted from the response is not blank. */
    public static void assertFieldNotBlank(String value, String fieldName, Response response, String context) {
        assertThat(value)
                .withFailMessage(() -> context + " — expected a non-blank '" + fieldName + "' in response."
                        + "\n  Response body : " + response.getBody().asString())
                .isNotBlank();
    }

    /** Asserts two values are equal, printing the response body on failure. */
    public static void assertEquals(Object actual, Object expected, String fieldName, Response response, String context) {
        assertThat(actual)
                .withFailMessage(() -> context
                        + "\n  Field           : " + fieldName
                        + "\n  Expected value  : " + expected
                        + "\n  Actual value    : " + actual
                        + "\n  Response body   : " + response.getBody().asString())
                .isEqualTo(expected);
    }
}
