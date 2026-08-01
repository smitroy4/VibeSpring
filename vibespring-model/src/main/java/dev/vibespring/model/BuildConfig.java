package dev.vibespring.model;

/**
 * Build settings of the generated application.
 *
 * @param javaVersion       the Java language version the generated project targets
 * @param springBootVersion the Spring Boot version the generated project uses
 */
public record BuildConfig(String javaVersion, String springBootVersion) {

    private static final String DEFAULT_JAVA_VERSION = "21";
    private static final String DEFAULT_SPRING_BOOT_VERSION = "4.0.7";

    /**
     * Creates a build configuration.
     *
     * @param javaVersion       the Java language version
     * @param springBootVersion the Spring Boot version
     */
    public BuildConfig {
        if (javaVersion == null) {
            javaVersion = DEFAULT_JAVA_VERSION;
        }
        if (springBootVersion == null) {
            springBootVersion = DEFAULT_SPRING_BOOT_VERSION;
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
     * Fluent builder for {@link BuildConfig}.
     */
    public static final class Builder {

        private String javaVersion = DEFAULT_JAVA_VERSION;
        private String springBootVersion = DEFAULT_SPRING_BOOT_VERSION;

        private Builder() {
        }

        /**
         * Sets the Java language version.
         *
         * @param javaVersion the version
         * @return this builder
         */
        public Builder javaVersion(String javaVersion) {
            this.javaVersion = javaVersion;
            return this;
        }

        /**
         * Sets the Spring Boot version.
         *
         * @param springBootVersion the version
         * @return this builder
         */
        public Builder springBootVersion(String springBootVersion) {
            this.springBootVersion = springBootVersion;
            return this;
        }

        /**
         * Builds the build configuration.
         *
         * @return the configuration
         */
        public BuildConfig build() {
            return new BuildConfig(javaVersion, springBootVersion);
        }
    }
}
