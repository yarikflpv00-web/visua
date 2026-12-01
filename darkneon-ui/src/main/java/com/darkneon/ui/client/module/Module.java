package com.darkneon.ui.client.module;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Module {

    private final String id;
    private final String name;
    private final boolean defaultEnabled;
    private boolean enabled;

    protected Module(String id, String name, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.defaultEnabled = defaultEnabled;
        this.enabled = defaultEnabled;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean value) {
        this.enabled = value;
    }

    public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
    }

    protected static Font font() {
        return Minecraft.getInstance().font;
    }

    protected static int guiWidth(GuiGraphics graphics) {
        return graphics.guiWidth();
    }

    protected static int textWidth(Font font, String text) {
        return font.width(text);
    }
}
