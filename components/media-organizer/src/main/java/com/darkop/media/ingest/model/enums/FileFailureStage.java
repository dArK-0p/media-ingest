package com.darkop.media.ingest.model.enums;

/**
 * Stage of the ingest pipeline where a file failure occurred.
 */
public enum FileFailureStage {
    /** Determining the target/destination location for a file. */
    DESTINATION_RESOLUTION,
    /** Moving/copying the file into its destination or quarantine location. */
    MOVE,
    /** Scanning directories and enumerating candidate files to process. */
    SCAN
}
