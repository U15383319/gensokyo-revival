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

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BlockShroom extends BlockModBush {

	private final DyeColor color;

	public BlockShroom(DyeColor color, BlockBehaviour.Properties properties) {
		super(Block.box(5.0D, 0.0D, 5.0D, 11.0D, 6.0D, 11.0D), properties);
		this.color = color;
	}

	public DyeColor getColor() {
		return color;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
		level.addParticle(ParticleTypes.EFFECT, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0D, 1.0D, 0.0D);
	}
}
