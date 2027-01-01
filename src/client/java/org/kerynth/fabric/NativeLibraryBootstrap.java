package org.kerynth.fabric;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class NativeLibraryBootstrap {
    private static final String RESOURCE_PATH = "/native/linux-x86_64/libkerynth_core.so";
    private static final String LIBRARY_NAME = "libkerynth_core.so";

    private NativeLibraryBootstrap() {
    }

    public static void prepare() {
        String operatingSystem = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String architecture = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);

        if (!operatingSystem.contains("linux")) {
            throw new UnsupportedOperationException("Kerynth native runtime is not available for this operating system yet");
        }

        if (!architecture.equals("amd64") && !architecture.equals("x86_64")) {
            throw new UnsupportedOperationException("Kerynth native runtime is not available for this CPU architecture yet");
        }

        Path nativeDirectory = FabricLoader.getInstance()
                .getGameDir()
                .resolve("kerynth")
                .resolve("native")
                .resolve("linux-x86_64")
                .toAbsolutePath()
                .normalize();

        Path target = nativeDirectory.resolve(LIBRARY_NAME);
        Path temporary = null;

        try {
            Files.createDirectories(nativeDirectory);
            temporary = Files.createTempFile(nativeDirectory, "kerynth-core-", ".tmp");

            try (InputStream input = NativeLibraryBootstrap.class.getResourceAsStream(RESOURCE_PATH)) {
                if (input == null) {
                    throw new IOException("Native library resource is missing: " + RESOURCE_PATH);
                }
                Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
            }

            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }

            System.setProperty("kerynth.native.path", target.toString());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to prepare the Kerynth native library", exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                }
            }
        }
    }
}
