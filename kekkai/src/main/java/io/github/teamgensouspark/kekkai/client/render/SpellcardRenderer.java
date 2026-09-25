// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Draws a declared spellcard as its item, spinning where it was declared.
 */
public class SpellcardRenderer extends EntityRenderer<EntitySpellcard> {
    private final ItemRenderer itemRenderer;

    public SpellcardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(EntitySpellcard entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        Spellcard type = entity.getSpellcardType();
        if (type != null) {
            pose.pushPose();
            pose.scale(1.5F, 1.5F, 1.5F);
            pose.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTick) * 20F));
            pose.mulPose(Axis.ZP.rotationDegrees(30F));
            itemRenderer.renderStatic(ItemSpellcard.createStack(type), ItemDisplayContext.GROUND, packedLight,
                    OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), entity.getId());
            pose.popPose();
        }
        super.render(entity, yaw, partialTick, pose, buffers, packedLight);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(EntitySpellcard entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
