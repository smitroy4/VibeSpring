package dev.vibespring.model.enums;

/**
 * The Hibernate schema-generation strategy used by the generated application.
 */
public enum DdlAuto {

    /** Do not touch the database schema. */
    NONE,

    /** Validate the schema; fail on mismatch. */
    VALIDATE,

    /** Update the schema. */
    UPDATE,

    /** Create the schema and never drop it. */
    CREATE,

    /** Create the schema and drop it on shutdown. */
    CREATE_DROP
}
