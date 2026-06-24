package com.example.odyssey.utils;

import com.example.odyssey.models.request.user.CreateUserRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * Factory for building request payloads from JSON templates.
 *
 * <p><b>Design:</b> static data (default field values, sample bodies) is defined
 * once in JSON files under {@code src/test/resources/testdata/}. Each factory
 * method loads the template and overrides only the fields that need runtime
 * uniqueness (e.g. a {@code username} gets a short UUID suffix).
 *
 * <p>This keeps tests free of hard-coded payload literals: change an address or a
 * default once, in one JSON file, and every test picks it up.
 *
 * <p>For data that must be unique <em>per parallel journey</em>, prefer
 * {@code JourneyDataBuilder} (Faker-backed, namespaced by journey id) instead.
 */
public final class TestDataFactory {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestDataFactory() {}

    /**
     * Loads the base new-user payload from {@code testdata/user/create-user.json}
     * and appends a short UUID to {@code username}/{@code email} for uniqueness.
     */
    public static CreateUserRequest createUserRequest() {
        CreateUserRequest base = loadJson("testdata/user/create-user.json", CreateUserRequest.class);
        String suffix = shortUuid();
        base.setUsername(base.getUsername() + "_" + suffix);
        base.setEmail(suffix + "+" + base.getEmail());
        return base;
    }

    /** First 12 chars of a random UUID — ~62 bits of entropy, collision-safe for CI. */
    public static String shortUuid() {
        return UUID.randomUUID().toString().substring(0, 12);
    }

    /**
     * Loads and deserializes a JSON file from the test classpath.
     *
     * @param classpathPath path relative to the classpath root
     *                      (e.g. {@code "testdata/user/create-user.json"})
     * @param type          target type to deserialize into
     * @throws IllegalStateException if the file is missing or cannot be parsed
     */
    private static <T> T loadJson(String classpathPath, Class<T> type) {
        try (InputStream is = TestDataFactory.class.getClassLoader().getResourceAsStream(classpathPath)) {
            if (is == null) {
                throw new IllegalStateException("Test data file not found on classpath: " + classpathPath);
            }
            return MAPPER.readValue(is, type);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load test data from: " + classpathPath, e);
        }
    }
}
