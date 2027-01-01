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
    private NativeLibraryBootstrap() {
    }

    public static void prepare() {
        String operatingSystem = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String architecture = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);

        if (!architecture.equals("amd64") && !architecture.equals("x86_64")) {
            throw new UnsupportedOperationException("Kerynth native runtime is not available for this CPU architecture yet");
        }

        String platform;
        String resourcePath;
        String libraryName;

        if (operatingSystem.contains("linux")) {
            platform = "linux-x86_64";
            resourcePath = "/native/linux-x86_64/libkerynth_core.so";
            libraryName = "libkerynth_core.so";
        } else if (operatingSystem.contains("windows")) {
            platform = "windows-x86_64";
            resourcePath = "/native/windows-x86_64/kerynth_core.dll";
            libraryName = "kerynth_core.dll";
        } else {
            throw new UnsupportedOperationException("Kerynth native runtime is not available for this operating system yet");
        }

        Path nativeDirectory = FabricLoader.getInstance()
                .getGameDir()
                .resolve("kerynth")
                .resolve("native")
                .resolve(platform)
                .toAbsolutePath()
                .normalize();

        Path target = nativeDirectory.resolve(libraryName);
        Path temporary = null;

        try {
            Files.createDirectories(nativeDirectory);
            temporary = Files.createTempFile(nativeDirectory, "kerynth-core-", ".tmp");

            try (InputStream input = NativeLibraryBootstrap.class.getResourceAsStream(resourcePath)) {
                if (input == null) {
                    throw new IOException("Native library resource is missing: " + resourcePath);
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
