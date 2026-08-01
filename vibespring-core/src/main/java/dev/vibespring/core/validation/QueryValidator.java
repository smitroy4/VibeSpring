package dev.vibespring.core.validation;

import dev.vibespring.model.Entity;
import dev.vibespring.model.Filter;
import dev.vibespring.model.Project;
import dev.vibespring.model.QueryDefinition;
import dev.vibespring.model.SortField;

import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Validates query definitions: filter and sort fields must exist on the queried entity.
 */
public final class QueryValidator implements MetadataValidator {

    @Override
    public String name() {
        return "query";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        Set<String> seenNames = new HashSet<>();
        for (QueryDefinition query : project.queries()) {
            String path = "queries[" + query.name() + "]";
            if (!JavaIdentifiers.isJavaIdentifier(query.name())) {
                context.error(path, "QUERY.INVALID_NAME",
                        "query name '" + query.name() + "' " + JavaIdentifiers.identifierMessage());
            }
            if (!seenNames.add(query.name().toLowerCase(Locale.ROOT))) {
                context.error(path, "QUERY.DUPLICATE_NAME",
                        "query name '" + query.name() + "' is already used");
            }
            Optional<Entity> entity = findEntity(project, query.entity());
            if (entity.isEmpty()) {
                context.error(path, "DEPENDENCY.ENTITY_MISSING",
                        "query references unknown entity '" + query.entity() + "'");
                continue;
            }
            Set<String> fieldNames = entity.get().fields().stream()
                    .map(field -> field.name().toLowerCase(Locale.ROOT))
                    .collect(java.util.stream.Collectors.toSet());
            for (Filter filter : query.filters()) {
                if (!fieldNames.contains(filter.field().toLowerCase(Locale.ROOT))) {
                    context.error(path + ".filters[" + filter.field() + "]",
                            "QUERY.UNKNOWN_FIELD",
                            "filter references unknown field '" + filter.field()
                                    + "' on entity '" + query.entity() + "'");
                }
            }
            for (SortField sort : query.sort()) {
                if (!fieldNames.contains(sort.field().toLowerCase(Locale.ROOT))) {
                    context.error(path + ".sort[" + sort.field() + "]",
                            "QUERY.UNKNOWN_FIELD",
                            "sort references unknown field '" + sort.field()
                                    + "' on entity '" + query.entity() + "'");
                }
            }
        }
    }

    private Optional<Entity> findEntity(Project project, String name) {
        return project.entities().stream()
                .filter(entity -> entity.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
