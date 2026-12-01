package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class LowHpModule extends Module {

    private static final float THRESHOLD = 0.35F;

    public LowHpModule() {
        super("low_hp", "Low HP Vignette", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        float frac = mc.player.getHealth() / Math.max(1.0F, mc.player.getMaxHealth());
        if (frac >= THRESHOLD) {
            return;
        }
        float intensity = (THRESHOLD - frac) / THRESHOLD;
        long time = System.currentTimeMillis();
        float pulse = 0.75F + 0.25F * (float) Math.sin(time / 250.0);
        int edgeAlpha = (int) (120 * intensity * pulse);

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        int thickness = 40;
        int top = makeColor(edgeAlpha, 0xFF);
        int bottom = makeColor((int) (edgeAlpha * 0.15F), 0xFF);

        graphics.fillGradient(0, 0, w, thickness, top, transparent());
        graphics.fillGradient(0, h - thickness, w, h, transparent(), bottom);
        graphics.fillGradient(0, 0, thickness, h, top, transparent());
        graphics.fillGradient(w - thickness, 0, w, h, transparent(), bottom);
    }

    private static int transparent() {
        return 0x00000000;
    }

    private static int makeColor(int alpha, int red) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (red << 16);
    }
}
