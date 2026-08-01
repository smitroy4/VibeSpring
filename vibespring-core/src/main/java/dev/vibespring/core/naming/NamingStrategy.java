package dev.vibespring.core.naming;

/**
 * The strategy that derives Java class and column names from metadata names.
 *
 * <p>Metadata names are logical (for example an entity named {@code customer}, a field named
 * {@code createdAt}). This strategy turns them into the exact names used in generated code and
 * database schemas. All generators must go through a naming strategy; hardcoded names are
 * forbidden.</p>
 */
public interface NamingStrategy {

    /**
     * The class name of a generated JPA entity.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String entityClassName(String entityName);

    /**
     * The physical table name of an entity.
     *
     * @param entityName the metadata entity name
     * @return the table name
     */
    String tableName(String entityName);

    /**
     * The physical column name of a field.
     *
     * @param fieldName the metadata field name
     * @return the column name
     */
    String columnName(String fieldName);

    /**
     * The canonical Java field name of a metadata field name.
     *
     * @param fieldName the metadata field name
     * @return the Java field name
     */
    String fieldName(String fieldName);

    /**
     * The class name of a generated Spring Data repository.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String repositoryClassName(String entityName);

    /**
     * The class name of a generated service interface.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String serviceClassName(String entityName);

    /**
     * The class name of a generated service implementation.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String serviceImplClassName(String entityName);

    /**
     * The class name of a generated REST controller.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String controllerClassName(String entityName);

    /**
     * The class name of a generated response DTO.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String responseDtoClassName(String entityName);

    /**
     * The class name of a generated create request DTO.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String createRequestDtoClassName(String entityName);

    /**
     * The class name of a generated update request DTO.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String updateRequestDtoClassName(String entityName);

    /**
     * The class name of a generated MapStruct mapper.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String mapperClassName(String entityName);

    /**
     * The class name of a generated specification factory.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String specificationsClassName(String entityName);

    /**
     * The class name of a generated dynamic query builder.
     *
     * @param entityName the metadata entity name
     * @return the class name
     */
    String dynamicQueryClassName(String entityName);

    /**
     * The class name of the generated application entry point.
     *
     * @param projectName the metadata project name
     * @return the class name
     */
    String applicationClassName(String projectName);
}
