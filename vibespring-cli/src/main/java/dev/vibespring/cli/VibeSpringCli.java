package dev.vibespring.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * The VibeSpring command line entry point.
 *
 * <p>Commands:</p>
 * <ul>
 *   <li>{@code new} - scaffold a starter metadata file</li>
 *   <li>{@code validate} - validate a metadata file</li>
 *   <li>{@code generate} - generate a Spring Boot project</li>
 *   <li>{@code export} - convert metadata between formats</li>
 * </ul>
 */
@Command(name = "vibespring",
        description = "Metadata-driven Spring Boot backend compiler.",
        subcommands = {
                NewCommand.class,
                ValidateCommand.class,
                GenerateCommand.class,
                ExportCommand.class
        },
        mixinStandardHelpOptions = true,
        version = "vibespring 1.0.0")
public final class VibeSpringCli {

    private VibeSpringCli() {
    }

    /**
     * Program entry point.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new VibeSpringCli()).execute(args);
        System.exit(exitCode);
    }
}
