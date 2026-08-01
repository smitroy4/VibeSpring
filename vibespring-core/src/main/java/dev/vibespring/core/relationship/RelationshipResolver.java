package dev.vibespring.core.relationship;

import dev.vibespring.model.Entity;
import dev.vibespring.model.Project;
import dev.vibespring.model.Relationship;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Resolves relationship declarations into their target entities.
 *
 * <p>This resolver is structural: it pairs each relationship with its target entity. It assumes
 * the project has been validated; missing targets are reported as an {@link IllegalStateException}
 * because they should have been caught earlier by the validation engine.</p>
 */
public final class RelationshipResolver {

    private final Map<String, Entity> entitiesByName;

    /**
     * Creates a resolver for the given project.
     *
     * @param project the project
     */
    public RelationshipResolver(Project project) {
        entitiesByName = project.entities().stream()
                .collect(Collectors.toMap(
                        entity -> entity.name().toLowerCase(Locale.ROOT),
                        entity -> entity,
                        (first, second) -> {
                            throw new IllegalArgumentException(
                                    "duplicate entity name '" + first.name() + "'");
                        }));
    }

    /**
     * Resolves every relationship of the project.
     *
     * @return the resolved relationships
     * @throws IllegalStateException if a relationship references a missing entity
     */
    public List<ResolvedRelationship> resolve() {
        List<ResolvedRelationship> result = new ArrayList<>();
        for (Entity entity : entitiesByName.values()) {
            for (Relationship relationship : entity.relationships()) {
                Entity target = lookup(relationship.targetEntity());
                if (target == null) {
                    throw new IllegalStateException(
                            "relationship '" + relationship.name() + "' on entity '"
                                    + entity.name() + "' references unknown entity '"
                                    + relationship.targetEntity() + "'");
                }
                result.add(new ResolvedRelationship(entity, relationship, target));
            }
        }
        return List.copyOf(result);
    }

    /**
     * Resolves the relationships owned by one entity.
     *
     * @param entity the entity
     * @return the resolved relationships declared on the entity
     */
    public List<ResolvedRelationship> resolveFor(Entity entity) {
        return resolve().stream()
                .filter(resolved -> resolved.owner().equals(entity))
                .toList();
    }

    private Entity lookup(String name) {
        return entitiesByName.get(name.toLowerCase(Locale.ROOT));
    }
}
