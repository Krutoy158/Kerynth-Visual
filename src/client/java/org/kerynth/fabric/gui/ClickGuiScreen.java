package org.kerynth.fabric.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.kerynth.fabric.module.KerynthModule;
import org.kerynth.fabric.module.ModuleManager;

import java.util.ArrayList;
import java.util.List;

public final class ClickGuiScreen extends Screen {
    private final ModuleManager moduleManager;
    private final List<Button> moduleButtons = new ArrayList<>();

    public ClickGuiScreen(ModuleManager moduleManager) {
        super(Component.translatable("screen.kerynth.clickgui.title"));
        this.moduleManager = moduleManager;
    }

    @Override
    protected void init() {
        moduleButtons.clear();
        List<KerynthModule> modules = moduleManager.modules();
        int buttonWidth = Math.min(260, this.width - 32);
        int buttonX = (this.width - buttonWidth) / 2;
        int buttonY = 54;

        for (KerynthModule module : modules) {
            Button button = Button.builder(moduleLabel(module), widget -> {
                moduleManager.toggle(module.id());
                widget.setMessage(moduleLabel(module));
            }).bounds(buttonX, buttonY, buttonWidth, 20).build();

            moduleButtons.add(addRenderableWidget(button));
            buttonY += 25;
        }

        addRenderableWidget(
                Button.builder(Component.translatable("gui.done"), button -> onClose())
                        .bounds(this.width / 2 - 100, this.height - 30, 200, 20)
                        .build()
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 24, 0xFFFFFFFF);
        graphics.drawCenteredString(
                this.font,
                Component.translatable("screen.kerynth.clickgui.description"),
                this.width / 2,
                38,
                0xFFAAAAAA
        );

        List<KerynthModule> modules = moduleManager.modules();
        int count = Math.min(modules.size(), moduleButtons.size());
        for (int index = 0; index < count; index++) {
            moduleButtons.get(index).setMessage(moduleLabel(modules.get(index)));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private Component moduleLabel(KerynthModule module) {
        String state = moduleManager.isEnabled(module.id()) ? "ON" : "OFF";
        return Component.literal(module.name() + "  [" + state + "]");
    }
}
