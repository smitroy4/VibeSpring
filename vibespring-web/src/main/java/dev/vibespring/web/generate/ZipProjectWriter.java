package dev.vibespring.web.generate;

import dev.vibespring.generator.artifact.FileKind;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.template.TemplateFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Packages generated artifacts and rendered templates into an in-memory zip archive.
 *
 * <p>Generation never touches the file system; the caller decides whether to write to disk (CLI)
 * or stream an archive (web). Paths are guarded so no entry can escape the project root.</p>
 */
public final class ZipProjectWriter {

    private ZipProjectWriter() {
    }

    /**
     * Builds a zip archive containing the given artifacts under a root folder.
     *
     * @param rootFolder the folder wrapping the project inside the archive, for example the
     *                   artifact id
     * @param generated  the generated Java artifacts
     * @param templates  the rendered scaffolding files
     * @return the archive bytes
     */
    public static byte[] toZip(String rootFolder, List<GeneratedFile> generated,
                               List<TemplateFile> templates) {
        Objects.requireNonNull(generated, "generated must not be null");
        Objects.requireNonNull(templates, "templates must not be null");
        String root = normalizeRoot(rootFolder);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
            Set<String> written = new LinkedHashSet<>();
            for (GeneratedFile artifact : generated) {
                String entryPath = entryPath(root, artifact.relativePath());
                if (!written.add(entryPath)) {
                    continue;
                }
                if (artifact.kind() == FileKind.BINARY) {
                    addEntry(zip, entryPath, artifact.bytes());
                } else {
                    addEntry(zip, entryPath, artifact.content().getBytes(StandardCharsets.UTF_8));
                }
            }
            for (TemplateFile template : templates) {
                String entryPath = entryPath(root, template.relativePath());
                if (!written.add(entryPath)) {
                    continue;
                }
                addEntry(zip, entryPath, template.content().getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("cannot create project archive", e);
        }
        return buffer.toByteArray();
    }

    private static String normalizeRoot(String rootFolder) {
        if (rootFolder == null || rootFolder.isBlank()) {
            return "";
        }
        String root = rootFolder.replace('\\', '/');
        if (root.startsWith("/")) {
            root = root.substring(1);
        }
        return root.endsWith("/") ? root.substring(0, root.length() - 1) : root;
    }

    private static String entryPath(String root, String relativePath) {
        String path = relativePath.replace('\\', '/');
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (path.contains("../") || path.contains("..")) {
            throw new IllegalArgumentException("path escapes the project root: '" + relativePath + "'");
        }
        return root.isEmpty() ? path : root + "/" + path;
    }

    private static void addEntry(ZipOutputStream zip, String path, byte[] bytes) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(bytes);
        zip.closeEntry();
    }
}
