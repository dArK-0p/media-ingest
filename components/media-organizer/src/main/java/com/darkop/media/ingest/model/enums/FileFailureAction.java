package com.darkop.media.ingest.model.enums;

/**
 * Action taken by the ingest pipeline in response to a file-level failure.
 */
public enum FileFailureAction {
    /** The file was moved aside into quarantine for later inspection. */
    QUARANTINED,
    /** The file was not processed further and was left in place. */
    SKIPPED
}
