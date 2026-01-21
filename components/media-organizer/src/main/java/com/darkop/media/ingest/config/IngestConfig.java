package com.darkop.media.ingest.config;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads and provides configuration values for the ingest application.
 * <p>
 * Configuration is loaded once at class initialization time into an in-memory {@link Properties} instance.
 * The properties source is chosen as follows:
 * <ol>
 *   <li>If system property {@code nas.config} is set, it is treated as a filesystem path to a properties file.</li>
 *   <li>Otherwise, {@code application.properties} is loaded from the classpath.</li>
 * </ol>
 * <p>
 * All accessors in this class are strict: missing/blank values cause an exception to be thrown to fail fast.
 */
public final class IngestConfig {

    private static final Properties PROPS = new Properties();

    static {
        String externalPath = System.getProperty("nas.config");
        try (InputStream is = externalPath != null ? new FileInputStream(externalPath) : IngestConfig.class.getClassLoader().getResourceAsStream("application.properties")) {

            if (is == null) {
                throw new RuntimeException("application.properties not found on classpath");
            }

            PROPS.load(is);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

    /**
     * Utility class; not instantiable.
     */
    private IngestConfig() {
        // no instances
    }

    /**
     * @return JDBC URL for the ingest database ({@code db.url})
     */
    public static String dbUrl() {
        return require("db.url");
    }

    /**
     * @return database username ({@code db.username})
     */
    public static String dbUser() {
        return require("db.username");
    }

    /**
     * @return database password ({@code db.password})
     */
    public static String dbPassword() {
        return require("db.password");
    }

    /**
     * @return root directory containing per-user upload folders ({@code uploads.root})
     */
    public static String uploadsRoot() {
        return require("uploads.root");
    }

    /**
     * @return root directory where sorted media is stored ({@code media.root})
     */
    public static String mediaRoot() {
        return require("media.root");
    }

    /**
     * @return root directory where failed files are quarantined ({@code quarantine.root})
     */
    public static String quarantineRoot() {
        return require("quarantine.root");
    }

    /**
     * Retrieves a required configuration property.
     *
     * @param key property key
     * @return non-blank property value
     * @throws RuntimeException if the key is missing or resolves to a blank value
     */
    private static String require(String key) {
        String value = PROPS.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Missing required config: " + key);
        }
        return value;
    }
}
