package org.kerynth.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.kerynth.core.NativeCore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KerynthClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Kerynth");
    private static final String MOD_ID = "kerynth";
    private static final int STATUS_HUD_MODULE = 0;
    private static final int DEFAULT_STATUS_KEY = InputConstants.KEY_J;
    private static final int REQUIRED_FEATURES =
            NativeCore.FEATURE_INTEGER64
                    | NativeCore.FEATURE_MODULE_MASK
                    | NativeCore.FEATURE_MODULE_KEYBINDS;

    private static KeyMapping toggleStatusHud;

    @Override
    public void onInitializeClient() {
        NativeLibraryBootstrap.prepare();
        verifyNativeCore();

        NativeCore.moduleSetEnabled(STATUS_HUD_MODULE, true);
        NativeCore.moduleSetKeybind(STATUS_HUD_MODULE, DEFAULT_STATUS_KEY);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "general")
        );

        toggleStatusHud = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.kerynth.toggle_status_hud",
                        InputConstants.Type.KEYSYM,
                        DEFAULT_STATUS_KEY,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleStatusHud.consumeClick()) {
                int moduleId = NativeCore.moduleFindByKeybind(DEFAULT_STATUS_KEY);
                if (moduleId >= 0 && moduleId < NativeCore.MAX_MODULES) {
                    boolean enabled = NativeCore.moduleIsEnabled(moduleId);
                    NativeCore.moduleSetEnabled(moduleId, !enabled);
                }
            }
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "native_status"),
                KerynthClient::renderStatusHud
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

    private static void renderStatusHud(GuiGraphics graphics, DeltaTracker tickCounter) {
        if (!NativeCore.moduleIsEnabled(STATUS_HUD_MODULE)) {
            return;
        }

        graphics.drawString(
                Minecraft.getInstance().font,
                "Kerynth Visual | Native core online",
                8,
                8,
                0xFFFFFFFF,
                true
        );
    }
}
