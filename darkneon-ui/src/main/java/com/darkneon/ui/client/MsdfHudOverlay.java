package com.darkneon.ui.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

@Environment(EnvType.CLIENT)
public final class MsdfHudOverlay implements HudElement {

    private static final int NEON = 0xFF00E5FF;
    private static final int SHADOW = 0x88000000;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;

        String label = "DARKNEON MSDF";
        String info = minecraft.getFps() + " FPS";

        float size = 14.0F;
        float baseline = graphics.guiHeight() - 26.0F;
        float spacing = font.lineHeight + 8.0F;
        float x = 6.0F;

        MsdfFont f = MsdfFont.get();
        float labelWidth = f.width(label, size);

        graphics.fill(2, (int) baseline - 15, (int) (x + labelWidth + 7),
                (int) (baseline + spacing + 4), 0x66000000);

        f.draw(graphics, label, x + 1, baseline + 1, size, SHADOW);
        f.draw(graphics, label, x, baseline, size, NEON);

        f.draw(graphics, info, x + 1, baseline + spacing + 1, size, SHADOW);
        f.draw(graphics, info, x, baseline + spacing, size, 0xFFFFFFFF);
    }
}
