package dev.vibespring.generator.mapper;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.CodeBlock;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.type.JavaTypeResolver;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.AccessorNames;
import dev.vibespring.generator.support.DtoComponents;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.model.Entity;
import dev.vibespring.model.enums.DtoKind;
import dev.vibespring.model.enums.ProjectFeature;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generates the entity to DTO mappers.
 *
 * <p>When the {@link ProjectFeature#MAPSTRUCT} feature is enabled a MapStruct {@code @Mapper}
 * interface is generated. Otherwise a plain interface plus a hand-written Spring {@code @Component}
 * implementation is produced, so services can always depend on the same mapper contract.</p>
 */
public final class MapStructGenerator implements Generator {

    private final JavaSourceRenderer renderer = new JavaSourceRenderer();
    private final JavaTypeResolver typeResolver = new JavaTypeResolver();

    @Override
    public String name() {
        return "mapper";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        boolean mapstruct = context.project().features().contains(ProjectFeature.MAPSTRUCT);
        List<GeneratedFile> files = new ArrayList<>();
        for (Entity entity : context.project().entities()) {
            files.add(mapperInterface(context, entity, mapstruct));
            if (!mapstruct) {
                files.add(mapperImpl(context, entity));
            }
        }
        return files;
    }

    private GeneratedFile mapperInterface(GenerationContext context, Entity entity, boolean mapstruct) {
        String packageName = context.packaging().mapperPackage(context.project().basePackage());
        ClassName entityType = entityType(context, entity);

        TypeSpec.Builder builder = TypeSpec.interfaceBuilder(
                        context.naming().mapperClassName(entity.name()))
                .addModifiers(Modifier.PUBLIC)
                .addMethod(MethodSpec.methodBuilder("toResponse")
                        .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                        .returns(responseType(context, entity))
                        .addParameter(entityType, "entity")
                        .build())
                .addMethod(MethodSpec.methodBuilder("toEntity")
                        .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                        .returns(entityType)
                        .addParameter(createType(context, entity), "request")
                        .build())
                .addMethod(MethodSpec.methodBuilder("updateEntity")
                        .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                        .returns(void.class)
                        .addParameter(updateType(context, entity), "request")
                        .addParameter(ParameterSpec.builder(entityType, "entity")
                                .addAnnotation(SupportClasses.MAPPING_TARGET)
                                .build())
                        .build());

        if (mapstruct) {
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.MAPPER)
                    .addMember("componentModel", "$S", "spring")
                    .build());
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private GeneratedFile mapperImpl(GenerationContext context, Entity entity) {
        String packageName = context.packaging().mapperPackage(context.project().basePackage());
        ClassName entityType = entityType(context, entity);

        TypeSpec.Builder builder = TypeSpec.classBuilder(
                        context.naming().mapperClassName(entity.name()) + "Impl")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.COMPONENT)
                .addSuperinterface(ClassName.get(packageName,
                        context.naming().mapperClassName(entity.name())))
                .addMethod(toResponseImpl(context, entity))
                .addMethod(toEntityImpl(context, entity))
                .addMethod(updateEntityImpl(context, entity));

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private MethodSpec toResponseImpl(GenerationContext context, Entity entity) {
        ClassName entityType = entityType(context, entity);
        ClassName responseType = responseType(context, entity);
        List<DtoComponents.Component> components =
                DtoComponents.of(context, entity, DtoKind.RESPONSE);

        CodeBlock.Builder args = CodeBlock.builder();
        for (int i = 0; i < components.size(); i++) {
            if (i > 0) {
                args.add(",\n");
            }
            args.add("$L", responseExpression(context, entity, components.get(i)));
        }

        return MethodSpec.methodBuilder("toResponse")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(responseType)
                .addParameter(entityType, "entity")
                .addStatement("return new $T($L)", responseType, args.build())
                .build();
    }

    private MethodSpec toEntityImpl(GenerationContext context, Entity entity) {
        ClassName entityType = entityType(context, entity);
        ClassName createType = createType(context, entity);
        List<DtoComponents.Component> components =
                DtoComponents.of(context, entity, DtoKind.CREATE_REQUEST);

        MethodSpec.Builder builder = MethodSpec.methodBuilder("toEntity")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(entityType)
                .addParameter(createType, "request");
        builder.addStatement("$T entity = new $T()", entityType, entityType);
        for (DtoComponents.Component component : components) {
            String fieldName = context.naming().fieldName(component.name());
            builder.addStatement("entity.$L(request.$L())",
                    AccessorNames.setter(fieldName), fieldName);
        }
        builder.addStatement("return entity");
        return builder.build();
    }

    private MethodSpec updateEntityImpl(GenerationContext context, Entity entity) {
        ClassName entityType = entityType(context, entity);
        ClassName updateType = updateType(context, entity);
        List<DtoComponents.Component> components =
                DtoComponents.of(context, entity, DtoKind.UPDATE_REQUEST);

        MethodSpec.Builder builder = MethodSpec.methodBuilder("updateEntity")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(void.class)
                .addParameter(updateType, "request")
                .addParameter(entityType, "entity");
        for (DtoComponents.Component component : components) {
            String fieldName = context.naming().fieldName(component.name());
            builder.addStatement("entity.$L(request.$L())",
                    AccessorNames.setter(fieldName), fieldName);
        }
        return builder.build();
    }

    private String responseExpression(GenerationContext context, Entity entity,
                                      DtoComponents.Component component) {
        String source = "entity";
        if (component.audit()) {
            String fieldName = context.naming().fieldName(component.name());
            return source + "." + AccessorNames.getter(fieldName, SupportClasses.LOCAL_DATE_TIME) + "()";
        }
        String fieldName = context.naming().fieldName(component.field().name());
        TypeName type = ClassName.bestGuess(typeResolver.resolve(component.field()));
        return source + "." + AccessorNames.getter(fieldName, type) + "()";
    }

    private ClassName entityType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().entityPackage(context.project().basePackage()),
                context.naming().entityClassName(entity.name()));
    }

    private ClassName responseType(GenerationContext context, Entity entity) {
        return dtoType(context, context.naming().responseDtoClassName(entity.name()));
    }

    private ClassName createType(GenerationContext context, Entity entity) {
        return dtoType(context, context.naming().createRequestDtoClassName(entity.name()));
    }

    private ClassName updateType(GenerationContext context, Entity entity) {
        return dtoType(context, context.naming().updateRequestDtoClassName(entity.name()));
    }

    private ClassName dtoType(GenerationContext context, String simpleName) {
        return ClassName.get(context.packaging().dtoPackage(context.project().basePackage()),
                simpleName);
    }
}
