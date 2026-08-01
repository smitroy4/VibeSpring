package dev.vibespring.cli;

import dev.vibespring.model.Project;
import dev.vibespring.parser.JsonProjectParser;
import dev.vibespring.parser.MetadataFormat;
import dev.vibespring.parser.ParserException;
import dev.vibespring.parser.YamlProjectParser;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

/**
 * Converts a metadata file between the JSON and YAML formats.
 */
@Command(name = "export", description = "Convert a metadata file to another format.",
        mixinStandardHelpOptions = true)
public final class ExportCommand implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "METADATA", description = "the metadata file")
    private Path input;

    @Option(names = {"-o", "--output"}, required = true, description = "the output file")
    private Path output;

    @Override
    public Integer call() {
        try {
            Project project = MetadataLoader.load(input);
            MetadataFormat target = MetadataFormat.fromFileName(output.getFileName().toString());
            String text = switch (target) {
                case JSON -> new JsonProjectParser().write(project);
                case YAML -> new YamlProjectParser().write(project);
            };
            Files.writeString(output, text);
            System.out.println("Exported " + input + " to " + output);
            return 0;
        } catch (ParserException | IllegalArgumentException | UncheckedIOException e) {
            System.err.println("ERROR " + e.getMessage());
            return 1;
        } catch (IOException e) {
            System.err.println("ERROR cannot write output file: " + e.getMessage());
            return 1;
        }
    }
}
