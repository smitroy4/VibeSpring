package dev.vibespring.model.enums;

/**
 * The kinds of validation constraints that can be attached to a field through metadata.
 *
 * <p>Each rule may carry named parameters. For example, {@link #SIZE} requires {@code min} and
 * {@code max} parameters. See {@link dev.vibespring.model.ValidationRule}.</p>
 */
public enum ValidationRuleType {

    /** The value must not be null. */
    NOT_NULL,

    /** The value must contain non-whitespace characters. */
    NOT_BLANK,

    /** The string length or collection size must be within {@code min}..{@code max}. */
    SIZE,

    /** The numeric value must be greater than or equal to {@code value}. */
    MIN,

    /** The numeric value must be less than or equal to {@code value}. */
    MAX,

    /** The string length must be at least {@code value}. */
    MIN_LENGTH,

    /** The string length must be at most {@code value}. */
    MAX_LENGTH,

    /** The string must match the {@code regexp} pattern. */
    PATTERN,

    /** The string must be a well-formed email address. */
    EMAIL,

    /** The numeric value must be strictly positive. */
    POSITIVE,

    /** The numeric value must be positive or zero. */
    POSITIVE_OR_ZERO,

    /** The numeric value must be strictly negative. */
    NEGATIVE,

    /** The numeric value must be negative or zero. */
    NEGATIVE_OR_ZERO,

    /** The date must be in the past. */
    PAST,

    /** The date must be in the future. */
    FUTURE
}
