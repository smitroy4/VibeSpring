package dev.vibespring.parser;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import dev.vibespring.model.Project;

import java.io.IOException;
import java.io.InputStream;

/**
 * Parses and serializes project metadata using the JSON format.
 */
public final class JsonProjectParser implements ProjectParser {

    private final ObjectMapper mapper;

    /**
     * Creates a JSON parser with a default mapper.
     */
    public JsonProjectParser() {
        this(defaultMapper());
    }

    /**
     * Creates a JSON parser backed by the given mapper.
     *
     * @param mapper the mapper
     */
    public JsonProjectParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Project parse(String source) {
        try {
            return mapper.readValue(source, Project.class);
        } catch (IOException e) {
            throw new ParserException("cannot parse JSON metadata", e);
        }
    }

    @Override
    public Project parse(InputStream input) {
        try {
            return mapper.readValue(input, Project.class);
        } catch (IOException e) {
            throw new ParserException("cannot parse JSON metadata", e);
        }
    }

    /**
     * Serializes a project to JSON.
     *
     * @param project the project
     * @return the JSON text
     */
    public String write(Project project) {
        try {
            return mapper.writeValueAsString(project);
        } catch (IOException e) {
            throw new ParserException("cannot serialize project metadata", e);
        }
    }

    private static ObjectMapper defaultMapper() {
        ObjectMapper mapper = new ObjectMapper();
        configure(mapper);
        return mapper;
    }

    /**
     * Applies the shared parser configuration to a mapper.
     *
     * @param mapper the mapper to configure
     */
    static void configure(ObjectMapper mapper) {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
        mapper.enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
    }
}
