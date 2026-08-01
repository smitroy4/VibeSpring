package dev.vibespring.core.type;

import dev.vibespring.model.Field;
import dev.vibespring.model.enums.FieldType;

import java.util.Objects;

/**
 * Resolves a metadata {@link FieldType} into the fully qualified Java type used in generated code.
 *
 * <p>This mapping is a core business rule shared by every generator that emits a typed field.</p>
 */
public final class JavaTypeResolver {

    /**
     * Resolves the fully qualified Java type of a field.
     *
     * @param field the field
     * @return the fully qualified Java type name
     */
    public String resolve(Field field) {
        Objects.requireNonNull(field, "field must not be null");
        if (field.type() == FieldType.ENUM) {
            return field.enumType();
        }
        return resolve(field.type());
    }

    /**
     * Resolves the fully qualified Java type of a logical field type.
     *
     * @param type the logical type
     * @return the fully qualified Java type name
     */
    public String resolve(FieldType type) {
        Objects.requireNonNull(type, "type must not be null");
        return switch (type) {
            case STRING, TEXT, JSON -> "java.lang.String";
            case INTEGER -> "java.lang.Integer";
            case LONG -> "java.lang.Long";
            case DOUBLE -> "java.lang.Double";
            case BIG_DECIMAL -> "java.math.BigDecimal";
            case BOOLEAN -> "java.lang.Boolean";
            case LOCAL_DATE -> "java.time.LocalDate";
            case LOCAL_DATE_TIME -> "java.time.LocalDateTime";
            case INSTANT -> "java.time.Instant";
            case UUID -> "java.util.UUID";
            case ENUM -> throw new IllegalArgumentException(
                    "ENUM fields require an enumType; use resolve(Field) instead");
            case BINARY -> "byte[]";
        };
    }
}
