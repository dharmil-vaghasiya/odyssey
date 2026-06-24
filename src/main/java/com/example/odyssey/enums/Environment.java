package com.example.odyssey.enums;

/**
 * Target environment, resolved at suite startup from the {@code -Denv} system property.
 *
 * <p>Each value carries the lowercase wire string used in config-file names
 * (e.g. {@code dev.properties}) and in any external system that keys on the env.
 */
public enum Environment {
    DEV("dev"),
    STAGING("staging"),
    PROD("prod");

    private final String wireValue;

    Environment(String wireValue) {
        this.wireValue = wireValue;
    }

    public static Environment fromString(String value) {
        for (Environment env : values()) {
            if (env.wireValue.equalsIgnoreCase(value)) {
                return env;
            }
        }
        throw new IllegalArgumentException("Unknown environment: " + value
                + ". Valid values: dev, staging, prod");
    }

    public String wireValue() {
        return wireValue;
    }
}
