package dev.vibespring.model.enums;

/**
 * The logical data type of a field in the metadata model.
 *
 * <p>This is intentionally independent of any concrete Java or database type. The mapping from a
 * {@link FieldType} to a Java type, column type, and Spring Data type is a business rule owned by
 * the core module, not by the model.</p>
 */
public enum FieldType {

    /** A short textual value, typically mapped to a VARCHAR column. */
    STRING,

    /** A long textual value, typically mapped to a TEXT/CLOB column. */
    TEXT,

    /** A 32-bit integer. */
    INTEGER,

    /** A 64-bit integer. */
    LONG,

    /** A double-precision floating point number. */
    DOUBLE,

    /** An arbitrary-precision decimal number. */
    BIG_DECIMAL,

    /** A boolean flag. */
    BOOLEAN,

    /** A calendar date without time. */
    LOCAL_DATE,

    /** A calendar date with time, without zone. */
    LOCAL_DATE_TIME,

    /** An instant in time. */
    INSTANT,

    /** A universally unique identifier. */
    UUID,

    /** A value chosen from a closed set of options. */
    ENUM,

    /** A binary payload, typically mapped to a BLOB column. */
    BINARY,

    /** A JSON document. */
    JSON
}
