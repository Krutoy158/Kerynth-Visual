package org.kerynth.fabric.modules;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.kerynth.fabric.module.KerynthModule;

public final class StatusHudModule implements KerynthModule {
    public static final int ID = 0;

    @Override
    public int id() {
        return ID;
    }

    @Override
    public String name() {
        return "Native Status HUD";
    }

    @Override
    public boolean defaultEnabled() {
        return true;
    }

    @Override
    public int defaultKeybind() {
        return InputConstants.KEY_J;
    }

    @Override
    public void onHudRender(GuiGraphics graphics, DeltaTracker tickCounter) {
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
