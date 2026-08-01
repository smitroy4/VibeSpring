package dev.vibespring.core.validation;

/**
 * Shared checks for Java source identifiers.
 *
 * <p>Utility is justified: identifier validation is stateless and reused by several validators
 * and by generated-code consistency rules.</p>
 */
final class JavaIdentifiers {

    private static final String PREFIX_MESSAGE = "must be a valid Java identifier";

    private JavaIdentifiers() {
    }

    /**
     * Whether the value is a valid Java identifier and not a reserved keyword.
     *
     * @param value the candidate identifier
     * @return true if valid
     */
    static boolean isJavaIdentifier(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        if (!Character.isJavaIdentifierStart(value.charAt(0))) {
            return false;
        }
        for (int i = 1; i < value.length(); i++) {
            if (!Character.isJavaIdentifierPart(value.charAt(i))) {
                return false;
            }
        }
        return !isKeyword(value);
    }

    /**
     * A description of the identifier rule for error messages.
     *
     * @return the rule description
     */
    static String identifierMessage() {
        return PREFIX_MESSAGE;
    }

    private static boolean isKeyword(String value) {
        return switch (value) {
            case "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
                    "class", "const", "continue", "default", "do", "double", "else", "enum",
                    "extends", "final", "finally", "float", "for", "goto", "if", "implements",
                    "import", "instanceof", "int", "interface", "long", "native", "new",
                    "package", "private", "protected", "public", "return", "short", "static",
                    "strictfp", "super", "switch", "synchronized", "this", "throw", "throws",
                    "transient", "try", "void", "volatile", "while", "var", "record", "sealed",
                    "permits", "yield", "true", "false", "null" -> true;
            default -> false;
        };
    }
}
