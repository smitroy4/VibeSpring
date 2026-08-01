package dev.vibespring.model;

import dev.vibespring.model.enums.ValidationRuleType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A single validation constraint attached to a field.
 *
 * <p>The rule type determines which parameters are meaningful. For example {@link
 * ValidationRuleType#SIZE} uses {@code min} and {@code max} parameters while {@link
 * ValidationRuleType#PATTERN} uses a {@code regexp} parameter.</p>
 *
 * @param type       the kind of constraint
 * @param parameters named parameters for the constraint
 */
public record ValidationRule(ValidationRuleType type, Map<String, Object> parameters) {

    /**
     * Creates a validation rule.
     *
     * @param type       the kind of constraint, must not be null
     * @param parameters named parameters for the constraint
     */
    public ValidationRule {
        Objects.requireNonNull(type, "type must not be null");
        parameters = ModelCollections.mapOf(parameters);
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
     * Fluent builder for {@link ValidationRule}.
     */
    public static final class Builder {

        private ValidationRuleType type;
        private final Map<String, Object> parameters = new LinkedHashMap<>();

        private Builder() {
        }

        /**
         * Sets the kind of constraint.
         *
         * @param type the constraint type
         * @return this builder
         */
        public Builder type(ValidationRuleType type) {
            this.type = type;
            return this;
        }

        /**
         * Adds a single named parameter.
         *
         * @param key   the parameter name
         * @param value the parameter value
         * @return this builder
         */
        public Builder parameter(String key, Object value) {
            this.parameters.put(key, value);
            return this;
        }

        /**
         * Replaces all parameters.
         *
         * @param parameters the parameters
         * @return this builder
         */
        public Builder parameters(Map<String, Object> parameters) {
            this.parameters.clear();
            this.parameters.putAll(parameters);
            return this;
        }

        /**
         * Builds the validation rule.
         *
         * @return the rule
         */
        public ValidationRule build() {
            Objects.requireNonNull(type, "type must not be null");
            return new ValidationRule(type, parameters);
        }
    }
}
