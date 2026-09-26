/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An armor model from 1.12.2. The pose of the parts comes from the wearer's model, like before. Models that move on
 * their own override {@link #renderToBuffer}, with the wearer and its age from {@link #prepare}.
 */
public class AliceArmorModel extends HumanoidModel<LivingEntity> {

	protected final ModelPart root;
	@Nullable
	protected LivingEntity wearer;
	protected ItemStack stack = ItemStack.EMPTY;
	protected float age;

	public AliceArmorModel(ModelPart root) {
		super(root);
		this.root = root;
	}

	/** Called before each render, with what the model is rendered for. */
	public void prepare(LivingEntity wearer, ItemStack stack) {
		this.wearer = wearer;
		this.stack = stack;
		this.age = wearer.tickCount + Minecraft.getInstance().getFrameTime();
	}

	/** The up and down bobbing of 1.12.2's floating models. */
	protected float bob() {
		return 0.05F * Mth.sin(age * 2 * Mth.DEG_TO_RAD);
	}

	@Override
	public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
		super.renderToBuffer(pose, buffer, light, overlay, r, g, b, a);
	}

	/**
	 * Shinmyoumaru's bowl sits tilted back on the head.
	 */
	public static class Tilted extends AliceArmorModel {

		public Tilted(ModelPart root) {
			super(root);
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			head.xRot -= 25 * Mth.DEG_TO_RAD;
			super.renderToBuffer(pose, buffer, light, overlay, r, g, b, a);
			head.xRot += 25 * Mth.DEG_TO_RAD;
		}
	}

	/**
	 * Utsuho's wings flap while she is in the air.
	 */
	public static class Wings extends AliceArmorModel {

		private final ModelPart wingRight;
		private final ModelPart wingLeft;
		private final float restRight;
		private final float restLeft;

		public Wings(ModelPart root) {
			super(root);
			wingRight = body.getChild("wing_right");
			wingLeft = body.getChild("wing_left");
			restRight = wingRight.yRot;
			restLeft = wingLeft.yRot;
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			if(wearer != null && !wearer.onGround()) {
				wingRight.yRot = 0.1F - (float) (Mth.cos(age * 0.1F) * Math.PI * 0.0425);
				wingLeft.yRot = -wingRight.yRot;
			} else {
				wingRight.yRot = restRight;
				wingLeft.yRot = restLeft;
			}
			super.renderToBuffer(pose, buffer, light, overlay, r, g, b, a);
		}
	}
}
