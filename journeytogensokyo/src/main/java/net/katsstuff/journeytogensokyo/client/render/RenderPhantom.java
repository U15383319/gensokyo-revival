/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.katsstuff.journeytogensokyo.entity.living.EntityPhantom;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * A white ball inside a bigger glow of the phantom's color, like 1.12.2 drew it, with no model around it.
 */
public class RenderPhantom extends EntityRenderer<EntityPhantom> {
    private static final int SEGMENTS = 12;
    private static final float SIZE = 0.3F;
    private static final float GLOW_SCALE = 1.4F;
    private static final float GLOW_ALPHA = 0.3F;

    public RenderPhantom(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5F;
    }

    @Override
    public void render(EntityPhantom phantom, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
                       int light) {
        super.render(phantom, yaw, partialTicks, pose, buffers, light);
        pose.pushPose();
        pose.translate(0, 0.2, 0);
        pose.scale(SIZE, SIZE, SIZE);
        sphere(pose, buffers.getBuffer(RenderType.debugQuads()), 1F, 1F, 1F, 1F);
        pose.scale(GLOW_SCALE, GLOW_SCALE, GLOW_SCALE);
        int color = EntityPhantom.formToColor(phantom.getForm());
        sphere(pose, buffers.getBuffer(RenderType.lightning()), (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F,
                (color & 255) / 255F, GLOW_ALPHA);
        pose.popPose();
    }

    /** A unit sphere out of quads. */
    private static void sphere(PoseStack pose, VertexConsumer buffer, float r, float g, float b, float a) {
        Matrix4f matrix = pose.last().pose();
        for (int lat = 0; lat < SEGMENTS; lat++) {
            float theta0 = Mth.PI * lat / SEGMENTS;
            float theta1 = Mth.PI * (lat + 1) / SEGMENTS;
            for (int lon = 0; lon < SEGMENTS; lon++) {
                float phi0 = Mth.TWO_PI * lon / SEGMENTS;
                float phi1 = Mth.TWO_PI * (lon + 1) / SEGMENTS;
                vertex(buffer, matrix, theta0, phi0, r, g, b, a);
                vertex(buffer, matrix, theta1, phi0, r, g, b, a);
                vertex(buffer, matrix, theta1, phi1, r, g, b, a);
                vertex(buffer, matrix, theta0, phi1, r, g, b, a);
            }
        }
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float theta, float phi, float r, float g,
                               float b, float a) {
        float sin = Mth.sin(theta);
        buffer.vertex(matrix, sin * Mth.cos(phi), Mth.cos(theta), sin * Mth.sin(phi)).color(r, g, b, a).endVertex();
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(EntityPhantom phantom) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
