package com.example.odyssey.config;

import com.example.odyssey.enums.Environment;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration manager.
 *
 * <p>Resolution order for each key (highest priority first):
 * <ol>
 *   <li>JVM system property — {@code -Dkey=value}</li>
 *   <li>Environment variable — dots and hyphens replaced with underscores, then
 *       upper-cased, e.g. {@code base.url} → {@code BASE_URL}, {@code log-level} → {@code LOG_LEVEL}</li>
 *   <li>Properties file — {@code src/test/resources/config/{env}.properties}</li>
 * </ol>
 *
 * <p>This ordering means CI can inject secrets via environment variables without
 * ever committing them, while local runs fall back to the checked-in defaults.
 *
 * <p>Usage: {@code ConfigManager.getInstance().get("base.url")}
 */
public class ConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static volatile ConfigManager instance;

    @Getter
    private volatile Environment environment;
    private volatile Properties properties;

    private ConfigManager() {}

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    /**
     * Loads configuration for the env resolved via {@code -Denv} (default: dev).
     * Idempotent — subsequent calls are no-ops. Safe to call eagerly at suite start
     * for fail-fast behavior; otherwise invoked lazily on the first {@link #get(String)}.
     */
    public void load() {
        if (properties != null) return;
        synchronized (this) {
            if (properties != null) return;
            doLoad();
        }
    }

    private void doLoad() {
        String envValue = System.getProperty("env", "dev");
        Environment resolvedEnv = Environment.fromString(envValue);
        String propertiesFile = "config/" + resolvedEnv.wireValue() + ".properties";

        Properties loadedProps = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(propertiesFile)) {
            if (is == null) {
                throw new IllegalStateException("Properties file not found on classpath: " + propertiesFile);
            }
            loadedProps.load(is);
            log.info("Loaded configuration for environment: {}", resolvedEnv);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load properties file: " + propertiesFile, e);
        }

        this.environment = resolvedEnv;
        this.properties = loadedProps;
    }

    /**
     * Returns the value for {@code key}, applying the resolution order described above.
     * Triggers lazy load on first call. Returns {@code null} if not found anywhere.
     */
    public String get(String key) {
        load();

        // 1. JVM system property
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp;
        }

        // 2. Environment variable (dots / hyphens → underscores, uppercase)
        String envVar = key.replace(".", "_").replace("-", "_").toUpperCase();
        String envValue = System.getenv(envVar);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        // 3. Properties file
        return properties.getProperty(key);
    }

    /** Like {@link #get(String)} but throws if the key is missing or blank. */
    public String getRequired(String key) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required configuration key '" + key + "' is not set for environment: " + environment);
        }
        return value;
    }

    /** Convenience accessor for a key with a fallback default. */
    public String get(String key, String defaultValue) {
        String value = get(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
