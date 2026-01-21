package com.darkop.media.ingest.db;

import com.darkop.media.ingest.db.dao.BatchRunDao;
import com.darkop.media.ingest.db.dao.FileFailureDao;
import com.darkop.media.ingest.db.dao.UserDailyUploadDao;
import com.darkop.media.ingest.model.records.BatchRun;
import com.darkop.media.ingest.model.records.FileFailure;
import com.darkop.media.ingest.model.records.SortResult;
import com.darkop.media.ingest.model.records.UploadSummary;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Persists the results of an ingest batch into the database using DAO classes.
 * <p>
 * This service writes, in a single transaction:
 * <ol>
 *   <li>The {@link BatchRun} row (creating a {@code runId}).</li>
 *   <li>Per-user daily upload rows derived from {@link UploadSummary} and {@link SortResult}.</li>
 *   <li>Optional file-level failures aggregated from all {@link SortResult} entries.</li>
 * </ol>
 * <p>
 * Transaction behavior:
 * <ul>
 *   <li>{@code autoCommit} is disabled for the duration of the call.</li>
 *   <li>On any exception, the transaction is rolled back and the exception is rethrown.</li>
 *   <li>{@code autoCommit} is restored to {@code true} in a {@code finally} block.</li>
 * </ul>
 * <p>
 * Note: this class assumes the provided {@link Connection} is valid and open for the lifetime of the call.
 */
public class PersistenceService {

    private final Connection connection;

    /**
     * Creates a new persistence service using the provided connection.
     *
     * @param connection JDBC connection to use for all persistence operations
     */
    public PersistenceService(Connection connection) {
        this.connection = connection;
    }

    /**
     * Persists a complete batch run and its associated per-user results.
     *
     * @param batchRun         batch metadata and aggregate counters
     * @param uploadSummaries  per-user scan summaries
     * @param sortResults      per-user sorting results (must contain an entry for each user in {@code uploadSummaries})
     * @throws SQLException if a database operation fails
     * @throws IllegalStateException if a user present in {@code uploadSummaries} is missing from {@code sortResults}
     */
    public void persistBatch(BatchRun batchRun, List<UploadSummary> uploadSummaries, List<SortResult> sortResults) throws SQLException {

        try {
            connection.setAutoCommit(false);

            BatchRunDao batchRunDao = new BatchRunDao(connection);
            long runId = batchRunDao.insert(batchRun);

            UserDailyUploadDao userDailyUploadDao = new UserDailyUploadDao(connection);

            Map<String, SortResult> sortResultByUser = sortResults.stream().collect(Collectors.toMap(SortResult::username, sr -> sr));

            for (UploadSummary uploadSummary : uploadSummaries) {

                SortResult sortResult = sortResultByUser.get(uploadSummary.username());

                if (sortResult == null) {
                    throw new IllegalStateException("Missing SortResult for user: " + uploadSummary.username());
                }

                userDailyUploadDao.insert(runId, uploadSummary, sortResult);
            }

            List<FileFailure> allFailures = new ArrayList<>();

            for (SortResult sortResult : sortResults) {
                if (sortResult.failures() != null) {
                    allFailures.addAll(sortResult.failures());
                }
            }

            if (!allFailures.isEmpty()) {
                FileFailureDao fileFailureDao = new FileFailureDao(connection);
                fileFailureDao.insertAll(runId, allFailures);
            }

            connection.commit();

        } catch (Exception e) {
            connection.rollback();
            throw e;

        } finally {
            connection.setAutoCommit(true);
        }
    }
}
