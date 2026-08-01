package dev.vibespring.generator.query;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.generator.support.QueryPredicates;
import dev.vibespring.model.Entity;
import dev.vibespring.model.QueryDefinition;
import dev.vibespring.model.SortField;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generates the executable query components for entities with {@link QueryDefinition}s.
 *
 * <p>Each entity receives a Spring {@code @Component} with one method per query. Methods accept
 * the query's runtime filter parameters plus a {@code Pageable} (or {@code Sort} for un-paginated
 * queries) and delegate to the repository using a criteria {@code Specification}.</p>
 */
public final class DynamicQueryGenerator implements Generator {

    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "dynamic-query";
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
        String packageName = context.packaging().queryPackage(context.project().basePackage());
        ClassName className = ClassName.get(packageName,
                context.naming().dynamicQueryClassName(entity.name()));
        ClassName entityType = entityType(context, entity);
        ClassName repositoryType = ClassName.get(
                context.packaging().repositoryPackage(context.project().basePackage()),
                context.naming().repositoryClassName(entity.name()));

        TypeSpec.Builder builder = TypeSpec.classBuilder(className)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.COMPONENT)
                .addField(repositoryType, "repository", Modifier.PRIVATE, Modifier.FINAL)
                .addMethod(MethodSpec.constructorBuilder()
                        .addModifiers(Modifier.PUBLIC)
                        .addParameter(repositoryType, "repository")
                        .addStatement("this.repository = repository")
                        .build());
        for (QueryDefinition query : queries) {
            builder.addMethod(queryMethod(context, entity, entityType, query));
        }
        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private MethodSpec queryMethod(GenerationContext context, Entity entity, ClassName entityType,
                                   QueryDefinition query) {
        TypeName returnType = query.pagination().enabled()
                ? ParameterizedTypeName.get(SupportClasses.PAGE, entityType)
                : ParameterizedTypeName.get(SupportClasses.LIST, entityType);

        MethodSpec.Builder builder = MethodSpec.methodBuilder(
                        QueryPredicates.methodName(context, query.name()))
                .addModifiers(Modifier.PUBLIC)
                .returns(returnType)
                .addParameters(QueryPredicates.filterParameters(context, entity, query.filters()))
                .addParameter(query.pagination().enabled() ? SupportClasses.PAGEABLE
                        : SupportClasses.SORT, "sort");
        builder.addStatement("$T spec = $L",
                ParameterizedTypeName.get(SupportClasses.SPECIFICATION, entityType),
                QueryPredicates.predicateChain(context, entity, query.filters()));
        if (query.pagination().enabled()) {
            builder.addStatement("return repository.findAll(spec, sort)");
        } else {
            builder.beginControlFlow("if (sort.isSorted())")
                    .addStatement("return repository.findAll(spec, sort)")
                    .endControlFlow();
            builder.addStatement("return repository.findAll(spec, $L)",
                    sortExpression(context, query.sort()));
        }
        return builder.build();
    }

    private String sortExpression(GenerationContext context, List<SortField> sort) {
        if (sort.isEmpty()) {
            return "Sort.unsorted()";
        }
        StringBuilder expression = new StringBuilder();
        for (int i = 0; i < sort.size(); i++) {
            if (i > 0) {
                expression.append(".and(");
            }
            SortField sortField = sort.get(i);
            expression.append("Sort.by(Sort.Direction.")
                    .append(sortField.direction().name())
                    .append(", \"")
                    .append(context.naming().fieldName(sortField.field()))
                    .append("\")");
        }
        for (int i = 1; i < sort.size(); i++) {
            expression.append(")");
        }
        return expression.toString();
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
