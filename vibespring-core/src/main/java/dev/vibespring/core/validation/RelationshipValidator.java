package dev.vibespring.core.validation;

import dev.vibespring.model.Entity;
import dev.vibespring.model.Project;
import dev.vibespring.model.Relationship;
import dev.vibespring.model.enums.RelationshipType;

import java.util.Locale;
import java.util.Optional;

/**
 * Validates relationship pairing: inverse sides must reference an owning side of a compatible
 * type, and exactly one side of a bidirectional pair may own the association.
 */
public final class RelationshipValidator implements MetadataValidator {

    @Override
    public String name() {
        return "relationship";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        for (Entity entity : project.entities()) {
            for (Relationship relationship : entity.relationships()) {
                String path = "entities[" + entity.name() + "].relationships["
                        + relationship.name() + "]";
                Optional<Entity> target = findEntity(project, relationship.targetEntity());
                if (target.isEmpty()) {
                    context.error(path, "DEPENDENCY.TARGET_ENTITY_MISSING",
                            "relationship targets unknown entity '"
                                    + relationship.targetEntity() + "'");
                    continue;
                }
                validateSide(entity, relationship, target.get(), path, context);
            }
        }
    }

    private void validateSide(Entity owner, Relationship side, Entity target, String path,
                              ValidationContext context) {
        if (side.owning() && side.mappedBy() != null) {
            context.error(path, "RELATIONSHIP.OWNER_WITH_MAPPED_BY",
                    "the owning side of a relationship must not declare mappedBy");
            return;
        }
        if (side.mappedBy() == null) {
            validateUnidirectional(owner, side, target, path, context);
            return;
        }
        validateBidirectional(owner, side, target, path, context);
    }

    private void validateUnidirectional(Entity owner, Relationship side, Entity target, String path,
                                        ValidationContext context) {
        if (!side.owning()) {
            context.error(path, "RELATIONSHIP.NO_OWNER",
                    "unidirectional relationship must be the owning side (owning=true)");
            return;
        }
        Optional<Relationship> partner = target.relationships().stream()
                .filter(candidate ->
                        side.name().toLowerCase(Locale.ROOT)
                                .equals(normalized(candidate.mappedBy()))
                                && candidate.targetEntity().equalsIgnoreCase(owner.name()))
                .findFirst();
        if (partner.isEmpty()) {
            return;
        }
        Relationship inverse = partner.get();
        if (inverse.owning()) {
            context.warning(path, "RELATIONSHIP.UNMATCHED_INVERSE",
                    "the inverse side '" + inverse.name() + "' on target '" + target.name()
                            + "' declares mappedBy but is also the owning side; "
                            + "it should declare owning=false");
        }
        if (!compatible(side.type(), inverse.type())) {
            context.error(path, "RELATIONSHIP.TYPE_MISMATCH",
                    "relationship type " + side.type() + " is not compatible with inverse "
                            + "side type " + inverse.type());
        }
    }

    private void validateBidirectional(Entity owner, Relationship side, Entity target, String path,
                                       ValidationContext context) {
        if (side.owning()) {
            context.error(path, "RELATIONSHIP.INVERSE_MUST_NOT_OWN",
                    "the inverse side (mappedBy set) must declare owning=false");
            return;
        }
        Optional<Relationship> ownerSide = findOwnerSide(target, side.mappedBy(), owner.name());
        if (ownerSide.isEmpty()) {
            context.error(path, "RELATIONSHIP.MAPPED_BY_MISSING",
                    "target entity '" + target.name() + "' has no relationship named '"
                            + side.mappedBy() + "' targeting '" + owner.name() + "'");
            return;
        }
        Relationship partner = ownerSide.get();
        if (!partner.owning()) {
            context.error(path, "RELATIONSHIP.NO_OWNER",
                    "neither side of the '" + owner.name() + " <-> " + target.name()
                            + "' association owns the relationship");
        }
        if (!compatible(side.type(), partner.type())) {
            context.error(path, "RELATIONSHIP.TYPE_MISMATCH",
                    "inverse relationship type " + side.type() + " is not compatible with owning "
                            + "side type " + partner.type());
        }
    }

    private Optional<Relationship> findOwnerSide(Entity target, String mappedBy, String ownerName) {
        return target.relationships().stream()
                .filter(candidate -> candidate.name().equalsIgnoreCase(mappedBy)
                        && candidate.targetEntity().equalsIgnoreCase(ownerName))
                .findFirst();
    }

    private Optional<Entity> findEntity(Project project, String name) {
        return project.entities().stream()
                .filter(entity -> entity.name().equalsIgnoreCase(name))
                .findFirst();
    }

    private static String normalized(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private static boolean compatible(RelationshipType inverse, RelationshipType owning) {
        return switch (inverse) {
            case ONE_TO_MANY -> owning == RelationshipType.MANY_TO_ONE;
            case MANY_TO_ONE -> owning == RelationshipType.ONE_TO_MANY;
            case ONE_TO_ONE -> owning == RelationshipType.ONE_TO_ONE;
            case MANY_TO_MANY -> owning == RelationshipType.MANY_TO_MANY;
        };
    }
}
