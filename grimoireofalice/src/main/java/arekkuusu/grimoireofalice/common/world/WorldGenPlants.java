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
package arekkuusu.grimoireofalice.common.world;

import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The shrooms and kyoumarubotan that grow deep underground, between y = 4 and 29. They were placed with the flowers
 * in 1.12.2, now they are features added to overworld biomes by {@code data/grimoireofalice/forge/biome_modifier}.
 * How many are tried per chunk still comes from the config.
 */
public final class WorldGenPlants {

	private static final int MIN_Y = 4;
	private static final int HEIGHT = 26;

	private WorldGenPlants() {
	}

	private static BlockPos randomPos(BlockPos chunk, RandomSource random) {
		return new BlockPos(chunk.getX() + random.nextInt(16), MIN_Y + random.nextInt(HEIGHT), chunk.getZ() + random.nextInt(16));
	}

	/** Shrooms of any color, in the air above stone, dirt or clay. */
	public static int placeShrooms(WorldGenLevel level, RandomSource random, BlockPos chunk, int tries) {
		DyeColor[] colors = DyeColor.values();
		int placed = 0;
		for(int i = 0; i < tries; i++) {
			BlockPos pos = randomPos(chunk, random);
			BlockState shroom = ModBlocks.SHROOMS.get(colors[random.nextInt(colors.length)]).get().defaultBlockState();
			if(level.isEmptyBlock(pos) && shroom.canSurvive(level, pos)) {
				level.setBlock(pos, shroom, 2);
				placed++;
			}
		}
		return placed;
	}

	/**
	 * At most one kyoumarubotan. Like in 1.12.2 it may grow inside the stone, so it is rarely seen. It only replaces
	 * air and stone now, not whatever was there.
	 */
	public static boolean placeKyoumarubotan(WorldGenLevel level, RandomSource random, BlockPos chunk, int tries) {
		BlockState kyoumarubotan = ModBlocks.KYOUMARUBOTAN.get().defaultBlockState();
		for(int i = 0; i < tries; i++) {
			BlockPos pos = randomPos(chunk, random);
			BlockState current = level.getBlockState(pos);
			if(random.nextBoolean() && (current.isAir() || current.is(BlockTags.BASE_STONE_OVERWORLD)) && kyoumarubotan.canSurvive(level, pos)) {
				level.setBlock(pos, kyoumarubotan, 2);
				return true;
			}
		}
		return false;
	}

	public static class Shrooms extends Feature<NoneFeatureConfiguration> {

		public Shrooms() {
			super(NoneFeatureConfiguration.CODEC);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
			return placeShrooms(context.level(), context.random(), context.origin(), ConfigHandler.SHROOM_SPAWN_RATE.get()) > 0;
		}
	}

	public static class Kyoumarubotan extends Feature<NoneFeatureConfiguration> {

		public Kyoumarubotan() {
			super(NoneFeatureConfiguration.CODEC);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
			return placeKyoumarubotan(context.level(), context.random(), context.origin(), ConfigHandler.KYOUMARUBOTAN_SPAWN_RATE.get());
		}
	}
}
