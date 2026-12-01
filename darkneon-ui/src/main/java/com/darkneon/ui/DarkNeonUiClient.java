package com.darkneon.ui;

import com.darkneon.ui.client.MsdfFontRenderer;
import com.darkneon.ui.client.VisualsHudOverlay;
import com.darkneon.ui.client.gui.VisualsClickGui;
import com.darkneon.ui.client.module.modules.CpsModule;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DarkNeonUiClient implements ClientModInitializer {
    public static final String MOD_ID = "darkneonui";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final KeyMapping.Category KEY_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "darkneon"));
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        MsdfFontRenderer.registerPipeline();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.darkneonui.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KEY_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (openGuiKey.consumeClick()) {
                if (minecraft.screen == null) {
                    minecraft.setScreen(new VisualsClickGui());
                }
            }
            CpsModule.tick(minecraft);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "visuals_hud"),
                new VisualsHudOverlay());

        com.darkneon.ui.client.module.ModuleManager.get().load();

        LOGGER.info("[DarkNeon UI] neon mode engaged (visuals, weather, MSDF vector font)");
    }
}
