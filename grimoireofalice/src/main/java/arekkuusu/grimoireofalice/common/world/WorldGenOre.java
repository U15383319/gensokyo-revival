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
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

/**
 * Impure stone, in veins inside stone and deepslate from y = -64 to 29. The number of veins per chunk and their size
 * come from the config, so this runs the vanilla ore feature itself instead of being a plain ore feature in data.
 * 1.12.2 placed it in plain stone from y = 0 to 29, the bottom of the world then; the range is three times as tall now,
 * so the default number of veins went from 5 to 16.
 */
public class WorldGenOre extends Feature<NoneFeatureConfiguration> {

	public static final int MIN_Y = -64;
	public static final int MAX_Y = 29;

	public WorldGenOre() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return placeVeins(context.level(), context.chunkGenerator(), context.random(), context.origin(),
				ConfigHandler.IMPURE_STONE_SPAWN_RATE.get(), ConfigHandler.IMPURE_STONE_QUANTITY.get()) > 0;
	}

	public static int placeVeins(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos chunk,
								 int veins, int veinSize) {
		if(veinSize <= 0) {
			return 0;
		}
		OreConfiguration config = new OreConfiguration(List.of(
				OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.HIHIIROKANE_ORE.get().defaultBlockState()),
				OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
						ModBlocks.DEEPSLATE_HIHIIROKANE_ORE.get().defaultBlockState())), veinSize);
		int placed = 0;
		for(int i = 0; i < veins; i++) {
			BlockPos pos = new BlockPos(chunk.getX() + random.nextInt(16), MIN_Y + random.nextInt(MAX_Y - MIN_Y + 1), chunk.getZ() + random.nextInt(16));
			if(Feature.ORE.place(config, level, generator, random, pos)) {
				placed++;
			}
		}
		return placed;
	}
}
