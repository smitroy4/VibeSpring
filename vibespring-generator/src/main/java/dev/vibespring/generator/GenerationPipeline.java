package dev.vibespring.generator;

import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.artifact.GeneratedFile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs a list of generators over a context and collects their artifacts.
 *
 * <p>The pipeline guarantees that two generators never produce the same path: a duplicate is a
 * wiring error and is reported immediately. Artifacts are returned in generator order.</p>
 */
public final class GenerationPipeline {

    private final List<Generator> generators;

    /**
     * Creates a pipeline.
     *
     * @param generators the generators, in execution order
     */
    public GenerationPipeline(List<Generator> generators) {
        this.generators = List.copyOf(generators);
    }

    /**
     * The generators in execution order.
     *
     * @return the generators
     */
    public List<Generator> generators() {
        return generators;
    }

    /**
     * Runs every generator and collects the artifacts.
     *
     * @param context the generation context
     * @return the artifacts in generator order
     * @throws IllegalStateException if two generators produce the same path
     */
    public List<GeneratedFile> run(GenerationContext context) {
        Map<String, String> producedBy = new LinkedHashMap<>();
        List<GeneratedFile> artifacts = new ArrayList<>();
        for (Generator generator : generators) {
            for (GeneratedFile artifact : generator.generate(context)) {
                String previous = producedBy.putIfAbsent(artifact.relativePath(), generator.name());
                if (previous != null) {
                    throw new IllegalStateException("artifact '" + artifact.relativePath()
                            + "' is produced by both '" + previous + "' and '" + generator.name() + "'");
                }
                artifacts.add(artifact);
            }
        }
        return List.copyOf(artifacts);
    }
}
