package dev.vibespring.generator.repository;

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
import dev.vibespring.generator.support.JavaTypeParser;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.MethodParameter;
import dev.vibespring.model.RepositoryDefinition;
import dev.vibespring.model.RepositoryMethod;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Generates Spring Data repository interfaces from entity metadata.
 *
 * <p>Repositories extend {@code JpaRepository} and, when the {@link
 * dev.vibespring.model.enums.ProjectFeature#SPECIFICATIONS} feature is enabled, {@code
 * JpaSpecificationExecutor} as well. Custom methods declared in metadata are added verbatim.</p>
 */
public final class RepositoryGenerator implements Generator {

    private final JavaTypeResolver typeResolver = new JavaTypeResolver();
    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "repository";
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
        String packageName = context.packaging().repositoryPackage(context.project().basePackage());
        ClassName entityType = entityType(context, entity);
        TypeName idType = idType(context, entity);

        TypeSpec.Builder builder = TypeSpec.interfaceBuilder(
                        context.naming().repositoryClassName(entity.name()))
                .addModifiers(Modifier.PUBLIC)
                .addSuperinterface(ParameterizedTypeName.get(SupportClasses.JPA_REPOSITORY,
                        entityType, idType))
                .addSuperinterface(ParameterizedTypeName.get(
                        SupportClasses.JPA_SPECIFICATION_EXECUTOR, entityType));

        for (RepositoryMethod method : customMethods(context, entity)) {
            builder.addMethod(customMethod(context, entity, method));
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private MethodSpec customMethod(GenerationContext context, Entity entity,
                                    RepositoryMethod method) {
        String entityFqcn = entityType(context, entity).toString();
        TypeName returnType = JavaTypeParser.parse(resolveTypeTokens(method.returnType(), entityFqcn));

        MethodSpec.Builder builder = MethodSpec.methodBuilder(method.name())
                .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                .returns(returnType);

        if (method.query() != null && !method.query().isBlank()) {
            AnnotationSpec.Builder query = AnnotationSpec.builder(SupportClasses.QUERY_ANNOTATION)
                    .addMember("value", "$S", method.query());
            if (method.nativeQuery()) {
                query.addMember("nativeQuery", "$L", true);
            }
            builder.addAnnotation(query.build());
        }
        for (MethodParameter parameter : method.parameters()) {
            ParameterSpec.Builder param = ParameterSpec.builder(
                    ClassName.bestGuess(resolveTypeTokens(parameter.type(), entityFqcn)),
                    parameter.name());
            if (method.query() != null) {
                param.addAnnotation(AnnotationSpec.builder(SupportClasses.PARAM)
                        .addMember("value", "$S", parameter.name())
                        .build());
            }
            builder.addParameter(param.build());
        }
        if (method.paginated()) {
            builder.addParameter(SupportClasses.PAGEABLE, "pageable");
        }
        return builder.build();
    }

    private List<RepositoryMethod> customMethods(GenerationContext context, Entity entity) {
        Optional<RepositoryDefinition> definition = context.project().repositories().stream()
                .filter(repository -> repository.entity().equalsIgnoreCase(entity.name()))
                .findFirst();
        return definition.map(RepositoryDefinition::customMethods).orElse(List.of());
    }

    private ClassName entityType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().entityPackage(context.project().basePackage()),
                context.naming().entityClassName(entity.name()));
    }

    private TypeName idType(GenerationContext context, Entity entity) {
        for (Field field : entity.fields()) {
            if (field.primaryKey()) {
                return ClassName.bestGuess(typeResolver.resolve(field));
            }
        }
        return ClassName.get(Long.class);
    }

    private static String resolveTypeTokens(String type, String entityFqcn) {
        return type
                .replace("{entity}", entityFqcn)
                .replace("{entityList}", "java.util.List<" + entityFqcn + ">")
                .replace("{entityOptional}", "java.util.Optional<" + entityFqcn + ">")
                .replace("{page}", "org.springframework.data.domain.Page<" + entityFqcn + ">");
    }
}
