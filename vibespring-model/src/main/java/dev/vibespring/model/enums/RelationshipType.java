package dev.vibespring.model.enums;

/**
 * The cardinality of a relationship between two entities.
 */
public enum RelationshipType {

    /** One record owns exactly one related record. */
    ONE_TO_ONE,

    /** One record owns many related records. */
    ONE_TO_MANY,

    /** Many records reference a single related record. */
    MANY_TO_ONE,

    /** Many records relate to many records through a join table. */
    MANY_TO_MANY
}
