package dev.vibespring.parser;

/**
 * Signals that metadata could not be parsed.
 */
public final class ParserException extends RuntimeException {

    /**
     * Creates a parser exception.
     *
     * @param message the description
     * @param cause   the underlying parse failure
     */
    public ParserException(String message, Throwable cause) {
        super(message, cause);
    }
}
