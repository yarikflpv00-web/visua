package com.darkneon.ui.client.module.modules;

import com.darkneon.ui.client.module.HudStyle;
import com.darkneon.ui.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsModule extends Module {

    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static boolean prevLeft;
    private static boolean prevRight;

    public CpsModule() {
        super("cps", "CPS", true);
    }

    public static void tick(Minecraft mc) {
        boolean left = mc.options.keyAttack.isDown();
        boolean right = mc.options.keyUse.isDown();
        long now = System.currentTimeMillis();
        if (left && !prevLeft) {
            leftClicks.addLast(now);
        }
        if (right && !prevRight) {
            rightClicks.addLast(now);
        }
        prevLeft = left;
        prevRight = right;
        trim(leftClicks, now);
        trim(rightClicks, now);
    }

    private static void trim(Deque<Long> deque, long now) {
        while (!deque.isEmpty() && now - deque.peekFirst() > 1000L) {
            deque.pollFirst();
        }
    }

    public static int leftCps() {
        trim(leftClicks, System.currentTimeMillis());
        return leftClicks.size();
    }

    public static int rightCps() {
        trim(rightClicks, System.currentTimeMillis());
        return rightClicks.size();
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Font font = font();
        FpsModule.drawLine(graphics, font, "CPS " + leftCps() + " | " + rightCps(), 6, 46);
    }
}
