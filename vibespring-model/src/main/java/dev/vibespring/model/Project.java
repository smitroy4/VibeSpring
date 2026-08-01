package dev.vibespring.model;

import dev.vibespring.model.enums.ProjectFeature;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The root metadata aggregate describing an entire application to be generated.
 *
 * <p>This is the single source of truth consumed by the compiler. Nothing about the model depends
 * on Spring, JPA, or any generation technology.</p>
 *
 * @param name         the project name
 * @param description  a human readable description
 * @param groupId      the Maven group id of the generated project
 * @param artifactId   the Maven artifact id of the generated project
 * @param version      the version of the generated project
 * @param basePackage  the root Java package of the generated project
 * @param features     the optional capabilities enabled on the generated project
 * @param config       the non-entity settings
 * @param entities     the entities
 * @param dtos         the DTO definitions
 * @param repositories the repository definitions
 * @param services     the service definitions
 * @param queries      the query definitions
 * @param mappings     the mapping definitions
 * @param security     the project-wide security settings
 */
public record Project(
        String name,
        String description,
        String groupId,
        String artifactId,
        String version,
        String basePackage,
        Set<ProjectFeature> features,
        ProjectConfig config,
        List<Entity> entities,
        List<DtoDefinition> dtos,
        List<RepositoryDefinition> repositories,
        List<ServiceDefinition> services,
        List<QueryDefinition> queries,
        List<MappingDefinition> mappings,
        SecurityConfig security) {

    private static final String DEFAULT_GROUP_ID = "com.example";
    private static final String DEFAULT_VERSION = "1.0.0";

    /**
     * Creates a project and copies its collections defensively.
     *
     * @param name         the project name
     * @param description  a human readable description
     * @param groupId      the Maven group id
     * @param artifactId   the Maven artifact id
     * @param version      the version
     * @param basePackage  the root Java package
     * @param features     the enabled features
     * @param config       the non-entity settings
     * @param entities     the entities
     * @param dtos         the DTO definitions
 * @param repositories the repository definitions
 * @param services     the service definitions
 * @param queries      the query definitions
 * @param mappings     the mapping definitions
 * @param security     the project-wide security settings
 */
    public Project {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(basePackage, "basePackage must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (basePackage.isBlank()) {
            throw new IllegalArgumentException("basePackage must not be blank");
        }
        if (groupId == null) {
            groupId = DEFAULT_GROUP_ID;
        }
        if (version == null) {
            version = DEFAULT_VERSION;
        }
        if (artifactId == null || artifactId.isBlank()) {
            artifactId = name.toLowerCase().replace(' ', '-');
        }
        features = ModelCollections.setOf(features);
        entities = ModelCollections.listOf(entities);
        dtos = ModelCollections.listOf(dtos);
        repositories = ModelCollections.listOf(repositories);
        services = ModelCollections.listOf(services);
        queries = ModelCollections.listOf(queries);
        mappings = ModelCollections.listOf(mappings);
        if (config == null) {
            config = ProjectConfig.builder().build();
        }
        if (security == null) {
            security = SecurityConfig.builder().build();
        }
    }

    /**
     * Returns a new builder.
     *
     * @return the builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link Project}.
     */
    public static final class Builder {

        private String name;
        private String description;
        private String groupId = DEFAULT_GROUP_ID;
        private String artifactId;
        private String version = DEFAULT_VERSION;
        private String basePackage;
        private final Set<ProjectFeature> features = new LinkedHashSet<>();
        private ProjectConfig config = ProjectConfig.builder().build();
        private final List<Entity> entities = new java.util.ArrayList<>();
        private final List<DtoDefinition> dtos = new java.util.ArrayList<>();
        private final List<RepositoryDefinition> repositories = new java.util.ArrayList<>();
        private final List<ServiceDefinition> services = new java.util.ArrayList<>();
        private final List<QueryDefinition> queries = new java.util.ArrayList<>();
        private final List<MappingDefinition> mappings = new java.util.ArrayList<>();
        private SecurityConfig security = SecurityConfig.builder().build();

        private Builder() {
        }

        /**
         * Sets the project name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the human readable description.
         *
         * @param description the description
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets the Maven group id.
         *
         * @param groupId the group id
         * @return this builder
         */
        public Builder groupId(String groupId) {
            this.groupId = groupId;
            return this;
        }

        /**
         * Sets the Maven artifact id.
         *
         * @param artifactId the artifact id
         * @return this builder
         */
        public Builder artifactId(String artifactId) {
            this.artifactId = artifactId;
            return this;
        }

        /**
         * Sets the version.
         *
         * @param version the version
         * @return this builder
         */
        public Builder version(String version) {
            this.version = version;
            return this;
        }

        /**
         * Sets the root Java package.
         *
         * @param basePackage the package
         * @return this builder
         */
        public Builder basePackage(String basePackage) {
            this.basePackage = basePackage;
            return this;
        }

        /**
         * Enables a feature.
         *
         * @param feature the feature
         * @return this builder
         */
        public Builder feature(ProjectFeature feature) {
            this.features.add(feature);
            return this;
        }

        /**
         * Enables all given features.
         *
         * @param features the features
         * @return this builder
         */
        public Builder features(Set<ProjectFeature> features) {
            this.features.addAll(features);
            return this;
        }

        /**
         * Sets the non-entity settings.
         *
         * @param config the settings
         * @return this builder
         */
        public Builder config(ProjectConfig config) {
            this.config = config;
            return this;
        }

        /**
         * Adds an entity.
         *
         * @param entity the entity
         * @return this builder
         */
        public Builder entity(Entity entity) {
            this.entities.add(entity);
            return this;
        }

        /**
         * Adds all entities.
         *
         * @param entities the entities
         * @return this builder
         */
        public Builder entities(List<Entity> entities) {
            this.entities.addAll(entities);
            return this;
        }

        /**
         * Adds a DTO definition.
         *
         * @param dto the DTO definition
         * @return this builder
         */
        public Builder dto(DtoDefinition dto) {
            this.dtos.add(dto);
            return this;
        }

        /**
         * Adds all DTO definitions.
         *
         * @param dtos the DTO definitions
         * @return this builder
         */
        public Builder dtos(List<DtoDefinition> dtos) {
            this.dtos.addAll(dtos);
            return this;
        }

        /**
         * Adds a repository definition.
         *
         * @param repository the definition
         * @return this builder
         */
        public Builder repository(RepositoryDefinition repository) {
            this.repositories.add(repository);
            return this;
        }

        /**
         * Adds all repository definitions.
         *
         * @param repositories the definitions
         * @return this builder
         */
        public Builder repositories(List<RepositoryDefinition> repositories) {
            this.repositories.addAll(repositories);
            return this;
        }

        /**
         * Adds a service definition.
         *
         * @param service the definition
         * @return this builder
         */
        public Builder service(ServiceDefinition service) {
            this.services.add(service);
            return this;
        }

        /**
         * Adds all service definitions.
         *
         * @param services the definitions
         * @return this builder
         */
        public Builder services(List<ServiceDefinition> services) {
            this.services.addAll(services);
            return this;
        }

        /**
         * Adds a query definition.
         *
         * @param query the definition
         * @return this builder
         */
        public Builder query(QueryDefinition query) {
            this.queries.add(query);
            return this;
        }

        /**
         * Adds all query definitions.
         *
         * @param queries the definitions
         * @return this builder
         */
        public Builder queries(List<QueryDefinition> queries) {
            this.queries.addAll(queries);
            return this;
        }

        /**
         * Sets the project-wide security settings.
         *
         * @param security the settings
         * @return this builder
         */
        public Builder security(SecurityConfig security) {
            this.security = security;
            return this;
        }

        /**
         * Adds a mapping definition.
         *
         * @param mapping the definition
         * @return this builder
         */
        public Builder mapping(MappingDefinition mapping) {
            this.mappings.add(mapping);
            return this;
        }

        /**
         * Adds all mapping definitions.
         *
         * @param mappings the definitions
         * @return this builder
         */
        public Builder mappings(List<MappingDefinition> mappings) {
            this.mappings.addAll(mappings);
            return this;
        }

        /**
         * Builds the project.
         *
         * @return the project
         */
        public Project build() {
            if (artifactId == null || artifactId.isBlank()) {
                artifactId = name.toLowerCase().replace(' ', '-');
            }
            return new Project(name, description, groupId, artifactId, version, basePackage,
                    features, config, entities, dtos, repositories, services, queries, mappings,
                    security);
        }
    }
}
