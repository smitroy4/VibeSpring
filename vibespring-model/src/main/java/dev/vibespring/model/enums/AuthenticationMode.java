package dev.vibespring.model.enums;

/**
 * The authentication mechanism used by the generated application.
 */
public enum AuthenticationMode {

    /** No authentication; all endpoints are public. */
    NONE,

    /** HTTP Basic authentication. */
    BASIC,

    /** JWT bearer token authentication. */
    JWT
}
