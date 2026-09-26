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
package arekkuusu.grimoireofalice.client.render.tile;

import arekkuusu.grimoireofalice.client.render.AliceRenderTypes;
import arekkuusu.grimoireofalice.common.block.tile.TileMiniShrine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;

/**
 * The crafted item floats above the shrine in a burst of red beams, like the ender dragon's death.
 */
public class TileMiniShrineRenderer extends TileItemStackRenderer<TileMiniShrine> {

	private static final int BEAMS = 10;
	private static final float SIZE = 0.35F;
	private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0D) / 2.0D);

	public TileMiniShrineRenderer(BlockEntityRendererProvider.Context context) {
		super(context, 1.38F);
	}

	@Override
	public void render(TileMiniShrine tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		super.render(tile, partialTicks, pose, buffers, light, overlay);
		if(tile.getItemStack().isEmpty() || tile.getLevel() == null) {
			return;
		}
		float age = (tile.getLevel().getGameTime() + partialTicks) / 20F * 0.25F;
		RandomSource rand = RandomSource.create(432L);
		VertexConsumer buffer = buffers.getBuffer(AliceRenderTypes.rays());
		pose.pushPose();
		pose.translate(0.5, 1.5, 0.5);
		float min = SIZE * 0.5F;
		for(int i = 0; i < BEAMS; ++i) {
			pose.mulPose(Axis.XP.rotationDegrees(rand.nextFloat() * 360.0F));
			pose.mulPose(Axis.YP.rotationDegrees(rand.nextFloat() * 360.0F));
			pose.mulPose(Axis.ZP.rotationDegrees(rand.nextFloat() * 360.0F));
			pose.mulPose(Axis.XP.rotationDegrees(rand.nextFloat() * 360.0F));
			pose.mulPose(Axis.YP.rotationDegrees(rand.nextFloat() * 360.0F));
			pose.mulPose(Axis.ZP.rotationDegrees(rand.nextFloat() * 360.0F + age % 500 * 90.0F));
			float length = rand.nextFloat() * SIZE + min;
			float width = rand.nextFloat() * min + min * 0.5F;
			Matrix4f matrix = pose.last().pose();
			triangle(buffer, matrix, -HALF_SQRT_3 * width, length, -0.5F * width, HALF_SQRT_3 * width, length, -0.5F * width);
			triangle(buffer, matrix, HALF_SQRT_3 * width, length, -0.5F * width, 0, length, width);
			triangle(buffer, matrix, 0, length, width, -HALF_SQRT_3 * width, length, -0.5F * width);
		}
		pose.popPose();
	}

	/** From the red center to two white, invisible outer corners. */
	private static void triangle(VertexConsumer buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2) {
		buffer.vertex(matrix, 0, 0, 0).color(1F, 0F, 0F, 1F).endVertex();
		buffer.vertex(matrix, x1, y1, z1).color(1F, 1F, 1F, 0F).endVertex();
		buffer.vertex(matrix, x2, y2, z2).color(1F, 1F, 1F, 0F).endVertex();
	}
}
