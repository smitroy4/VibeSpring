package dev.vibespring.web.api;

import dev.vibespring.model.Project;
import dev.vibespring.parser.JsonProjectParser;
import dev.vibespring.web.generate.GeneratedArchive;
import dev.vibespring.web.generate.GenerationService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * REST API for compiling projects into downloadable archives.
 */
@RestController
@RequestMapping("/api/projects/generate")
public final class GenerationController {

    private final GenerationService generationService;
    private final JsonProjectParser parser = new JsonProjectParser();

    /**
     * Creates the controller.
     *
     * @param generationService the generation service
     */
    public GenerationController(GenerationService generationService) {
        this.generationService = Objects.requireNonNull(generationService,
                "generationService must not be null");
    }

    /**
     * Compiles metadata into a zip archive.
     *
     * @param json the metadata JSON
     * @return the archive download
     */
    @PostMapping
    public ResponseEntity<byte[]> generate(@RequestBody String json) {
        Project project = parser.parse(Objects.requireNonNull(json, "json must not be null"));
        GeneratedArchive archive = generationService.generate(project);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(archive.fileName(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(archive.bytes());
    }
}
