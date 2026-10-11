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
import com.mojang.math.Axis;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.client.model.FairyModel;
import net.katsstuff.journeytogensokyo.client.model.JTGModelLayers;
import net.katsstuff.journeytogensokyo.entity.living.EntityFairy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Each of the four colors has its own model and texture. A fairy holding its flower holds it in its right hand.
 */
public class RenderFairy extends MobRenderer<EntityFairy, FairyModel> {
    private static final ResourceLocation[] TEXTURES = {
            JourneyToGensokyo.id("textures/entity/mob/fairy_red.png"),
            JourneyToGensokyo.id("textures/entity/mob/fairy_blue.png"),
            JourneyToGensokyo.id("textures/entity/mob/fairy_green.png"),
            JourneyToGensokyo.id("textures/entity/mob/fairy_yellow.png"),
    };

    private final FairyModel[] models;

    public RenderFairy(EntityRendererProvider.Context context) {
        super(context, new FairyModel(context.bakeLayer(JTGModelLayers.FAIRY_RED)), 0.5F);
        models = new FairyModel[]{
                model,
                new FairyModel(context.bakeLayer(JTGModelLayers.FAIRY_BLUE)),
                new FairyModel(context.bakeLayer(JTGModelLayers.FAIRY_GREEN)),
                new FairyModel(context.bakeLayer(JTGModelLayers.FAIRY_YELLOW)),
        };
        addLayer(new FlowerLayer(this));
    }

    @Override
    public void render(EntityFairy fairy, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
                       int light) {
        model = models[Math.floorMod(fairy.getForm(), models.length)];
        super.render(fairy, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityFairy fairy) {
        return TEXTURES[Math.floorMod(fairy.getForm(), TEXTURES.length)];
    }

    /** The flower, as a small block in the right hand. */
    private static class FlowerLayer extends RenderLayer<EntityFairy, FairyModel> {

        FlowerLayer(RenderLayerParent<EntityFairy, FairyModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, EntityFairy fairy, float limbSwing,
                           float limbSwingAmount, float partialTicks, float age, float headYaw, float headPitch) {
            if (!fairy.isHoldingFlower()) {
                return;
            }
            BlockState flower = Block.byItem(fairy.getLikedFlower().getItem()).defaultBlockState();
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(90F));
            pose.translate(-0.45F, -0.04F, -0.87F);
            pose.mulPose(Axis.XP.rotation(getParentModel().rightArm().xRot));
            pose.scale(0.4F, -0.4F, 0.4F);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(flower, pose, buffers, light,
                    OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
}
