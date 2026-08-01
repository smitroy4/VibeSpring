package dev.vibespring.web.project;

/**
 * Thrown when a project id does not reference a stored project.
 */
public final class ProjectNotFoundException extends RuntimeException {

    /**
     * Creates a not-found exception.
     *
     * @param id the missing project id
     */
    public ProjectNotFoundException(String id) {
        super("project '" + id + "' does not exist");
    }
}
