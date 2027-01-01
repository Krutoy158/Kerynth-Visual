package org.kerynth.config;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ModuleConfigStoreTest {
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("kerynth-config-test-");
        Path file = directory.resolve("modules.properties");

        try {
            ModuleConfigStore config = new ModuleConfigStore(file);
            require(config.isEnabled(0, true), "missing setting uses true default");
            require(!config.isEnabled(1, false), "missing setting uses false default");

            config.setEnabled(0, false);
            config.setEnabled(1, true);
            config.save();

            ModuleConfigStore reloaded = new ModuleConfigStore(file);
            require(!reloaded.isEnabled(0, true), "false value survives reload");
            require(reloaded.isEnabled(1, false), "true value survives reload");
            require(reloaded.isEnabled(2, true), "unwritten module uses default");

            Files.writeString(file, "module.0.enabled=invalid\nmodule.1.enabled=true\n");
            ModuleConfigStore malformed = new ModuleConfigStore(file);
            require(malformed.isEnabled(0, true), "invalid boolean uses default");
            require(malformed.isEnabled(1, false), "valid boolean is retained");

            boolean rejected = false;
            try {
                malformed.setEnabled(64, true);
            } catch (IllegalArgumentException exception) {
                rejected = true;
            }
            require(rejected, "invalid module ID is rejected");

            System.out.println("Kerynth module config tests passed");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }
}
