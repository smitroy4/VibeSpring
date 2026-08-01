package dev.vibespring.cli;

import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.validation.MetadataValidationException;
import dev.vibespring.core.validation.ValidationEngine;
import dev.vibespring.generator.DefaultGenerators;
import dev.vibespring.generator.GenerationPipeline;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.model.Project;
import dev.vibespring.parser.ParserException;
import dev.vibespring.template.ProjectTemplates;
import dev.vibespring.template.TemplateFile;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Generates a complete Spring Boot project from a metadata file.
 */
@Command(name = "generate", description = "Generate a Spring Boot project from metadata.",
        mixinStandardHelpOptions = true)
public final class GenerateCommand implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "METADATA", description = "the metadata file")
    private Path metadata;

    @Option(names = {"-o", "--output"}, defaultValue = "generated",
            description = "the output directory (default: ${DEFAULT-VALUE})")
    private Path output;

    @Override
    public Integer call() {
        try {
            Project project = MetadataLoader.load(metadata);
            ValidationEngine.defaults().validateOrThrow(project);

            GenerationContext context = GenerationContext.of(project);
            List<GeneratedFile> sources =
                    new GenerationPipeline(DefaultGenerators.create()).run(context);
            List<TemplateFile> templates = new ProjectTemplates().renderAll(project);
            ProjectWriter.write(output, sources, templates);

            System.out.println("Generated project: " + output.toAbsolutePath());
            System.out.println("  " + sources.size() + " source files, "
                    + templates.size() + " scaffolding files");
            return 0;
        } catch (MetadataValidationException e) {
            e.issues().forEach(issue ->
                    System.err.println("ERROR [" + issue.code() + "] " + issue.path()
                            + ": " + issue.message()));
            return 1;
        } catch (ParserException | IllegalArgumentException | UncheckedIOException e) {
            System.err.println("ERROR " + e.getMessage());
            return 1;
        }
    }
}
