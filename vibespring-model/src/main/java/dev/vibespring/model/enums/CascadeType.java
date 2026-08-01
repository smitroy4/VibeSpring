package dev.vibespring.model.enums;

/**
 * The persistence operations cascaded from an owning entity to its related entities.
 */
public enum CascadeType {

    /** Cascade all persistence operations. */
    ALL,

    /** Cascade the persist operation. */
    PERSIST,

    /** Cascade the merge operation. */
    MERGE,

    /** Cascade the remove operation. */
    REMOVE,

    /** Cascade the detach operation. */
    DETACH,

    /** Cascade the refresh operation. */
    REFRESH
}
