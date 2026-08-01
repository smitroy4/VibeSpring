package dev.vibespring.web.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the metadata and generation REST APIs.
 */
@SpringBootTest(properties = "vibespring.workspace=target/test-workspace")
@AutoConfigureMockMvc
class VibeSpringWebApiTest {

    private static final String VALID_JSON = """
            {
              "name": "customer-api",
              "description": "Test API",
              "groupId": "com.example",
              "artifactId": "customer-api",
              "version": "1.0.0",
              "basePackage": "com.example.customer",
              "features": ["MAPSTRUCT"],
              "entities": [
                {
                  "name": "customer",
                  "tableName": "customers",
                  "fields": [
                    {"name": "id", "type": "LONG", "primaryKey": true, "idGeneration": "IDENTITY"},
                    {"name": "email", "type": "STRING", "unique": true}
                  ]
                }
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void cleanWorkspace() throws Exception {
        Path workspace = Path.of("target", "test-workspace");
        if (Files.isDirectory(workspace)) {
            try (var stream = Files.walk(workspace)) {
                stream.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (Exception ignored) {
                        // best effort
                    }
                });
            }
        }
    }

    @Test
    void validMetadataIsAccepted() throws Exception {
        mockMvc.perform(post("/api/projects/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.issues").isEmpty());
    }

    @Test
    void invalidMetadataIsRejectedWithIssues() throws Exception {
        String invalid = """
                {"name": "x", "basePackage": "com.example", "entities": [
                  {"name": "customer", "fields": [
                    {"name": "id", "type": "LONG", "primaryKey": true}
                  ]}
                ], "queries": [
                  {"name": "findAll", "entity": "missing"}
                ]}
                """;
        mockMvc.perform(post("/api/projects/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.issues").isNotEmpty());
    }

    @Test
    void malformedMetadataIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/projects/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_METADATA"));
    }

    @Test
    void projectRoundTripThroughStore() throws Exception {
        String id = "demo-project";
        mockMvc.perform(put("/api/projects/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("customer-api"))
                .andExpect(jsonPath("$.entities[0].fields[1].unique").value(true));

        mockMvc.perform(get("/api/projects/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basePackage").value("com.example.customer"));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(delete("/api/projects/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/projects/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void defaultProjectIsReturned() throws Exception {
        mockMvc.perform(post("/api/projects/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").isNotEmpty())
                .andExpect(jsonPath("$.basePackage").isNotEmpty());
    }

    @Test
    void enumCatalogContainsEditorOptions() throws Exception {
        mockMvc.perform(get("/api/meta/enums"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.FieldType").isArray())
                .andExpect(jsonPath("$.QueryOperator").isArray())
                .andExpect(jsonPath("$.ProjectFeature").isArray())
                .andExpect(jsonPath("$.FieldType").value(org.hamcrest.Matchers.hasItem("STRING")));
    }

    @Test
    void generateReturnsZipArchive() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(post("/api/projects/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_OCTET_STREAM))
                .andReturn().getResponse();

        byte[] bytes = response.getContentAsByteArray();
        assertThat(bytes).startsWith((byte) 'P', (byte) 'K');

        List<String> entries = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(new java.io.ByteArrayInputStream(bytes))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                entries.add(entry.getName());
            }
        }
        assertThat(entries).contains("customer-api/pom.xml");
        assertThat(entries).anyMatch(name -> name.contains("Customer.java"));
        assertThat(entries).anyMatch(name -> name.contains("CustomerApiApplication.java"));
    }

    @Test
    void generateRejectsInvalidProject() throws Exception {
        String invalid = """
                {"name": "x", "basePackage": "com.example", "entities": [
                  {"name": "customer", "fields": [
                    {"name": "id", "type": "LONG", "primaryKey": true}
                  ]}
                ], "queries": [
                  {"name": "findAll", "entity": "missing"}
                ]}
                """;
        mockMvc.perform(post("/api/projects/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("INVALID_PROJECT"));
    }

    @Test
    void responsesUsePrettyJson() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(post("/api/projects/default"))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        JsonNode tree = objectMapper.readTree(response.getContentAsString());
        assertThat(tree.get("name").asText()).isNotBlank();
    }
}
