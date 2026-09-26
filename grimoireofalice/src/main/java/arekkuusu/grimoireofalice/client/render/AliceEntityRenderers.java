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
package arekkuusu.grimoireofalice.client.render;

import arekkuusu.grimoireofalice.client.render.model.AliceModelLayers;
import arekkuusu.grimoireofalice.client.render.model.PartsModel;
import arekkuusu.grimoireofalice.common.entity.EntityBarrier;
import arekkuusu.grimoireofalice.common.entity.EntityCameraSquare;
import arekkuusu.grimoireofalice.common.entity.EntityCursedDecoyDoll;
import arekkuusu.grimoireofalice.common.entity.EntityDragonJewel;
import arekkuusu.grimoireofalice.common.entity.EntityEllyScythe;
import arekkuusu.grimoireofalice.common.entity.EntityFierySword;
import arekkuusu.grimoireofalice.common.entity.EntityGap;
import arekkuusu.grimoireofalice.common.entity.EntityHakureiOrb;
import arekkuusu.grimoireofalice.common.entity.EntityIceBlock;
import arekkuusu.grimoireofalice.common.entity.EntityKinkakuJiCeiling;
import arekkuusu.grimoireofalice.common.entity.EntityMagicCircle;
import arekkuusu.grimoireofalice.common.entity.EntityMiracleCircle;
import arekkuusu.grimoireofalice.common.entity.EntityMiracleLantern;
import arekkuusu.grimoireofalice.common.entity.EntityNazrinPendulum;
import arekkuusu.grimoireofalice.common.entity.EntitySpiritualStrikeTalisman;
import arekkuusu.grimoireofalice.common.entity.EntityStopWatch;
import arekkuusu.grimoireofalice.common.entity.EntityUnzanFist;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The entity renderers of 1.12.2. Most draw a flat square, spun around in some way. Entities drawn without lighting in
 * 1.12.2 are full bright.
 */
public final class AliceEntityRenderers {

	private AliceEntityRenderers() {
	}

	public static ResourceLocation texture(String path) {
		return ResourceLocation.tryBuild(LibMod.MOD_ID, "textures/model/" + path + ".png");
	}

	private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;
	private static final int OVERLAY = OverlayTexture.NO_OVERLAY;

	/**
	 * Shared helpers: a flat square model, the camera angles and a smooth age.
	 */
	public abstract static class Base<T extends Entity> extends EntityRenderer<T> {

		protected final ResourceLocation texture;
		protected final PartsModel flat;

		protected Base(EntityRendererProvider.Context context, ResourceLocation texture) {
			super(context);
			this.texture = texture;
			this.flat = new PartsModel(context.bakeLayer(AliceModelLayers.FLAT));
		}

		@Override
		public ResourceLocation getTextureLocation(T entity) {
			return texture;
		}

		protected float cameraYaw() {
			return entityRenderDispatcher.camera.getYRot();
		}

		protected float cameraPitch() {
			return entityRenderDispatcher.camera.getXRot();
		}

		protected static float age(Entity entity, float partialTicks) {
			return entity.tickCount + partialTicks;
		}

		/** The up and down bobbing of floating things. */
		protected static float bob(float age) {
			return 0.05F * Mth.sin(age * 2 * Mth.DEG_TO_RAD);
		}
	}

	public static class Barrier extends Base<EntityBarrier> {

		public Barrier(EntityRendererProvider.Context context) {
			super(context, texture("entity/barrier"));
		}

