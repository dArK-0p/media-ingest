package com.darkop.media.ingest.model.enums;

/**
 * Classification of a file processing failure.
 * <p>
 * This enum is intended for persistence and reporting, so values should remain stable.
 */
public enum FileFailureType {
    /** The file could not be opened/read (e.g., permissions, missing, or I/O error). */
    UNREADABLE_FILE,
    /** The computed destination path was invalid or could not be used. */
    INVALID_DESTINATION,
    /** A move operation failed due to I/O or filesystem issues. */
    MOVE_FAILED,
    /** A name collision occurred and could not be resolved automatically. */
    NAME_COLLISION_UNRESOLVED,
    /** A directory scan failed (e.g., I/O error while listing contents). */
    DIRECTORY_SCAN_FAILED
}
