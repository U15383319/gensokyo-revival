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
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Murasa's dipper. It soaks up a whole body of water like a sponge, mending itself, or pours water while sneaking.
 */
public class ItemGhostDipper extends Item {

	public ItemGhostDipper(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if(hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}
		if(!player.isShiftKeyDown()) {
			BlockPos pos = hit.getBlockPos();
			if(absorb(level, pos)) {
				level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
				if(stack.isDamaged()) {
					stack.setDamageValue(stack.getDamageValue() - 1);
				}
				player.startUsingItem(hand);
				return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
			}
		} else {
			BlockPos pos = hit.getBlockPos();
			BlockState hitState = level.getBlockState(pos);
			BlockPos target = hitState.canBeReplaced() && hit.getDirection() == Direction.UP ? pos : pos.relative(hit.getDirection());
			if(player.mayUseItemAt(target, hit.getDirection(), stack)) {
				BlockState state = level.getBlockState(target);
				boolean solid = state.isSolid();
				boolean replaceable = state.canBeReplaced();
				if(state.isAir() || !solid || replaceable) {
					if(level.dimensionType().ultraWarm()) {
						level.playSound(null, target, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
								2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
						for(int k = 0; k < 8; ++k) {
							level.addParticle(ParticleTypes.LARGE_SMOKE, target.getX() + level.random.nextDouble(),
									target.getY() + level.random.nextDouble(), target.getZ() + level.random.nextDouble(), 0, 0, 0);
						}
					} else {
						if(!level.isClientSide && (solid || replaceable) && state.getFluidState().isEmpty()) {
							level.destroyBlock(target, true);
						}
						level.playSound(null, target, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
						level.setBlock(target, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
						stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
						player.startUsingItem(hand);
						return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
					}
				}
			}
		}
		return InteractionResultHolder.fail(stack);
	}

	/** Like a sponge: up to 64 water blocks, at most 6 blocks away. */
	private static boolean absorb(Level level, BlockPos start) {
		Queue<BlockPos> queue = new ArrayDeque<>();
		Queue<Integer> depths = new ArrayDeque<>();
		queue.add(start);
		depths.add(0);
		int changed = 0;
		while(!queue.isEmpty() && changed <= 64) {
			BlockPos pos = queue.poll();
			int depth = depths.poll();
			for(Direction direction : Direction.values()) {
				BlockPos offset = pos.relative(direction);
				if(level.getFluidState(offset).is(FluidTags.WATER)) {
					++changed;
					// The client only needs to know if anything changed
					if(!level.isClientSide) {
						level.setBlock(offset, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
						if(depth < 6) {
							queue.add(offset);
							depths.add(depth + 1);
						}
					} else {
						return true;
					}
				}
			}
		}
		return changed > 0;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 2000;
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
