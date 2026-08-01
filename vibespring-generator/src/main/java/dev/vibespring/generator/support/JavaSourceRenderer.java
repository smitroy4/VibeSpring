package dev.vibespring.generator.support;

import com.palantir.javapoet.JavaFile;
import dev.vibespring.generator.artifact.FileKind;
import dev.vibespring.generator.artifact.GeneratedFile;

/**
 * Turns a JavaPoet {@link JavaFile} into a {@link GeneratedFile} with a conventional source-tree path.
 */
public final class JavaSourceRenderer {

    /**
     * Renders a main source tree file.
     *
     * @param javaFile the Java file
     * @return the artifact
     */
    public GeneratedFile render(JavaFile javaFile) {
        return render(javaFile, "src/main/java", FileKind.JAVA_SOURCE);
    }

    /**
     * Renders a test source tree file.
     *
     * @param javaFile the Java file
     * @return the artifact
     */
    public GeneratedFile renderTest(JavaFile javaFile) {
        return render(javaFile, "src/test/java", FileKind.TEST_JAVA_SOURCE);
    }

    private GeneratedFile render(JavaFile javaFile, String sourceRoot, FileKind kind) {
        String packageDir = javaFile.packageName().replace('.', '/');
        String packagePath = packageDir.isEmpty() ? "" : packageDir + "/";
        String path = sourceRoot + "/" + packagePath + javaFile.typeSpec().name() + ".java";
        return GeneratedFile.text(path, javaFile.toString(), kind);
    }
}
