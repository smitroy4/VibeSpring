package dev.vibespring.model.enums;

/**
 * When related entities should be loaded from the database.
 */
public enum FetchType {

    /** Load lazily, only when the association is accessed. */
    LAZY,

    /** Load eagerly, together with the owning entity. */
    EAGER
}
