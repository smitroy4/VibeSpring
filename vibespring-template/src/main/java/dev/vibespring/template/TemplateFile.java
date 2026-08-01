package dev.vibespring.template;

import java.util.Objects;

/**
 * A rendered project template.
 *
 * @param relativePath the path relative to the generated project root, using forward slashes
 * @param content      the rendered text
 */
public record TemplateFile(String relativePath, String content) {

    /**
     * Creates a template file.
     *
     * @param relativePath the relative path
     * @param content      the rendered text
     */
    public TemplateFile {
        Objects.requireNonNull(relativePath, "relativePath must not be null");
        Objects.requireNonNull(content, "content must not be null");
        if (relativePath.isBlank()) {
            throw new IllegalArgumentException("relativePath must not be blank");
        }
    }
}
