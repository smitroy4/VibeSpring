package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * A MapStruct mapping between an entity and a DTO.
 *
 * @param entity            the source entity name
 * @param dto               the target DTO name
 * @param ignoreUpdateFields the entity fields excluded from the update mapping
 */
public record MappingDefinition(String entity, String dto, List<String> ignoreUpdateFields) {

    /**
     * Creates a mapping definition.
     *
     * @param entity             the source entity name
     * @param dto                the target DTO name
     * @param ignoreUpdateFields the fields excluded from the update mapping
     */
    public MappingDefinition {
        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(dto, "dto must not be null");
        ignoreUpdateFields = ModelCollections.listOf(ignoreUpdateFields);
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
     * Fluent builder for {@link MappingDefinition}.
     */
    public static final class Builder {

        private String entity;
        private String dto;
        private final List<String> ignoreUpdateFields = new java.util.ArrayList<>();

        private Builder() {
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
         * Sets the target DTO name.
         *
         * @param dto the DTO name
         * @return this builder
         */
        public Builder dto(String dto) {
            this.dto = dto;
            return this;
        }

        /**
         * Adds a field excluded from the update mapping.
         *
         * @param field the field name
         * @return this builder
         */
        public Builder ignoreUpdateField(String field) {
            this.ignoreUpdateFields.add(field);
            return this;
        }

        /**
         * Adds all fields excluded from the update mapping.
         *
         * @param fields the field names
         * @return this builder
         */
        public Builder ignoreUpdateFields(List<String> fields) {
            this.ignoreUpdateFields.addAll(fields);
            return this;
        }

        /**
         * Builds the mapping definition.
         *
         * @return the definition
         */
        public MappingDefinition build() {
            return new MappingDefinition(entity, dto, ignoreUpdateFields);
        }
    }
}
