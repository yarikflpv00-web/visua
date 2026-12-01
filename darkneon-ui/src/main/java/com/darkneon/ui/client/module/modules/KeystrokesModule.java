package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class KeystrokesModule extends Module {

    public static final int TOTAL_HEIGHT = 22 * 3 + 2 * 2;

    private static final int KEY = 22;
    private static final int GAP = 2;
    private static final int ON = 0xFF00E5FF;
    private static final int ON_TEXT = 0xFF001018;
    private static final int OFF = 0x66000000;
    private static final int OFF_TEXT = 0xFFBFD9E0;

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        int totalW = KEY * 3 + GAP * 2;
        int x = graphics.guiWidth() - totalW - 6;
        int y = 6;

        key(graphics, mc.options.keyUp.isDown(), "W", x + KEY + GAP, y);
        key(graphics, mc.options.keyLeft.isDown(), "A", x, y + KEY + GAP);
        key(graphics, mc.options.keyDown.isDown(), "S", x + KEY + GAP, y + KEY + GAP);
        key(graphics, mc.options.keyRight.isDown(), "D", x + (KEY + GAP) * 2, y + KEY + GAP);

        int mouseW = (totalW - GAP) / 2;
        mouse(graphics, mc.options.keyAttack.isDown(), "LMB", x, y + (KEY + GAP) * 2, mouseW);
        mouse(graphics, mc.options.keyUse.isDown(), "RMB", x + mouseW + GAP, y + (KEY + GAP) * 2, mouseW);
    }

    private static void key(GuiGraphics g, boolean down, String label, int x, int y) {
        box(g, down, label, x, y, KEY);
    }

    private static void mouse(GuiGraphics g, boolean down, String label, int x, int y, int w) {
        box(g, down, label, x, y, w);
    }

    private static void box(GuiGraphics g, boolean down, String label, int x, int y, int w) {
        g.fill(x, y, x + w, y + KEY, down ? ON : OFF);
        if (down) {
            g.fill(x, y, x + w, y + 1, 0xFFFFFFFF);
        }
        var font = Minecraft.getInstance().font;
        int tw = font.width(label);
        g.drawString(font, label, x + (w - tw) / 2, y + (KEY - 8) / 2, down ? ON_TEXT : OFF_TEXT, false);
    }
}
