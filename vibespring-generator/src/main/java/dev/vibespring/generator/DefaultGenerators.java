package dev.vibespring.generator;

import dev.vibespring.generator.application.ApplicationGenerator;
import dev.vibespring.generator.config.ConfigGenerator;
import dev.vibespring.generator.controller.ControllerGenerator;
import dev.vibespring.generator.dto.DtoGenerator;
import dev.vibespring.generator.entity.EntityGenerator;
import dev.vibespring.generator.mapper.MapStructGenerator;
import dev.vibespring.generator.query.DynamicQueryGenerator;
import dev.vibespring.generator.repository.RepositoryGenerator;
import dev.vibespring.generator.service.ServiceGenerator;
import dev.vibespring.generator.specification.SpecificationGenerator;

import java.util.List;

/**
 * Factory for the default generator set used by the CLI and the web layer.
 *
 * <p>The order matters: entities and DTOs are always produced first because every other
 * generator derives type names from them.</p>
 */
public final class DefaultGenerators {

    private DefaultGenerators() {
    }

    /**
     * The generators in execution order.
     *
     * @return the generator list
     */
    public static List<Generator> create() {
        return List.of(
                new EntityGenerator(),
                new DtoGenerator(),
                new RepositoryGenerator(),
                new MapStructGenerator(),
                new SpecificationGenerator(),
                new DynamicQueryGenerator(),
                new ServiceGenerator(),
                new ControllerGenerator(),
                new ConfigGenerator(),
                new ApplicationGenerator());
    }
}
