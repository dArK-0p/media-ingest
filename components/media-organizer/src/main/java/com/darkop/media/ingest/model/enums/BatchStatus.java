package com.darkop.media.ingest.model.enums;

/**
 * Overall outcome of an ingest batch run.
 */
public enum BatchStatus {
    /** The batch completed without unrecovered errors. */
    SUCCESS,
    /** The batch encountered an error and did not complete as intended. */
    FAILED
}