package dev.vibespring.generator.support;

import com.palantir.javapoet.CodeBlock;
import com.palantir.javapoet.ParameterSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.Filter;
import dev.vibespring.model.QueryDefinition;
import dev.vibespring.model.enums.QueryOperator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Builds JPA Criteria {@link com.palantir.javapoet.CodeBlock}s from {@link QueryDefinition} filters.
 *
 * <p>The specification generator and the dynamic query generator both derive their predicates from
 * the same metadata, so this class is the single source of truth for operator mapping and value
 * coercion.</p>
 */
public final class QueryPredicates {

    private QueryPredicates() {
    }

    /**
     * The Java method name derived from a query name.
     *
     * @param context   the generation context
     * @param queryName the query name
     * @return the method name
     */
    public static String methodName(GenerationContext context, String queryName) {
        return context.naming().fieldName(queryName);
    }

    /**
     * The runtime parameters of a query, one per filter without a baked-in value.
     *
     * <p>Filters that carry a value become fixed predicates; filters without a value become
     * parameters of the generated method.</p>
     *
     * @param context the generation context
     * @param entity  the queried entity
     * @param filters the filters
     * @return the parameter list
     */
    public static List<ParameterSpec> filterParameters(GenerationContext context, Entity entity,
                                                       List<Filter> filters) {
        Objects.requireNonNull(context, "context must not be null");
        List<ParameterSpec> parameters = new ArrayList<>();
        for (Filter filter : filters) {
            if (isLiteral(filter)) {
                continue;
            }
            Field field = requireField(entity, filter);
            parameters.add(ParameterSpec.builder(
                    resolvedType(field), context.naming().fieldName(filter.field())).build());
        }
        return parameters;
    }

    /**
     * The specification lambda for a query's filters, for example
     * {@code (root, query, cb) -> cb.and(cb.equal(root.get("email"), email))}.
     *
     * @param context the generation context
     * @param entity  the queried entity
     * @param filters the filters
     * @return the lambda code
     */
    public static CodeBlock predicateChain(GenerationContext context, Entity entity,
                                           List<Filter> filters) {
        Objects.requireNonNull(context, "context must not be null");
        List<CodeBlock> predicates = new ArrayList<>();
        for (Filter filter : filters) {
            predicates.add(predicate(context, entity, filter));
        }
        CodeBlock combined;
        if (predicates.isEmpty()) {
            combined = CodeBlock.of("$L", "cb.conjunction()");
        } else if (predicates.size() == 1) {
            combined = predicates.get(0);
        } else {
            CodeBlock.Builder args = CodeBlock.builder();
            for (int i = 0; i < predicates.size(); i++) {
                if (i > 0) {
                    args.add(", ");
                }
                args.add(predicates.get(i));
            }
            combined = CodeBlock.of("cb.and($L)", args.build());
        }
        return CodeBlock.of("(root, query, cb) -> $L", combined);
    }

    private static CodeBlock predicate(GenerationContext context, Entity entity, Filter filter) {
        Field field = requireField(entity, filter);
        String fieldName = context.naming().fieldName(filter.field());
        CodeBlock path = CodeBlock.of("$L.get($S)", "root", fieldName);
        CodeBlock value = filterValue(context, field, filter);
        String cb = "cb";
        return switch (filter.operator()) {
            case EQUALS -> binary(cb, "equal", path, value);
            case NOT_EQUALS -> binary(cb, "notEqual", path, value);
            case CONTAINS -> CodeBlock.of("$L.like($L.lower($L), $S.concat($L.toLowerCase()).concat($S))",
                    cb, cb, path, "%", value, "%");
            case STARTS_WITH -> CodeBlock.of("$L.like($L.lower($L), $L.toLowerCase().concat($S))",
                    cb, cb, path, value, "%");
            case ENDS_WITH -> CodeBlock.of("$L.like($L.lower($L), $S.concat($L.toLowerCase()))",
                    cb, cb, path, "%", value);
            case GREATER_THAN -> binary(cb, "greaterThan", path, value);
            case GREATER_THAN_OR_EQUAL -> binary(cb, "greaterThanOrEqualTo", path, value);
            case LESS_THAN -> binary(cb, "lessThan", path, value);
            case LESS_THAN_OR_EQUAL -> binary(cb, "lessThanOrEqualTo", path, value);
            case IN -> CodeBlock.of("$L.in($L)", path, inValues(context, field, filter));
            case NOT_IN -> CodeBlock.of("$L.not($L.in($L))", cb, path, inValues(context, field, filter));
            case BETWEEN -> between(context, cb, field, filter, path);
            case IS_NULL -> CodeBlock.of("$L.isNull($L)", cb, path);
            case IS_NOT_NULL -> CodeBlock.of("$L.isNotNull($L)", cb, path);
        };
    }

