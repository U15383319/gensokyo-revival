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

import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Seija's umbrella folds space: letting go of it takes the player to the looked at block, or 40 blocks ahead while
 * sneaking or looking at the sky.
 */
public class ItemGapFoldingUmbrella extends Item {

	private static final double RANGE = 40.0D;

	public ItemGapFoldingUmbrella(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(!(entity instanceof Player player)) {
			return;
		}
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(RANGE)), ClipContext.Block.OUTLINE,
				ClipContext.Fluid.NONE, player));
		BlockPos pos;
		if(hit.getType() == HitResult.Type.BLOCK && !player.isShiftKeyDown()) {
			pos = hit.getBlockPos().relative(hit.getDirection());
		} else {
			pos = BlockPos.containing(player.getX() + look.x * RANGE, player.getY() + 1 + look.y * RANGE, player.getZ() + look.z * RANGE);
		}
		if(isSafe(level, pos)) {
			if(player instanceof ServerPlayer serverPlayer) {
				serverPlayer.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			}
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
		}
		level.playSound(player, pos.getX(), pos.getY(), pos.getZ(), GrimoireSoundEvents.WARP.get(), SoundSource.PLAYERS, 0.2F,
				level.random.nextFloat() * 0.4F + 0.8F);
		player.getCooldowns().addCooldown(this, 30);
	}

	private static boolean isSafe(Level level, BlockPos pos) {
		if(pos.getY() < level.getMinBuildHeight()) {
			return false;
		}
		BlockState state = level.getBlockState(pos);
		return state.isAir() || !state.isFaceSturdy(level, pos, Direction.UP);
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
}
