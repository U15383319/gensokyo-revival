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
import arekkuusu.grimoireofalice.api.recipes.AltarRecipe;
import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.block.BlockOnbashira;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Crafts from the items on the stone spheres around it. A stone sphere counts when it stands on an onbashira at
 * least three blocks tall, whose lowest piece is surrounded by water. When nothing is crafted, it says why: 1.12.2
 * failed silently, and players could not know how to build the altar.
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
		return findSpheres(true);
	}

	/** The stone spheres in range that count, or the ones that don't. Only 16 count at most. */
	private List<TileStoneSphere> findSpheres(boolean valid) {
		List<TileStoneSphere> spheres = new ArrayList<>();
		if(level == null) {
			return spheres;
		}
		for(BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-RANGE, -RANGE, -RANGE), worldPosition.offset(RANGE, RANGE, RANGE))) {
			if(valid && spheres.size() >= 16) {
				break;
			}
			if(level.getBlockEntity(pos) instanceof TileStoneSphere sphere && isValid(pos) == valid) {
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

	/**
	 * Crafts from the items on the spheres.
	 *
	 * @return Why nothing was crafted, or null if something was.
	 */
	@Nullable
	public Component craft() {
		if(level == null || level.isClientSide || hasItemStack()) {
			return null;
		}
		List<TileStoneSphere> spheres = findSpheres().stream().filter(TileInventoryBase::hasItemStack).toList();
		List<TileStoneSphere> invalid = findSpheres(false);
		if(spheres.isEmpty()) {
			if(!invalid.isEmpty()) {
				return Component.translatable("grimoire.altar.invalid_pillars", invalid.size());
			}
			return Component.translatable(findSpheres().isEmpty() ? "grimoire.altar.no_spheres" : "grimoire.altar.no_items");
		}
		List<ItemStack> items = spheres.stream().map(TileInventoryBase::getItemStack).toList();
		Optional<AltarRecipe> match = AliceAPI.findAltarRecipeMatch(items, level);
		if(match.isPresent()) {
			spheres.forEach(s -> s.setItemStack(ItemStack.EMPTY));
			setItemStack(match.get().assemble(null, level.registryAccess()));
			level.playSound(null, worldPosition, GrimoireSoundEvents.CRAFTING_SPELL.get(), SoundSource.BLOCKS, 1F, 1F);
			return null;
		}
		Optional<Component> condition = AliceAPI.getAltarRecipes(level).stream()
				.filter(recipe -> recipe.matchesItems(items))
				.map(recipe -> recipe.getCondition().describe())
				.filter(Objects::nonNull)
				.findFirst();
		if(condition.isPresent()) {
			return Component.translatable("grimoire.altar.needs_condition", condition.get());
		}
		// The items on spheres that don't count may be the missing ones
		long misplaced = invalid.stream().filter(TileInventoryBase::hasItemStack).count();
		if(misplaced > 0) {
			return Component.translatable("grimoire.altar.invalid_pillars", misplaced);
		}
		return Component.translatable("grimoire.altar.no_recipe");
	}
}
