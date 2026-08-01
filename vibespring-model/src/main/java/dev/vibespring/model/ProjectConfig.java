package dev.vibespring.model;

/**
 * Aggregate of the non-entity settings of a generated project.
 *
 * @param database the database connection settings
 * @param web      the web server settings
 * @param build    the build settings
 */
public record ProjectConfig(DatabaseConfig database, WebConfig web, BuildConfig build) {

    /**
     * Creates a project configuration, defaulting any missing section.
     *
     * @param database the database settings
     * @param web      the web settings
     * @param build    the build settings
     */
    public ProjectConfig {
        if (database == null) {
            database = DatabaseConfig.builder().build();
        }
        if (web == null) {
            web = WebConfig.builder().build();
        }
        if (build == null) {
            build = BuildConfig.builder().build();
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
     * Fluent builder for {@link ProjectConfig}.
     */
    public static final class Builder {

        private DatabaseConfig database;
        private WebConfig web;
        private BuildConfig build;

        private Builder() {
        }

        /**
         * Sets the database settings.
         *
         * @param database the settings
         * @return this builder
         */
        public Builder database(DatabaseConfig database) {
            this.database = database;
            return this;
        }

        /**
         * Sets the web settings.
         *
         * @param web the settings
         * @return this builder
         */
        public Builder web(WebConfig web) {
            this.web = web;
            return this;
        }

        /**
         * Sets the build settings.
         *
         * @param build the settings
         * @return this builder
         */
        public Builder build(BuildConfig build) {
            this.build = build;
            return this;
        }

        /**
         * Builds the project configuration.
         *
         * @return the configuration
         */
        public ProjectConfig build() {
            return new ProjectConfig(database, web, build);
        }
    }
}
