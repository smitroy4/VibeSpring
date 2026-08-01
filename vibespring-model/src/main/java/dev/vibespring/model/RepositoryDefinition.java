package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * Metadata for a generated Spring Data repository.
 *
 * @param entity        the name of the {@link Entity} this repository manages
 * @param name          the repository name; derived from the entity when null
 * @param customMethods additional methods beyond the inherited CRUD contract
 */
public record RepositoryDefinition(String entity, String name, List<RepositoryMethod> customMethods) {

    /**
     * Creates a repository definition.
     *
     * @param entity        the entity name
     * @param name          the repository name
     * @param customMethods the custom methods
     */
    public RepositoryDefinition {
        Objects.requireNonNull(entity, "entity must not be null");
        if (entity.isBlank()) {
            throw new IllegalArgumentException("entity must not be blank");
        }
        customMethods = ModelCollections.listOf(customMethods);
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
     * Fluent builder for {@link RepositoryDefinition}.
     */
    public static final class Builder {

        private String entity;
        private String name;
        private final List<RepositoryMethod> customMethods = new java.util.ArrayList<>();

        private Builder() {
        }

        /**
         * Sets the entity name.
         *
         * @param entity the entity name
         * @return this builder
         */
        public Builder entity(String entity) {
            this.entity = entity;
            return this;
        }

        /**
         * Sets the repository name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Adds a custom method.
         *
         * @param method the method
         * @return this builder
         */
        public Builder method(RepositoryMethod method) {
            this.customMethods.add(method);
            return this;
        }

        /**
         * Adds all custom methods.
         *
         * @param methods the methods
         * @return this builder
         */
        public Builder methods(List<RepositoryMethod> methods) {
            this.customMethods.addAll(methods);
            return this;
        }

        /**
         * Builds the repository definition.
         *
         * @return the definition
         */
        public RepositoryDefinition build() {
            return new RepositoryDefinition(entity, name, customMethods);
        }
    }
}
