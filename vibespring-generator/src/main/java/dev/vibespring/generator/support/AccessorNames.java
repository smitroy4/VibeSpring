package dev.vibespring.generator.support;

import com.palantir.javapoet.TypeName;

/**
 * Derives JavaBeans accessor names from field names and types.
 *
 * <p>Every generator that emits getters or setters must go through this class so generated code
 * stays consistent across entities, DTOs and mappers.</p>
 */
public final class AccessorNames {

    private AccessorNames() {
    }

    /**
     * The getter name for a field.
     *
     * @param fieldName the field name
     * @param type      the field type
     * @return the getter name
     */
    public static String getter(String fieldName, TypeName type) {
        boolean primitiveBoolean = type.isPrimitive() && type.equals(TypeName.BOOLEAN);
        return primitiveBoolean ? "is" + capitalize(fieldName) : "get" + capitalize(fieldName);
    }

    /**
     * The setter name for a field.
     *
     * @param fieldName the field name
     * @return the setter name
     */
    public static String setter(String fieldName) {
        return "set" + capitalize(fieldName);
    }

    /**
     * Capitalizes the first character of a name.
     *
     * @param value the name
     * @return the capitalized name
     */
    public static String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
