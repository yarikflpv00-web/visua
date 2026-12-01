package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class FpsModule extends Module {

    public FpsModule() {
        super("fps", "FPS", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        Font font = font();
        String line = mc.getFps() + " FPS";
        drawLine(graphics, font, line, 6, 30);
    }

    static void drawLine(GuiGraphics graphics, Font font, String line, int x, int y) {
        int w = font.width(line) + 8;
        int h = 12;
        graphics.fill(x, y, x + w, y + h, HudStyle.PANEL);
        HudStyle.text(graphics, font, line, x + 4, y + 3, HudStyle.TEXT);
    }
}
