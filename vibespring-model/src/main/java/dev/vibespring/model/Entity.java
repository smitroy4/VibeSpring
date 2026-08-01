package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * A persistent aggregate described entirely by metadata.
 *
 * <p>An entity never contains generated code; it is the description from which the entity
 * generator derives the JPA class.</p>
 *
 * @param name              the entity name, used to derive the class name
 * @param tableName         the physical table name; derived when null
 * @param schema            the database schema, if any
 * @param comment           a human readable description
 * @param auditable         whether audit columns (created/updated) are maintained
 * @param softDelete        whether records are soft-deleted
 * @param optimisticLocking whether an optimistic lock version column is maintained
 * @param fields            the persistent attributes
 * @param relationships     the declared relationships
 * @param indexes           the database indexes
 * @param security          entity-level security rules
 */
public record Entity(
        String name,
        String tableName,
        String schema,
        String comment,
        boolean auditable,
        boolean softDelete,
        boolean optimisticLocking,
        List<Field> fields,
        List<Relationship> relationships,
        List<IndexDefinition> indexes,
        List<SecurityRule> security) {

    /**
     * Creates an entity and copies its collections defensively.
     *
     * @param name              the entity name
     * @param tableName         the physical table name
     * @param schema            the database schema
     * @param comment           a human readable description
     * @param auditable         whether audit columns are maintained
     * @param softDelete        whether records are soft-deleted
     * @param optimisticLocking whether an optimistic lock version column is maintained
     * @param fields            the persistent attributes
     * @param relationships     the declared relationships
     * @param indexes           the database indexes
     * @param security          entity-level security rules
     */
    public Entity {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        fields = ModelCollections.listOf(fields);
        relationships = ModelCollections.listOf(relationships);
        indexes = ModelCollections.listOf(indexes);
        security = ModelCollections.listOf(security);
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
     * Fluent builder for {@link Entity}.
     */
    public static final class Builder {

        private String name;
        private String tableName;
        private String schema;
        private String comment;
        private boolean auditable;
        private boolean softDelete;
        private boolean optimisticLocking;
        private final List<Field> fields = new java.util.ArrayList<>();
        private final List<Relationship> relationships = new java.util.ArrayList<>();
        private final List<IndexDefinition> indexes = new java.util.ArrayList<>();
        private final List<SecurityRule> security = new java.util.ArrayList<>();

        private Builder() {
        }

        /**
         * Sets the entity name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the physical table name.
         *
         * @param tableName the table name
         * @return this builder
         */
        public Builder tableName(String tableName) {
            this.tableName = tableName;
            return this;
        }

        /**
         * Sets the database schema.
         *
         * @param schema the schema
         * @return this builder
         */
        public Builder schema(String schema) {
            this.schema = schema;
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
         * Sets whether audit columns are maintained.
         *
         * @param auditable whether auditable
         * @return this builder
         */
        public Builder auditable(boolean auditable) {
            this.auditable = auditable;
            return this;
        }

        /**
         * Sets whether records are soft-deleted.
         *
         * @param softDelete whether soft delete
         * @return this builder
         */
        public Builder softDelete(boolean softDelete) {
            this.softDelete = softDelete;
            return this;
        }

        /**
         * Sets whether an optimistic lock version column is maintained.
         *
         * @param optimisticLocking whether optimistic locking
         * @return this builder
         */
        public Builder optimisticLocking(boolean optimisticLocking) {
            this.optimisticLocking = optimisticLocking;
            return this;
        }

        /**
         * Adds a field.
         *
         * @param field the field
         * @return this builder
         */
        public Builder field(Field field) {
            this.fields.add(field);
            return this;
        }

        /**
         * Adds all fields.
         *
         * @param fields the fields
         * @return this builder
         */
        public Builder fields(List<Field> fields) {
            this.fields.addAll(fields);
            return this;
        }

        /**
         * Adds a relationship.
         *
         * @param relationship the relationship
         * @return this builder
         */
        public Builder relationship(Relationship relationship) {
            this.relationships.add(relationship);
            return this;
        }

        /**
         * Adds all relationships.
         *
         * @param relationships the relationships
         * @return this builder
         */
        public Builder relationships(List<Relationship> relationships) {
            this.relationships.addAll(relationships);
            return this;
        }

        /**
         * Adds an index definition.
         *
         * @param index the index
         * @return this builder
         */
        public Builder index(IndexDefinition index) {
            this.indexes.add(index);
            return this;
        }

        /**
         * Adds all index definitions.
         *
         * @param indexes the indexes
         * @return this builder
         */
        public Builder indexes(List<IndexDefinition> indexes) {
            this.indexes.addAll(indexes);
            return this;
        }

        /**
         * Adds a security rule.
         *
         * @param rule the rule
         * @return this builder
         */
        public Builder security(SecurityRule rule) {
            this.security.add(rule);
            return this;
        }

        /**
         * Adds all security rules.
         *
         * @param rules the rules
         * @return this builder
         */
        public Builder securityAll(List<SecurityRule> rules) {
            this.security.addAll(rules);
            return this;
        }

        /**
         * Builds the entity.
         *
         * @return the entity
         */
        public Entity build() {
            return new Entity(name, tableName, schema, comment, auditable, softDelete,
                    optimisticLocking, fields, relationships, indexes, security);
        }
    }
}
