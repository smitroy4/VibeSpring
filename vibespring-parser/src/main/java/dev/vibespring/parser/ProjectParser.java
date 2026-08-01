package dev.vibespring.parser;

import dev.vibespring.model.Project;

import java.io.InputStream;

/**
 * Converts a textual metadata representation into a {@link Project}.
 *
 * <p>Implementations are deliberately thin: they deserialize into the metadata model and perform
 * no validation. Validation is the responsibility of the core module.</p>
 */
public interface ProjectParser {

    /**
     * Parses metadata from a string.
     *
     * @param source the metadata text
     * @return the parsed project
     * @throws ParserException if the text is not valid metadata
     */
    Project parse(String source);

    /**
     * Parses metadata from an input stream.
     *
     * @param input the metadata stream
     * @return the parsed project
     * @throws ParserException if the stream is not valid metadata
     */
    Project parse(InputStream input);
}
