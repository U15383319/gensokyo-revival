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
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.TierSortingRegistry;

/**
 * An all-in-one tool that lasts forever: a pickaxe, axe, shovel and sword, which never takes damage from mining.
 */
public class ItemBudahBoul extends DiggerItem {

	public ItemBudahBoul(Tier tier, Item.Properties properties) {
		super(4.0F, -2.8F, tier, BlockTags.MINEABLE_WITH_PICKAXE, properties);
	}

	private static boolean isEffective(BlockState state) {
		return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
				|| state.is(BlockTags.MINEABLE_WITH_AXE)
				|| state.is(BlockTags.MINEABLE_WITH_SHOVEL)
				|| state.is(BlockTags.MINEABLE_WITH_HOE);
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
		return state.is(Blocks.COBWEB) || isEffective(state) && TierSortingRegistry.isCorrectTierForDrops(getTier(), state);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		if(state.is(Blocks.COBWEB)) {
			return 20.0F;
		} else if(isEffective(state)) {
			return speed;
		} else if(state.is(BlockTags.SWORD_EFFICIENT)) {
			return 1.5F;
		}
		return 1.0F;
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
		return true;
	}
}
