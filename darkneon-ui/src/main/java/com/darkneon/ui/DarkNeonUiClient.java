package com.darkneon.ui;

import com.darkneon.ui.client.MsdfFontRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.darkneon.ui.client.MsdfHudOverlay;

public class DarkNeonUiClient implements ClientModInitializer {
    public static final String MOD_ID = "darkneonui";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        MsdfFontRenderer.registerPipeline();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "msdf_overlay"), new MsdfHudOverlay());
        LOGGER.info("[DarkNeon UI] neon mode engaged (menus, HUD, MSDF vector font)");
    }
}
