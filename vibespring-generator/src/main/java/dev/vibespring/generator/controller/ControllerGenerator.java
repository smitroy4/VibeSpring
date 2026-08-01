package dev.vibespring.generator.controller;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.type.JavaTypeResolver;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.QueryDefinition;
import dev.vibespring.model.ServiceDefinition;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Generates the REST controller for every entity.
 *
 * <p>Controllers expose the standard CRUD resource mapping under the pluralized entity name and,
 * when the entity references queries, one endpoint per query that forwards to the service.</p>
 */
public final class ControllerGenerator implements Generator {

    private final JavaTypeResolver typeResolver = new JavaTypeResolver();
    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "controller";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<GeneratedFile> files = new ArrayList<>();
        for (Entity entity : context.project().entities()) {
            files.add(generate(context, entity));
        }
        return files;
    }

    private GeneratedFile generate(GenerationContext context, Entity entity) {
        String packageName = context.packaging().controllerPackage(context.project().basePackage());
        ClassName serviceType = ClassName.get(
                context.packaging().servicePackage(context.project().basePackage()),
                context.naming().serviceClassName(entity.name()));
        TypeName idType = idType(context, entity);

        TypeSpec.Builder builder = TypeSpec.classBuilder(
                        context.naming().controllerClassName(entity.name()))
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.REST_CONTROLLER)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.REQUEST_MAPPING)
                        .addMember("value", "$S", resourcePath(context, entity))
                        .build())
                .addField(serviceType, "service", Modifier.PRIVATE, Modifier.FINAL)
                .addMethod(MethodSpec.constructorBuilder()
                        .addModifiers(Modifier.PUBLIC)
                        .addParameter(serviceType, "service")
                        .addStatement("this.service = service")
                        .build());

        builder.addMethod(MethodSpec.methodBuilder("findAll")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.GET_MAPPING)
                .returns(ParameterizedTypeName.get(SupportClasses.PAGE,
                        responseType(context, entity)))
                .addParameter(SupportClasses.PAGEABLE, "pageable")
                .addStatement("return service.findAll(pageable)")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("findById")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.GET_MAPPING)
                        .addMember("value", "$S", "/{id}")
                        .build())
                .returns(responseType(context, entity))
                .addParameter(ParameterSpec.builder(idType, "id")
                        .addAnnotation(SupportClasses.PATH_VARIABLE)
                        .build())
                .addStatement("return service.findById(id)")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("create")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.POST_MAPPING)
                .returns(responseType(context, entity))
                .addParameter(ParameterSpec.builder(createType(context, entity), "request")
                        .addAnnotation(SupportClasses.REQUEST_BODY)
                        .addAnnotation(SupportClasses.VALID)
                        .build())
                .addStatement("return service.create(request)")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("update")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.PUT_MAPPING)
                        .addMember("value", "$S", "/{id}")
                        .build())
                .returns(responseType(context, entity))
                .addParameter(ParameterSpec.builder(idType, "id")
                        .addAnnotation(SupportClasses.PATH_VARIABLE)
                        .build())
                .addParameter(ParameterSpec.builder(updateType(context, entity), "request")
                        .addAnnotation(SupportClasses.REQUEST_BODY)
                        .addAnnotation(SupportClasses.VALID)
                        .build())
                .addStatement("return service.update(id, request)")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("delete")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.DELETE_MAPPING)
                        .addMember("value", "$S", "/{id}")
                        .build())
                .returns(void.class)
                .addParameter(ParameterSpec.builder(idType, "id")
                        .addAnnotation(SupportClasses.PATH_VARIABLE)
                        .build())
                .addStatement("service.delete(id)")
                .build());

        for (QueryDefinition query : referencedQueries(context, entity)) {
            builder.addMethod(queryMethod(context, entity, query));
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private MethodSpec queryMethod(GenerationContext context, Entity entity,
                                   QueryDefinition query) {
        String methodName = dev.vibespring.generator.support.QueryPredicates.methodName(context,
                query.name());
        TypeName resultType = query.pagination().enabled()
                ? ParameterizedTypeName.get(SupportClasses.PAGE, responseType(context, entity))
                : ParameterizedTypeName.get(SupportClasses.LIST, responseType(context, entity));
        List<String> arguments = new ArrayList<>();
        MethodSpec.Builder builder = MethodSpec.methodBuilder(methodName)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.GET_MAPPING)
                        .addMember("value", "$S", "/query/" + query.name())
                        .build())
                .returns(resultType)
                .addParameter(SupportClasses.PAGEABLE, "pageable");
        for (dev.vibespring.model.Filter filter : query.filters()) {
            if (filter.value() != null && !filter.value().isBlank()) {
                continue;
            }
            Optional<Field> field = findField(entity, filter.field());
            if (field.isEmpty()) {
                continue;
            }
            String parameterName = context.naming().fieldName(filter.field());
            builder.addParameter(ParameterSpec.builder(
                            ClassName.bestGuess(typeResolver.resolve(field.get())), parameterName)
                    .addAnnotation(AnnotationSpec.builder(SupportClasses.REQUEST_PARAM)
                            .addMember("value", "$S", filter.field())
                            .build())
                    .build());
            arguments.add(parameterName);
        }
        arguments.add(query.pagination().enabled() ? "pageable" : "pageable.getSort()");
        builder.addStatement("return service.$L($L)", methodName, String.join(", ", arguments));
        return builder.build();
    }

    private List<QueryDefinition> referencedQueries(GenerationContext context, Entity entity) {
        Optional<ServiceDefinition> definition = context.project().services().stream()
                .filter(service -> service.entity().equalsIgnoreCase(entity.name()))
                .findFirst();
        if (definition.isEmpty()) {
            return List.of();
        }
        List<QueryDefinition> queries = new ArrayList<>();
        for (String name : definition.get().queries()) {
            context.project().queries().stream()
                    .filter(candidate -> candidate.name().equalsIgnoreCase(name))
                    .findFirst()
                    .ifPresent(queries::add);
        }
        return queries;
    }

    private String resourcePath(GenerationContext context, Entity entity) {
        String path = context.naming().tableName(entity.name());
        if (path.endsWith("s")) {
            return path;
        }
        return path + "s";
    }

    private Optional<Field> findField(Entity entity, String name) {
        return entity.fields().stream()
                .filter(field -> field.name().equalsIgnoreCase(name))
                .findFirst();
    }

    private ClassName responseType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().dtoPackage(context.project().basePackage()),
                context.naming().responseDtoClassName(entity.name()));
    }

    private ClassName createType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().dtoPackage(context.project().basePackage()),
                context.naming().createRequestDtoClassName(entity.name()));
    }

    private ClassName updateType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().dtoPackage(context.project().basePackage()),
                context.naming().updateRequestDtoClassName(entity.name()));
    }

    private TypeName idType(GenerationContext context, Entity entity) {
        for (Field field : entity.fields()) {
            if (field.primaryKey()) {
                return ClassName.bestGuess(typeResolver.resolve(field));
            }
        }
        return ClassName.get(Long.class);
    }
}
