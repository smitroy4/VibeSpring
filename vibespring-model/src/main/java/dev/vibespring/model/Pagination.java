package dev.vibespring.model;

/**
 * Pagination settings for a {@link QueryDefinition}.
 *
 * @param enabled        whether pagination is active
 * @param defaultPageSize the default page size
 * @param maxPageSize    the maximum allowed page size
 */
public record Pagination(Boolean enabled, Integer defaultPageSize, Integer maxPageSize) {

    private static final int DEFAULT_DEFAULT_PAGE_SIZE = 20;
    private static final int DEFAULT_MAX_PAGE_SIZE = 100;

    /**
     * Creates pagination settings.
     *
     * @param enabled         whether pagination is active
     * @param defaultPageSize the default page size
     * @param maxPageSize     the maximum allowed page size
     */
    public Pagination {
        if (enabled == null) {
            enabled = false;
        }
        if (defaultPageSize == null) {
            defaultPageSize = DEFAULT_DEFAULT_PAGE_SIZE;
        }
        if (maxPageSize == null) {
            maxPageSize = DEFAULT_MAX_PAGE_SIZE;
        }
        if (defaultPageSize < 1) {
            throw new IllegalArgumentException("defaultPageSize must be positive");
        }
        if (maxPageSize < defaultPageSize) {
            throw new IllegalArgumentException("maxPageSize must be greater or equal to defaultPageSize");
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
     * Fluent builder for {@link Pagination}.
     */
    public static final class Builder {

        private boolean enabled;
        private int defaultPageSize = DEFAULT_DEFAULT_PAGE_SIZE;
        private int maxPageSize = DEFAULT_MAX_PAGE_SIZE;

        private Builder() {
        }

        /**
         * Sets whether pagination is active.
         *
         * @param enabled whether enabled
         * @return this builder
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * Sets the default page size.
         *
         * @param defaultPageSize the page size
         * @return this builder
         */
        public Builder defaultPageSize(int defaultPageSize) {
            this.defaultPageSize = defaultPageSize;
            return this;
        }

        /**
         * Sets the maximum allowed page size.
         *
         * @param maxPageSize the max page size
         * @return this builder
         */
        public Builder maxPageSize(int maxPageSize) {
            this.maxPageSize = maxPageSize;
            return this;
        }

        /**
         * Builds the pagination settings.
         *
         * @return the pagination
         */
        public Pagination build() {
            return new Pagination(enabled, defaultPageSize, maxPageSize);
        }
    }
}
