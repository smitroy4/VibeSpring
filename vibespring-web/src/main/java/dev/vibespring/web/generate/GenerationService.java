package dev.vibespring.web.generate;

import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.validation.MetadataValidationException;
import dev.vibespring.core.validation.ValidationEngine;
import dev.vibespring.core.validation.ValidationIssue;
import dev.vibespring.generator.DefaultGenerators;
import dev.vibespring.generator.GenerationPipeline;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.model.Project;
import dev.vibespring.template.ProjectTemplates;
import dev.vibespring.template.TemplateFile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Coordinates validation and compilation of a project into a downloadable archive.
 */
@Service
public final class GenerationService {

    /**
     * Compiles a project into an in-memory archive.
     *
     * @param project the project metadata
     * @return the archive
     * @throws MetadataValidationException if the metadata has blocking issues
     */
    public GeneratedArchive generate(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        List<ValidationIssue> issues = ValidationEngine.defaults().validate(project);
        if (issues.stream().anyMatch(ValidationIssue::isError)) {
            throw new MetadataValidationException(issues);
        }

        GenerationContext context = GenerationContext.of(project);
        List<GeneratedFile> sources =
                new GenerationPipeline(DefaultGenerators.create()).run(context);
        List<TemplateFile> templates = new ProjectTemplates().renderAll(project);
        byte[] bytes = ZipProjectWriter.toZip(project.artifactId(), sources, templates);
        return new GeneratedArchive(project.artifactId() + ".zip", bytes);
    }
}
