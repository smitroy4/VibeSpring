package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * A named, reusable dynamic query over one entity.
 *
 * <p>A query composes filters, sorting and optional pagination into a specification at
 * generation time. The generated artifact can be invoked by services and controllers.</p>
 *
 * @param name       the query name, used to derive the generated class and method names
 * @param entity     the name of the {@link Entity} being queried
 * @param filters    the predicates
 * @param sort       the default sort instructions
 * @param pagination the pagination settings
 */
public record QueryDefinition(String name, String entity, List<Filter> filters, List<SortField> sort,
                              Pagination pagination) {

    /**
     * Creates a query definition.
     *
     * @param name       the query name
     * @param entity     the entity name
     * @param filters    the predicates
     * @param sort       the default sort instructions
     * @param pagination the pagination settings
     */
    public QueryDefinition {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(entity, "entity must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (pagination == null) {
            pagination = Pagination.builder().build();
        }
        filters = ModelCollections.listOf(filters);
        sort = ModelCollections.listOf(sort);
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
     * Fluent builder for {@link QueryDefinition}.
     */
    public static final class Builder {

        private String name;
        private String entity;
        private final List<Filter> filters = new java.util.ArrayList<>();
        private final List<SortField> sort = new java.util.ArrayList<>();
        private Pagination pagination = Pagination.builder().build();

        private Builder() {
        }

        /**
         * Sets the query name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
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
         * Adds a filter.
         *
         * @param filter the filter
         * @return this builder
         */
        public Builder filter(Filter filter) {
            this.filters.add(filter);
            return this;
        }

        /**
         * Adds all filters.
         *
         * @param filters the filters
         * @return this builder
         */
        public Builder filters(List<Filter> filters) {
            this.filters.addAll(filters);
            return this;
        }

        /**
         * Adds a sort instruction.
         *
         * @param sortField the sort instruction
         * @return this builder
         */
        public Builder sort(SortField sortField) {
            this.sort.add(sortField);
            return this;
        }

        /**
         * Adds all sort instructions.
         *
         * @param sortFields the sort instructions
         * @return this builder
         */
        public Builder sortAll(List<SortField> sortFields) {
            this.sort.addAll(sortFields);
            return this;
        }

        /**
         * Sets the pagination settings.
         *
         * @param pagination the pagination
         * @return this builder
         */
        public Builder pagination(Pagination pagination) {
            this.pagination = pagination;
            return this;
        }

        /**
         * Builds the query definition.
         *
         * @return the definition
         */
        public QueryDefinition build() {
            return new QueryDefinition(name, entity, filters, sort, pagination);
        }
    }
}
