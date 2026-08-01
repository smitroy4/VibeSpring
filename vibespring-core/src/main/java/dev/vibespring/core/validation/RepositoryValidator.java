package dev.vibespring.core.validation;

import dev.vibespring.model.Project;
import dev.vibespring.model.RepositoryDefinition;
import dev.vibespring.model.RepositoryMethod;

import java.util.HashSet;
import java.util.Set;

/**
 * Validates repository definition structure: identifiers and unique custom method names.
 */
public final class RepositoryValidator implements MetadataValidator {

    @Override
    public String name() {
        return "repository";
    }

    @Override
    public void validate(Project project, ValidationContext context) {
        for (RepositoryDefinition repository : project.repositories()) {
            String path = "repositories[" + (repository.name() != null
                    ? repository.name() : repository.entity()) + "]";
            if (repository.name() != null
                    && !JavaIdentifiers.isJavaIdentifier(repository.name())) {
                context.error(path, "REPOSITORY.INVALID_NAME",
                        "repository name '" + repository.name() + "' "
                                + JavaIdentifiers.identifierMessage());
            }
            Set<String> seenMethods = new HashSet<>();
            for (RepositoryMethod method : repository.customMethods()) {
                String methodPath = path + ".methods[" + method.name() + "]";
                if (!JavaIdentifiers.isJavaIdentifier(method.name())) {
                    context.error(methodPath, "REPOSITORY.INVALID_METHOD_NAME",
                            "method name '" + method.name() + "' "
                                    + JavaIdentifiers.identifierMessage());
                }
                if (!seenMethods.add(method.name())) {
                    context.error(methodPath, "REPOSITORY.DUPLICATE_METHOD",
                            "method '" + method.name() + "' is declared twice");
                }
                if (method.paginated() && !method.returnType().contains("Page")) {
                    context.warning(methodPath, "REPOSITORY.PAGINATED_RETURN_TYPE",
                            "paginated method should return a Spring Data Page type");
                }
            }
        }
    }
}
