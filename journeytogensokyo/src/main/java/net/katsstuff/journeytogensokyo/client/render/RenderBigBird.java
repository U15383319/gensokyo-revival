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

import net.katsstuff.journeytogensokyo.client.model.BigBirdModel;
import net.katsstuff.journeytogensokyo.entity.living.EntityBigBird;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** The crow tengu and the hell raven. */
public class RenderBigBird<T extends EntityBigBird> extends MobRenderer<T, BigBirdModel<T>> {
    private final ResourceLocation texture;

    public RenderBigBird(EntityRendererProvider.Context context, ModelLayerLocation layer, String bird,
                         ResourceLocation texture) {
        super(context, new BigBirdModel<>(context.bakeLayer(layer), bird), 0.5F);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T bird) {
        return texture;
    }
}
