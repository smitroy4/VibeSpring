package dev.vibespring.core.validation;

import dev.vibespring.model.DtoDefinition;
import dev.vibespring.model.DtoField;
import dev.vibespring.model.Project;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Validates DTO definition structure: unique names and well-formed identifiers.
 *
 * <p>Cross references to entities and entity fields are checked by {@link DependencyValidator}.</p>
 */
public final class DtoValidator implements MetadataValidator {

    @Override
    public String name() {
        return "dto";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        Set<String> seenNames = new HashSet<>();
        for (DtoDefinition dto : project.dtos()) {
            String path = "dtos[" + dto.name() + "]";
            if (dto.name() != null) {
                if (!JavaIdentifiers.isJavaIdentifier(dto.name())) {
                    context.error(path, "DTO.INVALID_NAME",
                            "DTO name '" + dto.name() + "' "
                                    + JavaIdentifiers.identifierMessage());
                }
                if (!seenNames.add(dto.name().toLowerCase(Locale.ROOT))) {
                    context.error(path, "DTO.DUPLICATE_NAME",
                            "DTO name '" + dto.name() + "' is already used");
                }
            }
            for (DtoField field : dto.fields()) {
                if (field.targetName() != null && !JavaIdentifiers.isJavaIdentifier(field.targetName())) {
                    context.error(path + ".fields[" + field.source() + "]",
                            "DTO.INVALID_FIELD_NAME",
                            "DTO field name '" + field.targetName() + "' "
                                    + JavaIdentifiers.identifierMessage());
                }
            }
        }
    }
}
