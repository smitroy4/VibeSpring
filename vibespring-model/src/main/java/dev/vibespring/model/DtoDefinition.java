package dev.vibespring.model;

import dev.vibespring.model.enums.DtoKind;

import java.util.List;
import java.util.Objects;

/**
 * A data transfer object described by metadata.
 *
 * <p>When {@code fields} is empty the DTO mirrors every non-ignored field of the referenced
 * entity. Explicit {@link DtoField} entries can rename, include, or exclude components.</p>
 *
 * @param name        the DTO name; derived from the entity and kind when null
 * @param entity      the name of the source {@link Entity}
 * @param kind        the role of the DTO
 * @param fields      the explicit field mappings; empty means "derive from entity"
 * @param description a human readable description
 */
public record DtoDefinition(String name, String entity, DtoKind kind, List<DtoField> fields,
                            String description) {

    /**
     * Creates a DTO definition.
     *
     * @param name        the DTO name
     * @param entity      the source entity name
     * @param kind        the role of the DTO
     * @param fields      the explicit field mappings
     * @param description a human readable description
     */
    public DtoDefinition {
        Objects.requireNonNull(entity, "entity must not be null");
        if (kind == null) {
            kind = DtoKind.CUSTOM;
        }
        fields = ModelCollections.listOf(fields);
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
     * Fluent builder for {@link DtoDefinition}.
     */
    public static final class Builder {

        private String name;
        private String entity;
        private DtoKind kind = DtoKind.CUSTOM;
        private final List<DtoField> fields = new java.util.ArrayList<>();
        private String description;

        private Builder() {
        }

        /**
         * Sets the DTO name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the source entity name.
         *
         * @param entity the entity name
         * @return this builder
         */
        public Builder entity(String entity) {
            this.entity = entity;
            return this;
        }

        /**
         * Sets the role of the DTO.
         *
         * @param kind the role
         * @return this builder
         */
        public Builder kind(DtoKind kind) {
            this.kind = kind;
            return this;
        }

        /**
         * Adds a field mapping.
         *
         * @param field the mapping
         * @return this builder
         */
        public Builder field(DtoField field) {
            this.fields.add(field);
            return this;
        }

        /**
         * Adds all field mappings.
         *
         * @param fields the mappings
         * @return this builder
         */
        public Builder fields(List<DtoField> fields) {
            this.fields.addAll(fields);
            return this;
        }

        /**
         * Sets the human readable description.
         *
         * @param description the description
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Builds the DTO definition.
         *
         * @return the definition
         */
        public DtoDefinition build() {
            return new DtoDefinition(name, entity, kind, fields, description);
        }
    }
}
