// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import io.github.teamgensouspark.kekkai.Kekkai;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

/**
 * Core shaders used to draw danmaku. The vertex format carries both colors and the per shot render properties, so
 * all danmaku of a render type can be drawn in one call.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DanmakuShaders {
    public static final VertexFormatElement ELEMENT_PARAMS =
            new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);

    /**
     * Position, edge color, local coordinates of the quad in [-1, 1], core color, and four render properties
     * (core size, core hardness, edge hardness, edge glow).
     */
    public static final VertexFormat DANMAKU = new VertexFormat(ImmutableMap.<String, VertexFormatElement>builder()
            .put("Position", DefaultVertexFormat.ELEMENT_POSITION)
            .put("Color", DefaultVertexFormat.ELEMENT_COLOR)
            .put("UV0", DefaultVertexFormat.ELEMENT_UV0)
            .put("CoreColor", DefaultVertexFormat.ELEMENT_COLOR)
            .put("Params", ELEMENT_PARAMS)
            .build());

    private static ShaderInstance glowShader;
    private static ShaderInstance texturedShader;

    private DanmakuShaders() {
    }

    public static ShaderInstance glow() {
        return glowShader;
    }

    public static ShaderInstance textured() {
        return texturedShader;
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), Kekkai.id("danmaku_glow"), DANMAKU),
                shader -> glowShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), Kekkai.id("danmaku_textured"), DANMAKU),
                shader -> texturedShader = shader);
    }
}
