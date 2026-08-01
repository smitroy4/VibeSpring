package dev.vibespring.model;

import java.util.Objects;

/**
 * A mapping between one entity field and one DTO component.
 *
 * @param source     the entity field name
 * @param targetName the DTO component name; derived from the source when null
 * @param ignored    whether the source field is excluded from the DTO
 */
public record DtoField(String source, String targetName, boolean ignored) {

    /**
     * Creates a DTO field mapping.
     *
     * @param source     the entity field name
     * @param targetName the DTO component name
     * @param ignored    whether the source field is excluded
     */
    public DtoField {
        Objects.requireNonNull(source, "source must not be null");
        if (source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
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
     * Fluent builder for {@link DtoField}.
     */
    public static final class Builder {

        private String source;
        private String targetName;
        private boolean ignored;

        private Builder() {
        }

        /**
         * Sets the entity field name.
         *
         * @param source the entity field name
         * @return this builder
         */
        public Builder source(String source) {
            this.source = source;
            return this;
        }

        /**
         * Sets the DTO component name.
         *
         * @param targetName the DTO component name
         * @return this builder
         */
        public Builder targetName(String targetName) {
            this.targetName = targetName;
            return this;
        }

        /**
         * Sets whether the source field is excluded.
         *
         * @param ignored whether ignored
         * @return this builder
         */
        public Builder ignored(boolean ignored) {
            this.ignored = ignored;
            return this;
        }

        /**
         * Builds the DTO field mapping.
         *
         * @return the mapping
         */
        public DtoField build() {
            return new DtoField(source, targetName, ignored);
        }
    }
}
