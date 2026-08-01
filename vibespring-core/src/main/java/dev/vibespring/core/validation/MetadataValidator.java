package dev.vibespring.core.validation;

import dev.vibespring.model.Project;

/**
 * A single, focused validation rule over a project.
 *
 * <p>Validators are small and independent. They must report every issue they find into the
 * context and must never throw for invalid input; throwing is reserved for {@link
 * ValidationEngine#validateOrThrow}.</p>
 */
public interface MetadataValidator {

    /**
     * The stable name of this validator, used for diagnostics and ordering.
     *
     * @return the validator name
     */
    String name();

    /**
     * Validates the project, reporting issues into the context.
     *
     * @param project the project to validate
     * @param context the issue accumulator
     */
    void validate(Project project, ValidationContext context);
}
