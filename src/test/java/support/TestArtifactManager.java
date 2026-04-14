package support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TestArtifactManager {
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final List<Path> DIRECTORIES_TO_RESET = List.of(
        Path.of("target", "test-results"),
        Path.of("target", "test-fixtures")
    );
    private static final List<Path> DIRECTORIES_TO_ENSURE = List.of(
        Path.of("target", "surefire-reports"),
        Path.of("target", "cucumber-reports"),
        Path.of("target", "surefire-report")
    );

    private TestArtifactManager() {
    }

    public static void initializeRunArtifacts() {
        if (!INITIALIZED.compareAndSet(false, true)) {
            return;
        }

        for (Path directory : DIRECTORIES_TO_RESET) {
            resetDirectory(directory);
        }

        for (Path directory : DIRECTORIES_TO_ENSURE) {
            ensureDirectory(directory);
        }
    }

    private static void resetDirectory(Path directory) {
        try {
            if (Files.exists(directory)) {
                Files.walk(directory)
                        .sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException exception) {
                                throw new RuntimeException("Failed to delete artifact path: " + path, exception);
                            }
                        });
            }

            Files.createDirectories(directory);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to reset artifact directory: " + directory, exception);
        }
    }

    private static void ensureDirectory(Path directory) {
        try {
            Files.createDirectories(directory);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to create artifact directory: " + directory, exception);
        }
    }
}