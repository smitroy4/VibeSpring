package dev.vibespring.generator.dto;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.type.JavaTypeResolver;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.DtoComponents;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.generator.support.ValidationMapper;
import dev.vibespring.model.DtoDefinition;
import dev.vibespring.model.DtoField;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.enums.DtoKind;
import dev.vibespring.model.enums.FieldType;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Generates DTO classes from metadata.
 *
 * <p>Every entity receives default response, create-request and update-request DTOs. Explicit
 * {@link DtoDefinition} entries add custom DTOs with explicit field mappings. DTOs are generated
 * as Java records, which fits the immutable data-carrier role perfectly.</p>
 */
public final class DtoGenerator implements Generator {

    private static final String DEFAULT_CUSTOM_SUFFIX = "CustomDto";

    private final JavaTypeResolver typeResolver = new JavaTypeResolver();
    private final ValidationMapper validationMapper = new ValidationMapper();
    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "dto";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<GeneratedFile> files = new ArrayList<>();
        for (Entity entity : context.project().entities()) {
            files.add(generate(context, entity, null, DtoKind.RESPONSE));
            files.add(generate(context, entity, null, DtoKind.CREATE_REQUEST));
            files.add(generate(context, entity, null, DtoKind.UPDATE_REQUEST));
        }
        for (DtoDefinition dto : context.project().dtos()) {
            Entity entity = context.entity(dto.entity());
            files.add(generate(context, entity, dto, dto.kind()));
        }
        return files;
    }

    private GeneratedFile generate(GenerationContext context, Entity entity, DtoDefinition dto,
                                   DtoKind kind) {
        String packageName = context.packaging().dtoPackage(context.project().basePackage());
        String simpleName = dtoName(context, entity, dto, kind);
        ClassName className = ClassName.get(packageName, simpleName);

        List<ParameterSpec> components = components(context, entity, dto, kind);

        TypeSpec.Builder builder = TypeSpec.recordBuilder(className)
                .addModifiers(Modifier.PUBLIC)
                .recordConstructor(MethodSpec.constructorBuilder()
                        .addParameters(components)
                        .build());

        if (dto != null && dto.description() != null && !dto.description().isBlank()) {
            builder.addJavadoc("$L\n", dto.description());
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private String dtoName(GenerationContext context, Entity entity, DtoDefinition dto, DtoKind kind) {
        if (dto != null && dto.name() != null) {
            return dto.name();
        }
        return switch (kind) {
            case RESPONSE -> context.naming().responseDtoClassName(entity.name());
            case CREATE_REQUEST -> context.naming().createRequestDtoClassName(entity.name());
            case UPDATE_REQUEST -> context.naming().updateRequestDtoClassName(entity.name());
            case CUSTOM -> context.naming().entityClassName(entity.name()) + DEFAULT_CUSTOM_SUFFIX;
        };
    }

    private List<ParameterSpec> components(GenerationContext context, Entity entity,
                                           DtoDefinition dto, DtoKind kind) {
        boolean withValidation = DtoComponents.isRequestKind(kind);
        List<ParameterSpec> components = new ArrayList<>();

        if (dto != null && !dto.fields().isEmpty()) {
            for (DtoField mapping : dto.fields()) {
                if (mapping.ignored()) {
                    continue;
                }
                Optional<Field> field = findField(entity, mapping.source());
                if (field.isEmpty()) {
                    continue;
                }
                components.add(component(context, field.get(),
                        mapping.targetName() != null ? mapping.targetName() : mapping.source(),
                        withValidation));
            }
            return components;
        }

        for (DtoComponents.Component component : DtoComponents.of(context, entity, kind)) {
            if (component.audit()) {
                components.add(component(context, localDateTimeType(), component.name(), false));
            } else {
                components.add(component(context, component.field(), component.name(), withValidation));
            }
        }
        return components;
    }

    private ParameterSpec component(GenerationContext context, Field field, String name,
                                    boolean withValidation) {
        TypeName type = resolveType(field);
        ParameterSpec.Builder builder = ParameterSpec.builder(type, context.naming().fieldName(name));
        if (withValidation) {
            for (dev.vibespring.model.ValidationRule rule : field.validations()) {
                Optional<AnnotationSpec> annotation = validationMapper.map(rule);
                annotation.ifPresent(builder::addAnnotation);
            }
        }
        return builder.build();
    }

    private ParameterSpec component(GenerationContext context, TypeName type, String name,
                                    boolean withValidation) {
        return ParameterSpec.builder(type, context.naming().fieldName(name)).build();
    }

    private TypeName resolveType(Field field) {
        if (field.type() == FieldType.BINARY) {
            return ArrayTypeName.of(byte.class);
        }
        return ClassName.bestGuess(typeResolver.resolve(field));
    }

    private Optional<Field> findField(Entity entity, String name) {
        return entity.fields().stream()
                .filter(field -> field.name().equalsIgnoreCase(name))
                .findFirst();
    }

    private static TypeName localDateTimeType() {
        return ClassName.get("java.time", "LocalDateTime");
    }
}
