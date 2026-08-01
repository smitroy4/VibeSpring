package dev.vibespring.model.enums;

/**
 * The role a DTO plays in the generated application.
 *
 * <p>Response DTOs serialize entities out of the application, request DTOs carry input into it,
 * and custom DTOs are used exactly as defined in metadata.</p>
 */
public enum DtoKind {

    /** A read model returned by query endpoints. */
    RESPONSE,

    /** An input model used to create resources. */
    CREATE_REQUEST,

    /** An input model used to update resources. */
    UPDATE_REQUEST,

    /** A DTO fully defined in metadata with no implicit convention. */
    CUSTOM
}
