// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.math.Quat;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * State shared by all form renderers during one frame. Positions handed to buffers are relative to the camera.
 */
public final class DanmakuRenderContext {
    private final Map<RenderType, BufferBuilder> builders = new IdentityHashMap<>();

    private float partialTick;
    private Vec3 cameraPos = Vec3.ZERO;
    private final Vector3f cameraUp = new Vector3f();
    private final Vector3f cameraLeft = new Vector3f();

    void begin(Camera camera, float partialTick) {
        this.partialTick = partialTick;
        this.cameraPos = camera.getPosition();
        this.cameraUp.set(camera.getUpVector());
        this.cameraLeft.set(camera.getLeftVector());
    }

    void end(PoseStack cameraPose) {
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.mulPoseMatrix(cameraPose.last().pose());
        RenderSystem.applyModelViewMatrix();

        for (Map.Entry<RenderType, BufferBuilder> entry : builders.entrySet()) {
            if (entry.getValue().building()) {
                entry.getKey().end(entry.getValue(), VertexSorting.DISTANCE_TO_ORIGIN);
            }
        }

        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    public float partialTick() {
        return partialTick;
    }

    /** Camera up in world space. */
    public Vector3f cameraUp() {
        return cameraUp;
    }

    /** Camera left in world space. */
    public Vector3f cameraLeft() {
        return cameraLeft;
    }

    /** The interpolated position of the danmaku, relative to the camera. */
    public Vector3f relativePos(Danmaku danmaku) {
        double x = danmaku.prevPos().x() + (danmaku.pos().x() - danmaku.prevPos().x()) * partialTick;
        double y = danmaku.prevPos().y() + (danmaku.pos().y() - danmaku.prevPos().y()) * partialTick;
        double z = danmaku.prevPos().z() + (danmaku.pos().z() - danmaku.prevPos().z()) * partialTick;
        return new Vector3f((float) (x - cameraPos.x), (float) (y - cameraPos.y), (float) (z - cameraPos.z));
    }

    public Quat orientation(Danmaku danmaku) {
        return danmaku.prevOrientation().equals(danmaku.orientation())
                ? danmaku.orientation()
                : danmaku.prevOrientation().slerp(danmaku.orientation(), partialTick);
    }

    /** A buffer for the render type, drawn after all danmaku are processed. */
    public BufferBuilder buffer(RenderType type) {
        BufferBuilder builder = builders.computeIfAbsent(type, t -> new BufferBuilder(t.bufferSize()));
        if (!builder.building()) {
            builder.begin(type.mode(), type.format());
        }
        return builder;
    }

    /**
     * Emits a quad in {@link DanmakuShaders#DANMAKU} format. The quad spans {@code center ± a ± b}, with local
     * coordinates going from -1 to 1 along a and b.
     */
    public static void quad(BufferBuilder bb, Vector3f center, Vector3f a, Vector3f b, int edgeColor, int alpha,
                            int coreColor, float p0, float p1, float p2, float p3) {
        vertex(bb, center.x - a.x - b.x, center.y - a.y - b.y, center.z - a.z - b.z, -1, -1,
                edgeColor, alpha, coreColor, p0, p1, p2, p3);
        vertex(bb, center.x + a.x - b.x, center.y + a.y - b.y, center.z + a.z - b.z, 1, -1,
                edgeColor, alpha, coreColor, p0, p1, p2, p3);
        vertex(bb, center.x + a.x + b.x, center.y + a.y + b.y, center.z + a.z + b.z, 1, 1,
                edgeColor, alpha, coreColor, p0, p1, p2, p3);
        vertex(bb, center.x - a.x + b.x, center.y - a.y + b.y, center.z - a.z + b.z, -1, 1,
                edgeColor, alpha, coreColor, p0, p1, p2, p3);
    }

    private static void vertex(BufferBuilder bb, float x, float y, float z, float u, float v, int edgeColor,
                               int alpha, int coreColor, float p0, float p1, float p2, float p3) {
        bb.vertex(x, y, z)
                .color((edgeColor >> 16) & 0xFF, (edgeColor >> 8) & 0xFF, edgeColor & 0xFF, alpha)
                .uv(u, v)
                .color((coreColor >> 16) & 0xFF, (coreColor >> 8) & 0xFF, coreColor & 0xFF, 255);
        bb.putFloat(0, p0);
        bb.putFloat(4, p1);
        bb.putFloat(8, p2);
        bb.putFloat(12, p3);
        bb.nextElement();
        bb.endVertex();
    }
}
