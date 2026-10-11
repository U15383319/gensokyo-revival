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
package net.katsstuff.journeytogensokyo.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.katsstuff.journeytogensokyo.entity.living.EntityBigBird;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The crow tengu and the hell raven: a head that looks around, a body that bobs, and two-part wings that flap. The
 * parts are named after the bird, like {@code tengu_body} and {@code raven_body}.
 */
public class BigBirdModel<T extends EntityBigBird> extends EntityModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart wingRight;
    private final ModelPart wingLeft;
    private final ModelPart wingRight2;
    private final ModelPart wingLeft2;

    public BigBirdModel(ModelPart root, String bird) {
        this.root = root;
        this.head = root.getChild(bird + "_head");
        this.body = root.getChild(bird + "_body");
        this.wingRight = body.getChild(bird + "_wing_right");
        this.wingLeft = body.getChild(bird + "_wing_left");
        this.wingRight2 = wingRight.getChild(bird + "_wing_right2");
        this.wingLeft2 = wingLeft.getChild(bird + "_wing_left2");
    }

    @Override
    public void setupAnim(T bird, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        body.xRot = (float) (Math.PI / 3F + Mth.cos(age * 0.1F) * 0.15F);
        wingRight.yRot = (float) (Mth.cos(age * 0.8F) * Math.PI * 0.25F);
        wingLeft.yRot = -wingRight.yRot;
        wingRight2.yRot = wingRight.yRot * 0.5F;
        wingLeft2.yRot = -wingRight.yRot * 0.5F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float red, float green,
                               float blue, float alpha) {
        root.render(pose, buffer, light, overlay, red, green, blue, alpha);
    }
}
