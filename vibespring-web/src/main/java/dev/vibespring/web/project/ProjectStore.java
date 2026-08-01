package dev.vibespring.web.project;

import dev.vibespring.model.Project;

import java.util.List;

/**
 * Persists project metadata by identifier.
 *
 * <p>Implementations are storage-only; they neither validate nor generate. The compiler modules
 * are invoked by the service layer, never by the store.</p>
 */
public interface ProjectStore {

    /**
     * Lists the ids of all stored projects.
     *
     * @return the project ids, sorted
     */
    List<String> listIds();

    /**
     * Loads a project by id.
     *
     * @param id the project id
     * @return the project
     * @throws ProjectNotFoundException if no project with that id exists
     */
    Project load(String id);

    /**
     * Saves a project, creating or replacing the entry with the given id.
     *
     * @param id      the project id
     * @param project the project to store
     */
    void save(String id, Project project);

    /**
     * Removes a project by id.
     *
     * @param id the project id
     * @throws ProjectNotFoundException if no project with that id exists
     */
    void delete(String id);

    /**
     * Whether a project with the given id exists.
     *
     * @param id the project id
     * @return true if present
     */
    boolean exists(String id);
}
