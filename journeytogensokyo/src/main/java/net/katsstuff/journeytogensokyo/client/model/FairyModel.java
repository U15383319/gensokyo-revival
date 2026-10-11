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

import net.katsstuff.journeytogensokyo.entity.living.EntityFairy;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The four fairy models share their parts, the green one has no ribbon. Their wings beat fast in the air. */
public class FairyModel extends TouhouGirlModel<EntityFairy> {
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public FairyModel(ModelPart root) {
        this(root, root.getChild("body"));
    }

    private FairyModel(ModelPart root, ModelPart body) {
        super(root, body, body.getChild("head"), body.getChild("right_arm"), body.getChild("left_arm"),
                body.getChild("right_leg"), body.getChild("left_leg"), 0.5061454830783556F);
        this.rightWing = body.getChild("right_wing");
        this.leftWing = body.getChild("left_wing");
    }

    @Override
    protected void animateExtra(EntityFairy fairy, boolean closeToGround, float age) {
        if (closeToGround) {
            rightWing.yRot = -Mth.cos(age * 0.09F) * 0.1F - Mth.PI / 4F;
            leftWing.yRot = Mth.cos(age * 0.09F) * 0.1F + Mth.PI / 4F;
        } else {
            rightWing.yRot = -Mth.cos(age * 0.9F) * 0.6F - Mth.PI / 4F;
            leftWing.yRot = Mth.cos(age * 0.9F) * 0.6F + Mth.PI / 4F;
        }
    }
}
