// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * Render types for danmaku. Extends {@link RenderType} only to reach its protected state shards.
 */
public final class DanmakuRenderTypes extends RenderType {
    private static final int BUFFER_SIZE = 1 << 18;

    /** Glowing spheres and ellipsoids. Translucent, sorted, and not writing depth. */
    public static final RenderType GLOW = create(
            "kekkai_danmaku_glow",
            DanmakuShaders.DANMAKU,
            VertexFormat.Mode.QUADS,
            BUFFER_SIZE,
            false,
            true,
            CompositeState.builder()
                    .setShaderState(new ShaderStateShard(DanmakuShaders::glow))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));

    private static final Function<ResourceLocation, RenderType> TEXTURED = Util.memoize(texture -> create(
            "kekkai_danmaku_textured",
            DanmakuShaders.DANMAKU,
            VertexFormat.Mode.QUADS,
            BUFFER_SIZE,
            false,
            true,
            CompositeState.builder()
                    .setShaderState(new ShaderStateShard(DanmakuShaders::textured))
                    .setTextureState(new TextureStateShard(texture, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .createCompositeState(false)));

    private DanmakuRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                               boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
    }

    /** Colorized textured cards, like talismans. */
    public static RenderType textured(ResourceLocation texture) {
        return TEXTURED.apply(texture);
    }
}
