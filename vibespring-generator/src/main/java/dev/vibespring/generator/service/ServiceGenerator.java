package dev.vibespring.generator.service;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.type.JavaTypeResolver;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.generator.support.QueryPredicates;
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
 * Generates the application service contract and implementation for every entity.
 *
 * <p>The service exposes a CRUD contract derived from the entity plus one method per
 * {@link QueryDefinition} referenced by the entity's {@link ServiceDefinition}. Query methods
 * delegate to the dynamic query executor.</p>
 */
public final class ServiceGenerator implements Generator {

    private final JavaTypeResolver typeResolver = new JavaTypeResolver();
    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "service";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<GeneratedFile> files = new ArrayList<>();
        boolean emittedException = false;
        for (Entity entity : context.project().entities()) {
            files.add(generateInterface(context, entity));
            files.add(generateImpl(context, entity));
            if (!emittedException) {
                files.add(generateException(context));
                emittedException = true;
            }
        }
        return files;
    }

    private GeneratedFile generateInterface(GenerationContext context, Entity entity) {
        String packageName = context.packaging().servicePackage(context.project().basePackage());
        ClassName entityType = entityType(context, entity);
        TypeName idType = idType(context, entity);

        TypeSpec.Builder builder = TypeSpec.interfaceBuilder(
                        context.naming().serviceClassName(entity.name()))
                .addModifiers(Modifier.PUBLIC);
        builder.addMethod(abstractMethod("findAll")
                .returns(ParameterizedTypeName.get(SupportClasses.PAGE,
                        responseType(context, entity)))
                .addParameter(SupportClasses.PAGEABLE, "pageable")
                .build());
        builder.addMethod(abstractMethod("findById")
                .returns(responseType(context, entity))
                .addParameter(idType, "id")
                .build());
        builder.addMethod(abstractMethod("create")
                .returns(responseType(context, entity))
                .addParameter(createType(context, entity), "request")
                .build());
        builder.addMethod(abstractMethod("update")
                .returns(responseType(context, entity))
                .addParameter(idType, "id")
                .addParameter(updateType(context, entity), "request")
                .build());
        builder.addMethod(abstractMethod("delete")
                .returns(void.class)
                .addParameter(idType, "id")
                .build());

        List<QueryDefinition> queries = referencedQueries(context, entity);
        for (QueryDefinition query : queries) {
            builder.addMethod(queryMethod(context, entity, query));
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private GeneratedFile generateImpl(GenerationContext context, Entity entity) {
        String packageName = context.packaging().serviceImplPackage(context.project().basePackage());
        ClassName entityType = entityType(context, entity);
        TypeName idType = idType(context, entity);
        ClassName repositoryType = repositoryType(context, entity);
        ClassName mapperType = mapperType(context, entity);
        ClassName exceptionType = exceptionType(context);
        List<QueryDefinition> queries = referencedQueries(context, entity);
        boolean hasQueries = !queries.isEmpty();

        TypeSpec.Builder builder = TypeSpec.classBuilder(
                        context.naming().serviceImplClassName(entity.name()))
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.SERVICE)
                .addAnnotation(SupportClasses.TRANSACTIONAL)
                .addSuperinterface(ClassName.get(
                        context.packaging().servicePackage(context.project().basePackage()),
                        context.naming().serviceClassName(entity.name())))
                .addField(repositoryType, "repository", Modifier.PRIVATE, Modifier.FINAL)
                .addField(mapperType, "mapper", Modifier.PRIVATE, Modifier.FINAL);

        ClassName queryType = hasQueries
                ? ClassName.get(context.packaging().queryPackage(context.project().basePackage()),
                        context.naming().dynamicQueryClassName(entity.name()))
                : null;
        if (queryType != null) {
            builder.addField(queryType, "query", Modifier.PRIVATE, Modifier.FINAL);
        }

        MethodSpec.Builder constructor = MethodSpec.constructorBuilder()
                .addModifiers(Modifier.PUBLIC)
                .addParameter(repositoryType, "repository")
                .addParameter(mapperType, "mapper");
        if (queryType != null) {
            constructor.addParameter(queryType, "query");
        }
        constructor.addStatement("this.repository = repository")
                .addStatement("this.mapper = mapper");
        if (queryType != null) {
            constructor.addStatement("this.query = query");
        }
        builder.addMethod(constructor.build());

        builder.addMethod(MethodSpec.methodBuilder("findAll")
                .addAnnotation(Override.class)
                .addAnnotation(readOnly())
                .addModifiers(Modifier.PUBLIC)
                .returns(ParameterizedTypeName.get(SupportClasses.PAGE,
                        responseType(context, entity)))
                .addParameter(SupportClasses.PAGEABLE, "pageable")
                .addStatement("return repository.findAll(pageable).map(mapper::toResponse)")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("findById")
                .addAnnotation(Override.class)
                .addAnnotation(readOnly())
                .addModifiers(Modifier.PUBLIC)
                .returns(responseType(context, entity))
                .addParameter(idType, "id")
                .addStatement("return repository.findById(id).map(mapper::toResponse)"
                        + ".orElseThrow(() -> new $T($S, id))", exceptionType,
                        context.naming().entityClassName(entity.name()))
                .build());
        builder.addMethod(MethodSpec.methodBuilder("create")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(responseType(context, entity))
                .addParameter(createType(context, entity), "request")
                .addStatement("$T entity = mapper.toEntity(request)", entityType)
                .addStatement("return mapper.toResponse(repository.save(entity))")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("update")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(responseType(context, entity))
                .addParameter(idType, "id")
                .addParameter(updateType(context, entity), "request")
                .addStatement("$T entity = repository.findById(id)"
                        + ".orElseThrow(() -> new $T($S, id))", entityType, exceptionType,
                        context.naming().entityClassName(entity.name()))
                .addStatement("mapper.updateEntity(request, entity)")
                .addStatement("return mapper.toResponse(repository.save(entity))")
                .build());
        builder.addMethod(MethodSpec.methodBuilder("delete")
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(void.class)
                .addParameter(idType, "id")
                .beginControlFlow("if (!repository.existsById(id))")
                .addStatement("throw new $T($S, id)", exceptionType,
                        context.naming().entityClassName(entity.name()))
                .endControlFlow()
                .addStatement("repository.deleteById(id)")
                .build());

        for (QueryDefinition query : queries) {
            builder.addMethod(queryMethodImpl(context, entity, query));
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private GeneratedFile generateException(GenerationContext context) {
        String packageName = context.packaging().exceptionPackage(context.project().basePackage());
        TypeSpec type = TypeSpec.classBuilder("ResourceNotFoundException")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(responseStatusNotFound())
                .superclass(ClassName.get(RuntimeException.class))
                .addMethod(MethodSpec.constructorBuilder()
                        .addModifiers(Modifier.PUBLIC)
                        .addParameter(String.class, "resourceName")
                        .addParameter(Object.class, "id")
                        .addStatement("super(resourceName + \" with id [\" + id + \"] not found\")")
                        .build())
                .build();
        JavaFile javaFile = JavaFile.builder(packageName, type).build();
        return renderer.render(javaFile);
    }

    private MethodSpec queryMethod(GenerationContext context, Entity entity,
                                   QueryDefinition query) {
        TypeName resultType = query.pagination().enabled()
                ? ParameterizedTypeName.get(SupportClasses.PAGE, responseType(context, entity))
                : ParameterizedTypeName.get(SupportClasses.LIST, responseType(context, entity));
        return MethodSpec.methodBuilder(QueryPredicates.methodName(context, query.name()))
                .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                .returns(resultType)
                .addParameters(QueryPredicates.filterParameters(context, entity, query.filters()))
                .addParameter(query.pagination().enabled() ? SupportClasses.PAGEABLE
                        : SupportClasses.SORT, "sort")
                .build();
    }

    private MethodSpec queryMethodImpl(GenerationContext context, Entity entity,
                                       QueryDefinition query) {
        ClassName queryType = ClassName.get(
                context.packaging().queryPackage(context.project().basePackage()),
                context.naming().dynamicQueryClassName(entity.name()));
        String methodName = QueryPredicates.methodName(context, query.name());
        List<String> arguments = new ArrayList<>();
        for (dev.vibespring.model.Filter filter : query.filters()) {
            if (filter.value() == null || filter.value().isBlank()) {
                arguments.add(context.naming().fieldName(filter.field()));
            }
        }
        arguments.add("sort");

        TypeName resultType = query.pagination().enabled()
                ? ParameterizedTypeName.get(SupportClasses.PAGE, responseType(context, entity))
                : ParameterizedTypeName.get(SupportClasses.LIST, responseType(context, entity));
        MethodSpec.Builder builder = MethodSpec.methodBuilder(methodName)
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(resultType)
                .addParameters(QueryPredicates.filterParameters(context, entity, query.filters()))
                .addParameter(query.pagination().enabled() ? SupportClasses.PAGEABLE
                        : SupportClasses.SORT, "sort");
        if (query.pagination().enabled()) {
            builder.addStatement("return query.$L($L).map(mapper::toResponse)",
                    methodName, String.join(", ", arguments));
        } else {
            builder.addStatement("return query.$L($L).stream().map(mapper::toResponse).toList()",
                    methodName, String.join(", ", arguments));
        }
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
            QueryDefinition query = context.project().queries().stream()
                    .filter(candidate -> candidate.name().equalsIgnoreCase(name))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "service references unknown query '" + name + "'"));
            queries.add(query);
        }
        return queries;
    }

    private MethodSpec.Builder abstractMethod(String name) {
        return MethodSpec.methodBuilder(name)
                .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT);
    }

    private com.palantir.javapoet.AnnotationSpec readOnly() {
        return com.palantir.javapoet.AnnotationSpec.builder(SupportClasses.TRANSACTIONAL)
                .addMember("readOnly", "$L", true)
                .build();
    }

    private com.palantir.javapoet.AnnotationSpec responseStatusNotFound() {
        return com.palantir.javapoet.AnnotationSpec.builder(SupportClasses.RESPONSE_STATUS)
                .addMember("value", "$T.NOT_FOUND", SupportClasses.HTTP_STATUS)
                .build();
    }

    private ClassName entityType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().entityPackage(context.project().basePackage()),
                context.naming().entityClassName(entity.name()));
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

    private ClassName repositoryType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().repositoryPackage(context.project().basePackage()),
                context.naming().repositoryClassName(entity.name()));
    }

    private ClassName mapperType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().mapperPackage(context.project().basePackage()),
                context.naming().mapperClassName(entity.name()));
    }

    private ClassName exceptionType(GenerationContext context) {
        return ClassName.get(context.packaging().exceptionPackage(context.project().basePackage()),
                "ResourceNotFoundException");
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