    private static CodeBlock binary(String cb, String operator, CodeBlock path, CodeBlock value) {
        return CodeBlock.of("$L.$L($L, $L)", cb, operator, path, value);
    }

    private static CodeBlock between(GenerationContext context, String cb, Field field,
                                     Filter filter, CodeBlock path) {
        if (!isLiteral(filter)) {
            throw new IllegalStateException(
                    "filter '" + filter.field() + "' with BETWEEN requires a literal 'low,high' value");
        }
        String[] parts = filter.value().split(",");
        if (parts.length != 2) {
            throw new IllegalStateException(
                    "filter '" + filter.field() + "' with BETWEEN requires exactly two comma separated values");
        }
        CodeBlock low = literalValue(field, parts[0].trim());
        CodeBlock high = literalValue(field, parts[1].trim());
        return CodeBlock.of("$L.between($L, $L, $L)", cb, path, low, high);
    }

    private static CodeBlock inValues(GenerationContext context, Field field, Filter filter) {
        if (!isLiteral(filter)) {
            return CodeBlock.of("$L", runtimeParameterName(context, filter));
        }
        CodeBlock.Builder values = CodeBlock.builder();
        String[] parts = filter.value().split(",");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                values.add(", ");
            }
            values.add(literalValue(field, parts[i].trim()));
        }
        return values.build();
    }

    private static CodeBlock filterValue(GenerationContext context, Field field, Filter filter) {
        if (!isLiteral(filter)) {
            return CodeBlock.of("$L", runtimeParameterName(context, filter));
        }
        return literalValue(field, filter.value().trim());
    }

    private static String runtimeParameterName(GenerationContext context, Filter filter) {
        return context.naming().fieldName(filter.field());
    }

    private static boolean isLiteral(Filter filter) {
        return filter.value() != null && !filter.value().isBlank();
    }

    private static CodeBlock literalValue(Field field, String value) {
        return switch (field.type()) {
            case STRING, TEXT, JSON -> CodeBlock.of("$S", value);
            case INTEGER -> CodeBlock.of("$L", Integer.valueOf(value));
            case LONG -> CodeBlock.of("$LL", Long.valueOf(value));
            case DOUBLE -> CodeBlock.of("$L", Double.valueOf(value));
            case BIG_DECIMAL -> CodeBlock.of("new $T($S)", SupportClasses.BIG_DECIMAL, value);
            case BOOLEAN -> CodeBlock.of("$L", Boolean.valueOf(value));
            case LOCAL_DATE -> CodeBlock.of("$T.parse($S)", SupportClasses.LOCAL_DATE, value);
            case LOCAL_DATE_TIME -> CodeBlock.of("$T.parse($S)", SupportClasses.LOCAL_DATE_TIME, value);
            case INSTANT -> CodeBlock.of("$T.parse($S)", SupportClasses.INSTANT, value);
            case UUID -> CodeBlock.of("$T.fromString($S)", SupportClasses.UUID, value);
            case ENUM -> CodeBlock.of("$T.valueOf($S)",
                    com.palantir.javapoet.ClassName.bestGuess(field.enumType()), value);
            case BINARY -> throw new IllegalStateException(
                    "binary fields cannot be filtered: '" + field.name() + "'");
        };
    }

    private static Field requireField(Entity entity, Filter filter) {
        Optional<Field> field = entity.fields().stream()
                .filter(candidate -> candidate.name().equalsIgnoreCase(filter.field()))
                .findFirst();
        if (field.isEmpty()) {
            throw new IllegalStateException("query filter references unknown field '"
                    + filter.field() + "' on entity '" + entity.name() + "'");
        }
        return field.get();
    }

    private static com.palantir.javapoet.TypeName resolvedType(Field field) {
        return com.palantir.javapoet.ClassName.bestGuess(
                new dev.vibespring.core.type.JavaTypeResolver().resolve(field));
    }
}
