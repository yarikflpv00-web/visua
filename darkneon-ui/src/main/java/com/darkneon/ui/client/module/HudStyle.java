package com.darkneon.ui.client.module;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class HudStyle {

    public static final int NEON = 0xFF00E5FF;
    public static final int NEON_GREEN = 0xFF3CFF64;
    public static final int TEXT = 0xFFE8F6FF;
    public static final int PANEL = 0x88001018;
    public static final int PANEL_EDGE = 0xFF00E5FF;
    public static final int DIM = 0xFF7FA8B8;

    private HudStyle() {
    }

    public static void panel(GuiGraphics g, int x, int y, int width, int height) {
        g.fill(x, y, x + width, y + height, PANEL);
        g.fill(x, y, x + width, y + 1, PANEL_EDGE);
        g.fill(x, y + height - 1, x + width, y + height, PANEL_EDGE);
        g.fill(x, y, x + 1, y + height, PANEL_EDGE);
        g.fill(x + width - 1, y, x + width, y + height, PANEL_EDGE);
    }

    public static void text(GuiGraphics g, Font font, String text, int x, int y, int color) {
        g.drawString(font, text, x, y, color, true);
    }
}
