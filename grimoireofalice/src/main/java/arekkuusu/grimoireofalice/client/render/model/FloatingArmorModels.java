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

import arekkuusu.grimoireofalice.common.item.ItemBaseArmor;
import arekkuusu.grimoireofalice.common.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The armor models of 1.12.2 that drew themselves instead of following a part of the wearer: they float, bob and
 * spin. The transformations are the old GL calls.
 */
public final class FloatingArmorModels {

	private FloatingArmorModels() {
	}

	/**
	 * One of Kokoro's masks, worn on the side of the head. It turns with the head and bobs a little.
	 */
	public static class Mask extends AliceArmorModel {

		private final ModelPart mask;
		private final float restX;

		public Mask(ModelPart root) {
			super(root);
			mask = root.getChild("mask");
			restX = mask.xRot;
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			if(!head.visible) {
				return;
			}
			mask.yRot = head.yRot;
			mask.xRot = wearer != null && wearer.getFallFlyingTicks() > 4 ? -Mth.HALF_PI / 2 : restX;
			mask.y = crouching ? 1.0F : 0.0F;
			pose.pushPose();
			pose.translate(0, bob(), 0.05F * Mth.cos(age * 2 * Mth.DEG_TO_RAD));
			pose.mulPose(Axis.YP.rotationDegrees(45));
			if(crouching) {
				pose.translate(0.0F, 0.2F, 0.0F);
			}
			pose.scale(1.5F, 1.5F, 1.5F);
			mask.render(pose, buffer, light, overlay, r, g, b, a);
			pose.popPose();
		}
	}

	/**
	 * All of Kokoro's masks, circling around her head. Anyone else only gets a single mask, like the mask of hope.
	 */
	public static class KokoroMasks extends AliceArmorModel {

		private final List<ModelPart> circling;
		private final ModelPart front;

		public KokoroMasks(ModelPart root) {
			super(root);
			circling = List.of(root.getChild("mask1"), root.getChild("mask2"), root.getChild("mask3"), root.getChild("mask4"),
					root.getChild("mask5"), root.getChild("mask6"), root.getChild("mask7"), root.getChild("mask8"));
			front = root.getChild("mask9");
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			if(!head.visible) {
				return;
			}
			pose.pushPose();
			pose.scale(0.7F, 0.7F, 0.7F);
			pose.translate(0, bob(), 0);
			pose.pushPose();
			pose.mulPose(Axis.YP.rotationDegrees(age * 5));
			circling.forEach(mask -> mask.render(pose, buffer, light, overlay, r, g, b, a));
			pose.popPose();
			front.render(pose, buffer, light, overlay, r, g, b, a);
			pose.popPose();
		}
	}

	/**
	 * Satori's third eye, floating in front of the chest.
	 */
	public static class ThirdEye extends AliceArmorModel {

		private final ModelPart eye;

		public ThirdEye(ModelPart root) {
			super(root);
			eye = root.getChild("eye");
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			if(!body.visible) {
				return;
			}
			pose.pushPose();
			pose.translate(0, bob(), 0);
			if(crouching) {
				pose.translate(0.0F, 0.2F, 0.0F);
			}
			pose.scale(1.2F, 1.2F, 1.2F);
			eye.render(pose, buffer, light, overlay, r, g, b, a);
			pose.popPose();
		}
	}

	/**
	 * Unzan floats behind Ichirin. Its fists come out when she holds a ring in that hand.
	 */
	public static class Unzan extends AliceArmorModel {

		private static final ResourceLocation TEXTURE = ResourceLocation.tryParse(ItemBaseArmor.armorTexture("ichirin_unzan"));
		private final ModelPart cloud;
		private final List<ModelPart> squares;
		private final ModelPart jewel;
		private final ModelPart fistRight;
		private final ModelPart fistLeft;

		public Unzan(ModelPart root) {
			super(root);
			cloud = root.getChild("custom_head");
			squares = List.of(root.getChild("square1"), root.getChild("square2"), root.getChild("square3"), root.getChild("square4"),
					root.getChild("square5"), root.getChild("square6"), root.getChild("square7"), root.getChild("square8"),
					root.getChild("square9"), root.getChild("square10"));
			jewel = root.getChild("jewel");
			fistRight = root.getChild("fist_right");
			fistLeft = root.getChild("fist_left");
		}

		private boolean holdsRing(LivingEntity entity, boolean right) {
			ItemStack held = right == (entity.getMainArm() == HumanoidArm.RIGHT)
					? entity.getMainHandItem() : entity.getOffhandItem();
			return held.is(ModItems.ICHIRIN_RING.get());
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			if(!body.visible) {
				return;
			}
			// The fists swing like arms
			fistRight.setPos(-5.0F, fistRight.y, 0.0F);
			fistLeft.setPos(5.0F, fistLeft.y, 0.0F);
			fistRight.xRot = rightArm.xRot + Mth.sin(age * 0.067F) * 0.05F;
			fistLeft.xRot = leftArm.xRot - Mth.sin(age * 0.067F) * 0.05F;
			fistRight.yRot = rightArm.yRot;
			fistLeft.yRot = leftArm.yRot;
			fistRight.zRot = Mth.cos(age * 0.09F) * 0.05F + 0.05F;
			fistLeft.zRot = -(Mth.cos(age * 0.09F) * 0.05F + 0.05F);
			jewel.xRot = crouching ? 0.5F : 0.0F;
			jewel.yRot = body.yRot;

			pose.pushPose();
			if(crouching) {
				pose.translate(0.0F, 0.2F, 0.0F);
			}
			jewel.render(pose, buffer, light, overlay, r, g, b, a);
			if(wearer != null && holdsRing(wearer, true)) {
				renderFist(fistRight, pose, buffer, light, overlay, r, g, b, a);
			}
			if(wearer != null && holdsRing(wearer, false)) {
				renderFist(fistLeft, pose, buffer, light, overlay, r, g, b, a);
			}
			pose.popPose();

			// The see-through cloud comes last: asking for another buffer ends the one of the armor
			VertexConsumer translucent = Minecraft.getInstance().renderBuffers().bufferSource()
					.getBuffer(RenderType.entityTranslucent(TEXTURE));
			pose.pushPose();
			pose.translate(0, bob(), 0);
			// 1.12.2 drew the cloud at a scale of 0.05 instead of 1/16
			pose.scale(0.8F, 0.8F, 0.8F);
			cloud.render(pose, translucent, light, overlay, r, g, b, 0.95F);
			for(int i = 0; i < squares.size(); i++) {
				// The two big front squares were less see-through than the rest
				float alpha = i == 0 || i == 7 ? 0.9F : 0.8F;
				squares.get(i).render(pose, translucent, light, overlay, r, g, b, alpha);
			}
			pose.popPose();
		}

		private static void renderFist(ModelPart fist, PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g,
									   float b, float a) {
			pose.pushPose();
			pose.translate(fist.x / 16F, fist.y / 16F, fist.z / 16F);
			pose.scale(2.5F, 2.5F, 2.5F);
			pose.translate(-fist.x / 16F, -fist.y / 16F, -fist.z / 16F);
			fist.render(pose, buffer, light, overlay, r, g, b, a);
			pose.popPose();
		}
	}
}
