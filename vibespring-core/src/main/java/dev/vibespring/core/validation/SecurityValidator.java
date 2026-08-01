package dev.vibespring.core.validation;

import dev.vibespring.model.Project;
import dev.vibespring.model.SecurityRule;
import dev.vibespring.model.enums.AuthenticationMode;

/**
 * Validates project security configuration.
 */
public final class SecurityValidator implements MetadataValidator {

    @Override
    public String name() {
        return "security";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        if (!project.security().enabled()) {
            return;
        }
        if (project.security().authentication() == AuthenticationMode.NONE) {
            context.warning("security", "SECURITY.NO_AUTHENTICATION",
                    "security is enabled but authentication is NONE; rules will not protect endpoints");
        }
        for (SecurityRule rule : project.security().rules()) {
            String path = "security.rules[" + (rule.entity() != null ? rule.entity() : "global") + "]";
            if (rule.roles().isEmpty()) {
                context.warning(path, "SECURITY.NO_ROLES",
                        "rule grants no roles and will be ignored");
            }
            if (rule.entity() != null
                    && project.entities().stream()
                            .noneMatch(entity -> entity.name().equalsIgnoreCase(rule.entity()))) {
                context.error(path, "DEPENDENCY.ENTITY_MISSING",
                        "security rule references unknown entity '" + rule.entity() + "'");
            }
        }
    }
}
