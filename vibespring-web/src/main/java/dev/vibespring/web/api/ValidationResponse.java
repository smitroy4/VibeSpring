package dev.vibespring.web.api;

import dev.vibespring.core.validation.ValidationIssue;

import java.util.List;
import java.util.Objects;

/**
 * The response of a validation request.
 *
 * @param valid whether the metadata has no blocking issues
 * @param issues all issues found, blocking and non-blocking
 */
public record ValidationResponse(boolean valid, List<ValidationIssue> issues) {

    /**
     * Creates a validation response.
     *
     * @param valid  whether the metadata is valid
     * @param issues the issues
     */
    public ValidationResponse {
        Objects.requireNonNull(issues, "issues must not be null");
    }
}
