// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Draws score, power, life and bomb items as camera facing sprites.
 */
public class FallingDataRenderer extends EntityRenderer<FallingDataEntity> {
    private static final float SIZE = 0.35F;

    public FallingDataRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FallingDataEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        pose.translate(0, entity.getBbHeight() / 2, 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(entity)));
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        vertex(consumer, matrix, normal, -SIZE, -SIZE, 0, 1);
        vertex(consumer, matrix, normal, SIZE, -SIZE, 1, 1);
        vertex(consumer, matrix, normal, SIZE, SIZE, 1, 0);
        vertex(consumer, matrix, normal, -SIZE, SIZE, 0, 0);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, packedLight);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, float x, float y, float u,
                               float v) {
        consumer.vertex(matrix, x, y, 0)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(normal, 0, 1, 0)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(FallingDataEntity entity) {
        return entity.getDataType().texture();
    }
}
