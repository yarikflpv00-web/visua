package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class PingModule extends Module {

    public PingModule() {
        super("ping", "Ping", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            return;
        }
        var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        if (info == null) {
            return;
        }
        Font font = font();
        FpsModule.drawLine(graphics, font, info.getLatency() + " ms", 6, 62);
    }
}
