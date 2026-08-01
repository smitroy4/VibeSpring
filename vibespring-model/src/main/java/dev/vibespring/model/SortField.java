package dev.vibespring.model;

import dev.vibespring.model.enums.SortDirection;

import java.util.Objects;

/**
 * A single sort instruction of a {@link QueryDefinition}.
 *
 * @param field     the entity field to sort on
 * @param direction the sort direction
 */
public record SortField(String field, SortDirection direction) {

    /**
     * Creates a sort instruction.
     *
     * @param field     the entity field
     * @param direction the direction
     */
    public SortField {
        Objects.requireNonNull(field, "field must not be null");
        if (field.isBlank()) {
            throw new IllegalArgumentException("field must not be blank");
        }
        if (direction == null) {
            direction = SortDirection.ASC;
        }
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
     * Fluent builder for {@link SortField}.
     */
    public static final class Builder {

        private String field;
        private SortDirection direction = SortDirection.ASC;

        private Builder() {
        }

        /**
         * Sets the entity field.
         *
         * @param field the field name
         * @return this builder
         */
        public Builder field(String field) {
            this.field = field;
            return this;
        }

        /**
         * Sets the sort direction.
         *
         * @param direction the direction
         * @return this builder
         */
        public Builder direction(SortDirection direction) {
            this.direction = direction;
            return this;
        }

        /**
         * Builds the sort instruction.
         *
         * @return the sort field
         */
        public SortField build() {
            return new SortField(field, direction);
        }
    }
}
