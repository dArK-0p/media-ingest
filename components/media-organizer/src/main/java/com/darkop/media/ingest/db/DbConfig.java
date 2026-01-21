package com.darkop.media.ingest.db;

import com.darkop.media.ingest.config.IngestConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connectivity helper for the ingest application.
 * <p>
 * This class is responsible for:
 * <ul>
 *   <li>Ensuring the PostgreSQL JDBC driver is available at startup.</li>
 *   <li>Creating JDBC {@link Connection} instances using configuration from {@link IngestConfig}.</li>
 * </ul>
 * <p>
 * Configuration keys are read indirectly via {@link IngestConfig} (URL, username, password).
 */
public final class DbConfig {

    static {
        try {
            // Explicit driver load (good practice for clarity)
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("PostgreSQL JDBC Driver not found", e);
        }
    }

    /**
     * Utility class; not instantiable.
     */
    private DbConfig() {
    }

    /**
     * Gets a new JDBC connection to the configured database.
     * <p>
     * The caller is responsible for closing the returned connection.
     *
     * @return a new {@link Connection}
     * @throws SQLException if establishing the connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(IngestConfig.dbUrl(), IngestConfig.dbUser(), IngestConfig.dbPassword());
    }
}
