package dev.vibespring.web.project;

import dev.vibespring.model.Project;
import dev.vibespring.parser.JsonProjectParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A file-backed {@link ProjectStore}.
 *
 * <p>Each project is stored as {@code <workspace>/<id>/metadata.json}. The workspace directory is
 * configurable via the {@code vibespring.workspace} property.</p>
 */
@Component
public final class FileProjectStore implements ProjectStore {

    private static final Pattern SAFE_ID = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]*");
    private static final String METADATA_FILE = "metadata.json";

    private final Path workspace;
    private final JsonProjectParser parser = new JsonProjectParser();

    /**
     * Creates a file-backed store.
     *
     * @param workspace the workspace directory
     */
    public FileProjectStore(@Value("${vibespring.workspace:workspace}") String workspace) {
        this.workspace = Path.of(Objects.requireNonNull(workspace, "workspace must not be null"))
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.workspace);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot create workspace directory", e);
        }
    }

    @Override
    public List<String> listIds() {
        List<String> ids = new ArrayList<>();
        try (var stream = Files.list(workspace)) {
            stream.filter(Files::isDirectory)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .forEach(ids::add);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot list workspace", e);
        }
        ids.sort(Comparator.naturalOrder());
        return ids;
    }

    @Override
    public Project load(String id) {
        Path file = metadataFile(id);
        if (!Files.isRegularFile(file)) {
            throw new ProjectNotFoundException(id);
        }
        try {
            return parser.parse(Files.readString(file));
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read project '" + id + "'", e);
        }
    }

    @Override
    public void save(String id, Project project) {
        Objects.requireNonNull(project, "project must not be null");
        Path file = metadataFile(id);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, parser.write(project));
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write project '" + id + "'", e);
        }
    }

    @Override
    public void delete(String id) {
        Path dir = projectDir(id);
        if (!Files.isDirectory(dir)) {
            throw new ProjectNotFoundException(id);
        }
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(this::deleteQuietly);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot delete project '" + id + "'", e);
        }
    }

    @Override
    public boolean exists(String id) {
        return Files.isRegularFile(metadataFile(id));
    }

    private Path metadataFile(String id) {
        return projectDir(id).resolve(METADATA_FILE);
    }

    private Path projectDir(String id) {
        Objects.requireNonNull(id, "id must not be null");
        if (!SAFE_ID.matcher(id).matches()) {
            throw new IllegalArgumentException("invalid project id '" + id + "'");
        }
        Path dir = workspace.resolve(id).normalize();
        if (!dir.startsWith(workspace)) {
            throw new IllegalArgumentException("invalid project id '" + id + "'");
        }
        return dir;
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot delete '" + path + "'", e);
        }
    }
}
