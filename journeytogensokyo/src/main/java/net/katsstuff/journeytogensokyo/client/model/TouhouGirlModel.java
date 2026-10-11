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
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The fairies, Rumia and Reimu, which 1.12.2 animated like ModelBiped: on the ground they walk, in the air they
 * float with their legs swaying, and their arms bob a little all the time.
 */
public abstract class TouhouGirlModel<T extends LivingEntity> extends EntityModel<T> {
    protected final ModelPart root;
    protected final ModelPart torso;
    protected final ModelPart head;
    protected final ModelPart rightArm;
    protected final ModelPart leftArm;
    protected final ModelPart rightLeg;
    protected final ModelPart leftLeg;
    private final float armSpread;

    /**
     * @param armSpread How far out the arms rest.
     */
    protected TouhouGirlModel(ModelPart root, ModelPart torso, ModelPart head, ModelPart rightArm, ModelPart leftArm,
                              ModelPart rightLeg, ModelPart leftLeg, float armSpread) {
        this.root = root;
        this.torso = torso;
        this.head = head;
        this.rightArm = rightArm;
        this.leftArm = leftArm;
        this.rightLeg = rightLeg;
        this.leftLeg = leftLeg;
        this.armSpread = armSpread;
    }

    public ModelPart rightArm() {
        return rightArm;
    }

    /** If the block below holds the point 0.2 blocks under the entity. */
    protected static boolean isCloseToGround(LivingEntity entity) {
        Level level = entity.level();
        BlockPos below = entity.blockPosition().below();
        VoxelShape shape = level.getBlockState(below).getCollisionShape(level, below);
        return !shape.isEmpty() && shape.bounds().move(below).contains(entity.position().subtract(0, 0.2, 0));
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                          float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean fallFlying = entity.getFallFlyingTicks() > 4;
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = fallFlying ? -Mth.PI / 4F : headPitch * Mth.DEG_TO_RAD;
        torso.yRot = 0F;
        float speed = 1F;
        if (fallFlying) {
            speed = (float) entity.getDeltaMovement().lengthSqr() / 0.2F;
            speed = speed * speed * speed;
        }
        speed = Math.max(1F, speed);
        rightArm.zRot = armSpread;
        leftArm.zRot = -armSpread;
        boolean closeToGround = isCloseToGround(entity);
        if (closeToGround) {
            rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 2F * limbSwingAmount * 0.5F / speed;
            leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2F * limbSwingAmount * 0.5F / speed;
            rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount / speed;
            leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount / speed;
            rightLeg.yRot = 0F;
            leftLeg.yRot = 0F;
            rightLeg.zRot = 0F;
            leftLeg.zRot = 0F;
        } else {
            rightArm.xRot = 0F;
            leftArm.xRot = 0F;
            rightLeg.xRot = -Mth.cos(age * 0.03F) * 0.1F + 0.12F;
            leftLeg.xRot = -Mth.cos(age * 0.03F) * 0.1F + 0.12F;
        }
        animateExtra(entity, closeToGround, age);
        if (riding) {
            rightArm.xRot += -Mth.PI / 5F;
            leftArm.xRot += -Mth.PI / 5F;
            rightLeg.xRot = -1.4137167F;
            rightLeg.yRot = Mth.PI / 10F;
            rightLeg.zRot = 0.07853982F;
            leftLeg.xRot = -1.4137167F;
            leftLeg.yRot = -Mth.PI / 10F;
            leftLeg.zRot = -0.07853982F;
        }
        if (attackTime > 0F) {
            animateSwing(entity);
        }
        rightArm.zRot += Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        leftArm.zRot -= Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        rightArm.xRot += Mth.sin(age * 0.067F) * 0.05F;
        leftArm.xRot -= Mth.sin(age * 0.067F) * 0.05F;
    }

    /** Anything else the model moves, like wings. */
    protected void animateExtra(T entity, boolean closeToGround, float age) {
    }

    private void animateSwing(T entity) {
        boolean left = entity.getMainArm() == HumanoidArm.LEFT;
        ModelPart arm = left ? leftArm : rightArm;
        torso.yRot = Mth.sin(Mth.sqrt(attackTime) * Mth.TWO_PI) * 0.2F;
        if (left) {
            torso.yRot *= -1F;
        }
        rightArm.z = Mth.sin(torso.yRot) * 5F;
        rightArm.x = -Mth.cos(torso.yRot) * 5F;
        leftArm.z = -Mth.sin(torso.yRot) * 5F;
        leftArm.x = Mth.cos(torso.yRot) * 5F;
        rightArm.yRot += torso.yRot;
        leftArm.yRot += torso.yRot;
        leftArm.xRot += torso.yRot;
        float swing = 1F - attackTime;
        swing = swing * swing;
        swing = swing * swing;
        swing = 1F - swing;
        float f2 = Mth.sin(swing * Mth.PI);
        float f3 = Mth.sin(attackTime * Mth.PI) * -(head.xRot - 0.7F) * 0.75F;
        arm.xRot = (float) (arm.xRot - (f2 * 1.2D + f3));
        arm.yRot += torso.yRot * 2F;
        arm.zRot += Mth.sin(attackTime * Mth.PI) * -0.4F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float red, float green,
                               float blue, float alpha) {
        root.render(pose, buffer, light, overlay, red, green, blue, alpha);
    }

    /** Rumia and Reimu: a torso holding the head and arms, and a skirt holding the legs. */
    public static class Simple<T extends LivingEntity> extends TouhouGirlModel<T> {

        public Simple(ModelPart root, float armSpread) {
            this(root, root.getChild("torso"), armSpread);
        }

        private Simple(ModelPart root, ModelPart torso, float armSpread) {
            super(root, torso, torso.getChild("head"), torso.getChild("arm_right"), torso.getChild("arm_left"),
                    torso.getChild("skirt_base").getChild("leg_right"), torso.getChild("skirt_base").getChild("leg_left"),
                    armSpread);
        }
    }
}
