package dev.vibespring.model.enums;

/**
 * The database vendor targeted by the generated application.
 */
public enum DatabaseVendor {

    /** The in-memory H2 database, ideal for development and tests. */
    H2,

    /** PostgreSQL. */
    POSTGRESQL,

    /** MySQL. */
    MYSQL,

    /** MariaDB. */
    MARIADB,

    /** The in-memory HSQLDB database. */
    HSQLDB,

    /** Oracle Database. */
    ORACLE,

    /** Microsoft SQL Server. */
    SQLSERVER,

    /** SQLite. */
    SQLITE
}
