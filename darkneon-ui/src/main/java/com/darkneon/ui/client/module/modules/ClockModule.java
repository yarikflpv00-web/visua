package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class ClockModule extends Module {

    public ClockModule() {
        super("clock", "Clock", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        long dayTime = mc.level.getDayTime();
        long ticks = ((dayTime % 24000L) + 24000L) % 24000L;
        int hours = (int) ((ticks / 1000L + 6L) % 24L);
        int minutes = (int) ((ticks % 1000L) * 60L / 1000L);
        boolean night = hours < 5 || hours >= 19;
        String line = String.format("%02d:%02d %s", hours, minutes, night ? "\u263D" : "\u2600");
        Font font = font();
        FpsModule.drawLine(graphics, font, line, 6, 112);
    }
}
