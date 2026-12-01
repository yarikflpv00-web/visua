package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class TargetHudModule extends Module {

    private static final int WIDTH = 120;

    public TargetHudModule() {
        super("target_hud", "Target HUD", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.ENTITY) {
            return;
        }
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target)) {
            return;
        }
        Font font = font();
        String name = target.getName().getString();
        float health = Math.max(0.0F, target.getHealth());
        float max = Math.max(1.0F, target.getMaxHealth());
        float frac = Math.min(1.0F, health / max);

        int x = (graphics.guiWidth() - WIDTH) / 2;
        int y = 6;
        int h = 28;
        graphics.fill(x, y, x + WIDTH, y + h, HudStyle.PANEL);
        graphics.fill(x, y, x + WIDTH, y + 1, HudStyle.NEON);

        int textX = x + 6;
        int nameW = font.width(name);
        String hpText = (int) health + " HP";
        HudStyle.text(graphics, font, name, textX, y + 5, HudStyle.TEXT);
        HudStyle.text(graphics, font, hpText, x + WIDTH - font.width(hpText) - 6, y + 5, HudStyle.NEON_GREEN);

        int barX = x + 6;
        int barW = WIDTH - 12;
        int barY = y + 17;
        graphics.fill(barX, barY, barX + barW, barY + 4, 0xFF1A2A33);
        int fillW = Math.max(1, (int) (barW * frac));
        int color = frac > 0.5F ? HudStyle.NEON_GREEN : frac > 0.25F ? 0xFFFFC400 : 0xFFFF3355;
        graphics.fill(barX, barY, barX + fillW, barY + 4, color);
    }
}
