package org.kerynth.fabric.module;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public interface KerynthModule {
    int id();

    String name();

    default void onInitialize() {
    }

    default void onEnable() {
    }

    default void onDisable() {
    }

    default void onClientTick(Minecraft client) {
    }

    default void onHudRender(GuiGraphics graphics, DeltaTracker tickCounter) {
    }

    default void onShutdown() {
    }
}
