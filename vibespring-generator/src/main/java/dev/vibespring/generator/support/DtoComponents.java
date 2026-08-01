package dev.vibespring.generator.support;

import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.enums.DtoKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * The single source of truth for the components of the default DTOs of an entity.
 *
 * <p>The DTO generator, the MapStruct generator and the service generator must all agree on which
 * fields appear in the default response, create-request and update-request DTOs. This class
 * computes that shape once.</p>
 */
public final class DtoComponents {

    /**
     * One component of a default DTO.
     *
     * @param name  the metadata field name (or audit pseudo-field name)
     * @param field the source entity field; null for audit pseudo-fields
     * @param audit whether this is an audit pseudo-field
     */
    public record Component(String name, Field field, boolean audit) {
    }

    private DtoComponents() {
    }

    /**
     * Computes the components of a default DTO for an entity.
     *
     * @param context the generation context
     * @param entity  the entity
     * @param kind    the DTO kind
     * @return the components
     */
    public static List<Component> of(GenerationContext context, Entity entity, DtoKind kind) {
        Objects.requireNonNull(context, "context must not be null");
        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(kind, "kind must not be null");

        List<Component> components = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Field field : entity.fields()) {
            if (excluded(context, entity, field, kind)) {
                continue;
            }
            components.add(new Component(field.name(), field, false));
            names.add(field.name().toLowerCase(Locale.ROOT));
        }
        if (entity.auditable() && isReadKind(kind)) {
            addAudit(components, names, "createdAt");
            addAudit(components, names, "updatedAt");
        }
        return components;
    }

    private static void addAudit(List<Component> components, List<String> names, String name) {
        if (!names.contains(name)) {
            components.add(new Component(name, null, true));
            names.add(name);
        }
    }

    /**
     * Whether a kind carries request validation constraints.
     *
     * @param kind the kind
     * @return true for request kinds
     */
    public static boolean isRequestKind(DtoKind kind) {
        return kind == DtoKind.CREATE_REQUEST || kind == DtoKind.UPDATE_REQUEST;
    }

    private static boolean isReadKind(DtoKind kind) {
        return kind == DtoKind.RESPONSE || kind == DtoKind.CUSTOM;
    }

    private static boolean excluded(GenerationContext context, Entity entity, Field field,
                                    DtoKind kind) {
        if (isInternal(field)) {
            return true;
        }
        if (isReadKind(kind)) {
            return false;
        }
        return field.primaryKey() || isAudit(entity, field);
    }

    private static boolean isInternal(Field field) {
        String name = field.name().toLowerCase(Locale.ROOT);
        return "deleted".equals(name) || "version".equals(name);
    }

    private static boolean isAudit(Entity entity, Field field) {
        if (!entity.auditable()) {
            return false;
        }
        String name = field.name().toLowerCase(Locale.ROOT);
        return "createdat".equals(name) || "updatedat".equals(name);
    }
}
