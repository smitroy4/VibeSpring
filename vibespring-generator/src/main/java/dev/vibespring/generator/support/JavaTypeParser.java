package dev.vibespring.generator.support;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Parses fully qualified type expressions into JavaPoet {@link TypeName}s.
 *
 * <p>Supports primitive names and a single level of generic arguments, for example {@code
 * java.util.List<com.example.dto.CustomerResponse>}. Deeper nesting is intentionally rejected so
 * that metadata type strings stay simple.</p>
 */
public final class JavaTypeParser {

    private static final Map<String, TypeName> PRIMITIVES = Map.of(
            "boolean", TypeName.BOOLEAN,
            "byte", TypeName.BYTE,
            "short", TypeName.SHORT,
            "int", TypeName.INT,
            "long", TypeName.LONG,
            "char", TypeName.CHAR,
            "float", TypeName.FLOAT,
            "double", TypeName.DOUBLE);

    /**
     * Parses a fully qualified type expression.
     *
     * @param expression the type expression
     * @return the JavaPoet type
     * @throws IllegalArgumentException if the expression is invalid
     */
    public static TypeName parse(String expression) {
        Objects.requireNonNull(expression, "expression must not be null");
        String source = expression.trim();
        if (source.isEmpty()) {
            throw new IllegalArgumentException("type expression must not be blank");
        }
        int open = source.indexOf('<');
        if (open < 0) {
            return baseType(source);
        }
        if (!source.endsWith(">")) {
            throw new IllegalArgumentException("unbalanced generic type '" + expression + "'");
        }
        ClassName raw = rawType(source.substring(0, open), expression);
        String inner = source.substring(open + 1, source.length() - 1);
        List<String> arguments = splitArguments(inner);
        TypeName[] types = arguments.stream()
                .map(String::trim)
                .map(JavaTypeParser::parse)
                .toArray(TypeName[]::new);
        return ParameterizedTypeName.get(raw, types);
    }

    private static TypeName baseType(String name) {
        TypeName primitive = PRIMITIVES.get(name);
        if (primitive != null) {
            return primitive;
        }
        if (!name.contains(".")) {
            throw new IllegalArgumentException(
                    "type '" + name + "' must be fully qualified or a primitive");
        }
        return ClassName.bestGuess(name);
    }

    private static ClassName rawType(String name, String original) {
        TypeName base = baseType(name);
        if (base instanceof ClassName className) {
            return className;
        }
        throw new IllegalArgumentException("generic raw type must not be primitive in '" + original + "'");
    }

    private static List<String> splitArguments(String inner) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < inner.length(); i++) {
            char c = inner.charAt(i);
            if (c == '<') {
                depth++;
            } else if (c == '>') {
                depth--;
            } else if (c == ',' && depth == 0) {
                result.add(inner.substring(start, i));
                start = i + 1;
            }
        }
        result.add(inner.substring(start));
        return result;
    }
}
