package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.MsdfFont;
import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public class WatermarkModule extends Module {

    private static final String LABEL = "DARKNEON VISUALS";

    public WatermarkModule() {
        super("watermark", "Watermark", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        MsdfFont font = MsdfFont.get();
        float size = 13.0F;
        float width = font.width(LABEL, size);
        int x = 6;
        int y = 6;
        int w = (int) width + 12;
        int h = 20;
        graphics.fill(x, y, x + w, y + h, HudStyle.PANEL);
        graphics.fill(x, y + h - 1, x + w, y + h, HudStyle.PANEL_EDGE);
        font.draw(graphics, LABEL, x + 6, y + 14.5F, size, HudStyle.NEON);
    }
}
