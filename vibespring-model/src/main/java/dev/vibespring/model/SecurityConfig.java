package dev.vibespring.model;

import dev.vibespring.model.enums.AuthenticationMode;

import java.util.List;
import java.util.Objects;

/**
 * Project-wide security configuration.
 *
 * @param enabled        whether security is generated
 * @param authentication the authentication mechanism
 * @param rules          the role-based access rules
 */
public record SecurityConfig(boolean enabled, AuthenticationMode authentication, List<SecurityRule> rules) {

    /**
     * Creates a security configuration.
     *
     * @param enabled        whether security is generated
     * @param authentication the authentication mechanism
     * @param rules          the access rules
     */
    public SecurityConfig {
        Objects.requireNonNull(authentication, "authentication must not be null");
        rules = ModelCollections.listOf(rules);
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
     * Fluent builder for {@link SecurityConfig}.
     */
    public static final class Builder {

        private boolean enabled;
        private AuthenticationMode authentication = AuthenticationMode.NONE;
        private final List<SecurityRule> rules = new java.util.ArrayList<>();

        private Builder() {
        }

        /**
         * Sets whether security is generated.
         *
         * @param enabled whether enabled
         * @return this builder
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * Sets the authentication mechanism.
         *
         * @param authentication the mechanism
         * @return this builder
         */
        public Builder authentication(AuthenticationMode authentication) {
            this.authentication = authentication;
            return this;
        }

        /**
         * Adds a rule.
         *
         * @param rule the rule
         * @return this builder
         */
        public Builder rule(SecurityRule rule) {
            this.rules.add(rule);
            return this;
        }

        /**
         * Adds all rules.
         *
         * @param rules the rules
         * @return this builder
         */
        public Builder rules(List<SecurityRule> rules) {
            this.rules.addAll(rules);
            return this;
        }

        /**
         * Builds the security configuration.
         *
         * @return the configuration
         */
        public SecurityConfig build() {
            return new SecurityConfig(enabled, authentication, rules);
        }
    }
}
