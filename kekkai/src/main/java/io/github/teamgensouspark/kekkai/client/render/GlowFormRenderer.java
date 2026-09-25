// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import org.joml.Vector3f;

/**
 * Draws a danmaku as a glowing sphere or ellipsoid: a solid core fading into a bright edge, like DanmakuCore's fancy
 * sphere shader. Uses a camera facing quad, with the sphere shading computed in the fragment shader.
 *
 * <p>Render properties: {@code coreSize}, {@code coreHardness}, {@code edgeHardness}, {@code edgeGlow}.
 */
public class GlowFormRenderer implements FormRenderer {
    public static final String CORE_SIZE = "coreSize";
    public static final String CORE_HARDNESS = "coreHardness";
    public static final String EDGE_HARDNESS = "edgeHardness";
    public static final String EDGE_GLOW = "edgeGlow";

    private final float coreSize;
    private final float coreHardness;
    private final float edgeHardness;
    private final float edgeGlow;

    public GlowFormRenderer() {
        this(1.1F, 2.5F, 3F, 3F);
    }

    public GlowFormRenderer(float coreSize, float coreHardness, float edgeHardness, float edgeGlow) {
        this.coreSize = coreSize;
        this.coreHardness = coreHardness;
        this.edgeHardness = edgeHardness;
        this.edgeGlow = edgeGlow;
    }

    @Override
    public void render(Danmaku danmaku, DanmakuRenderContext ctx) {
        ShotData shot = danmaku.shot();
        BufferBuilder bb = ctx.buffer(DanmakuRenderTypes.GLOW);
        Vector3f center = ctx.relativePos(danmaku);

        float width = Math.max(shot.sizeX(), shot.sizeY()) / 2F;
        float length = shot.sizeZ() / 2F;

        Vector3f a = null;
        Vector3f b = null;
        if (length > width) {
            // Stretched along the direction of travel, and turned to face the camera as much as possible
            Vector3f axis = ctx.orientation(danmaku).rotate(Vector3.FORWARD).toVector3f();
            Vector3f toCamera = new Vector3f(center).negate().normalize();
            Vector3f side = new Vector3f(axis).cross(toCamera);
            // |side| is the sine of the angle to the view direction, so length * |side| is how long it looks
            float sin = side.length();
            if (length * sin > width) {
                a = axis.mul(length);
                b = side.div(sin).mul(width);
            }
        }
        if (a == null) {
            // Round, or stretched but seen end on
            a = new Vector3f(ctx.cameraLeft()).mul(width);
            b = new Vector3f(ctx.cameraUp()).mul(width);
        }

        DanmakuRenderContext.quad(bb, center, a, b, shot.edgeColor(), 255, shot.coreColor(),
                shot.getRenderProperty(CORE_SIZE, coreSize),
                shot.getRenderProperty(CORE_HARDNESS, coreHardness),
                shot.getRenderProperty(EDGE_HARDNESS, edgeHardness),
                shot.getRenderProperty(EDGE_GLOW, edgeGlow));
    }
}
