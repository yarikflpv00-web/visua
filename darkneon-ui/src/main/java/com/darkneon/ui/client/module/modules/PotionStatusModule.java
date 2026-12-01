package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Collection;
import java.util.List;

public class PotionStatusModule extends Module {

    private static final int ROW = 14;
    private static final int MAX_ROWS = 10;

    public PotionStatusModule() {
        super("potion_status", "Potion Status", true);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Collection<MobEffectInstance> effects = mc.player.getActiveEffects();
        if (effects.isEmpty()) {
            return;
        }
        Font font = font();
        List<MobEffectInstance> list = effects.stream()
                .sorted((a, b) -> Integer.compare(b.getDuration(), a.getDuration()))
                .limit(MAX_ROWS)
                .toList();

        int w = 0;
        for (MobEffectInstance inst : list) {
            MobEffect effect = inst.getEffect().value();
            String line = line(inst, effect);
            w = Math.max(w, font.width(line));
        }
        w += 10;
        int h = list.size() * ROW + 6;
        int x = graphics.guiWidth() - w - 6;
        int y = 6 + KeystrokesModule.TOTAL_HEIGHT + 2 + 36;

        graphics.fill(x, y, x + w, y + h, HudStyle.PANEL);
        graphics.fill(x, y, x + w, y + 1, HudStyle.PANEL_EDGE);

        int rowY = y + 4;
        for (MobEffectInstance inst : list) {
            MobEffect effect = inst.getEffect().value();
            int color = effect.getColor() | 0xFF000000;
            graphics.fill(x + 3, rowY + 1, x + 5, rowY + 9, color);
            HudStyle.text(graphics, font, line(inst, effect), x + 8, rowY, HudStyle.TEXT);
            rowY += ROW;
        }
    }

    private static String line(MobEffectInstance inst, MobEffect effect) {
        Component name = effect.getDisplayName();
        String base = name.getString();
        int amp = inst.getAmplifier();
        if (amp > 0) {
            base += " " + roman(amp + 1);
        }
        int seconds = Math.max(0, inst.getDuration() / 20);
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return base + " " + String.format("%d:%02d", minutes, secs);
    }

    private static String roman(int value) {
        String[] numerals = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return value < numerals.length ? numerals[value] : String.valueOf(value);
    }
}
