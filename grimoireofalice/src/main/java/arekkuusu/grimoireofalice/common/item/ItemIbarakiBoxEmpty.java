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
package arekkuusu.grimoireofalice.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Fills up from a water or lava source, both give the same filled box.
 */
public class ItemIbarakiBoxEmpty extends Item {

	public ItemIbarakiBoxEmpty(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if(hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}
		BlockPos pos = hit.getBlockPos();
		if(!level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(hit.getDirection()), hit.getDirection(), stack)) {
			return InteractionResultHolder.fail(stack);
		}
		FluidState fluid = level.getFluidState(pos);
		if(fluid.isSource() && (fluid.is(FluidTags.WATER) || fluid.is(FluidTags.LAVA))) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
			player.playSound(SoundEvents.BUCKET_FILL, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
			ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.IBARAKI_BOX_FILLED.get()));
			return InteractionResultHolder.sidedSuccess(filled, level.isClientSide);
		}
		return InteractionResultHolder.fail(stack);
	}
}
