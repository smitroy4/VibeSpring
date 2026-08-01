package dev.vibespring.cli;

import dev.vibespring.generator.artifact.FileKind;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.template.TemplateFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Writes generated artifacts and templates to a project directory.
 *
 * <p>Generators never write files; this writer is the single place where in-memory artifacts
 * become files on disk.</p>
 */
public final class ProjectWriter {

    /**
     * Writes generated files under an output directory, merging with rendered templates.
     *
     * @param outputDir the target project root
     * @param generated the generated Java artifacts
     * @param templates the rendered scaffolding files
     */
    public static void write(Path outputDir, List<GeneratedFile> generated,
                             List<TemplateFile> templates) {
        Objects.requireNonNull(outputDir, "outputDir must not be null");
        for (GeneratedFile artifact : generated) {
            if (artifact.kind() == FileKind.BINARY) {
                writeBytes(outputDir, artifact.relativePath(), artifact.bytes());
            } else {
                writeText(outputDir, artifact.relativePath(), artifact.content());
            }
        }
        List<String> written = new ArrayList<>();
        for (TemplateFile template : templates) {
            if (written.add(template.relativePath())) {
                writeText(outputDir, template.relativePath(), template.content());
            }
        }
    }

    private static void writeText(Path outputDir, String relativePath, String content) {
        Path target = resolve(outputDir, relativePath);
        try {
            Files.createDirectories(target.getParent());
            Files.writeString(target, content);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write file '" + relativePath + "'", e);
        }
    }

    private static void writeBytes(Path outputDir, String relativePath, byte[] content) {
        Path target = resolve(outputDir, relativePath);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write file '" + relativePath + "'", e);
        }
    }

    private static Path resolve(Path outputDir, String relativePath) {
        Path target = outputDir.resolve(relativePath).normalize();
        if (!target.startsWith(outputDir.toAbsolutePath().normalize())) {
            throw new IllegalArgumentException(
                    "path escapes the output directory: '" + relativePath + "'");
        }
        return target;
    }
}
