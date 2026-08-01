package dev.vibespring.core.validation;

import java.util.Objects;

/**
 * A single problem found while validating metadata.
 *
 * @param severity the severity of the problem
 * @param path     the metadata path that failed, for example {@code entities[Customer].fields[email]}
 * @param code     a stable machine-readable problem code
 * @param message  a human readable description
 */
public record ValidationIssue(Severity severity, String path, String code, String message) {

    /**
     * Creates a validation issue.
     *
     * @param severity the severity
     * @param path     the metadata path
     * @param code     the problem code
     * @param message  the description
     */
    public ValidationIssue {
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(code, "code must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }

    /**
     * Whether this issue blocks compilation.
     *
     * @return true if the severity is {@link Severity#ERROR}
     */
    public boolean isError() {
        return severity == Severity.ERROR;
    }
}
