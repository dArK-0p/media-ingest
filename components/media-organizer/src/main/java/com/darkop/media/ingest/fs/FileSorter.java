package com.darkop.media.ingest.fs;

import com.darkop.media.ingest.model.enums.FileFailureAction;
import com.darkop.media.ingest.model.enums.FileFailureStage;
import com.darkop.media.ingest.model.enums.FileFailureType;
import com.darkop.media.ingest.model.records.FileFailure;
import com.darkop.media.ingest.model.records.SortResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Sorts uploaded media files into a year/month folder structure under a configured media root.
 * <p>
 * This component iterates user directories under {@code uploadsRoot}. For each user, it looks for an
 * {@code incoming} directory and moves regular (non-symlink) files into:
 * {@code mediaRoot/<year>/<month>/}<br>
 * based on the source file's last-modified timestamp.
 * <p>
 * When a file cannot be moved, it is quarantined under {@code quarantineRoot/<username>/} and a
 * {@link FileFailure} is recorded in the returned {@link SortResult}.
 * <p>
 * Root paths are validated before processing; cleanup of empty directories is best-effort and never
 * fails the batch.
 */
public class FileSorter {

    private final Path uploadsRoot;
    private final Path mediaRoot;
    private final Path quarantineRoot;

    /**
     * Creates a new sorter.
     *
     * @param uploadsRoot    root directory containing per-user upload folders
     * @param mediaRoot      destination root for sorted media
     * @param quarantineRoot root directory for quarantined files
     */
    public FileSorter(Path uploadsRoot, Path mediaRoot, Path quarantineRoot) {
        this.uploadsRoot = uploadsRoot;
        this.mediaRoot = mediaRoot;
        this.quarantineRoot = quarantineRoot;
    }

    /**
     * Sorts uploads for all users found directly under {@code uploadsRoot}.
     *
     * @return one {@link SortResult} per user directory processed
     * @throws IllegalStateException if any configured root path is invalid (missing or lacks required permissions)
     * @throws RuntimeException      if listing the uploads root fails
     */
    public List<SortResult> sort() {
        validateRoots();

        List<SortResult> results = new ArrayList<>();

        try (Stream<Path> users = Files.list(uploadsRoot)) {
            users.filter(Files::isDirectory).forEach(userDir -> results.add(sortUser(userDir)));
        } catch (IOException e) {
            throw new RuntimeException("Failed to list uploads root: " + uploadsRoot, e);
        }

        return results;
    }

    private SortResult sortUser(Path userDir) {
        String username = userDir.getFileName().toString();
        Path incoming = userDir.resolve("incoming");
        Path quarantine = quarantineRoot.resolve(username);

        long filesSorted = 0;
        long bytesSorted = 0;

        List<FileFailure> failures = new ArrayList<>();

        if (!Files.exists(incoming) || !Files.isDirectory(incoming)) {
            return new SortResult(username, 0, 0, failures);
        }

        try {
            Files.createDirectories(quarantine);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create quarantine for user " + username, e);
        }

        try (Stream<Path> paths = Files.walk(incoming)) {
            List<Path> sources = paths.filter(Files::isRegularFile).filter(p -> !Files.isSymbolicLink(p)).toList();

            for (Path source : sources) {
                try {
                    long size = Files.size(source);

                    YearMonth ym = YearMonth.from(Files.getLastModifiedTime(source).toInstant().atZone(java.time.ZoneId.systemDefault()));

                    Path targetDir = mediaRoot.resolve(String.valueOf(ym.getYear())).resolve(String.format("%02d", ym.getMonthValue()));

                    Files.createDirectories(targetDir);

                    Path target = targetDir.resolve(source.getFileName());

                    Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);

                    filesSorted++;
                    bytesSorted += size;

                } catch (Exception ex) {
                    failures.add(new FileFailure(username, source.toAbsolutePath().toString(), safeSize(source), FileFailureType.MOVE_FAILED, FileFailureStage.MOVE, FileFailureAction.QUARANTINED, LocalDateTime.now()));

                    quarantineFile(source, quarantine);
                }
            }
        } catch (IOException e) {
            failures.add(new FileFailure(username, incoming.toAbsolutePath().toString(), -1, FileFailureType.DIRECTORY_SCAN_FAILED, FileFailureStage.SCAN, FileFailureAction.SKIPPED, LocalDateTime.now()));
        }

        cleanupEmptyDirectories(incoming);

        return new SortResult(username, filesSorted, bytesSorted, failures);
    }

    /**
     * Attempts to move a failed source file into the user's quarantine directory.
     * <p>
     * Failures are deliberately ignored: quarantining is best-effort and should not interrupt the batch.
     *
     * @param source        the source file to quarantine
     * @param quarantineDir the user's quarantine directory
     */
    private void quarantineFile(Path source, Path quarantineDir) {
        try {
            Files.move(source, quarantineDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
        }
    }

    /**
     * Returns the size of a file in bytes, or {@code -1} if it cannot be determined.
     *
     * @param path file path
     * @return file size in bytes, or {@code -1} on error
     */
    private long safeSize(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            return -1;
        }
    }

    /**
     * Validates that the configured root directories exist and have the necessary access.
     *
     * @throws IllegalStateException if any root is missing or does not have required permissions
     */
    private void validateRoots() {
        if (!Files.exists(uploadsRoot) || !Files.isReadable(uploadsRoot)) {
            throw new IllegalStateException("Uploads root invalid: " + uploadsRoot);
        }

        if (!Files.exists(mediaRoot) || !Files.isWritable(mediaRoot)) {
            throw new IllegalStateException("Media root invalid: " + mediaRoot);
        }

        if (!Files.exists(quarantineRoot) || !Files.isWritable(quarantineRoot)) {
            throw new IllegalStateException("Quarantine root invalid: " + quarantineRoot);
        }
    }

    /**
     * Removes empty directories under the given root, deepest-first.
     * <p>
     * This method is best-effort: all I/O errors are intentionally ignored.
     *
     * @param root directory tree to clean up
     */
    private void cleanupEmptyDirectories(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {

            walk.filter(Files::isDirectory)
                    // deepest directories first
                    .sorted((a, b) -> b.getNameCount() - a.getNameCount()).forEach(dir -> {
                        try (Stream<Path> contents = Files.list(dir)) {
                            if (contents.findAny().isEmpty()) {
                                Files.delete(dir);
                            }
                        } catch (IOException ignored) {
                            // deliberately ignored — cleanup must never fail the batch
                        }
                    });

        } catch (IOException ignored) {
            // deliberately ignored
        }
    }

}
