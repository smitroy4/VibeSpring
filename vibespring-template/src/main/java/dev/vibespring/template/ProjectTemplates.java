package dev.vibespring.template;

import dev.vibespring.model.Project;
import dev.vibespring.model.enums.ProjectFeature;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Renders the static project scaffolding files from {@link Project} metadata.
 *
 * <p>Generators produce Java sources; this class produces everything else: the Maven build file,
 * the application configuration, the README and the optional deployment assets.</p>
 */
public final class ProjectTemplates {

    private final TemplateEngine engine = new TemplateEngine();

    /**
     * Creates the template renderer.
     */
    public ProjectTemplates() {
    }

    /**
     * Renders every scaffolding file for a project.
     *
     * @param project the project
     * @return the rendered files
     */
    public List<TemplateFile> renderAll(Project project) {
        Objects.requireNonNull(project, "project must not be null");
        List<TemplateFile> files = new ArrayList<>();
        files.add(render(project, "pom.xml.ftl", "pom.xml"));
        files.add(render(project, "application.yml.ftl", "src/main/resources/application.yml"));
        files.add(render(project, "README.md.ftl", "README.md"));
        files.add(render(project, ".gitignore.ftl", ".gitignore"));
        if (project.features().contains(ProjectFeature.DOCKER)) {
            files.add(render(project, "Dockerfile.ftl", "Dockerfile"));
        }
        if (project.features().contains(ProjectFeature.DOCKER_COMPOSE)) {
            files.add(render(project, "docker-compose.yml.ftl", "docker-compose.yml"));
        }
        if (project.features().contains(ProjectFeature.GITHUB_ACTIONS)) {
            files.add(render(project, "ci.yml.ftl", ".github/workflows/ci.yml"));
        }
        return List.copyOf(files);
    }

    private TemplateFile render(Project project, String template, String relativePath) {
        Map<String, Object> model = ProjectModel.of(project);
        return new TemplateFile(relativePath, engine.render(template, model));
    }
}
