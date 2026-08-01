package dev.vibespring.model;

import java.util.List;
import java.util.Objects;

/**
 * A custom method declared on a generated repository.
 *
 * <p>When {@code query} is null the method name follows Spring Data derived-query conventions,
 * for example {@code findByEmail}. Otherwise the method carries a JPQL or native query.</p>
 *
 * @param name        the method name
 * @param returnType  the fully qualified return type
 * @param parameters  the method parameters
 * @param query       the JPQL or native query, if any
 * @param nativeQuery whether the query is a native SQL query
 * @param paginated   whether the method accepts pagination and returns a {@code Page}
 */
public record RepositoryMethod(String name, String returnType, List<MethodParameter> parameters,
                               String query, boolean nativeQuery, boolean paginated) {

    /**
     * Creates a repository method.
     *
     * @param name        the method name
     * @param returnType  the fully qualified return type
     * @param parameters  the method parameters
     * @param query       the JPQL or native query
     * @param nativeQuery whether the query is native SQL
     * @param paginated   whether the method is paginated
     */
    public RepositoryMethod {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(returnType, "returnType must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (query != null && nativeQuery == false) {
            // JPQL queries are allowed and detected by the keyword; nothing to validate here.
        }
        parameters = ModelCollections.listOf(parameters);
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
     * Fluent builder for {@link RepositoryMethod}.
     */
    public static final class Builder {

        private String name;
        private String returnType;
        private final List<MethodParameter> parameters = new java.util.ArrayList<>();
        private String query;
        private boolean nativeQuery;
        private boolean paginated;

        private Builder() {
        }

        /**
         * Sets the method name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the fully qualified return type.
         *
         * @param returnType the return type
         * @return this builder
         */
        public Builder returnType(String returnType) {
            this.returnType = returnType;
            return this;
        }

        /**
         * Adds a parameter.
         *
         * @param parameter the parameter
         * @return this builder
         */
        public Builder parameter(MethodParameter parameter) {
            this.parameters.add(parameter);
            return this;
        }

        /**
         * Adds all parameters.
         *
         * @param parameters the parameters
         * @return this builder
         */
        public Builder parameters(List<MethodParameter> parameters) {
            this.parameters.addAll(parameters);
            return this;
        }

        /**
         * Sets the JPQL or native query.
         *
         * @param query the query
         * @return this builder
         */
        public Builder query(String query) {
            this.query = query;
            return this;
        }

        /**
         * Sets whether the query is native SQL.
         *
         * @param nativeQuery whether native
         * @return this builder
         */
        public Builder nativeQuery(boolean nativeQuery) {
            this.nativeQuery = nativeQuery;
            return this;
        }

        /**
         * Sets whether the method is paginated.
         *
         * @param paginated whether paginated
         * @return this builder
         */
        public Builder paginated(boolean paginated) {
            this.paginated = paginated;
            return this;
        }

        /**
         * Builds the repository method.
         *
         * @return the method
         */
        public RepositoryMethod build() {
            return new RepositoryMethod(name, returnType, parameters, query, nativeQuery,
                    paginated);
        }
    }
}
