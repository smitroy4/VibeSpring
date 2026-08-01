package dev.vibespring.core.naming;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * The default naming strategy.
 *
 * <p>Conventions applied:
 * <ul>
 *   <li>Class names are UpperCamelCase.</li>
 *   <li>Field names are lowerCamelCase.</li>
 *   <li>Table and column names are snake_case.</li>
 * </ul>
 * </p>
 */
public final class DefaultNamingStrategy implements NamingStrategy {

    @Override
    public String entityClassName(String entityName) {
        return upperCamel(entityName);
    }

    @Override
    public String tableName(String entityName) {
        return toSnakeCase(entityClassName(entityName));
    }

    @Override
    public String columnName(String fieldName) {
        return toSnakeCase(fieldName(fieldName));
    }

    @Override
    public String fieldName(String fieldName) {
        return lowerCamel(fieldName);
    }

    @Override
    public String repositoryClassName(String entityName) {
        return entityClassName(entityName) + "Repository";
    }

    @Override
    public String serviceClassName(String entityName) {
        return entityClassName(entityName) + "Service";
    }

    @Override
    public String serviceImplClassName(String entityName) {
        return entityClassName(entityName) + "ServiceImpl";
    }

    @Override
    public String controllerClassName(String entityName) {
        return entityClassName(entityName) + "Controller";
    }

    @Override
    public String responseDtoClassName(String entityName) {
        return entityClassName(entityName) + "Response";
    }

    @Override
    public String createRequestDtoClassName(String entityName) {
        return entityClassName(entityName) + "CreateRequest";
    }

    @Override
    public String updateRequestDtoClassName(String entityName) {
        return entityClassName(entityName) + "UpdateRequest";
    }

    @Override
    public String mapperClassName(String entityName) {
        return entityClassName(entityName) + "Mapper";
    }

    @Override
    public String specificationsClassName(String entityName) {
        return entityClassName(entityName) + "Specifications";
    }

    @Override
    public String dynamicQueryClassName(String entityName) {
        return entityClassName(entityName) + "Query";
    }

    @Override
    public String applicationClassName(String projectName) {
        return upperCamel(projectName) + "Application";
    }

    private static String upperCamel(String value) {
        String cleaned = sanitize(value);
        String[] parts = cleaned.split("[\\s_-]+");
        return Arrays.stream(parts)
                .filter(part -> !part.isEmpty())
                .map(DefaultNamingStrategy::capitalize)
                .collect(Collectors.joining());
    }

    private static String lowerCamel(String value) {
        String camel = upperCamel(value);
        if (camel.isEmpty()) {
            return camel;
        }
        return Character.toLowerCase(camel.charAt(0)) + camel.substring(1);
    }

    private static String toSnakeCase(String camel) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < camel.length(); i++) {
            char c = camel.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0 && Character.isLowerCase(camel.charAt(i - 1))) {
                    result.append('_');
                }
                result.append(Character.toLowerCase(c));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String capitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        if (value.equals(value.toUpperCase(Locale.ROOT))) {
            value = value.toLowerCase(Locale.ROOT);
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
