package org.kerynth.fabric.module;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.kerynth.config.ModuleConfigStore;
import org.kerynth.core.NativeCore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ModuleManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Kerynth/Modules");

    private final Map<Integer, KerynthModule> modules = new LinkedHashMap<>();
    private final ModuleConfigStore configStore;
    private boolean closed;

    public ModuleManager(Path configPath) {
        try {
            configStore = new ModuleConfigStore(configPath);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load Kerynth module settings", exception);
        }

        NativeCore.resetModules();
        NativeCore.eventReset();
        NativeCore.inputReset();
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
        if (NativeCore.moduleRegister(moduleId) != 0) {
            throw new IllegalStateException("Native core rejected module registration: " + moduleId);
        }

        int keybind = configStore.getKeybind(moduleId, module.defaultKeybind());
        if (NativeCore.moduleSetKeybind(moduleId, keybind) != 0) {
            NativeCore.moduleUnregister(moduleId);
            throw new IllegalStateException("Native core rejected module keybind: " + moduleId);
        }

        try {
            module.onInitialize();
        } catch (RuntimeException | Error exception) {
            try {
                module.onShutdown();
            } catch (RuntimeException | Error cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            NativeCore.moduleUnregister(moduleId);
            throw exception;
        }

        modules.put(moduleId, module);
        boolean enabled = configStore.isEnabled(moduleId, module.defaultEnabled());
        try {
            if (enabled) {
                NativeCore.moduleSetEnabled(moduleId, true);
                module.onEnable();
            }
            configStore.setEnabled(moduleId, enabled);
            configStore.setKeybind(moduleId, keybind);
            saveConfiguration();
        } catch (RuntimeException | Error exception) {
            NativeCore.moduleSetEnabled(moduleId, false);
            configStore.setEnabled(moduleId, false);
            saveConfiguration();
            modules.remove(moduleId);
            try {
                module.onDisable();
            } catch (RuntimeException | Error cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            try {
                module.onShutdown();
            } catch (RuntimeException | Error cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            NativeCore.moduleUnregister(moduleId);
            throw exception;
        }

        LOGGER.info("Registered module {} ({})", module.name(), moduleId);
    }

    public List<KerynthModule> modules() {
        ensureOpen();
        return List.copyOf(modules.values());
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
            NativeCore.moduleSetEnabled(moduleId, previous);
            throw exception;
        }

        configStore.setEnabled(moduleId, enabled);
        saveConfiguration();
        return true;
    }

    public boolean setKeybind(int moduleId, int keycode) {
        ensureOpen();
        requireModule(moduleId);
        if (keycode < 0 || keycode > NativeCore.MAX_KEYCODE) {
            throw new IllegalArgumentException("Key code is outside the native keybind range");
        }

        if (NativeCore.moduleSetKeybind(moduleId, keycode) != 0) {
            throw new IllegalStateException("Native core rejected module keybind: " + moduleId);
        }

        configStore.setKeybind(moduleId, keycode);
        saveConfiguration();
        return true;
    }

    public int getKeybind(int moduleId) {
        ensureOpen();
        requireModule(moduleId);
        return NativeCore.moduleGetKeybind(moduleId);
    }

    public int findByKeybind(int keycode) {
        ensureOpen();
        if (keycode < 0 || keycode > NativeCore.MAX_KEYCODE) {
            return -1;
        }
        return NativeCore.moduleFindByKeybind(keycode);
    }

    public boolean toggle(int moduleId) {
        ensureOpen();
        return setEnabled(moduleId, !isEnabled(moduleId));
    }

    public void dispatchNativeEvents() {
        ensureOpen();
        int pendingEvents = NativeCore.eventCount();
        for (int index = 0; index < pendingEvents; index++) {
            long event = NativeCore.eventPoll();
            if (event == 0L) {
                break;
            }

            int type = NativeCore.eventType(event);
            int code = NativeCore.eventCode(event);
            int value = NativeCore.eventValue(event);

            if (type == NativeCore.EVENT_KEY_DOWN && value != 0) {
                int moduleId = findByKeybind(code);
                if (moduleId >= 0) {
                    toggle(moduleId);
                }
            }

            for (KerynthModule module : List.copyOf(modules.values())) {
                if (!NativeCore.moduleIsEnabled(module.id())) {
                    continue;
                }

                try {
                    module.onNativeEvent(type, code, value);
                } catch (RuntimeException exception) {
                    disableAfterFailure(module, "native event", exception);
                }
            }
        }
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
                NativeCore.moduleSetEnabled(module.id(), false);
                try {
                    module.onDisable();
                } catch (RuntimeException | Error exception) {
                    LOGGER.error("Module {} failed during disable", module.name(), exception);
                }
            }

            try {
                module.onShutdown();
            } catch (RuntimeException | Error exception) {
                LOGGER.error("Module {} failed during shutdown", module.name(), exception);
            }
            NativeCore.moduleUnregister(module.id());
        }

        saveConfiguration();
        NativeCore.resetModules();
        NativeCore.eventReset();
        NativeCore.inputReset();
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
            configStore.setEnabled(module.id(), false);
            saveConfiguration();
        }
    }

    private void saveConfiguration() {
        try {
            configStore.save();
        } catch (IOException exception) {
            LOGGER.error("Unable to save Kerynth module settings", exception);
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
