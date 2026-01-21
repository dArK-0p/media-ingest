package com.darkop.media.ingest.model.records;

import com.darkop.media.ingest.model.enums.FileFailureAction;
import com.darkop.media.ingest.model.enums.FileFailureStage;
import com.darkop.media.ingest.model.enums.FileFailureType;

import java.time.LocalDateTime;

/**
 * Describes a single file processing failure encountered during an ingest run.
 * <p>
 * This record is intended for diagnostics and persistence: it captures which user and file were involved,
 * what went wrong (type/stage), what the system did in response, and when it was recorded.
 *
 * @param username     the user whose upload contained the file
 * @param path         the path to the file (as observed during ingest)
 * @param size         the file size in bytes
 * @param type         classification of the failure (what kind of failure occurred)
 * @param stage        the stage of processing where the failure occurred
 * @param actionTaken  the action taken by the system in response to the failure
 * @param timestamp    when the failure was recorded
 */
public record FileFailure(
        String username,
        String path,
        long size,
        FileFailureType type,
        FileFailureStage stage,
        FileFailureAction actionTaken,
        LocalDateTime timestamp
) {
}