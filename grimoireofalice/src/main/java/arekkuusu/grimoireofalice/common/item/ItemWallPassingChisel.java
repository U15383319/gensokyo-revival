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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Seiga's chisel. Used on a wall, it takes the player through to the other side, up to 50 blocks.
 */
public class ItemWallPassingChisel extends Item {

	public ItemWallPassingChisel(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		Level level = context.getLevel();
		if(player == null) {
			return InteractionResult.PASS;
		}
		BlockPos travel = travelBlockPos(level, player, context.getClickedPos(), context.getClickedFace());
		if(travel != null && isSafePos(level, travel.above())) {
			if(player instanceof ServerPlayer serverPlayer) {
				serverPlayer.teleportTo(travel.getX() + 0.5, travel.getY(), travel.getZ() + 0.5);
				context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
			}
			level.playSound(player, travel.getX(), travel.getY(), travel.getZ(), GrimoireSoundEvents.WARP.get(), SoundSource.PLAYERS,
					0.2F, level.random.nextFloat() * 0.4F + 0.8F);
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		return InteractionResult.PASS;
	}

	/**
	 * Goes through the wall, away from the used face, until it finds air.
	 */
	@Nullable
	private static BlockPos travelBlockPos(Level level, Player player, BlockPos pos, Direction face) {
		Direction facing = face.getOpposite();
		BlockPos tried = pos;
		for(int i = 0; i < 50; i++) {
			BlockState state = level.getBlockState(tried);
			if(state.getDestroySpeed(level, tried) < 0 || !state.canEntityDestroy(level, tried, player)) {
				return null;
			}
			if(isSafePos(level, tried)) {
				// Keep the player from suffocating or ending up in odd places
				if(facing == Direction.DOWN) {
					if(!isSafePos(level, tried.relative(facing))) {
						return null;
					}
					tried = tried.relative(facing);
				} else if(facing != Direction.UP && isSafePos(level, tried.below())) {
					tried = tried.below();
				}
				return tried;
			}
			tried = tried.relative(facing);
		}
		return null;
	}

	private static boolean isSafePos(Level level, BlockPos pos) {
		return level.getBlockState(pos).isAir();
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
