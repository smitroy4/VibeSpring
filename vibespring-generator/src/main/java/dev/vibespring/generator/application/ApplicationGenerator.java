package dev.vibespring.generator.application;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.support.JavaSourceRenderer;

import javax.lang.model.element.Modifier;
import java.util.List;
import java.util.Objects;

/**
 * Generates the Spring Boot application entry point.
 */
public final class ApplicationGenerator implements Generator {

    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "application";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        String basePackage = context.project().basePackage();
        String className = context.naming().applicationClassName(context.project().name());
        ClassName typeName = ClassName.get(basePackage, className);

        TypeSpec type = TypeSpec.classBuilder(typeName)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.SPRING_BOOT_APPLICATION)
                .addMethod(MethodSpec.methodBuilder("main")
                        .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                        .addParameter(String[].class, "args")
                        .addStatement("$T.run($T.class, args)", SupportClasses.SPRING_APPLICATION,
                                typeName)
                        .build())
                .build();

        JavaFile javaFile = JavaFile.builder(basePackage, type).build();
        return List.of(renderer.render(javaFile));
    }
}
