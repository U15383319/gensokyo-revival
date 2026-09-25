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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Utsuho's boots. While the wearer holds something, the heat melts ice and snow and makes water steam.
 */
public class ItemNuclearBoots extends ItemBaseArmor {

	public ItemNuclearBoots(Item.Properties properties) {
		super(ModMaterials.Armor.WEAK_PAPER, ArmorItem.Type.BOOTS, "nuclear_boots", properties);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(!(level instanceof ServerLevel server) || player.tickCount % 20 != 0 || !isHoldingSomething(player)) {
			return;
		}
		BlockPos center = player.blockPosition();
		for(BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -4, -4), center.offset(4, 4, 4))) {
			BlockState state = level.getBlockState(pos);
			if(state.is(Blocks.WATER) && level.random.nextInt(10) == 0) {
				smoke(server, pos);
			} else if(state.is(BlockTags.ICE) && level.random.nextInt(5) == 0) {
				level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
				smoke(server, pos);
			} else if((state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)) && level.random.nextBoolean()) {
				level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
				smoke(server, pos);
			}
		}
	}

	/** 1.12.2 meant to check for the nuclear rod, but accepted any held item. */
	private static boolean isHoldingSomething(Player player) {
		return !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
	}

	private static void smoke(ServerLevel level, BlockPos pos) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY(), pos.getZ(), 8, 0D, 0D, 0D, 0D);
	}
}
