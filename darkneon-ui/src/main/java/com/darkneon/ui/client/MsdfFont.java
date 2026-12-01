package com.darkneon.ui.client;

import com.google.gson.Gson;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class MsdfFont {

    private static final Identifier METRICS_ID =
            Identifier.fromNamespaceAndPath("darkneonui", "font/msdf_metrics.json");

    private static volatile MsdfFont instance;

    public static MsdfFont get() {
        if (instance == null) {
            synchronized (MsdfFont.class) {
                if (instance == null) {
                    instance = load(Minecraft.getInstance().getResourceManager());
                }
            }
        }
        return instance;
    }

    private final int atlas;
    private final int pad;
    private final float scale;
    private final float pxRange;
    private final Map<String, Glyph> glyphs;
    private final transient float fallbackAdv;

    private MsdfFont(AtlasData data) {
        this.atlas = data.atlas;
        this.pad = data.pad;
        this.scale = data.scale;
        this.pxRange = data.pxRange;
        this.glyphs = data.glyphs;
        this.fallbackAdv = data.scale * 0.6F;
    }

    public float width(String text, float size) {
        float rs = size / scale;
        float w = 0.0F;
        for (int i = 0; i < text.length(); i++) {
            Glyph g = glyphs.get(text.substring(i, i + 1));
            w += (g != null ? g.adv : fallbackAdv) * rs;
        }
        return w;
    }

    public void draw(GuiGraphics graphics, String text, float x, float baselineY, float size, int argb) {
        RenderPipeline pipeline = MsdfFontRenderer.MSDF_TEXT;
        float rs = size / scale;
        float pen = x;
        for (int i = 0; i < text.length(); i++) {
            Glyph g = glyphs.get(text.substring(i, i + 1));
            if (g == null) {
                pen += fallbackAdv * rs;
                continue;
            }
            float before = pen;
            pen += g.adv * rs;
            if (g.w == 0 || g.h == 0) {
                continue;
            }
            int qx = Math.round(before - g.ox * rs);
            int qy = Math.round(baselineY - (g.h - g.oy) * rs);
            int qw = Math.max(1, Math.round(g.w * rs));
            int qh = Math.max(1, Math.round(g.h * rs));
            graphics.blit(pipeline, MsdfFontRenderer.ATLAS_ID, qx, qy,
                    g.u, g.v, qw, qh, g.w, g.h, atlas, atlas, argb);
        }
    }

    private static MsdfFont load(ResourceManager resourceManager) {
        try (var reader = new InputStreamReader(
                resourceManager.open(METRICS_ID), StandardCharsets.UTF_8)) {
            return new MsdfFont(new Gson().fromJson(reader, AtlasData.class));
        } catch (Exception e) {
            throw new IllegalStateException("DarkNeon UI: cannot load MSDF font metrics", e);
        }
    }

    private static final class AtlasData {
        int atlas;
        int cell;
        float pxRange;
        float scale;
        int pad;
        Map<String, Glyph> glyphs = new HashMap<>();
    }

    private static final class Glyph {
        float adv;
        int w;
        int h;
        int u;
        int v;
        float ox;
        float oy;
    }
}
