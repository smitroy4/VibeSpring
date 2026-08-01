package dev.vibespring.core.validation;

import dev.vibespring.model.DtoDefinition;
import dev.vibespring.model.MappingDefinition;
import dev.vibespring.model.Project;

/**
 * Validates mapping definitions: the referenced DTO must belong to the referenced entity.
 */
public final class MappingValidator implements MetadataValidator {

    @Override
    public String name() {
        return "mapping";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        for (MappingDefinition mapping : project.mappings()) {
            String path = "mappings[" + mapping.entity() + " -> " + mapping.dto() + "]";
            boolean entityExists = project.entities().stream()
                    .anyMatch(entity -> entity.name().equalsIgnoreCase(mapping.entity()));
            if (!entityExists) {
                context.error(path, "DEPENDENCY.ENTITY_MISSING",
                        "mapping references unknown entity '" + mapping.entity() + "'");
                continue;
            }
            boolean dtoExists = project.dtos().stream()
                    .anyMatch(dto -> mapping.dto().equalsIgnoreCase(dto.name()));
            if (!dtoExists) {
                context.error(path, "DEPENDENCY.DTO_MISSING",
                        "mapping references unknown DTO '" + mapping.dto() + "'");
                continue;
            }
            DtoDefinition dto = project.dtos().stream()
                    .filter(candidate -> mapping.dto().equalsIgnoreCase(candidate.name()))
                    .findFirst()
                    .orElseThrow();
            if (!mapping.entity().equalsIgnoreCase(dto.entity())) {
                context.error(path, "MAPPING.DTO_ENTITY_MISMATCH",
                        "DTO '" + mapping.dto() + "' belongs to entity '" + dto.entity()
                                + "', not '" + mapping.entity() + "'");
            }
        }
    }
}
