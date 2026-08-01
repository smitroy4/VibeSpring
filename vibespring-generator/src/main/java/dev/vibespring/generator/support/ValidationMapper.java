package dev.vibespring.generator.support;

import com.palantir.javapoet.AnnotationSpec;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.model.ValidationRule;
import dev.vibespring.model.enums.ValidationRuleType;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Maps metadata {@link ValidationRule}s to Jakarta Bean Validation annotations.
 *
 * <p>This is the single place that knows the parameter names of each rule type, so generators
 * never interpret validation parameters themselves.</p>
 */
public final class ValidationMapper {

    /**
     * Maps a validation rule to its annotation.
     *
     * @param rule the rule
     * @return the annotation, or empty for rules without a mapping
     */
    public Optional<AnnotationSpec> map(ValidationRule rule) {
        Objects.requireNonNull(rule, "rule must not be null");
        return switch (rule.type()) {
            case NOT_NULL -> Optional.of(annotation(SupportClasses.NOT_NULL));
            case NOT_BLANK -> Optional.of(annotation(SupportClasses.NOT_BLANK));
            case SIZE -> Optional.of(sizeAnnotation(rule.parameters()));
            case MIN -> Optional.of(numericAnnotation(SupportClasses.MIN, rule.parameters(), "value"));
            case MAX -> Optional.of(numericAnnotation(SupportClasses.MAX, rule.parameters(), "value"));
            case MIN_LENGTH -> Optional.of(sizeAnnotation(Map.of("min", rule.parameters().get("value"))));
            case MAX_LENGTH -> Optional.of(sizeAnnotation(Map.of("max", rule.parameters().get("value"))));
            case PATTERN -> Optional.of(stringAnnotation(SupportClasses.PATTERN, rule.parameters(), "regexp"));
            case EMAIL -> Optional.of(annotation(SupportClasses.EMAIL));
            case POSITIVE -> Optional.of(annotation(SupportClasses.POSITIVE));
            case POSITIVE_OR_ZERO -> Optional.of(annotation(SupportClasses.POSITIVE_OR_ZERO));
            case NEGATIVE -> Optional.of(annotation(SupportClasses.NEGATIVE));
            case NEGATIVE_OR_ZERO -> Optional.of(annotation(SupportClasses.NEGATIVE_OR_ZERO));
            case PAST -> Optional.of(annotation(SupportClasses.PAST));
            case FUTURE -> Optional.of(annotation(SupportClasses.FUTURE));
        };
    }

    private static AnnotationSpec annotation(com.palantir.javapoet.ClassName type) {
        return AnnotationSpec.builder(type).build();
    }

    private static AnnotationSpec sizeAnnotation(Map<String, Object> parameters) {
        AnnotationSpec.Builder builder = AnnotationSpec.builder(SupportClasses.SIZE);
        addNumberMember(builder, "min", parameters);
        addNumberMember(builder, "max", parameters);
        return builder.build();
    }

    private static AnnotationSpec numericAnnotation(
            com.palantir.javapoet.ClassName type, Map<String, Object> parameters, String name) {
        AnnotationSpec.Builder builder = AnnotationSpec.builder(type);
        addNumberMember(builder, name, parameters);
        return builder.build();
    }

    private static AnnotationSpec stringAnnotation(
            com.palantir.javapoet.ClassName type, Map<String, Object> parameters, String name) {
        AnnotationSpec.Builder builder = AnnotationSpec.builder(type);
        Object value = parameters.get(name);
        if (value != null) {
            builder.addMember(name, "$S", value.toString());
        }
        return builder.build();
    }

    private static void addNumberMember(AnnotationSpec.Builder builder, String name,
                                        Map<String, Object> parameters) {
        Object value = parameters.get(name);
        if (value instanceof Number number) {
            builder.addMember(name, "$L", number.longValue());
        }
    }
}