		@Override
		public void render(EntityBarrier entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			float age = age(entity, partialTicks);
			float color = age * (Mth.PI * 5.6125F / 90F);
			pose.pushPose();
			pose.scale(2F, 2F, 2F);
			pose.mulPose(Axis.YP.rotationDegrees(90 - entity.getYRot()));
			pose.mulPose(Axis.ZP.rotationDegrees(entity.getXRot() + 90F));
			pose.mulPose(Axis.YP.rotationDegrees(age * 4F));
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(texture)), FULL_BRIGHT, OVERLAY,
					0.2F + 0.8F * Mth.sin(color), 0, 0, 0.9F);
			pose.popPose();
		}
	}

	public static class CameraSquare extends Base<EntityCameraSquare> {

		public CameraSquare(EntityRendererProvider.Context context) {
			super(context, texture("entity/camera_square"));
		}

		@Override
		public void render(EntityCameraSquare entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			float size = entity.getSize();
			pose.pushPose();
			pose.scale(size, size, size);
			pose.mulPose(Axis.YP.rotationDegrees(180F - cameraYaw() + 90));
			pose.mulPose(Axis.ZP.rotationDegrees(450F + 180F - cameraPitch()));
			pose.mulPose(Axis.YP.rotationDegrees(entity.getAngle()));
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class DecoyDoll extends EntityRenderer<EntityCursedDecoyDoll> {

		private static final ResourceLocation TEXTURE = texture("entity/doll");
		private final PartsModel model;

		public DecoyDoll(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.DOLL));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityCursedDecoyDoll entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityCursedDecoyDoll entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
						   int light) {
			pose.pushPose();
			pose.translate(-0.1, 0.7, -0.1);
			pose.mulPose(Axis.XP.rotationDegrees(180F));
			pose.mulPose(Axis.YP.rotationDegrees(entity.getYRot() - 180));
			model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class DragonJewel extends Base<EntityDragonJewel> {

		private final ItemRenderer itemRenderer;

		public DragonJewel(EntityRendererProvider.Context context) {
			super(context, texture("entity/magic_circle_0"));
			itemRenderer = context.getItemRenderer();
		}

		@Override
		public void render(EntityDragonJewel entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			float age = age(entity, partialTicks);
			pose.pushPose();
			pose.scale(2F, 2F, 2F);
			pose.mulPose(Axis.YP.rotationDegrees(age * 32F));
			itemRenderer.renderStatic(new ItemStack(ModItems.DRAGON_JEWEL.get()), ItemDisplayContext.GROUND, light, OVERLAY, pose,
					buffers, entity.level(), entity.getId());
			pose.popPose();

			pose.pushPose();
			pose.scale(2F, 2F, 2F);
			pose.mulPose(Axis.YP.rotationDegrees(180F - cameraYaw() + 90));
			pose.mulPose(Axis.ZP.rotationDegrees(180F - cameraPitch()));
			pose.mulPose(Axis.XP.rotationDegrees(-cameraPitch() - age * 16));
			pose.mulPose(Axis.ZP.rotationDegrees(450F));
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(texture)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class EllyScythe extends EntityRenderer<EntityEllyScythe> {

		private final ItemRenderer itemRenderer;

		public EllyScythe(EntityRendererProvider.Context context) {
			super(context);
			itemRenderer = context.getItemRenderer();
		}

		@Override
		public ResourceLocation getTextureLocation(EntityEllyScythe entity) {
			return texture("entity/white");
		}

		@Override
		public void render(EntityEllyScythe entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			pose.pushPose();
			pose.scale(4F, 4F, 4F);
			pose.mulPose(Axis.YP.rotationDegrees(180));
			pose.mulPose(Axis.XP.rotationDegrees(90));
			pose.mulPose(Axis.ZP.rotationDegrees(Base.age(entity, partialTicks) * 16F));
			itemRenderer.renderStatic(entity.getStack(), ItemDisplayContext.GROUND, light, OVERLAY, pose, buffers, entity.level(),
					entity.getId());
			pose.popPose();
		}
	}

	public static class FierySword extends EntityRenderer<EntityFierySword> {

		private static final ResourceLocation TEXTURE = texture("entity/fiery_sword");
		private final PartsModel model;

		public FierySword(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.FIERY_SWORD));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityFierySword entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityFierySword entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			pose.pushPose();
			pose.mulPose(Axis.YP.rotationDegrees(-entity.getViewYRot(partialTicks) - 180F));
			pose.mulPose(Axis.XP.rotationDegrees(-entity.getViewXRot(partialTicks) - 180F));
			// A solid core inside a red glow
			model.renderPart("base_trs", pose, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			model.renderPart("base", pose, buffers.getBuffer(AliceRenderTypes.additive(TEXTURE)), FULL_BRIGHT, OVERLAY, 1, 0, 0, 1);
			pose.popPose();
		}
	}

	public static class Gap extends Base<EntityGap> {

		private static final ResourceLocation COLOR = texture("entity/gap_color");

		public Gap(EntityRendererProvider.Context context) {
			super(context, texture("entity/gap"));
		}

		@Override
		public void render(EntityGap entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			pose.pushPose();
			pose.translate(0, 0.5, 0);
			pose.mulPose(Axis.XP.rotationDegrees(180F));
			pose.translate(0, bob(age(entity, partialTicks)), 0);
			pose.mulPose(Axis.YP.rotationDegrees(entity.getYRot() + 90));
			pose.mulPose(Axis.ZP.rotationDegrees(entity.getXRot() + 90F));
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OVERLAY, 1, 1, 1, 1);
			float[] color = entity.getColor() == DyeColor.WHITE ? new float[]{1, 1, 1} : entity.getColor().getTextureDiffuseColors();
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(COLOR)), FULL_BRIGHT, OVERLAY,
					color[0], color[1], color[2], 1);
			pose.popPose();
		}
	}

	public static class HakureiOrb extends Base<EntityHakureiOrb> {

		public HakureiOrb(EntityRendererProvider.Context context) {
			super(context, texture("entity/orb"));
		}

		@Override
		public void render(EntityHakureiOrb entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			float size = entity.getSize();
			pose.pushPose();
			pose.translate(0, entity.getBbHeight() / 2, 0);
			pose.scale(size, size, size);
			pose.mulPose(Axis.YP.rotationDegrees(270F - cameraYaw()));
			pose.mulPose(Axis.ZP.rotationDegrees(180F - cameraPitch()));
			pose.mulPose(Axis.XP.rotationDegrees(age(entity, partialTicks) * 8));
			pose.mulPose(Axis.ZP.rotationDegrees(450F));
			flat.renderToBuffer(pose, buffers.getBuffer(AliceRenderTypes.screen(texture)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	/**
	 * A see-through box of ice around the frozen creature.
	 */
	public static class IceBlock extends EntityRenderer<EntityIceBlock> {

		private static final ResourceLocation TEXTURE = ResourceLocation.tryParse("minecraft:textures/block/ice.png");
		private static final int[][] FACES = {{0, 1, 2, 3}, {3, 2, 5, 4}, {2, 1, 6, 5}, {1, 0, 7, 6}, {0, 3, 4, 7}, {4, 5, 6, 7}};
		private static final int[][] UV = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};

		public IceBlock(EntityRendererProvider.Context context) {
			super(context);
		}

		@Override
		public ResourceLocation getTextureLocation(EntityIceBlock entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityIceBlock box, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			float width = box.getIceBlockWidth() / 2.0F + 0.4F;
			float height = box.getIceBlockHeight();
			float[] px = {-width, width, width, -width, -width, width, width, -width};
			float[] py = {height, height, height, height, 0.0F, 0.0F, 0.0F, 0.0F};
			float[] pz = {width, width, -width, -width, -width, -width, width, width};
			VertexConsumer buffer = buffers.getBuffer(AliceRenderTypes.screen(TEXTURE));
			Matrix4f matrix = pose.last().pose();
			Matrix3f normal = pose.last().normal();
			for(int[] face : FACES) {
				for(int j = 0; j < 4; j++) {
					buffer.vertex(matrix, px[face[j]], py[face[j]], pz[face[j]]).color(1F, 1F, 1F, 1F).uv(UV[j][0], UV[j][1])
							.overlayCoords(OVERLAY).uv2(FULL_BRIGHT).normal(normal, 0, 1, 0).endVertex();
				}
			}
		}
	}

	public static class KinkakuJiCeiling extends EntityRenderer<EntityKinkakuJiCeiling> {

		private static final ResourceLocation TEXTURE = texture("entity/kinkaku_ji_ceiling");
		private final PartsModel model;

		public KinkakuJiCeiling(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.KINKAKU_JI_CEILING));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityKinkakuJiCeiling entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityKinkakuJiCeiling entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
						   int light) {
			pose.pushPose();
			pose.scale(2F, 1F, 2F);
			model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class MagicCircle extends Base<EntityMagicCircle> {

		public MagicCircle(EntityRendererProvider.Context context) {
			super(context, texture("entity/magic_circle_0"));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityMagicCircle circle) {
			return texture("entity/magic_circle_" + Mth.clamp(circle.getTexture(), 0, 5));
		}

		@Override
		public void render(EntityMagicCircle circle, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			float size = circle.getCircleSize() * 6.0F;
			pose.pushPose();
			pose.scale(size, size, size);
			pose.mulPose(Axis.YP.rotationDegrees(circle.getAnimationCount() * 5F));
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(circle))), light, OVERLAY,
					1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class MiracleCircle extends Base<EntityMiracleCircle> {

		public MiracleCircle(EntityRendererProvider.Context context) {
			super(context, texture("entity/miracle_circle"));
		}

		@Override
		public void render(EntityMiracleCircle entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			pose.pushPose();
			pose.mulPose(Axis.YP.rotationDegrees(90 - entity.getYRot()));
			pose.mulPose(Axis.ZP.rotationDegrees(entity.getXRot() + 90F));
			flat.renderToBuffer(pose, buffers.getBuffer(AliceRenderTypes.screen(texture)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class MiracleLantern extends EntityRenderer<EntityMiracleLantern> {

		private static final ResourceLocation TEXTURE = texture("entity/miracle_lantern");
		private final PartsModel model;

		public MiracleLantern(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.MIRACLE_LANTERN));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityMiracleLantern entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityMiracleLantern entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
						   int light) {
			pose.pushPose();
			pose.mulPose(Axis.YP.rotationDegrees(yaw));
			pose.mulPose(Axis.XP.rotationDegrees(Base.age(entity, partialTicks) * 8F));
			model.renderPart("inside", pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			model.renderPart("outside", pose, buffers.getBuffer(AliceRenderTypes.additive(TEXTURE)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 0.15F);
			pose.popPose();
		}
	}

	public static class NazrinPendulum extends EntityRenderer<EntityNazrinPendulum> {

		private static final ResourceLocation TEXTURE = texture("entity/nazrin_pendulum");
		private final PartsModel model;

		public NazrinPendulum(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.NAZRIN_PENDULUM));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityNazrinPendulum entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityNazrinPendulum entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
						   int light) {
			float age = Base.age(entity, partialTicks);
			pose.pushPose();
			pose.translate(0, Base.bob(age), 0);
			pose.scale(0.15F, 0.15F, 0.15F);
			pose.mulPose(Axis.XP.rotationDegrees(180F));
			pose.mulPose(Axis.YP.rotationDegrees(age * 8F));
			model.renderToBuffer(pose, buffers.getBuffer(AliceRenderTypes.screen(TEXTURE)), FULL_BRIGHT, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class Talisman extends Base<EntitySpiritualStrikeTalisman> {

		public Talisman(EntityRendererProvider.Context context) {
			super(context, texture("entity/talisman"));
		}

		@Override
		public void render(EntitySpiritualStrikeTalisman entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers,
						   int light) {
			float age = age(entity, partialTicks);
			pose.pushPose();
			pose.mulPose(Axis.XP.rotationDegrees(90F));
			pose.mulPose(Axis.ZP.rotationDegrees(15F));
			pose.mulPose(Axis.YP.rotationDegrees(age * 2F));
			pose.mulPose(Axis.ZP.rotationDegrees(age * 8F));
			flat.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class StopWatch extends EntityRenderer<EntityStopWatch> {

		private static final ResourceLocation TEXTURE = texture("entity/stop_watch");
		private final PartsModel model;

		public StopWatch(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.STOP_WATCH));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityStopWatch entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityStopWatch entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			pose.pushPose();
			pose.translate(0, 0.4, 0);
			pose.scale(0.15F, 0.15F, 0.15F);
			pose.mulPose(Axis.XP.rotationDegrees(180F));
			pose.mulPose(Axis.YP.rotationDegrees(Base.age(entity, partialTicks) * 8F));
			model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OVERLAY, 1, 1, 1, 1);
			pose.popPose();
		}
	}

	public static class UnzanFist extends EntityRenderer<EntityUnzanFist> {

		private static final ResourceLocation TEXTURE = texture("entity/unzan_fist");
		private final PartsModel model;

		public UnzanFist(EntityRendererProvider.Context context) {
			super(context);
			model = new PartsModel(context.bakeLayer(AliceModelLayers.UNZAN_FIST));
		}

		@Override
		public ResourceLocation getTextureLocation(EntityUnzanFist entity) {
			return TEXTURE;
		}

		@Override
		public void render(EntityUnzanFist entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
			pose.pushPose();
			pose.translate(0, entity.getBbHeight() / 2, 0);
			pose.scale(3, 3, 3);
			pose.mulPose(Axis.YP.rotationDegrees(entity.getViewYRot(partialTicks) - 180));
			pose.mulPose(Axis.XP.rotationDegrees(entity.getViewXRot(partialTicks)));
			model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light, OVERLAY, 1, 1, 1, 0.9F);
			pose.popPose();
		}
	}
}
