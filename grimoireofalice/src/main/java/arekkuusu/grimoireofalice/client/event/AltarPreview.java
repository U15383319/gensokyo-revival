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
package arekkuusu.grimoireofalice.client.event;

import arekkuusu.grimoireofalice.common.block.AltarLayout;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Shows how to build the altar around a mini shrine, as see-through blue blocks, for 30 seconds. Parts already built
 * disappear, parts where something else is in the way are red: dig there, or move it.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class AltarPreview {

	private static final int DURATION = 30 * 20;
	private static final float ALPHA = 0.45F;
	private static final int WATER_COLOR = 0x3F76E4;
	/** See-through, from both sides. */
	private static final RenderType GHOST = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);

	private static final Map<BlockPos, Long> SHOWN = new HashMap<>();
	private static ClientLevel shownIn;

	private AltarPreview() {
	}

	public static void toggle(BlockPos shrine) {
		Minecraft mc = Minecraft.getInstance();
		if(mc.level == null || mc.player == null) {
			return;
		}
		if(shownIn != mc.level) {
			SHOWN.clear();
			shownIn = mc.level;
		}
		if(SHOWN.remove(shrine) != null) {
			mc.player.displayClientMessage(Component.translatable("grimoire.altar.preview_off").withStyle(ChatFormatting.GOLD), true);
		} else {
			SHOWN.put(shrine.immutable(), mc.level.getGameTime() + DURATION);
			mc.player.displayClientMessage(Component.translatable("grimoire.altar.preview_on").withStyle(ChatFormatting.GOLD), true);
		}
	}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if(event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || level == null || SHOWN.isEmpty()) {
			return;
		}
		if(level != shownIn) {
			SHOWN.clear();
			return;
		}
		PoseStack pose = event.getPoseStack();
		Vec3 camera = event.getCamera().getPosition();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
		VertexConsumer buffer = buffers.getBuffer(GHOST);
		List<AltarLayout.Part> parts = AltarLayout.parts();
		Iterator<Map.Entry<BlockPos, Long>> iterator = SHOWN.entrySet().iterator();
		while(iterator.hasNext()) {
			Map.Entry<BlockPos, Long> entry = iterator.next();
			BlockPos shrine = entry.getKey();
			if(level.getGameTime() > entry.getValue() || !level.getBlockState(shrine).is(ModBlocks.CRAFTING_ALTAR.get())) {
				iterator.remove();
				continue;
			}
			for(AltarLayout.Part part : parts) {
				BlockPos at = shrine.offset(part.offset());
				BlockState actual = level.getBlockState(at);
				if(part.isBuilt(actual)) {
					continue;
				}
				boolean blocked = !actual.isAir() && !actual.canBeReplaced();
				pose.pushPose();
				pose.translate(at.getX() - camera.x, at.getY() - camera.y, at.getZ() - camera.z);
				if(blocked) {
					// A bit bigger, so the block in the way shows red
					pose.translate(-0.01, -0.01, -0.01);
					pose.scale(1.02F, 1.02F, 1.02F);
				} else {
					pose.translate(0.02, 0.02, 0.02);
					pose.scale(0.96F, 0.96F, 0.96F);
				}
				if(part.isWater()) {
					renderWater(pose, buffer, blocked);
				} else {
					renderBlock(mc, pose, buffer, part.state(), blocked);
				}
				pose.popPose();
			}
		}
		buffers.endBatch(GHOST);
	}

	private static void renderBlock(Minecraft mc, PoseStack pose, VertexConsumer buffer, BlockState state, boolean blocked) {
		VertexConsumer ghost = new GhostVertexConsumer(buffer, blocked ? 1F : 0.6F, blocked ? 0.25F : 0.8F, blocked ? 0.25F : 1F, ALPHA);
		mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), ghost, state,
				mc.getBlockRenderer().getBlockModel(state), 1F, 1F, 1F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
				ModelData.EMPTY, null);
	}

	/** Water has no block model, so a cube with its texture. */
	private static void renderWater(PoseStack pose, VertexConsumer buffer, boolean blocked) {
		TextureAtlasSprite sprite = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper()
				.getParticleIcon(Blocks.WATER.defaultBlockState());
		float r = blocked ? 1F : (WATER_COLOR >> 16 & 0xFF) / 255F;
		float g = blocked ? 0.3F : (WATER_COLOR >> 8 & 0xFF) / 255F;
		float b = blocked ? 0.3F : (WATER_COLOR & 0xFF) / 255F;
		Matrix4f matrix = pose.last().pose();
		Matrix3f normal = pose.last().normal();
		for(Direction face : Direction.values()) {
			float[][] corners = corners(face);
			for(int i = 0; i < 4; i++) {
				float u = i == 1 || i == 2 ? sprite.getU1() : sprite.getU0();
				float v = i >= 2 ? sprite.getV1() : sprite.getV0();
				buffer.vertex(matrix, corners[i][0], corners[i][1], corners[i][2])
						.color(r, g, b, ALPHA)
						.uv(u, v)
						.overlayCoords(OverlayTexture.NO_OVERLAY)
						.uv2(LightTexture.FULL_BRIGHT)
						.normal(normal, face.getStepX(), face.getStepY(), face.getStepZ())
						.endVertex();
			}
		}
	}

	/** The corners of a face of the unit cube. */
	private static float[][] corners(Direction face) {
		return switch(face) {
			case DOWN -> new float[][]{{0, 0, 1}, {1, 0, 1}, {1, 0, 0}, {0, 0, 0}};
			case UP -> new float[][]{{0, 1, 0}, {1, 1, 0}, {1, 1, 1}, {0, 1, 1}};
			case NORTH -> new float[][]{{1, 1, 0}, {0, 1, 0}, {0, 0, 0}, {1, 0, 0}};
			case SOUTH -> new float[][]{{0, 1, 1}, {1, 1, 1}, {1, 0, 1}, {0, 0, 1}};
			case WEST -> new float[][]{{0, 1, 0}, {0, 1, 1}, {0, 0, 1}, {0, 0, 0}};
			case EAST -> new float[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 0}, {1, 0, 1}};
		};
	}

	/** Tints and fades everything drawn through it. */
	private record GhostVertexConsumer(VertexConsumer delegate, float red, float green, float blue, float alpha)
			implements VertexConsumer {

		@Override
		public VertexConsumer vertex(double x, double y, double z) {
			delegate.vertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer color(int r, int g, int b, int a) {
			delegate.color((int) (r * red), (int) (g * green), (int) (b * blue), (int) (a * alpha));
			return this;
		}

		@Override
		public VertexConsumer uv(float u, float v) {
			delegate.uv(u, v);
			return this;
		}

		@Override
		public VertexConsumer overlayCoords(int u, int v) {
			delegate.overlayCoords(u, v);
			return this;
		}

		@Override
		public VertexConsumer uv2(int u, int v) {
			delegate.uv2(u, v);
			return this;
		}

		@Override
		public VertexConsumer normal(float x, float y, float z) {
			delegate.normal(x, y, z);
			return this;
		}

		@Override
		public void endVertex() {
			delegate.endVertex();
		}

		@Override
		public void defaultColor(int r, int g, int b, int a) {
			delegate.defaultColor(r, g, b, a);
		}

		@Override
		public void unsetDefaultColor() {
			delegate.unsetDefaultColor();
		}
	}
}
