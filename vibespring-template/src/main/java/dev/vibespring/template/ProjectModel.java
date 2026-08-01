package dev.vibespring.template;

import dev.vibespring.model.BuildConfig;
import dev.vibespring.model.DatabaseConfig;
import dev.vibespring.model.Project;
import dev.vibespring.model.WebConfig;
import dev.vibespring.model.enums.DatabaseVendor;
import dev.vibespring.model.enums.ProjectFeature;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Converts {@link Project} metadata into a flat, template-friendly model.
 *
 * <p>Templates never touch the metadata records directly; this class precomputes booleans and
 * derived strings (for example the JDBC driver for a vendor) so the FreeMarker templates stay
 * simple.</p>
 */
public final class ProjectModel {

    private ProjectModel() {
    }

    /**
     * Builds the model map for a project.
     *
     * @param project the project
     * @return the model
     */
    public static Map<String, Object> of(Project project) {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("name", project.name());
        model.put("description", project.description());
        model.put("groupId", project.groupId());
        model.put("artifactId", project.artifactId());
        model.put("version", project.version());
        model.put("basePackage", project.basePackage());
        model.put("artifactCamel", camelCase(project.artifactId()));

        BuildConfig build = project.config().build();
        model.put("javaVersion", build.javaVersion());
        model.put("springBootVersion", build.springBootVersion());
        model.put("mapstructVersion", "1.6.3");

        model.put("features", project.features().stream()
                .map(Enum::name)
                .toList());
        for (ProjectFeature feature : ProjectFeature.values()) {
            model.put(feature.name().toLowerCase(Locale.ROOT),
                    project.features().contains(feature));
        }

        DatabaseConfig database = project.config().database();
        model.put("vendor", database.vendor().name());
        model.put("databaseUrl", databaseUrl(database, project.name()));
        model.put("databaseUsername", database.username());
        model.put("databasePassword", database.password());
        model.put("databaseDriver", driver(database.vendor()));
        model.put("ddlAuto", database.ddlAuto().name().toLowerCase(Locale.ROOT));
        model.put("showSql", database.showSql());

        WebConfig web = project.config().web();
        model.put("serverPort", web.serverPort());
        model.put("contextPath", web.contextPath());
        model.put("corsEnabled", web.corsEnabled());
        return model;
    }

    private static String databaseUrl(DatabaseConfig database, String projectName) {
        if (database.url() != null && !database.url().isBlank()) {
            return database.url();
        }
        String name = slug(projectName);
        return switch (database.vendor()) {
            case H2 -> "jdbc:h2:mem:" + name;
            case POSTGRESQL -> "jdbc:postgresql://localhost:5432/" + name;
            case MYSQL -> "jdbc:mysql://localhost:3306/" + name;
            case MARIADB -> "jdbc:mariadb://localhost:3306/" + name;
            case HSQLDB -> "jdbc:hsqldb:mem:" + name;
            case ORACLE -> "jdbc:oracle:thin:@localhost:1521:" + name;
            case SQLSERVER -> "jdbc:sqlserver://localhost:1433;databaseName=" + name;
            case SQLITE -> "jdbc:sqlite:" + name + ".db";
        };
    }

    private static String driver(DatabaseVendor vendor) {
        return switch (vendor) {
            case H2 -> "org.h2.Driver";
            case POSTGRESQL -> "org.postgresql.Driver";
            case MYSQL -> "com.mysql.cj.jdbc.Driver";
            case MARIADB -> "org.mariadb.jdbc.Driver";
            case HSQLDB -> "org.hsqldb.jdbc.JDBCDriver";
            case ORACLE -> "oracle.jdbc.OracleDriver";
            case SQLSERVER -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            case SQLITE -> "org.sqlite.JDBC";
        };
    }

    private static String slug(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    private static String camelCase(String value) {
        StringBuilder result = new StringBuilder();
        boolean upper = false;
        for (char c : value.toCharArray()) {
            if (c == '-' || c == '_' || c == ' ') {
                upper = true;
            } else if (upper) {
                result.append(Character.toUpperCase(c));
                upper = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
