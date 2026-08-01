package dev.vibespring.model;

import dev.vibespring.model.enums.CascadeType;
import dev.vibespring.model.enums.FetchType;
import dev.vibespring.model.enums.RelationshipType;

import java.util.List;
import java.util.Objects;

/**
 * A relationship between the owning entity and a target entity.
 *
 * <p>Both sides of a bidirectional relationship are declared explicitly: the owning side declares
 * the join column while the inverse side sets {@code mappedBy} to the owning field name. The
 * relationship resolver in the core module validates that declarations pair up correctly.</p>
 *
 * @param name         the field name of this side of the relationship
 * @param type         the cardinality
 * @param targetEntity the name of the target {@link Entity}
 * @param mappedBy     the owning field name for the inverse side of a bidirectional relationship
 * @param joinColumn   the owning foreign key column name; derived when null
 * @param owning       whether this side owns the relationship
 * @param cascade      the cascade operations
 * @param fetch        the fetch strategy
 * @param orphanRemoval whether orphans should be removed
 * @param comment      a human readable description
 */
public record Relationship(
        String name,
        RelationshipType type,
        String targetEntity,
        String mappedBy,
        String joinColumn,
        Boolean owning,
        List<CascadeType> cascade,
        FetchType fetch,
        boolean orphanRemoval,
        String comment) {

    /**
     * Creates a relationship and copies its collections defensively.
     *
     * @param name          the field name
     * @param type          the cardinality
     * @param targetEntity  the target entity name
     * @param mappedBy      the inverse-side owning field name
     * @param joinColumn    the owning foreign key column name
     * @param owning        whether this side owns the relationship
     * @param cascade       the cascade operations
     * @param fetch         the fetch strategy
     * @param orphanRemoval whether orphans should be removed
     * @param comment       a human readable description
     */
    public Relationship {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(targetEntity, "targetEntity must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (owning == null) {
            owning = true;
        }
        if (fetch == null) {
            fetch = FetchType.LAZY;
        }
        if (type == RelationshipType.MANY_TO_MANY && owning && mappedBy != null) {
            throw new IllegalArgumentException(
                    "owning MANY_TO_MANY relationships must not declare mappedBy");
        }
        cascade = ModelCollections.listOf(cascade);
    }

    /**
     * Returns a new builder.
     *
     * @return the builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link Relationship}.
     */
    public static final class Builder {

        private String name;
        private RelationshipType type;
        private String targetEntity;
        private String mappedBy;
        private String joinColumn;
        private boolean owning = true;
        private final List<CascadeType> cascade = new java.util.ArrayList<>();
        private FetchType fetch = FetchType.LAZY;
        private boolean orphanRemoval;
        private String comment;

        private Builder() {
        }

        /**
         * Sets the field name of this side.
         *
         * @param name the field name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the cardinality.
         *
         * @param type the cardinality
         * @return this builder
         */
        public Builder type(RelationshipType type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the target entity name.
         *
         * @param targetEntity the target entity name
         * @return this builder
         */
        public Builder targetEntity(String targetEntity) {
            this.targetEntity = targetEntity;
            return this;
        }

        /**
         * Sets the inverse-side owning field name.
         *
         * @param mappedBy the owning field name
         * @return this builder
         */
        public Builder mappedBy(String mappedBy) {
            this.mappedBy = mappedBy;
            return this;
        }

        /**
         * Sets the owning foreign key column name.
         *
         * @param joinColumn the column name
         * @return this builder
         */
        public Builder joinColumn(String joinColumn) {
            this.joinColumn = joinColumn;
            return this;
        }

        /**
         * Sets whether this side owns the relationship.
         *
         * @param owning whether owning
         * @return this builder
         */
        public Builder owning(boolean owning) {
            this.owning = owning;
            return this;
        }

        /**
         * Adds a cascade operation.
         *
         * @param cascadeType the operation
         * @return this builder
         */
        public Builder cascade(CascadeType cascadeType) {
            this.cascade.add(cascadeType);
            return this;
        }

        /**
         * Adds all cascade operations.
         *
         * @param cascadeTypes the operations
         * @return this builder
         */
        public Builder cascadeAll(List<CascadeType> cascadeTypes) {
            this.cascade.addAll(cascadeTypes);
            return this;
        }

        /**
         * Sets the fetch strategy.
         *
         * @param fetch the strategy
         * @return this builder
         */
        public Builder fetch(FetchType fetch) {
            this.fetch = fetch;
            return this;
        }

        /**
         * Sets whether orphans should be removed.
         *
         * @param orphanRemoval whether orphan removal
         * @return this builder
         */
        public Builder orphanRemoval(boolean orphanRemoval) {
            this.orphanRemoval = orphanRemoval;
            return this;
        }

        /**
         * Sets the human readable description.
         *
         * @param comment the description
         * @return this builder
         */
        public Builder comment(String comment) {
            this.comment = comment;
            return this;
        }

        /**
         * Builds the relationship.
         *
         * @return the relationship
         */
        public Relationship build() {
            return new Relationship(name, type, targetEntity, mappedBy, joinColumn, owning,
                    cascade, fetch, orphanRemoval, comment);
        }
    }
}
