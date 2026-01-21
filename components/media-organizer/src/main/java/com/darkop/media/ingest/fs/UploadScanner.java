package com.darkop.media.ingest.fs;

import com.darkop.media.ingest.model.records.UploadSummary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Scans the uploads directory tree and produces per-user upload summaries.
 * <p>
 * Expected layout:
 * <pre>{@code
 * <uploadsRoot>/
 *   <username>/
 *     incoming/
 *       ... files and subdirectories ...
 * }</pre>
 * <p>
 * For each user directory under {@code uploadsRoot}, this scanner counts regular files found under
 * {@code incoming/} (excluding symbolic links) and sums their sizes in bytes.
 * <p>
 * Failures are isolated per user: if a particular user's {@code incoming} tree cannot be walked,
 * a warning is printed and a {@link UploadSummary} with zero counts is still emitted so downstream
 * batch logic remains deterministic.
 */
public class UploadScanner {

    private final Path uploadsRoot;

    /**
     * Creates a new scanner.
     *
     * @param uploadsRoot root directory containing per-user upload folders
     */
    public UploadScanner(Path uploadsRoot) {
        this.uploadsRoot = uploadsRoot;
    }

    /**
     * Scans all user directories directly under {@code uploadsRoot}.
     *
     * @return a list of {@link UploadSummary} entries, one per user directory
     * @throws IllegalStateException if {@code uploadsRoot} does not exist or is not a directory
     * @throws RuntimeException      if listing {@code uploadsRoot} fails
     */
    public List<UploadSummary> scan() {
        List<UploadSummary> results = new ArrayList<>();

        if (!Files.isDirectory(uploadsRoot)) {
            throw new IllegalStateException("Uploads root does not exist or is not a directory: " + uploadsRoot);
        }

        try (Stream<Path> userDirs = Files.list(uploadsRoot)) {
            userDirs.filter(Files::isDirectory).forEach(userDir -> scanUser(userDir, results));
        } catch (IOException e) {
            throw new RuntimeException("Failed to list uploads root: " + uploadsRoot, e);
        }

        return results;
    }

    /**
     * Scans a single user's directory and appends an {@link UploadSummary} to {@code results}.
     *
     * @param userDir  the user directory under {@code uploadsRoot}
     * @param results  accumulator for emitted summaries
     */
    private void scanUser(Path userDir, List<UploadSummary> results) {
        String username = userDir.getFileName().toString();
        Path incomingDir = userDir.resolve("incoming");

        if (!Files.isDirectory(incomingDir)) {
            // User exists but has no incoming dir → zero uploads
            results.add(new UploadSummary(username, 0, 0));
            return;
        }

        long fileCount = 0, byteCount = 0;

        try (Stream<Path> paths = Files.walk(incomingDir)) {
            for (Path path : (Iterable<Path>) paths::iterator) {

                if (Files.isSymbolicLink(path)) {
                    continue;
                }

                if (Files.isRegularFile(path)) {
                    fileCount++;
                    byteCount += Files.size(path);
                }
            }
        } catch (IOException e) {
            // Per-user failure isolation
            System.err.println("[WARN] Failed to scan uploads for user '" + username + "': " + e.getMessage());

            // Still emit a row so batch logic remains deterministic
            results.add(new UploadSummary(username, 0, 0));
            return;
        }

        results.add(new UploadSummary(username, fileCount, byteCount));
    }
}