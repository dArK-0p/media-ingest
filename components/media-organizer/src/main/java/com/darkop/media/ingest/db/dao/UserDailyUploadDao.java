package com.darkop.media.ingest.db.dao;

import com.darkop.media.ingest.model.records.SortResult;
import com.darkop.media.ingest.model.records.UploadSummary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO for persisting per-user, per-run upload metrics.
 * <p>
 * Writes a single row into the {@code user_daily_upload} table that combines:
 * <ul>
 *   <li>scan-derived counts from {@link UploadSummary} (files/bytes uploaded)</li>
 *   <li>sort-derived counts from {@link SortResult} (files sorted/failed)</li>
 * </ul>
 * The row is associated with a specific ingest run via {@code run_id}.
 */
public class UserDailyUploadDao {

    private static final String INSERT_SQL = """
            INSERT INTO user_daily_upload (
                run_id,
                username,
                files_uploaded,
                bytes_uploaded,
                files_sorted,
                files_failed
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final Connection connection;

    /**
     * Creates a new DAO using the provided connection.
     *
     * @param connection JDBC connection used to execute statements
     */
    public UserDailyUploadDao(Connection connection) {
        this.connection = connection;
    }

    /**
     * Inserts a per-user upload metrics row for the given run.
     *
     * @param runId         database identifier of the batch run
     * @param uploadSummary per-user upload summary produced during scanning
     * @param sortResult    per-user sort result produced during file sorting
     * @throws SQLException if the insert fails
     */
    public void insert(long runId, UploadSummary uploadSummary, SortResult sortResult) throws SQLException {

        try (PreparedStatement ps = connection.prepareStatement(INSERT_SQL)) {

            ps.setLong(1, runId);
            ps.setString(2, uploadSummary.username());

            ps.setLong(3, uploadSummary.fileCount());
            ps.setLong(4, uploadSummary.byteCount());

            ps.setLong(5, sortResult.filesSorted());
            ps.setLong(6, sortResult.failures().size());

            ps.executeUpdate();
        }
    }
}
