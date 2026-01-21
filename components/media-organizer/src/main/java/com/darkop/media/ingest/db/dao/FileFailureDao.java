package com.darkop.media.ingest.db.dao;

import com.darkop.media.ingest.model.records.FileFailure;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO for persisting file-level failures for an ingest run.
 * <p>
 * Inserts one row per {@link FileFailure} into the {@code file_failure} table, associated with a
 * specific batch run via {@code run_id}.
 * <p>
 * Insert is performed using JDBC batching for efficiency.
 */
public class FileFailureDao {

    private static final String INSERT_SQL = """
            INSERT INTO file_failure (
                run_id,
                username,
                file_path,
                file_size_bytes,
                failure_type,
                failure_stage,
                action_taken,
                recorded_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final Connection connection;

    /**
     * Creates a new DAO using the provided connection.
     *
     * @param connection JDBC connection used to execute statements
     */
    public FileFailureDao(Connection connection) {
        this.connection = connection;
    }

    /**
     * Inserts all provided failures for the given run id.
     * <p>
     * If {@code failures} is {@code null} or empty, the method returns without doing anything.
     *
     * @param runId    database identifier of the batch run
     * @param failures list of file failures to persist (may be {@code null} or empty)
     * @throws SQLException if preparing or executing the insert fails
     */
    public void insertAll(long runId, List<FileFailure> failures) throws SQLException {

        if (failures == null || failures.isEmpty()) {
            return;
        }

        try (PreparedStatement ps = connection.prepareStatement(INSERT_SQL)) {

            for (FileFailure failure : failures) {

                ps.setLong(1, runId);
                ps.setString(2, failure.username());
                ps.setString(3, failure.path());
                ps.setLong(4, failure.size());

                ps.setString(5, failure.type().name());
                ps.setString(6, failure.stage().name());
                ps.setString(7, failure.actionTaken().name());

                ps.setObject(8, failure.timestamp());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }
}
