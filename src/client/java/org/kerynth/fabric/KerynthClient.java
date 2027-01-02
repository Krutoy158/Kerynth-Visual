package org.kerynth.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.kerynth.core.NativeCore;
import org.kerynth.fabric.gui.ClickGuiScreen;
import org.kerynth.fabric.module.ModuleManager;
import org.kerynth.fabric.modules.StatusHudModule;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KerynthClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Kerynth");
    private static final String MOD_ID = "kerynth";
    private static final int REQUIRED_FEATURES =
            NativeCore.FEATURE_INTEGER64
                    | NativeCore.FEATURE_MODULE_MASK
                    | NativeCore.FEATURE_MODULE_KEYBINDS
                    | NativeCore.FEATURE_MODULE_REGISTRY
                    | NativeCore.FEATURE_EVENT_QUEUE
                    | NativeCore.FEATURE_INPUT_STATE;

    private static ModuleManager moduleManager;
    private static KeyMapping toggleStatusHud;
    private static KeyMapping openClickGui;
    private static int statusHudInputKeycode = NativeCore.KEY_UNBOUND;

    @Override
    public void onInitializeClient() {
        NativeLibraryBootstrap.prepare();
        verifyNativeCore();

        moduleManager = new ModuleManager(
                FabricLoader.getInstance().getConfigDir().resolve("kerynth").resolve("modules.properties")
        );
        moduleManager.register(new StatusHudModule());

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "general")
        );

        toggleStatusHud = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.kerynth.toggle_status_hud",
                        InputConstants.Type.KEYSYM,
                        InputConstants.KEY_J,
                        category
                )
        );

        openClickGui = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.kerynth.open_clickgui",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(KerynthClient::onClientTick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> moduleManager.shutdown());

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "module_hud"),
                KerynthClient::renderModules
        );

        LOGGER.info("Kerynth Visual initialized with native ABI {}", NativeCore.abiVersion());
    }

    private static void verifyNativeCore() {
        int abiVersion = NativeCore.abiVersion();
        if (abiVersion != NativeCore.ABI_VERSION) {
            throw new IllegalStateException(
                    "Kerynth native ABI mismatch: expected 0x"
                            + Integer.toHexString(NativeCore.ABI_VERSION)
                            + ", received 0x"
                            + Integer.toHexString(abiVersion)
            );
        }

        int availableFeatures = NativeCore.featureFlags();
        if ((availableFeatures & REQUIRED_FEATURES) != REQUIRED_FEATURES) {
            throw new IllegalStateException("Kerynth native core is missing required features");
        }
    }

    private static void postNativeInputEvent(int type, int keycode, int value) {
        int status = NativeCore.eventPush(type, keycode, value);
        if (status != 0) {
            LOGGER.warn("Native input event was rejected: status={}, dropped={}", status, NativeCore.eventDropped());
        }
    }

    private static void onClientTick(Minecraft client) {
        int keycode = InputConstants.getKey(toggleStatusHud.saveString()).getValue();
        if (keycode < 0 || keycode > NativeCore.MAX_KEYCODE) {
            keycode = NativeCore.KEY_UNBOUND;
        }
        if (moduleManager.getKeybind(StatusHudModule.ID) != keycode) {
            moduleManager.setKeybind(StatusHudModule.ID, keycode);
        }
        if (statusHudInputKeycode != keycode) {
            if (statusHudInputKeycode != NativeCore.KEY_UNBOUND
                    && NativeCore.inputKeyUp(statusHudInputKeycode) == 1) {
                postNativeInputEvent(NativeCore.EVENT_KEY_UP, statusHudInputKeycode, 0);
            }
            statusHudInputKeycode = keycode;
        }

        while (toggleStatusHud.consumeClick()) {
            if (keycode == NativeCore.KEY_UNBOUND || NativeCore.inputKeyDown(keycode) != 1) {
                continue;
            }
            postNativeInputEvent(NativeCore.EVENT_KEY_DOWN, keycode, 1);
        }
        if (keycode != NativeCore.KEY_UNBOUND
                && !toggleStatusHud.isDown()
                && NativeCore.inputKeyUp(keycode) == 1) {
            postNativeInputEvent(NativeCore.EVENT_KEY_UP, keycode, 0);
        }

        moduleManager.dispatchNativeEvents();

        while (openClickGui.consumeClick()) {
            client.setScreen(new ClickGuiScreen(moduleManager));
        }

        moduleManager.tick(client);
    }

    private static void renderModules(GuiGraphics graphics, DeltaTracker tickCounter) {
        moduleManager.render(graphics, tickCounter);
    }
}
