package dev.vibespring.cli;

import dev.vibespring.model.Project;
import dev.vibespring.parser.MetadataFormat;
import dev.vibespring.parser.ParserException;
import dev.vibespring.parser.ParserFactory;
import dev.vibespring.parser.ProjectParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Loads project metadata from the file system.
 */
public final class MetadataLoader {

    private MetadataLoader() {
    }

    /**
     * Reads and parses a metadata file.
     *
     * @param file the metadata file
     * @return the parsed project
     * @throws ParserException if the file is not valid metadata
     */
    public static Project load(Path file) {
        Objects.requireNonNull(file, "file must not be null");
        String source;
        try {
            source = Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read metadata file '" + file + "'", e);
        }
        MetadataFormat format = MetadataFormat.fromFileName(file.getFileName().toString());
        ProjectParser parser = ParserFactory.parser(format);
        return parser.parse(source);
    }
}
