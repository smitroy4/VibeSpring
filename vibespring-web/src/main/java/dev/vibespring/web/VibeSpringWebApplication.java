package dev.vibespring.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the VibeSpring orchestration backend.
 *
 * <p>Exposes REST APIs for loading, validating, saving and generating projects from metadata.
 * The module performs coordination only; all business logic lives in the compiler modules.</p>
 */
@SpringBootApplication
public class VibeSpringWebApplication {

    /**
     * Starts the backend.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(VibeSpringWebApplication.class, args);
    }
}
