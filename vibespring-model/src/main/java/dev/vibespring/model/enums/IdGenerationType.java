package dev.vibespring.model.enums;

/**
 * The strategy used to generate primary key values.
 */
public enum IdGenerationType {

    /** The primary key is assigned by the application; no database generation. */
    NONE,

    /** The database auto-increments the identity column. */
    IDENTITY,

    /** A database sequence is used to generate the value. */
    SEQUENCE,

    /** A UUID is assigned by the application. */
    UUID
}
