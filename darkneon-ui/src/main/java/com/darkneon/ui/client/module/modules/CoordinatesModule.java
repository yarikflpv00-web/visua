package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public class CoordinatesModule extends Module {

    public CoordinatesModule() {
        super("coordinates", "Coordinates", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        Font font = font();
        Vec3 pos = mc.player.position();
        Direction dir = mc.player.getDirection();
        String facing = switch (dir) {
            case NORTH -> "north (-Z)";
            case SOUTH -> "south (+Z)";
            case WEST -> "west (-X)";
            case EAST -> "east (+X)";
            default -> dir.getName();
        };
        String line = String.format("XYZ %.0f / %.0f / %.0f", pos.x, pos.y, pos.z);
        String line2 = "Facing: " + facing;
        int w = Math.max(font.width(line), font.width(line2)) + 8;
        int x = 6;
        int y = 78;
        graphics.fill(x, y, x + w, y + 24, HudStyle.PANEL);
        graphics.fill(x, y, x + w, y + 1, HudStyle.PANEL_EDGE);
        HudStyle.text(graphics, font, line, x + 4, y + 3, HudStyle.TEXT);
        HudStyle.text(graphics, font, line2, x + 4, y + 14, HudStyle.DIM);
    }
}
