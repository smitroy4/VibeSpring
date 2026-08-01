package dev.vibespring.core.validation;

import dev.vibespring.model.Project;
import dev.vibespring.model.QueryDefinition;
import dev.vibespring.model.ServiceDefinition;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validates service definition structure: identifiers and unique service names.
 */
public final class ServiceValidator implements MetadataValidator {

    @Override
    public String name() {
        return "service";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        Set<String> entityNames = project.entities().stream()
                .map(entity -> entity.name().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        Set<String> queryNames = project.queries().stream()
                .map(QueryDefinition::name)
                .map(name -> name.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        for (ServiceDefinition service : project.services()) {
            String path = "services[" + (service.name() != null
                    ? service.name() : service.entity()) + "]";
            if (service.name() != null && !JavaIdentifiers.isJavaIdentifier(service.name())) {
                context.error(path, "SERVICE.INVALID_NAME",
                        "service name '" + service.name() + "' "
                                + JavaIdentifiers.identifierMessage());
            }
            if (!entityNames.contains(service.entity().toLowerCase(Locale.ROOT))) {
                context.error(path, "DEPENDENCY.ENTITY_MISSING",
                        "service references unknown entity '" + service.entity() + "'");
            }
            for (String query : service.queries()) {
                if (!queryNames.contains(query.toLowerCase(Locale.ROOT))) {
                    context.error(path + ".queries[" + query + "]",
                            "DEPENDENCY.QUERY_MISSING",
                            "service references unknown query '" + query + "'");
                }
            }
        }
    }
}
