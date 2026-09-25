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

import arekkuusu.grimoireofalice.common.block.tile.TileInventoryBase;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Shows the held item slowly spinning above the block.
 */
public class TileItemStackRenderer<T extends TileInventoryBase> implements BlockEntityRenderer<T> {

	private final ItemRenderer itemRenderer;
	private final float height;

	public TileItemStackRenderer(BlockEntityRendererProvider.Context context, float height) {
		this.itemRenderer = context.getItemRenderer();
		this.height = height;
	}

	@Override
	public void render(T tile, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		ItemStack stack = tile.getItemStack();
		if(stack.isEmpty() || tile.getLevel() == null) {
			return;
		}
		float time = tile.getLevel().getGameTime() + partialTicks;
		pose.pushPose();
		pose.translate(0.5, height + (stack.getItem() instanceof BlockItem ? 0.02 : 0.12), 0.5);
		pose.mulPose(Axis.YP.rotationDegrees(time * 2.5F % 360F));
		itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, light, overlay, pose, buffers, tile.getLevel(), 0);
		pose.popPose();
	}
}
