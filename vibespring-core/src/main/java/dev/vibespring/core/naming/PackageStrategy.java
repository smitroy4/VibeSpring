package dev.vibespring.core.naming;

/**
 * The strategy that assigns generated classes to Java packages.
 *
 * <p>Package layout is a business decision, not a generator concern. Generators ask this strategy
 * where a class belongs and never compute package names themselves.</p>
 */
public interface PackageStrategy {

    /**
     * The package for generated JPA entities.
     *
     * @param basePackage the project base package
     * @return the entity package
     */
    String entityPackage(String basePackage);

    /**
     * The package for generated repositories.
     *
     * @param basePackage the project base package
     * @return the repository package
     */
    String repositoryPackage(String basePackage);

    /**
     * The package for generated service interfaces.
     *
     * @param basePackage the project base package
     * @return the service package
     */
    String servicePackage(String basePackage);

    /**
     * The package for generated service implementations.
     *
     * @param basePackage the project base package
     * @return the service implementation package
     */
    String serviceImplPackage(String basePackage);

    /**
     * The package for generated controllers.
     *
     * @param basePackage the project base package
     * @return the controller package
     */
    String controllerPackage(String basePackage);

    /**
     * The package for generated DTOs.
     *
     * @param basePackage the project base package
     * @return the DTO package
     */
    String dtoPackage(String basePackage);

    /**
     * The package for generated mappers.
     *
     * @param basePackage the project base package
     * @return the mapper package
     */
    String mapperPackage(String basePackage);

    /**
     * The package for generated specification factories.
     *
     * @param basePackage the project base package
     * @return the specification package
     */
    String specificationPackage(String basePackage);

    /**
     * The package for generated dynamic queries.
     *
     * @param basePackage the project base package
     * @return the query package
     */
    String queryPackage(String basePackage);

    /**
     * The package for generated configuration classes.
     *
     * @param basePackage the project base package
     * @return the configuration package
     */
    String configPackage(String basePackage);

    /**
     * The package for generated exception classes.
     *
     * @param basePackage the metadata base package
     * @return the package name
     */
    String exceptionPackage(String basePackage);
}
