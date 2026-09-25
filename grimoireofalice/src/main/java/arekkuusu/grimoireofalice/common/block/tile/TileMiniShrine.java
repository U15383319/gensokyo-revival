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
package arekkuusu.grimoireofalice.common.block.tile;

import arekkuusu.grimoireofalice.api.AliceAPI;
import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.block.BlockOnbashira;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Crafts from the items on the stone spheres around it. A stone sphere counts when it stands on an onbashira at
 * least two blocks tall, whose lowest piece is surrounded by water.
 */
public class TileMiniShrine extends TileInventoryBase {

	public static final int RANGE = 5;

	public TileMiniShrine(BlockPos pos, BlockState state) {
		super(ModTiles.MINI_SHRINE.get(), pos, state, 1);
	}

	/**
	 * The 1.12.2 shrine only looked for spheres when it was loaded, so spheres placed later did not count until the
	 * chunk reloaded. Now they are looked up each time.
	 */
	public List<TileStoneSphere> findSpheres() {
		List<TileStoneSphere> spheres = new ArrayList<>();
		if(level == null) {
			return spheres;
		}
		for(BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-RANGE, -RANGE, -RANGE), worldPosition.offset(RANGE, RANGE, RANGE))) {
			if(spheres.size() >= 16) {
				break;
			}
			if(level.getBlockEntity(pos) instanceof TileStoneSphere sphere && isValid(pos)) {
				spheres.add(sphere);
			}
		}
		return spheres;
	}

	private boolean isValid(BlockPos spherePos) {
		int height = 0;
		BlockPos.MutableBlockPos pos = spherePos.mutable().move(Direction.DOWN);
		BlockState state = level.getBlockState(pos);
		// The pillar needs two pieces above its lowest one
		while(state.is(ModBlocks.ONBASHIRA.get())) {
			if(state.getValue(BlockOnbashira.PIECE) == BlockOnbashira.OnbashiraPiece.LOWER) {
				BlockPos lower = pos.immutable();
				return height >= 2 && Direction.Plane.HORIZONTAL.stream()
						.allMatch(f -> level.getBlockState(lower.relative(f)).is(Blocks.WATER));
			}
			state = level.getBlockState(pos.move(Direction.DOWN));
			++height;
		}
		return false;
	}

	public void craft() {
		if(level == null || level.isClientSide || hasItemStack()) {
			return;
		}
		List<TileStoneSphere> spheres = findSpheres().stream().filter(TileInventoryBase::hasItemStack).toList();
		List<ItemStack> items = spheres.stream().map(TileInventoryBase::getItemStack).toList();
		AliceAPI.findAltarRecipeMatch(items, level).ifPresent(recipe -> {
			spheres.forEach(s -> s.setItemStack(ItemStack.EMPTY));
			setItemStack(recipe.assemble(null, level.registryAccess()));
			level.playSound(null, worldPosition, GrimoireSoundEvents.CRAFTING_SPELL.get(), SoundSource.BLOCKS, 1F, 1F);
		});
	}
}
