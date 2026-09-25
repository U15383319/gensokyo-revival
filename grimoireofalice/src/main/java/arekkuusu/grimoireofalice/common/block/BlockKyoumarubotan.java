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
package arekkuusu.grimoireofalice.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Drops gold nuggets, or itself with silk touch, see its loot table.
 */
public class BlockKyoumarubotan extends BlockModBush {

	public BlockKyoumarubotan(BlockBehaviour.Properties properties) {
		super(Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D), properties);
	}
}
