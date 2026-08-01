package dev.vibespring.cli;

import dev.vibespring.core.validation.ValidationEngine;
import dev.vibespring.core.validation.ValidationIssue;
import dev.vibespring.model.Project;
import dev.vibespring.parser.ParserException;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Validates a metadata file and prints every issue found.
 */
@Command(name = "validate", description = "Validate a metadata file.",
        mixinStandardHelpOptions = true)
public final class ValidateCommand implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "METADATA", description = "the metadata file")
    private Path metadata;

    @Override
    public Integer call() {
        try {
            Project project = MetadataLoader.load(metadata);
            List<ValidationIssue> issues = ValidationEngine.defaults().validate(project);
            if (issues.isEmpty()) {
                System.out.println("OK: metadata is valid");
                return 0;
            }
            for (ValidationIssue issue : issues) {
                String line = (issue.isError() ? "ERROR" : "WARN") + " [" + issue.code()
                        + "] " + issue.path() + ": " + issue.message();
                if (issue.isError()) {
                    System.err.println(line);
                } else {
                    System.out.println(line);
                }
            }
            long errors = issues.stream().filter(ValidationIssue::isError).count();
            System.out.println(errors + " error(s), "
                    + (issues.size() - errors) + " warning(s)");
            return errors > 0 ? 1 : 0;
        } catch (ParserException | IllegalArgumentException | UncheckedIOException e) {
            System.err.println("ERROR " + e.getMessage());
            return 1;
        }
    }
}
