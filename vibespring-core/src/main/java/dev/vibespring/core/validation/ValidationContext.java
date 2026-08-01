package dev.vibespring.core.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Accumulates validation issues produced by one validation pass.
 *
 * <p>Validators report into a context; the context never throws during accumulation. A single
 * pass collects every issue so users can fix all problems at once instead of failing fast on the
 * first one.</p>
 */
public final class ValidationContext {

    private final List<ValidationIssue> issues = new ArrayList<>();

    /**
     * Records an error issue.
     *
     * @param path    the metadata path
     * @param code    the problem code
     * @param message the description
     */
    public void error(String path, String code, String message) {
        issues.add(new ValidationIssue(Severity.ERROR, path, code, message));
    }

    /**
     * Records a warning issue.
     *
     * @param path    the metadata path
     * @param code    the problem code
     * @param message the description
     */
    public void warning(String path, String code, String message) {
        issues.add(new ValidationIssue(Severity.WARNING, path, code, message));
    }

    /**
     * Returns a read-only snapshot of the collected issues.
     *
     * @return the issues
     */
    public List<ValidationIssue> issues() {
        return Collections.unmodifiableList(issues);
    }

    /**
     * Whether any blocking issue was collected.
     *
     * @return true if at least one error was reported
     */
    public boolean hasErrors() {
        return issues.stream().anyMatch(ValidationIssue::isError);
    }
}
