package org.kerynth.fabric.module;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.kerynth.core.NativeCore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ModuleManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Kerynth/Modules");

    private final Map<Integer, KerynthModule> modules = new LinkedHashMap<>();
    private boolean closed;

    public ModuleManager() {
        NativeCore.resetModules();
        for (int moduleId = 0; moduleId < NativeCore.MAX_MODULES; moduleId++) {
            NativeCore.moduleSetKeybind(moduleId, NativeCore.KEY_UNBOUND);
        }
    }

    public void register(KerynthModule module) {
        ensureOpen();
        Objects.requireNonNull(module, "module");

        int moduleId = module.id();
        if (moduleId < 0 || moduleId >= NativeCore.MAX_MODULES) {
            throw new IllegalArgumentException("Module ID is outside the native module range: " + moduleId);
        }
        if (modules.containsKey(moduleId)) {
            throw new IllegalStateException("Module ID is already registered: " + moduleId);
        }

        int status = NativeCore.moduleSetEnabled(moduleId, false);
        if (status != 0) {
            throw new IllegalStateException("Native core rejected module registration: " + moduleId);
        }

        try {
            module.onInitialize();
        } catch (RuntimeException | Error exception) {
            try {
                module.onShutdown();
            } catch (RuntimeException | Error cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }

        modules.put(moduleId, module);
        LOGGER.info("Registered module {} ({})", module.name(), moduleId);
    }

    public boolean isEnabled(int moduleId) {
        ensureOpen();
        requireModule(moduleId);
        return NativeCore.moduleIsEnabled(moduleId);
    }

    public boolean setEnabled(int moduleId, boolean enabled) {
        ensureOpen();
        KerynthModule module = requireModule(moduleId);
        boolean previous = NativeCore.moduleIsEnabled(moduleId);
        if (previous == enabled) {
            return false;
        }

        int status = NativeCore.moduleSetEnabled(moduleId, enabled);
        if (status != 0) {
            throw new IllegalStateException("Native core rejected module state change: " + moduleId);
        }

        try {
            if (enabled) {
                module.onEnable();
            } else {
                module.onDisable();
            }
        } catch (RuntimeException | Error exception) {
            if (enabled) {
                NativeCore.moduleSetEnabled(moduleId, false);
                try {
                    module.onDisable();
                } catch (RuntimeException | Error cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            throw exception;
        }

        return true;
    }

    public boolean toggle(int moduleId) {
        ensureOpen();
        return setEnabled(moduleId, !isEnabled(moduleId));
    }

    public void tick(Minecraft client) {
        ensureOpen();
        for (KerynthModule module : List.copyOf(modules.values())) {
            if (!NativeCore.moduleIsEnabled(module.id())) {
                continue;
            }

            try {
                module.onClientTick(client);
            } catch (RuntimeException exception) {
                disableAfterFailure(module, "client tick", exception);
            }
        }
    }

    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        ensureOpen();
        for (KerynthModule module : List.copyOf(modules.values())) {
            if (!NativeCore.moduleIsEnabled(module.id())) {
                continue;
            }

            try {
                module.onHudRender(graphics, tickCounter);
            } catch (RuntimeException exception) {
                disableAfterFailure(module, "HUD render", exception);
            }
        }
    }

    public void shutdown() {
        if (closed) {
            return;
        }

        for (KerynthModule module : List.copyOf(modules.values())) {
            if (NativeCore.moduleIsEnabled(module.id())) {
                try {
                    setEnabled(module.id(), false);
                } catch (RuntimeException | Error exception) {
                    LOGGER.error("Module {} failed during disable", module.name(), exception);
                    NativeCore.moduleSetEnabled(module.id(), false);
                }
            }

            try {
                module.onShutdown();
            } catch (RuntimeException exception) {
                LOGGER.error("Module {} failed during shutdown", module.name(), exception);
            }
        }

        closed = true;
        modules.clear();
    }

    private void disableAfterFailure(KerynthModule module, String stage, RuntimeException exception) {
        LOGGER.error("Module {} failed during {}", module.name(), stage, exception);
        try {
            setEnabled(module.id(), false);
        } catch (RuntimeException | Error disableException) {
            LOGGER.error("Module {} failed while disabling after an error", module.name(), disableException);
            NativeCore.moduleSetEnabled(module.id(), false);
        }
    }

    private KerynthModule requireModule(int moduleId) {
        KerynthModule module = modules.get(moduleId);
        if (module == null) {
            throw new IllegalArgumentException("Module is not registered: " + moduleId);
        }
        return module;
    }

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("Module manager is shut down");
        }
    }
}
