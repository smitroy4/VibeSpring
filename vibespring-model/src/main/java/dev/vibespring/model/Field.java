package dev.vibespring.model;

import dev.vibespring.model.enums.FieldType;
import dev.vibespring.model.enums.IdGenerationType;

import java.util.List;
import java.util.Objects;

/**
 * A persistent attribute of an {@link Entity}.
 *
 * @param name          the attribute name in the entity
 * @param type          the logical data type
 * @param columnName    the physical column name; derived from the name when null
 * @param primaryKey    whether this field is the primary key
 * @param idGeneration  the primary key generation strategy
 * @param nullable      whether the column allows null values
 * @param unique        whether the column has a uniqueness constraint
 * @param length        the maximum length for {@link FieldType#STRING} columns
 * @param precision     the total number of digits for {@link FieldType#BIG_DECIMAL} columns
 * @param scale         the number of fractional digits for {@link FieldType#BIG_DECIMAL} columns
 * @param defaultValue  the database default value expression, if any
 * @param indexed       whether an index should be created on this column
 * @param enumType      the fully qualified enum class name for {@link FieldType#ENUM}
 * @param validations   validation constraints attached to this field
 * @param comment       a human readable description
 */
public record Field(
        String name,
        FieldType type,
        String columnName,
        boolean primaryKey,
        IdGenerationType idGeneration,
        Boolean nullable,
        boolean unique,
        Integer length,
        Integer precision,
        Integer scale,
        String defaultValue,
        boolean indexed,
        String enumType,
        List<ValidationRule> validations,
        String comment) {

    /**
     * Creates a field and copies its collections defensively.
     *
     * @param name         the attribute name
     * @param type         the logical data type
     * @param columnName   the physical column name
     * @param primaryKey   whether this field is the primary key
     * @param idGeneration the primary key generation strategy
     * @param nullable     whether the column allows null values
     * @param unique       whether the column has a uniqueness constraint
     * @param length       the maximum length
     * @param precision    the total number of digits
     * @param scale        the number of fractional digits
     * @param defaultValue the database default value
     * @param indexed      whether an index should be created
     * @param enumType     the fully qualified enum class name
     * @param validations  validation constraints
     * @param comment      a human readable description
     */
    public Field {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(type, "type must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (type == FieldType.ENUM && enumType == null) {
            throw new IllegalArgumentException("enumType must be set for ENUM fields");
        }
        if (nullable == null) {
            nullable = true;
        }
        validations = ModelCollections.listOf(validations);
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
     * Fluent builder for {@link Field}.
     */
    public static final class Builder {

        private String name;
        private FieldType type;
        private String columnName;
        private boolean primaryKey;
        private IdGenerationType idGeneration = IdGenerationType.NONE;
        private boolean nullable = true;
        private boolean unique;
        private Integer length;
        private Integer precision;
        private Integer scale;
        private String defaultValue;
        private boolean indexed;
        private String enumType;
        private final List<ValidationRule> validations = new java.util.ArrayList<>();
        private String comment;

        private Builder() {
        }

        /**
         * Sets the attribute name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the logical data type.
         *
         * @param type the type
         * @return this builder
         */
        public Builder type(FieldType type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the physical column name.
         *
         * @param columnName the column name
         * @return this builder
         */
        public Builder columnName(String columnName) {
            this.columnName = columnName;
            return this;
        }

        /**
         * Marks this field as the primary key.
         *
         * @param primaryKey whether primary key
         * @return this builder
         */
        public Builder primaryKey(boolean primaryKey) {
            this.primaryKey = primaryKey;
            return this;
        }

        /**
         * Sets the primary key generation strategy.
         *
         * @param idGeneration the strategy
         * @return this builder
         */
        public Builder idGeneration(IdGenerationType idGeneration) {
            this.idGeneration = idGeneration;
            return this;
        }

        /**
         * Sets whether the column allows null values.
         *
         * @param nullable whether nullable
         * @return this builder
         */
        public Builder nullable(boolean nullable) {
            this.nullable = nullable;
            return this;
        }

        /**
         * Sets whether the column has a uniqueness constraint.
         *
         * @param unique whether unique
         * @return this builder
         */
        public Builder unique(boolean unique) {
            this.unique = unique;
            return this;
        }

        /**
         * Sets the maximum length for string columns.
         *
         * @param length the length
         * @return this builder
         */
        public Builder length(Integer length) {
            this.length = length;
            return this;
        }

        /**
         * Sets the total number of digits for decimal columns.
         *
         * @param precision the precision
         * @return this builder
         */
        public Builder precision(Integer precision) {
            this.precision = precision;
            return this;
        }

        /**
         * Sets the number of fractional digits for decimal columns.
         *
         * @param scale the scale
         * @return this builder
         */
        public Builder scale(Integer scale) {
            this.scale = scale;
            return this;
        }

        /**
         * Sets the database default value expression.
         *
         * @param defaultValue the default value
         * @return this builder
         */
        public Builder defaultValue(String defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        /**
         * Sets whether an index should be created on this column.
         *
         * @param indexed whether indexed
         * @return this builder
         */
        public Builder indexed(boolean indexed) {
            this.indexed = indexed;
            return this;
        }

        /**
         * Sets the fully qualified enum class name for enum fields.
         *
         * @param enumType the enum class name
         * @return this builder
         */
        public Builder enumType(String enumType) {
            this.enumType = enumType;
            return this;
        }

        /**
         * Adds a validation rule.
         *
         * @param rule the rule
         * @return this builder
         */
        public Builder validation(ValidationRule rule) {
            this.validations.add(rule);
            return this;
        }

        /**
         * Adds all validation rules.
         *
         * @param rules the rules
         * @return this builder
         */
        public Builder validations(List<ValidationRule> rules) {
            this.validations.addAll(rules);
            return this;
        }

        /**
         * Sets the human readable description.
         *
         * @param comment the description
         * @return this builder
         */
        public Builder comment(String comment) {
            this.comment = comment;
            return this;
        }

        /**
         * Builds the field.
         *
         * @return the field
         */
        public Field build() {
            return new Field(name, type, columnName, primaryKey, idGeneration, nullable, unique,
                    length, precision, scale, defaultValue, indexed, enumType, validations, comment);
        }
    }
}
