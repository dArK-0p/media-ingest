package com.darkop.media.ingest.model.records;

/**
 * Summary of an upload scan for a single user.
 * <p>
 * This record aggregates how many files were discovered and their total size in bytes.
 *
 * @param username  the user the upload belongs to (as identified by the ingest system)
 * @param fileCount total number of files found for the user
 * @param byteCount total size in bytes across all files found for the user
 */
public record UploadSummary(String username, long fileCount, long byteCount) {
}