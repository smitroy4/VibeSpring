package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * A database index defined over one or more columns of an {@link Entity}.
 *
 * @param name    the index name; derived when null
 * @param columns the indexed column names, in order
 * @param unique  whether the index enforces uniqueness
 */
public record IndexDefinition(String name, List<String> columns, boolean unique) {

    /**
     * Creates an index definition.
     *
     * @param name    the index name
     * @param columns the indexed column names
     * @param unique  whether the index enforces uniqueness
     */
    public IndexDefinition {
        Objects.requireNonNull(columns, "columns must not be null");
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("columns must not be empty");
        }
        columns = ModelCollections.listOf(columns);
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
     * Fluent builder for {@link IndexDefinition}.
     */
    public static final class Builder {

        private String name;
        private final List<String> columns = new java.util.ArrayList<>();
        private boolean unique;

        private Builder() {
        }

        /**
         * Sets the index name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Adds a column to the index.
         *
         * @param column the column name
         * @return this builder
         */
        public Builder column(String column) {
            this.columns.add(column);
            return this;
        }

        /**
         * Adds all columns to the index.
         *
         * @param columns the column names
         * @return this builder
         */
        public Builder columns(List<String> columns) {
            this.columns.addAll(columns);
            return this;
        }

        /**
         * Sets whether the index enforces uniqueness.
         *
         * @param unique whether unique
         * @return this builder
         */
        public Builder unique(boolean unique) {
            this.unique = unique;
            return this;
        }

        /**
         * Builds the index definition.
         *
         * @return the index definition
         */
        public IndexDefinition build() {
            return new IndexDefinition(name, columns, unique);
        }
    }
}
