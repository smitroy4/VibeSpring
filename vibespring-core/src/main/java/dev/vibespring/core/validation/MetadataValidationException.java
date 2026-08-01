package dev.vibespring.core.validation;

import java.util.Collections;
import java.util.List;

/**
 * Thrown when metadata contains blocking validation errors.
 */
public final class MetadataValidationException extends RuntimeException {

    private final List<ValidationIssue> issues;

    /**
     * Creates an exception carrying the blocking issues.
     *
     * @param issues the blocking issues
     */
    public MetadataValidationException(List<ValidationIssue> issues) {
        super(issues.stream()
                .map(issue -> issue.path() + ": " + issue.message())
                .reduce((a, b) -> a + "; " + b)
                .orElse("metadata validation failed"));
        this.issues = Collections.unmodifiableList(issues);
    }

    /**
     * The issues that triggered this exception.
     *
     * @return the issues
     */
    public List<ValidationIssue> issues() {
        return issues;
    }
}
