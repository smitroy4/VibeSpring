package dev.vibespring.generator.config;

import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.model.Entity;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generates application configuration classes derived from entity capabilities.
 *
 * <p>Currently enables JPA auditing when at least one entity is auditable.</p>
 */
public final class ConfigGenerator implements Generator {

    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "config";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<GeneratedFile> files = new ArrayList<>();
        boolean auditable = context.project().entities().stream().anyMatch(Entity::auditable);
        if (auditable) {
            files.add(jpaAuditingConfig(context));
        }
        return files;
    }

    private GeneratedFile jpaAuditingConfig(GenerationContext context) {
        String packageName = context.packaging().configPackage(context.project().basePackage());
        TypeSpec type = TypeSpec.classBuilder("JpaAuditingConfig")
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.CONFIGURATION)
                .addAnnotation(SupportClasses.ENABLE_JPA_AUDITING)
                .build();
        JavaFile javaFile = JavaFile.builder(packageName, type).build();
        return renderer.render(javaFile);
    }
}
