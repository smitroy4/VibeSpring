package dev.vibespring.web.api;

import dev.vibespring.core.validation.ValidationEngine;
import dev.vibespring.core.validation.ValidationIssue;
import dev.vibespring.model.Project;
import dev.vibespring.parser.JsonProjectParser;
import dev.vibespring.parser.ParserException;
import dev.vibespring.web.project.ProjectNotFoundException;
import dev.vibespring.web.project.ProjectStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * REST API for loading, saving, listing and validating project metadata.
 */
@RestController
@RequestMapping("/api/projects")
public final class MetadataController {

    private final ProjectStore store;
    private final JsonProjectParser parser = new JsonProjectParser();

    /**
     * Creates the controller.
     *
     * @param store the project store
     */
    public MetadataController(ProjectStore store) {
        this.store = Objects.requireNonNull(store, "store must not be null");
    }

    /**
     * Lists all stored projects.
     *
     * @return the project summaries
     */
    @GetMapping
    public List<ProjectSummary> list() {
        return store.listIds().stream()
                .filter(store::exists)
                .map(id -> new ProjectSummary(id, store.load(id).name()))
                .toList();
    }

    /**
     * Returns a template project the client can edit.
     *
     * @return a default project
     */
    @PostMapping("/default")
    public Project defaults() {
        return Project.builder()
                .name("my-api")
                .artifactId("my-api")
                .basePackage("com.example.myapi")
                .build();
    }

    /**
     * Loads a stored project.
     *
     * @param id the project id
     * @return the project
     */
    @GetMapping("/{id}")
    public Project get(@PathVariable String id) {
        return store.load(id);
    }

    /**
     * Saves a project under the given id.
     *
     * @param id   the project id
     * @param json the metadata JSON
     * @return the stored project
     */
    @PutMapping("/{id}")
    public Project put(@PathVariable String id, @RequestBody String json) {
        Project project = parse(json);
        store.save(id, project);
        return project;
    }

    /**
     * Deletes a stored project.
     *
     * @param id the project id
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        store.delete(id);
    }

    /**
     * Validates metadata without storing it.
     *
     * @param json the metadata JSON
     * @return the validation result
     */
    @PostMapping("/validate")
    public ValidationResponse validate(@RequestBody String json) {
        Project project = parse(json);
        List<ValidationIssue> issues = ValidationEngine.defaults().validate(project);
        boolean valid = issues.stream().noneMatch(ValidationIssue::isError);
        return new ValidationResponse(valid, issues);
    }

    private Project parse(String json) {
        return parser.parse(Objects.requireNonNull(json, "json must not be null"));
    }

    /**
     * A lightweight summary of a stored project.
     *
     * @param id   the project id
     * @param name the project name
     */
    public record ProjectSummary(String id, String name) {
    }
}
