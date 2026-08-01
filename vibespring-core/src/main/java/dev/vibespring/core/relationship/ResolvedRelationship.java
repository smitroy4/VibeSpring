package dev.vibespring.core.relationship;

import dev.vibespring.model.Entity;
import dev.vibespring.model.Relationship;
import dev.vibespring.model.enums.RelationshipType;

/**
 * A relationship resolved against the project model.
 *
 * <p>Resolution attaches the actual {@link Entity} instance referenced by the relationship so
 * generators never look entities up by name themselves.</p>
 *
 * @param owner        the entity declaring the relationship
 * @param relationship the relationship as declared in metadata
 * @param target       the resolved target entity
 */
public record ResolvedRelationship(Entity owner, Relationship relationship, Entity target) {

    /**
     * Whether this side declares the inverse side of a bidirectional association.
     *
     * @return true if the relationship declares {@code mappedBy}
     */
    public boolean isBidirectional() {
        return relationship.mappedBy() != null;
    }

    /**
     * Whether the Java member on this side is a collection.
     *
     * @return true for one-to-many and many-to-many cardinalities
     */
    public boolean isCollection() {
        RelationshipType type = relationship.type();
        return type == RelationshipType.ONE_TO_MANY || type == RelationshipType.MANY_TO_MANY;
    }
}
