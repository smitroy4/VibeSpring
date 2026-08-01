package dev.vibespring.core.validation;

import dev.vibespring.model.DtoDefinition;
import dev.vibespring.model.DtoField;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.Project;
import dev.vibespring.model.RepositoryDefinition;
import dev.vibespring.model.Relationship;

import java.util.Locale;
import java.util.Optional;

/**
 * Validates every named reference against the rest of the project.
 *
 * <p>This is the single place where entity, DTO, query and field references are resolved. Keeping
 * reference checking here guarantees that no other validator duplicates the logic.</p>
 */
public final class DependencyValidator implements MetadataValidator {

    @Override
    public String name() {
        return "dependency";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        for (Entity entity : project.entities()) {
            String path = "entities[" + entity.name() + "]";
            for (Relationship relationship : entity.relationships()) {
                if (findEntity(project, relationship.targetEntity()).isEmpty()) {
                    context.error(path + ".relationships[" + relationship.name() + "]",
                            "DEPENDENCY.TARGET_ENTITY_MISSING",
                            "relationship targets unknown entity '"
                                    + relationship.targetEntity() + "'");
                }
            }
        }
        for (DtoDefinition dto : project.dtos()) {
            String path = "dtos[" + (dto.name() != null ? dto.name() : dto.entity()) + "]";
            Optional<Entity> entity = findEntity(project, dto.entity());
            if (entity.isEmpty()) {
                context.error(path, "DEPENDENCY.ENTITY_MISSING",
                        "DTO references unknown entity '" + dto.entity() + "'");
                continue;
            }
            for (DtoField field : dto.fields()) {
                if (field.ignored()) {
                    continue;
                }
                if (findField(entity.get(), field.source()).isEmpty()) {
                    context.error(path + ".fields[" + field.source() + "]",
                            "DEPENDENCY.FIELD_MISSING",
                            "DTO references unknown field '" + field.source()
                                    + "' on entity '" + dto.entity() + "'");
                }
            }
        }
        for (RepositoryDefinition repository : project.repositories()) {
            String path = "repositories[" + (repository.name() != null
                    ? repository.name() : repository.entity()) + "]";
            if (findEntity(project, repository.entity()).isEmpty()) {
                context.error(path, "DEPENDENCY.ENTITY_MISSING",
                        "repository references unknown entity '" + repository.entity() + "'");
            }
        }
    }

    private Optional<Entity> findEntity(Project project, String name) {
        return project.entities().stream()
                .filter(entity -> entity.name().equalsIgnoreCase(name))
                .findFirst();
    }

    private Optional<Field> findField(Entity entity, String name) {
        return entity.fields().stream()
                .filter(field -> field.name().toLowerCase(Locale.ROOT)
                        .equals(name.toLowerCase(Locale.ROOT)))
                .findFirst();
    }
}
