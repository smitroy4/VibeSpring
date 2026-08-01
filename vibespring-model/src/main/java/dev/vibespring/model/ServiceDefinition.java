package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * Metadata for a generated application service.
 *
 * <p>The generated service exposes a CRUD contract derived from its entity plus one method per
 * referenced {@link QueryDefinition}.</p>
 *
 * @param entity the name of the {@link Entity} this service manages
 * @param name   the service name; derived from the entity when null
 * @param queries the names of the {@link QueryDefinition} instances this service exposes
 */
public record ServiceDefinition(String entity, String name, List<String> queries) {

    /**
     * Creates a service definition.
     *
     * @param entity  the entity name
     * @param name    the service name
     * @param queries the query names
     */
    public ServiceDefinition {
        Objects.requireNonNull(entity, "entity must not be null");
        if (entity.isBlank()) {
            throw new IllegalArgumentException("entity must not be blank");
        }
        queries = ModelCollections.listOf(queries);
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
     * Fluent builder for {@link ServiceDefinition}.
     */
    public static final class Builder {

        private String entity;
        private String name;
        private final List<String> queries = new java.util.ArrayList<>();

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
         * Sets the service name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Adds a referenced query name.
         *
         * @param query the query name
         * @return this builder
         */
        public Builder query(String query) {
            this.queries.add(query);
            return this;
        }

        /**
         * Adds all referenced query names.
         *
         * @param queries the query names
         * @return this builder
         */
        public Builder queries(List<String> queries) {
            this.queries.addAll(queries);
            return this;
        }

        /**
         * Builds the service definition.
         *
         * @return the definition
         */
        public ServiceDefinition build() {
            return new ServiceDefinition(entity, name, queries);
        }
    }
}
