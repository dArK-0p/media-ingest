package com.darkop.media.ingest.model.records;

import com.darkop.media.ingest.model.enums.BatchStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Summary of a single ingested batch execution.
 * <p>
 * Captures the run date/time window, aggregate counts observed/processed, and the final batch status.
 * This is typically persisted for reporting and auditing.
 *
 * @param runDate          the calendar date the batch is associated with
 * @param startTime        when the batch started
 * @param endTime          when the batch finished (successfully or not)
 * @param totalUsersSeen   number of distinct users discovered during scanning
 * @param totalFilesSeen   total number of files discovered during scanning
 * @param totalBytesSeen   total number of bytes across all discovered files
 * @param totalFilesSorted number of files successfully sorted/moved into the target location
 * @param totalFilesFailed number of files that failed processing
 * @param status           final status of the batch
 */
public record BatchRun(
        LocalDate runDate,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int totalUsersSeen,
        long totalFilesSeen,
        long totalBytesSeen,
        long totalFilesSorted,
        long totalFilesFailed,
        BatchStatus status
) {
}
