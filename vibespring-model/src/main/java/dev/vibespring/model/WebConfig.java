package dev.vibespring.model;

/**
 * Web server settings rendered into the generated application's configuration.
 *
 * @param contextPath the application context path
 * @param serverPort  the server port
 * @param corsEnabled whether cross-origin requests are allowed
 */
public record WebConfig(String contextPath, Integer serverPort, boolean corsEnabled) {

    private static final int DEFAULT_SERVER_PORT = 8080;

    /**
     * Creates a web configuration.
     *
     * @param contextPath the application context path
     * @param serverPort  the server port
     * @param corsEnabled whether cross-origin requests are allowed
     */
    public WebConfig {
        if (serverPort == null) {
            serverPort = DEFAULT_SERVER_PORT;
        }
        if (serverPort < 0 || serverPort > 65535) {
            throw new IllegalArgumentException("serverPort must be between 0 and 65535");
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
     * Fluent builder for {@link WebConfig}.
     */
    public static final class Builder {

        private String contextPath;
        private int serverPort = DEFAULT_SERVER_PORT;
        private boolean corsEnabled;

        private Builder() {
        }

        /**
         * Sets the application context path.
         *
         * @param contextPath the context path
         * @return this builder
         */
        public Builder contextPath(String contextPath) {
            this.contextPath = contextPath;
            return this;
        }

        /**
         * Sets the server port.
         *
         * @param serverPort the port
         * @return this builder
         */
        public Builder serverPort(int serverPort) {
            this.serverPort = serverPort;
            return this;
        }

        /**
         * Sets whether cross-origin requests are allowed.
         *
         * @param corsEnabled whether CORS is enabled
         * @return this builder
         */
        public Builder corsEnabled(boolean corsEnabled) {
            this.corsEnabled = corsEnabled;
            return this;
        }

        /**
         * Builds the web configuration.
         *
         * @return the configuration
         */
        public WebConfig build() {
            return new WebConfig(contextPath, serverPort, corsEnabled);
        }
    }
}
