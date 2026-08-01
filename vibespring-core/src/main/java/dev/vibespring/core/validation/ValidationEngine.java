package dev.vibespring.core.validation;

import dev.vibespring.model.Project;

import java.util.List;
import java.util.Objects;

/**
 * The entry point of the validation engine.
 *
 * <p>Runs a configurable set of {@link MetadataValidator}s over a project. Validation always
 * collects every issue; callers decide whether to fail fast via {@link #validateOrThrow}.</p>
 */
public final class ValidationEngine {

    private final List<MetadataValidator> validators;

    /**
     * Creates a validation engine.
     *
     * @param validators the validators to run, in order
     */
    public ValidationEngine(List<MetadataValidator> validators) {
        this.validators = List.copyOf(validators);
    }

    /**
     * Creates a validation engine with the standard set of validators.
     *
     * @return the engine
     */
    public static ValidationEngine defaults() {
        return new ValidationEngine(StandardValidators.all());
    }

    /**
     * Validates the project and returns every issue found.
     *
     * @param project the project to validate
     * @return the issues, possibly empty
     */
    public List<ValidationIssue> validate(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        ValidationContext context = new ValidationContext();
        for (MetadataValidator validator : validators) {
            validator.validate(project, context);
        }
        return context.issues();
    }

    /**
     * Validates the project and fails fast when any blocking issue exists.
     *
     * @param project the project to validate
     * @throws MetadataValidationException if any error-level issue is found
     */
    public void validateOrThrow(Project project) {
        List<ValidationIssue> issues = validate(project);
        if (issues.stream().anyMatch(ValidationIssue::isError)) {
            throw new MetadataValidationException(issues);
        }
    }
}
