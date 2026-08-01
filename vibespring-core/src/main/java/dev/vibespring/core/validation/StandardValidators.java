package dev.vibespring.core.validation;

import java.util.List;

/**
 * The default composition of metadata validators used by {@link ValidationEngine#defaults()}.
 */
final class StandardValidators {

    private StandardValidators() {
    }

    /**
     * The standard validators in execution order.
     *
     * @return the validators
     */
    static List<MetadataValidator> all() {
        return List.of(
                new EntityValidator(),
                new RelationshipValidator(),
                new DtoValidator(),
                new RepositoryValidator(),
                new ServiceValidator(),
                new QueryValidator(),
                new SecurityValidator(),
                new MappingValidator(),
                new DependencyValidator()
        );
    }
}
