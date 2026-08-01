package dev.vibespring.model;

import dev.vibespring.model.enums.DatabaseVendor;
import dev.vibespring.model.enums.DdlAuto;

/**
 * Database connection settings rendered into the generated application's configuration.
 *
 * @param vendor   the database vendor
 * @param url      the JDBC URL; derived from the vendor when null
 * @param username the connection username
 * @param password the connection password
 * @param ddlAuto  the schema generation strategy
 * @param showSql  whether SQL statements are logged
 */
public record DatabaseConfig(DatabaseVendor vendor, String url, String username, String password,
                             DdlAuto ddlAuto, boolean showSql) {

    private static final DatabaseVendor DEFAULT_VENDOR = DatabaseVendor.H2;
    private static final DdlAuto DEFAULT_DDL_AUTO = DdlAuto.UPDATE;

    /**
     * Creates a database configuration.
     *
     * @param vendor   the vendor
     * @param url      the JDBC URL
     * @param username the username
     * @param password the password
     * @param ddlAuto  the schema generation strategy
     * @param showSql  whether SQL is logged
     */
    public DatabaseConfig {
        if (vendor == null) {
            vendor = DEFAULT_VENDOR;
        }
        if (ddlAuto == null) {
            ddlAuto = DEFAULT_DDL_AUTO;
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
     * Fluent builder for {@link DatabaseConfig}.
     */
    public static final class Builder {

        private DatabaseVendor vendor = DEFAULT_VENDOR;
        private String url;
        private String username;
        private String password;
        private DdlAuto ddlAuto = DEFAULT_DDL_AUTO;
        private boolean showSql;

        private Builder() {
        }

        /**
         * Sets the vendor.
         *
         * @param vendor the vendor
         * @return this builder
         */
        public Builder vendor(DatabaseVendor vendor) {
            this.vendor = vendor;
            return this;
        }

        /**
         * Sets the JDBC URL.
         *
         * @param url the URL
         * @return this builder
         */
        public Builder url(String url) {
            this.url = url;
            return this;
        }

        /**
         * Sets the username.
         *
         * @param username the username
         * @return this builder
         */
        public Builder username(String username) {
            this.username = username;
            return this;
        }

        /**
         * Sets the password.
         *
         * @param password the password
         * @return this builder
         */
        public Builder password(String password) {
            this.password = password;
            return this;
        }

        /**
         * Sets the schema generation strategy.
         *
         * @param ddlAuto the strategy
         * @return this builder
         */
        public Builder ddlAuto(DdlAuto ddlAuto) {
            this.ddlAuto = ddlAuto;
            return this;
        }

        /**
         * Sets whether SQL is logged.
         *
         * @param showSql whether SQL is logged
         * @return this builder
         */
        public Builder showSql(boolean showSql) {
            this.showSql = showSql;
            return this;
        }

        /**
         * Builds the database configuration.
         *
         * @return the configuration
         */
        public DatabaseConfig build() {
            return new DatabaseConfig(vendor, url, username, password, ddlAuto, showSql);
        }
    }
}
