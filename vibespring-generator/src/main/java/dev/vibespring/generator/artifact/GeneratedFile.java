package dev.vibespring.generator.artifact;

import java.util.Objects;

/**
 * A single artifact produced by a generator.
 *
 * <p>Generators never write to the file system; they produce these in-memory files. Writing is a
 * concern of the caller, which keeps generators independently testable.</p>
 *
 * @param relativePath the artifact path relative to the generated project root, using forward slashes
 * @param content      the UTF-8 text content; empty for binary artifacts
 * @param bytes        the binary content; empty for text artifacts
 * @param kind         the category of the artifact
 */
public record GeneratedFile(String relativePath, String content, byte[] bytes, FileKind kind) {

    /**
     * Creates a text artifact.
     *
     * @param relativePath the relative path
     * @param content      the text content
     * @param kind         the category
     * @return the artifact
     */
    public static GeneratedFile text(String relativePath, String content, FileKind kind) {
        return new GeneratedFile(relativePath, content, new byte[0], kind);
    }

    /**
     * Creates a binary artifact.
     *
     * @param relativePath the relative path
     * @param bytes        the binary content
     * @return the artifact
     */
    public static GeneratedFile binary(String relativePath, byte[] bytes) {
        return new GeneratedFile(relativePath, "", bytes, FileKind.BINARY);
    }

    /**
     * Creates an artifact.
     *
     * @param relativePath the relative path
     * @param content      the text content
     * @param bytes        the binary content
     * @param kind         the category
     */
    public GeneratedFile {
        Objects.requireNonNull(relativePath, "relativePath must not be null");
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(bytes, "bytes must not be null");
        Objects.requireNonNull(kind, "kind must not be null");
        if (relativePath.isBlank()) {
            throw new IllegalArgumentException("relativePath must not be blank");
        }
    }
}
