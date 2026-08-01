package dev.vibespring.model;

import dev.vibespring.model.enums.QueryOperator;

import java.util.Objects;

/**
 * A single predicate of a {@link QueryDefinition}.
 *
 * @param field    the entity field the predicate applies to
 * @param operator the comparison operator
 * @param value    the comparison value; null for operators such as {@link QueryOperator#IS_NULL}
 */
public record Filter(String field, QueryOperator operator, String value) {

    /**
     * Creates a filter.
     *
     * @param field    the entity field
     * @param operator the comparison operator
     * @param value    the comparison value
     */
    public Filter {
        Objects.requireNonNull(field, "field must not be null");
        Objects.requireNonNull(operator, "operator must not be null");
        if (field.isBlank()) {
            throw new IllegalArgumentException("field must not be blank");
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
     * Fluent builder for {@link Filter}.
     */
    public static final class Builder {

        private String field;
        private QueryOperator operator;
        private String value;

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
         * Sets the comparison operator.
         *
         * @param operator the operator
         * @return this builder
         */
        public Builder operator(QueryOperator operator) {
            this.operator = operator;
            return this;
        }

        /**
         * Sets the comparison value.
         *
         * @param value the value
         * @return this builder
         */
        public Builder value(String value) {
            this.value = value;
            return this;
        }

        /**
         * Builds the filter.
         *
         * @return the filter
         */
        public Filter build() {
            return new Filter(field, operator, value);
        }
    }
}
