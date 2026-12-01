package com.darkneon.ui.client;

import com.darkneon.ui.mixin.RenderPipelinesAccessor;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class MsdfFontRenderer {

    public static final Identifier ATLAS_ID =
            Identifier.fromNamespaceAndPath("darkneonui", "textures/font/msdf_atlas.png");

    private static final RenderPipeline.Snippet MATRICES_SNIPPET = RenderPipeline.builder()
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .buildSnippet();

    public static final RenderPipeline MSDF_TEXT = RenderPipeline.builder(MATRICES_SNIPPET)
            .withLocation("pipeline/darkneon_msdf_text")
            .withVertexShader(Identifier.fromNamespaceAndPath("darkneonui", "msdf_text"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("darkneonui", "msdf_text"))
            .withShaderDefine("PX_RANGE", 4.0F)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .build();

    private static boolean registered;

    private MsdfFontRenderer() {
    }

    public static synchronized void registerPipeline() {
        if (!registered) {
            RenderPipelinesAccessor.darkneon$register(MSDF_TEXT);
            registered = true;
        }
    }
}
