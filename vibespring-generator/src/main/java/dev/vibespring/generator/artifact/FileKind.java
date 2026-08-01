package dev.vibespring.generator.artifact;

/**
 * The category of a generated artifact.
 */
public enum FileKind {

    /** A Java source file in the main source tree. */
    JAVA_SOURCE,

    /** A Java source file in the test source tree. */
    TEST_JAVA_SOURCE,

    /** A text resource such as a configuration, template or readme. */
    RESOURCE,

    /** A binary resource such as an image or a font. */
    BINARY
}
