package com.darkneon.ui;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DarkNeonUiClient implements ClientModInitializer {
    public static final String MOD_ID = "darkneonui";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("[DarkNeon UI] neon mode engaged (menus & HUD)");
    }
}
