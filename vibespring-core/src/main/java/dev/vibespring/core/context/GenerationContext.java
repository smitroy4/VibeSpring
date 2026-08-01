package dev.vibespring.core.context;

import dev.vibespring.core.naming.DefaultNamingStrategy;
import dev.vibespring.core.naming.DefaultPackageStrategy;
import dev.vibespring.core.naming.NamingStrategy;
import dev.vibespring.core.naming.PackageStrategy;
import dev.vibespring.core.relationship.RelationshipResolver;
import dev.vibespring.core.relationship.ResolvedRelationship;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Project;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * The immutable view of a project handed to generators.
 *
 * <p>The context bundles the validated metadata with the naming and package strategies and
 * precomputed lookups. Generators depend on the context instead of reaching into raw project
 * data, which keeps them decoupled and independently testable.</p>
 */
public final class GenerationContext {

    private final Project project;
    private final NamingStrategy naming;
    private final PackageStrategy packaging;
    private final Map<String, Entity> entitiesByName;
    private final RelationshipResolver relationshipResolver;

    /**
     * Creates a context with the default strategies.
     *
     * @param project the validated project
     * @return the context
     */
    public static GenerationContext of(Project project) {
        return new GenerationContext(project, new DefaultNamingStrategy(),
                new DefaultPackageStrategy());
    }

    /**
     * Creates a context with explicit strategies.
     *
     * @param project   the validated project
     * @param naming    the naming strategy
     * @param packaging the package strategy
     * @return the context
     */
    public static GenerationContext of(Project project, NamingStrategy naming,
                                       PackageStrategy packaging) {
        return new GenerationContext(project, naming, packaging);
    }

    private GenerationContext(Project project, NamingStrategy naming, PackageStrategy packaging) {
        this.project = Objects.requireNonNull(project, "project must not be null");
        this.naming = Objects.requireNonNull(naming, "naming must not be null");
        this.packaging = Objects.requireNonNull(packaging, "packaging must not be null");
        this.entitiesByName = project.entities().stream()
                .collect(Collectors.toMap(
                        entity -> entity.name().toLowerCase(Locale.ROOT),
                        entity -> entity,
                        (first, second) -> {
                            throw new IllegalArgumentException(
                                    "duplicate entity name '" + first.name() + "'");
                        }));
        this.relationshipResolver = new RelationshipResolver(project);
    }

    /**
     * The validated project.
     *
     * @return the project
     */
    public Project project() {
        return project;
    }

    /**
     * The naming strategy.
     *
     * @return the naming strategy
     */
    public NamingStrategy naming() {
        return naming;
    }

    /**
     * The package strategy.
     *
     * @return the package strategy
     */
    public PackageStrategy packaging() {
        return packaging;
    }

    /**
     * Looks up an entity by name.
     *
     * @param name the metadata entity name
     * @return the entity
     * @throws IllegalArgumentException if no entity matches
     */
    public Entity entity(String name) {
        Entity entity = entitiesByName.get(name.toLowerCase(Locale.ROOT));
        if (entity == null) {
            throw new IllegalArgumentException("unknown entity '" + name + "'");
        }
        return entity;
    }

    /**
     * The relationships declared on an entity, resolved to their targets.
     *
     * @param entity the entity
     * @return the resolved relationships
     */
    public List<ResolvedRelationship> relationshipsOf(Entity entity) {
        return relationshipResolver.resolveFor(entity);
    }
}
