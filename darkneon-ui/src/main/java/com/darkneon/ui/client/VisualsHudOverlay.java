package com.darkneon.ui.client;

import com.darkneon.ui.client.module.Module;
import com.darkneon.ui.client.module.ModuleManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

@Environment(EnvType.CLIENT)
public final class VisualsHudOverlay implements HudElement {

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        for (Module module : ModuleManager.get().modules()) {
            if (module.isEnabled()) {
                module.render(graphics, tickCounter);
            }
        }
    }
}
