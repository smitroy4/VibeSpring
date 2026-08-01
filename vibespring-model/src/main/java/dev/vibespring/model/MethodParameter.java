package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * A named parameter of a custom repository method.
 *
 * @param name the parameter name
 * @param type the fully qualified Java type of the parameter
 */
public record MethodParameter(String name, String type) {

    /**
     * Creates a method parameter.
     *
     * @param name the parameter name
     * @param type the fully qualified Java type
     */
    public MethodParameter {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(type, "type must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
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
     * Fluent builder for {@link MethodParameter}.
     */
    public static final class Builder {

        private String name;
        private String type;

        private Builder() {
        }

        /**
         * Sets the parameter name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the fully qualified Java type.
         *
         * @param type the type
         * @return this builder
         */
        public Builder type(String type) {
            this.type = type;
            return this;
        }

        /**
         * Builds the method parameter.
         *
         * @return the parameter
         */
        public MethodParameter build() {
            return new MethodParameter(name, type);
        }
    }
}
