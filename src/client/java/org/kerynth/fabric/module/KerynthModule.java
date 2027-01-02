package org.kerynth.fabric.module;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public interface KerynthModule {
    int id();

    String name();

    default boolean defaultEnabled() {
        return false;
    }

    default int defaultKeybind() {
        return 0;
    }

    default void onInitialize() {
    }

    default void onEnable() {
    }

    default void onDisable() {
    }

    default void onNativeEvent(int type, int code, int value) {
    }

    default void onClientTick(Minecraft client) {
    }

    default void onHudRender(GuiGraphics graphics, DeltaTracker tickCounter) {
    }

    default void onShutdown() {
    }
}
