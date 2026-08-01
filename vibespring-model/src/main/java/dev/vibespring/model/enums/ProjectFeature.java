package dev.vibespring.model.enums;

/**
 * Optional capabilities enabled on a generated project.
 *
 * <p>Each feature must map to a generator capability or a plugin. Optional capabilities must never
 * change the behavior of the core compiler; they only add artifacts.</p>
 */
public enum ProjectFeature {

    /** Generate MapStruct mapper interfaces between entities and DTOs. */
    MAPSTRUCT,

    /** Generate Spring Data Specifications from filter metadata. */
    SPECIFICATIONS,

    /** Generate dynamic query builders from query metadata. */
    DYNAMIC_QUERY,

    /** Generate a Dockerfile. */
    DOCKER,

    /** Generate a docker-compose file. */
    DOCKER_COMPOSE,

    /** Generate GitHub Actions CI workflows. */
    GITHUB_ACTIONS,

    /** Generate OpenAPI documentation configuration. */
    OPENAPI,

    /** Generate Spring Security configuration from security metadata. */
    SECURITY,

    /** Expose Spring Boot Actuator endpoints. */
    ACTUATOR
}
