package dev.vibespring.template;

/**
 * Signals a failure to render a project template.
 */
public class TemplateRenderException extends RuntimeException {

    /**
     * Creates an exception.
     *
     * @param message the message
     * @param cause   the underlying failure
     */
    public TemplateRenderException(String message, Throwable cause) {
        super(message, cause);
    }
}
