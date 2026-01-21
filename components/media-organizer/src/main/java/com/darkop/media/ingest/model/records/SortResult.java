package com.darkop.media.ingest.model.records;

import java.util.List;

/**
 * Result of sorting/processing a single user's uploaded files during an ingest run.
 * <p>
 * Contains basic counts for successful and failed operations, plus optional details
 * about individual failures.
 *
 * @param username    the user whose uploads were processed
 * @param filesSorted number of files successfully sorted/moved into the target location
 * @param filesFailed number of files that could not be processed successfully
 * @param failures    detailed failure records (may be empty but should not be {@code null})
 */
public record SortResult(String username, long filesSorted, long filesFailed, List<FileFailure> failures) {
}
