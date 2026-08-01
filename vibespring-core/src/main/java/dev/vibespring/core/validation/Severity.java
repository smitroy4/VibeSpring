package dev.vibespring.core.validation;

/**
 * The severity of a validation issue.
 */
public enum Severity {

    /** A blocking problem; the metadata cannot be compiled. */
    ERROR,

    /** A non-blocking concern; the metadata compiles but may behave unexpectedly. */
    WARNING
}
