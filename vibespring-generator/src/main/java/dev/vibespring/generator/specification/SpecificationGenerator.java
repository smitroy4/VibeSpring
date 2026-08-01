package dev.vibespring.generator.specification;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.generator.support.QueryPredicates;
import dev.vibespring.model.Entity;
import dev.vibespring.model.QueryDefinition;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generates Spring Data {@code Specification} factory classes from query metadata.
 *
 * <p>Each entity with queries receives a {@code {Entity}Specifications} class with one static
 * factory method per query. The factories are pure predicate builders and are also reused by the
 * dynamic query executor and the generated services.</p>
 */
public final class SpecificationGenerator implements Generator {

    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "specification";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<GeneratedFile> files = new ArrayList<>();
        for (Entity entity : context.project().entities()) {
            List<QueryDefinition> queries = queriesFor(context, entity);
            if (!queries.isEmpty()) {
                files.add(generate(context, entity, queries));
            }
        }
        return files;
    }

    private GeneratedFile generate(GenerationContext context, Entity entity,
                                   List<QueryDefinition> queries) {
        String packageName = context.packaging().specificationPackage(context.project().basePackage());
        TypeSpec.Builder builder = TypeSpec.classBuilder(
                        context.naming().specificationsClassName(entity.name()))
                .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                .addMethod(MethodSpec.constructorBuilder()
                        .addModifiers(Modifier.PRIVATE)
                        .build());
        for (QueryDefinition query : queries) {
            builder.addMethod(specificationMethod(context, entity, query));
        }
        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private MethodSpec specificationMethod(GenerationContext context, Entity entity,
                                           QueryDefinition query) {
        ClassName entityType = entityType(context, entity);
        MethodSpec.Builder builder = MethodSpec.methodBuilder(
                        QueryPredicates.methodName(context, query.name()))
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                .returns(ParameterizedTypeName.get(SupportClasses.SPECIFICATION, entityType))
                .addParameters(QueryPredicates.filterParameters(context, entity, query.filters()));
        builder.addStatement("return $L",
                QueryPredicates.predicateChain(context, entity, query.filters()));
        return builder.build();
    }

    private List<QueryDefinition> queriesFor(GenerationContext context, Entity entity) {
        return context.project().queries().stream()
                .filter(query -> query.entity().equalsIgnoreCase(entity.name()))
                .toList();
    }

    private ClassName entityType(GenerationContext context, Entity entity) {
        return ClassName.get(context.packaging().entityPackage(context.project().basePackage()),
                context.naming().entityClassName(entity.name()));
    }
}
