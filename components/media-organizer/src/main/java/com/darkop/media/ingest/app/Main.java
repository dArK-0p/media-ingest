package com.darkop.media.ingest.app;

import com.darkop.media.ingest.config.IngestConfig;
import com.darkop.media.ingest.db.DbConfig;
import com.darkop.media.ingest.db.PersistenceService;
import com.darkop.media.ingest.fs.FileSorter;
import com.darkop.media.ingest.fs.UploadScanner;
import com.darkop.media.ingest.model.enums.BatchStatus;
import com.darkop.media.ingest.model.records.BatchRun;
import com.darkop.media.ingest.model.records.SortResult;
import com.darkop.media.ingest.model.records.UploadSummary;

import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Application entry point for the media ingest batch job.
 * <p>
 * The batch performs the following high-level steps:
 * <ol>
 *   <li>Load configuration (uploads/media/quarantine roots).</li>
 *   <li>Scan uploads to produce per-user summaries.</li>
 *   <li>Sort/move files into their destinations (or quarantine on failure).</li>
 *   <li>Persist the batch run, per-user results, and file-level failures.</li>
 * </ol>
 * <p>
 * Exit codes:
 * <ul>
 *   <li>{@code 0} - success</li>
 *   <li>{@code 2} - batch failed (recoverable error during processing)</li>
 *   <li>{@code 3} - fatal startup error (e.g., could not get DB connection)</li>
 * </ul>
 */
public class Main {

    /**
     * Runs a single ingested batch.
     *
     * @param args command-line arguments (currently unused)
     */
    public static void main(String[] args) {

        Path uploadsRoot = Path.of(IngestConfig.uploadsRoot()),
        mediaRoot = Path.of(IngestConfig.mediaRoot()),
        quarantineRoot = Path.of(IngestConfig.quarantineRoot());

        LocalDateTime batchStart = LocalDateTime.now();
        LocalDateTime batchEnd;

        int totalUsersSeen = 0;
        long totalFilesSeen = 0,
        totalBytesSeen = 0,
        totalFilesSorted = 0,
        totalFilesFailed = 0;

        BatchStatus status = BatchStatus.FAILED;

        List<UploadSummary> uploadSummaries = List.of();
        List<SortResult> sortResults = List.of();

        try (Connection connection = DbConfig.getConnection()) {

            try {
                System.out.println("Media ingest batch starting...");

                UploadScanner scanner = new UploadScanner(uploadsRoot);
                uploadSummaries = scanner.scan();

                totalUsersSeen = uploadSummaries.size();
                for (UploadSummary us : uploadSummaries) {
                    totalFilesSeen += us.fileCount();
                    totalBytesSeen += us.byteCount();
                }

                FileSorter sorter = new FileSorter(uploadsRoot, mediaRoot, quarantineRoot);
                sortResults = sorter.sort();

                for (SortResult sr : sortResults) {
                    totalFilesSorted += sr.filesSorted();
                    totalFilesFailed += sr.failures().size();
                }

                status = BatchStatus.SUCCESS;
                System.out.println("Media ingest batch completed successfully.");

            } catch (Exception e) {
                System.err.println("Media ingest batch failed.");
                e.printStackTrace();
            } finally {
                batchEnd = LocalDateTime.now();

                BatchRun batchRun = new BatchRun(LocalDate.now(), batchStart, batchEnd, totalUsersSeen, totalFilesSeen, totalBytesSeen, totalFilesSorted, totalFilesFailed, status);

                PersistenceService persistenceService = new PersistenceService(connection);
                persistenceService.persistBatch(batchRun, uploadSummaries, sortResults);
            }

            System.exit(status == BatchStatus.SUCCESS ? 0 : 2);

        } catch (Exception fatal) {
            System.err.println("Fatal error: unable to start batch job");
            fatal.printStackTrace();
            System.exit(3);
        }
    }
}
