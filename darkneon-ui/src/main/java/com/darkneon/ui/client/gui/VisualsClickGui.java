package com.darkneon.ui.client.gui;

import com.darkneon.ui.client.MsdfFont;
import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import com.darkneon.ui.client.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class VisualsClickGui extends Screen {

    private static final int COLS = 3;
    private static final int BUTTON_W = 140;
    private static final int BUTTON_H = 20;
    private static final int GAP = 6;

    private final List<Button> moduleButtons = new ArrayList<>();

    public VisualsClickGui() {
        super(Component.literal("DARKNEON VISUALS"));
    }

    @Override
    protected void init() {
        moduleButtons.clear();
        List<Module> modules = ModuleManager.get().modules();
        int rows = (modules.size() + COLS - 1) / COLS;
        int gridW = COLS * BUTTON_W + (COLS - 1) * GAP;
        int startX = (this.width - gridW) / 2;
        int startY = Math.max(48, (this.height - rows * (BUTTON_H + GAP)) / 2);

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % COLS;
            int row = i / COLS;
            Button button = Button.builder(label(module), b -> {
                module.setEnabled(!module.isEnabled());
                b.setMessage(label(module));
                ModuleManager.get().save();
            }).bounds(startX + col * (BUTTON_W + GAP), startY + row * (BUTTON_H + GAP),
                    BUTTON_W, BUTTON_H).build();
            moduleButtons.add(button);
            addRenderableWidget(button);
        }
    }

    private static Component label(Module module) {
        return Component.literal(module.name() + ": " + (module.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        MsdfFont font = MsdfFont.get();
        float size = 16.0F;
        float w = font.width("DARKNEON VISUALS", size);
        float titleX = (graphics.guiWidth() - w) / 2.0F;
        font.draw(graphics, "DARKNEON VISUALS", titleX + 1, 25.0F, size, 0x88000000);
        font.draw(graphics, "DARKNEON VISUALS", titleX, 24.0F, size, HudStyle.NEON);

        String hint = "RSHIFT / ESC - close";
        graphics.drawString(this.font, hint,
                (graphics.guiWidth() - this.font.width(hint)) / 2, graphics.guiHeight() - 22,
                HudStyle.DIM, true);
    }

    @Override
    public void onClose() {
        ModuleManager.get().save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
