package dev.vibespring.web.api;

import dev.vibespring.core.validation.MetadataValidationException;
import dev.vibespring.parser.ParserException;
import dev.vibespring.web.project.ProjectNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Maps backend exceptions to structured JSON error responses.
 */
@RestControllerAdvice
public final class ApiExceptionHandler {

    /**
     * Handles malformed metadata.
     *
     * @param e the exception
     * @return a 400 response
     */
    @ExceptionHandler(ParserException.class)
    public ResponseEntity<Object> invalidMetadata(ParserException e) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_METADATA", e.getMessage());
    }

    /**
     * Handles metadata that parsed but failed validation.
     *
     * @param e the exception
     * @return a 422 response
     */
    @ExceptionHandler(MetadataValidationException.class)
    public ResponseEntity<Object> invalidProject(MetadataValidationException e) {
        return ResponseEntity.unprocessableEntity()
                .body(Map.of("error", "INVALID_PROJECT",
                        "issues", e.issues()));
    }

    /**
     * Handles missing stored projects.
     *
     * @param e the exception
     * @return a 404 response
     */
    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<Object> notFound(ProjectNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", e.getMessage());
    }

    /**
     * Handles rejected arguments.
     *
     * @param e the exception
     * @return a 400 response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> badRequest(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e.getMessage());
    }

    /**
     * Handles unexpected failures.
     *
     * @param e the exception
     * @return a 500 response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception e) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", e.getMessage());
    }

    private ResponseEntity<Object> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("error", code, "message", message));
    }
}
