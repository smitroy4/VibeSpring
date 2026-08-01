package dev.vibespring.model.enums;

/**
 * The comparison operator used by a dynamic query filter.
 */
public enum QueryOperator {

    /** Equals the given value. */
    EQUALS,

    /** Not equals the given value. */
    NOT_EQUALS,

    /** Contains the given value (case-insensitive). */
    CONTAINS,

    /** Starts with the given value (case-insensitive). */
    STARTS_WITH,

    /** Ends with the given value (case-insensitive). */
    ENDS_WITH,

    /** Greater than the given value. */
    GREATER_THAN,

    /** Greater than or equal to the given value. */
    GREATER_THAN_OR_EQUAL,

    /** Less than the given value. */
    LESS_THAN,

    /** Less than or equal to the given value. */
    LESS_THAN_OR_EQUAL,

    /** In the given value list. */
    IN,

    /** Not in the given value list. */
    NOT_IN,

    /** Between two given values. */
    BETWEEN,

    /** The field is null. */
    IS_NULL,

    /** The field is not null. */
    IS_NOT_NULL
}
