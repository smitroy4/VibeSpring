package dev.vibespring.generator;

import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.generator.artifact.GeneratedFile;

import java.util.List;

/**
 * A compiler unit: consumes a generation context and produces artifacts.
 *
 * <p>Generators are small, independent and stateless. Each knows only its own responsibility and
 * never writes to the file system. A generator may decline to produce anything when its feature
 * is not enabled; it must never mutate the context or other generators' output.</p>
 */
public interface Generator {

    /**
     * The stable name of this generator, used for diagnostics and ordering.
     *
     * @return the generator name
     */
    String name();

    /**
     * Generates the artifacts for the given context.
     *
     * @param context the validated generation context
     * @return the artifacts, possibly empty
     */
    List<GeneratedFile> generate(GenerationContext context);
}
