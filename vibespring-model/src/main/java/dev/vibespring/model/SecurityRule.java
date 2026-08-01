package dev.vibespring.model;

import dev.vibespring.model.enums.HttpMethod;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A rule that restricts which roles may invoke which HTTP operations on an entity.
 *
 * @param entity     the target entity; null means the rule applies project-wide
 * @param operations the allowed HTTP operations
 * @param roles      the roles granted access
 */
public record SecurityRule(String entity, Set<HttpMethod> operations, Set<String> roles) {

    /**
     * Creates a security rule.
     *
     * @param entity     the target entity
     * @param operations the allowed operations
     * @param roles      the granted roles
     */
    public SecurityRule {
        Objects.requireNonNull(operations, "operations must not be null");
        Objects.requireNonNull(roles, "roles must not be null");
        if (operations.isEmpty()) {
            throw new IllegalArgumentException("operations must not be empty");
        }
        operations = ModelCollections.setOf(operations);
        roles = ModelCollections.setOf(roles);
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
     * Fluent builder for {@link SecurityRule}.
     */
    public static final class Builder {

        private String entity;
        private final Set<HttpMethod> operations = new LinkedHashSet<>();
        private final Set<String> roles = new LinkedHashSet<>();

        private Builder() {
        }

        /**
         * Sets the target entity.
         *
         * @param entity the entity name
         * @return this builder
         */
        public Builder entity(String entity) {
            this.entity = entity;
            return this;
        }

        /**
         * Adds an allowed operation.
         *
         * @param method the operation
         * @return this builder
         */
        public Builder operation(HttpMethod method) {
            this.operations.add(method);
            return this;
        }

        /**
         * Adds all allowed operations.
         *
         * @param methods the operations
         * @return this builder
         */
        public Builder operations(Set<HttpMethod> methods) {
            this.operations.addAll(methods);
            return this;
        }

        /**
         * Adds a granted role.
         *
         * @param role the role
         * @return this builder
         */
        public Builder role(String role) {
            this.roles.add(role);
            return this;
        }

        /**
         * Adds all granted roles.
         *
         * @param roles the roles
         * @return this builder
         */
        public Builder roles(Set<String> roles) {
            this.roles.addAll(roles);
            return this;
        }

        /**
         * Builds the security rule.
         *
         * @return the rule
         */
        public SecurityRule build() {
            return new SecurityRule(entity, operations, roles);
        }
    }
}
