package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorModule extends Module {

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorModule() {
        super("armor", "Armor HUD", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Font font = font();
        int size = 20;
        int pad = 3;
        int w = (size + pad) * 4 + pad;
        int h = size + pad * 2 + 10;
        int x = graphics.guiWidth() - w - 6;
        int y = 6 + KeystrokesModule.TOTAL_HEIGHT;
        graphics.fill(x, y, x + w, y + h, HudStyle.PANEL);
        graphics.fill(x, y, x + w, y + 1, HudStyle.PANEL_EDGE);

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(SLOTS[i]);
            int ix = x + pad + i * (size + pad);
            int iy = y + pad;
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, ix, iy);
                int max = stack.getMaxDamage();
                if (max > 0) {
                    int damage = stack.getDamageValue();
                    float frac = 1.0F - (float) damage / (float) max;
                    int barW = size - 2;
                    graphics.fill(ix + 1, iy + size + 1, ix + 1 + barW, iy + size + 3, 0xFF222222);
                    int color = frac > 0.5F ? 0xFF3CFF64 : frac > 0.2F ? 0xFFFFC400 : 0xFFFF3355;
                    graphics.fill(ix + 1, iy + size + 1, ix + 1 + Math.max(1, (int) (barW * frac)),
                            iy + size + 3, color);
                }
            }
        }
    }
}
