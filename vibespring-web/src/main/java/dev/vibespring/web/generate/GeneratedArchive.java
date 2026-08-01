package dev.vibespring.web.generate;

import java.util.Objects;

/**
 * The result of a generation run.
 *
 * @param fileName the suggested download file name
 * @param bytes    the zip archive bytes
 */
public record GeneratedArchive(String fileName, byte[] bytes) {

    /**
     * Creates an archive.
     *
     * @param fileName the file name
     * @param bytes    the archive bytes
     */
    public GeneratedArchive {
        Objects.requireNonNull(fileName, "fileName must not be null");
        Objects.requireNonNull(bytes, "bytes must not be null");
    }
}
