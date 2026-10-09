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
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A way to build the mini shrine's altar that works, shown in the world to players. The shrine only asks for stone
 * spheres within 5 blocks, each on an onbashira of three blocks or more whose lowest block has water on all four
 * sides, so this is one layout among many.
 *
 * <p>Sixteen pillars stand in two rings around the shrine, like the slots of the JEI category. Their lowest block
 * and its water are sunk one block into the ground, where the water can't flow away.
 */
public final class AltarLayout {

	/** A block of the layout, relative to the shrine. */
	public record Part(BlockPos offset, BlockState state) {

		public boolean isWater() {
			return state.is(Blocks.WATER);
		}

		/** If the block in the world is what this part asks for. */
		public boolean isBuilt(BlockState actual) {
			return actual.is(state.getBlock());
		}
	}

	private static final int[] RINGS = {2, 4};

	private AltarLayout() {
	}

	/** Where the pillars stand, on the ground level of the shrine. */
	public static List<BlockPos> pillars() {
		List<BlockPos> pillars = new ArrayList<>();
		for(int ring : RINGS) {
			for(int x = -ring; x <= ring; x += ring) {
				for(int z = -ring; z <= ring; z += ring) {
					if(x != 0 || z != 0) {
						pillars.add(new BlockPos(x, 0, z));
					}
				}
			}
		}
		return pillars;
	}

	public static List<Part> parts() {
		List<Part> parts = new ArrayList<>();
		Set<BlockPos> water = new LinkedHashSet<>();
		BlockState onbashira = ModBlocks.ONBASHIRA.get().defaultBlockState();
		for(BlockPos pillar : pillars()) {
			BlockPos base = pillar.below();
			parts.add(new Part(base, onbashira.setValue(BlockOnbashira.PIECE, BlockOnbashira.OnbashiraPiece.LOWER)));
			parts.add(new Part(pillar, onbashira.setValue(BlockOnbashira.PIECE, BlockOnbashira.OnbashiraPiece.MIDDLE)));
			parts.add(new Part(pillar.above(), onbashira.setValue(BlockOnbashira.PIECE, BlockOnbashira.OnbashiraPiece.TOP)));
			parts.add(new Part(pillar.above(2), ModBlocks.STONE_SPHERE.get().defaultBlockState()));
			for(Direction direction : Direction.Plane.HORIZONTAL) {
				water.add(base.relative(direction));
			}
		}
		water.forEach(pos -> parts.add(new Part(pos, Blocks.WATER.defaultBlockState())));
		return parts;
	}
}
