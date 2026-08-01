package dev.vibespring.parser;

import java.util.Locale;

/**
 * The supported metadata formats.
 */
public enum MetadataFormat {

    /** JavaScript Object Notation. */
    JSON,

    /** YAML Ain't Markup Language. */
    YAML;

    /**
     * Resolves a format from a file name or extension.
     *
     * @param fileName the file name, for example {@code vibespring.yaml}
     * @return the format
     * @throws IllegalArgumentException if the extension is unsupported
     */
    public static MetadataFormat fromFileName(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);
        if (name.endsWith(".yaml") || name.endsWith(".yml")) {
            return YAML;
        }
        if (name.endsWith(".json")) {
            return JSON;
        }
        throw new IllegalArgumentException(
                "unsupported metadata format for file '" + fileName + "'");
    }
}
