package dev.vibespring.core.validation;

import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.Project;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Validates entity-level structure: unique names, unique fields, identifiers and primary keys.
 */
public final class EntityValidator implements MetadataValidator {

    @Override
    public String name() {
        return "entity";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        Set<String> seenNames = new HashSet<>();
        for (Entity entity : project.entities()) {
            String path = "entities[" + entity.name() + "]";
            String lowered = entity.name().toLowerCase(Locale.ROOT);
            if (!seenNames.add(lowered)) {
                context.error(path, "ENTITY.DUPLICATE_NAME",
                        "entity name '" + entity.name() + "' is already used");
            }
            validateFields(entity, path, context);
            validateRelationshipNames(entity, path, context);
        }
    }

    private void validateFields(Entity entity, String path, ValidationContext context) {
        if (entity.fields().isEmpty()) {
            context.warning(path, "ENTITY.NO_FIELDS", "entity has no fields");
        }
        Set<String> seenFields = new HashSet<>();
        long primaryKeys = 0;
        for (Field field : entity.fields()) {
            String fieldPath = path + ".fields[" + field.name() + "]";
            if (!JavaIdentifiers.isJavaIdentifier(field.name())) {
                context.error(fieldPath, "FIELD.INVALID_NAME",
                        "field name '" + field.name() + "' " + JavaIdentifiers.identifierMessage());
            }
            if (!seenFields.add(field.name().toLowerCase(Locale.ROOT))) {
                context.error(fieldPath, "FIELD.DUPLICATE_NAME",
                        "field name '" + field.name() + "' is already used");
            }
            if (field.primaryKey()) {
                primaryKeys++;
            }
        }
        if (primaryKeys == 0) {
            context.error(path, "ENTITY.NO_PRIMARY_KEY",
                    "entity must declare exactly one primary key field");
        } else if (primaryKeys > 1) {
            context.warning(path, "ENTITY.MULTIPLE_PRIMARY_KEYS",
                    "entity declares " + primaryKeys + " primary key fields");
        }
    }

    private void validateRelationshipNames(Entity entity, String path, ValidationContext context) {
        Set<String> fieldNames = new HashSet<>();
        entity.fields().forEach(field -> fieldNames.add(field.name().toLowerCase(Locale.ROOT)));
        Set<String> seenRelationships = new HashSet<>();
        entity.relationships().forEach(relationship -> {
            String relationshipPath = path + ".relationships[" + relationship.name() + "]";
            String lowered = relationship.name().toLowerCase(Locale.ROOT);
            if (fieldNames.contains(lowered)) {
                context.error(relationshipPath, "RELATIONSHIP.CONFLICTS_WITH_FIELD",
                        "relationship name '" + relationship.name() + "' conflicts with a field");
            }
            if (!seenRelationships.add(lowered)) {
                context.error(relationshipPath, "RELATIONSHIP.DUPLICATE_NAME",
                        "relationship name '" + relationship.name() + "' is already used");
            }
        });
    }
}
