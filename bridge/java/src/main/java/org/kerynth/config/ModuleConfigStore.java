package org.kerynth.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Properties;

public final class ModuleConfigStore {
    private final Path file;
    private final Properties properties = new Properties();

    public ModuleConfigStore(Path file) throws IOException {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        load();
    }

    public boolean isEnabled(int moduleId, boolean defaultValue) {
        validateModuleId(moduleId);
        String value = properties.getProperty(enabledKey(moduleId));
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        return defaultValue;
    }

    public void setEnabled(int moduleId, boolean enabled) {
        validateModuleId(moduleId);
        properties.setProperty(enabledKey(moduleId), Boolean.toString(enabled));
    }

    public void save() throws IOException {
        Path parent = file.getParent();
        Files.createDirectories(parent);

        Path temporary = Files.createTempFile(parent, "kerynth-modules-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "Kerynth module settings");
            }

            try {
                Files.move(
                        temporary,
                        file,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void load() throws IOException {
        if (!Files.isRegularFile(file)) {
            return;
        }

        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }
    }

    private static String enabledKey(int moduleId) {
        return "module." + moduleId + ".enabled";
    }

    private static void validateModuleId(int moduleId) {
        if (moduleId < 0 || moduleId >= 64) {
            throw new IllegalArgumentException("Module ID must be between 0 and 63");
        }
    }
}
