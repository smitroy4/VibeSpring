package dev.vibespring.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import dev.vibespring.model.Project;

import java.io.IOException;
import java.io.InputStream;

/**
 * Parses and serializes project metadata using the YAML format.
 */
public final class YamlProjectParser implements ProjectParser {

    private final ObjectMapper mapper;

    /**
     * Creates a YAML parser with a default mapper.
     */
    public YamlProjectParser() {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        JsonProjectParser.configure(mapper);
        this.mapper = mapper;
    }

    /**
     * Creates a YAML parser backed by the given mapper.
     *
     * @param mapper the mapper
     */
    public YamlProjectParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Project parse(String source) {
        try {
            return mapper.readValue(source, Project.class);
        } catch (JsonProcessingException e) {
            throw new ParserException("cannot parse YAML metadata", e);
        }
    }

    @Override
    public Project parse(InputStream input) {
        try {
            return mapper.readValue(input, Project.class);
        } catch (IOException e) {
            throw new ParserException("cannot parse YAML metadata", e);
        }
    }

    /**
     * Serializes a project to YAML.
     *
     * @param project the project
     * @return the YAML text
     */
    public String write(Project project) {
        try {
            return mapper.writeValueAsString(project);
        } catch (JsonProcessingException e) {
            throw new ParserException("cannot serialize project metadata", e);
        }
    }
}
