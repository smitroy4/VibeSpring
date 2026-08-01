package dev.vibespring.model.enums;

/**
 * The HTTP methods exposed on generated REST controllers and protected by security rules.
 */
public enum HttpMethod {

    /** Read a resource. */
    GET,

    /** Create a resource. */
    POST,

    /** Fully replace a resource. */
    PUT,

    /** Partially update a resource. */
    PATCH,

    /** Delete a resource. */
    DELETE
}
