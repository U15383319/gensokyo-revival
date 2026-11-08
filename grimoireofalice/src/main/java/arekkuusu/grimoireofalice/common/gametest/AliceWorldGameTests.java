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
package arekkuusu.grimoireofalice.common.gametest;

import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.block.BlockShroom;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.world.WorldGenOre;
import arekkuusu.grimoireofalice.common.world.WorldGenPlants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.function.Predicate;

/**
 * Checks of the world generation: the biome modifiers, and the features placed in a chunk far from the other tests.
 */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AliceWorldGameTests {

	private static final String FLOOR = "floor9x9";

	private AliceWorldGameTests() {
	}

	private static Biome biome(ServerLevel level, ResourceKey<Biome> key) {
		return level.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(key);
	}

	private static boolean hasBooks(Biome biome) {
		return biome.getMobSettings().getMobs(MobCategory.AMBIENT).unwrap().stream()
				.anyMatch(data -> data.type == ModEntities.YOUKAI_BOOK.get());
	}

	@GameTest(template = FLOOR)
	public static void youkaiBooksSpawnInTheirBiomes(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.assertTrue(hasBooks(biome(level, Biomes.FOREST)), "No books in forests");
		helper.assertTrue(hasBooks(biome(level, Biomes.PLAINS)), "No books in plains");
		helper.assertTrue(hasBooks(biome(level, Biomes.SNOWY_PLAINS)), "No books in snowy plains");
		helper.assertFalse(hasBooks(biome(level, Biomes.DESERT)), "Books in deserts");
		helper.assertFalse(hasBooks(biome(level, Biomes.NETHER_WASTES)), "Books in the nether");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void advancementsLoad(GameTestHelper helper) {
		for(String name : new String[]{"craft_altar", "craft_buddha_bowl", "craft_jeweled_hourai", "craft_fire_robe",
				"craft_dragon_jewel", "craft_cowrie_shell", "craft_aya_stone", "craft_golden_ceiling", "craft_elixir"}) {
			helper.assertTrue(helper.getLevel().getServer().getAdvancements().getAdvancement(Alice.id(name)) != null,
					"Missing advancement " + name);
		}
		helper.succeed();
	}

	private static boolean hasFeature(Biome biome, GenerationStep.Decoration step, String name) {
		HolderSet<PlacedFeature> features = biome.getGenerationSettings().features().get(step.ordinal());
		return features.stream().anyMatch(feature -> feature.is(Alice.id(name)));
	}

	@GameTest(template = FLOOR)
	public static void overworldBiomesGetTheFeatures(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Biome plains = biome(level, Biomes.PLAINS);
		helper.assertTrue(hasFeature(plains, GenerationStep.Decoration.UNDERGROUND_ORES, "hihiirokane_ore"), "No ore in plains");
		helper.assertTrue(hasFeature(plains, GenerationStep.Decoration.UNDERGROUND_DECORATION, "shrooms"), "No shrooms in plains");
		helper.assertTrue(hasFeature(plains, GenerationStep.Decoration.UNDERGROUND_DECORATION, "kyoumarubotan"),
				"No kyoumarubotan in plains");
		helper.assertFalse(hasFeature(biome(level, Biomes.NETHER_WASTES), GenerationStep.Decoration.UNDERGROUND_ORES,
				"hihiirokane_ore"), "Ore in the nether");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void oresDropRawHihiirokane(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
		ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
		ItemStack silkTouch = new ItemStack(Items.IRON_PICKAXE);
		silkTouch.enchant(Enchantments.SILK_TOUCH, 1);
		for(Block ore : new Block[]{ModBlocks.HIHIIROKANE_ORE.get(), ModBlocks.DEEPSLATE_HIHIIROKANE_ORE.get()}) {
			List<ItemStack> drops = Block.getDrops(ore.defaultBlockState(), level, pos, null, null, pickaxe);
			helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.RAW_HIHIIROKANE.get()), ore + " dropped " + drops);
			drops = Block.getDrops(ore.defaultBlockState(), level, pos, null, null, silkTouch);
			helper.assertTrue(drops.size() == 1 && drops.get(0).is(ore.asItem()), ore + " dropped " + drops + " with silk touch");
		}
		for(Item item : new Item[]{ModItems.RAW_HIHIIROKANE.get(), ModItems.DEEPSLATE_HIHIIROKANE_ORE.get()}) {
			Container input = new SimpleContainer(new ItemStack(item));
			ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
					.map(recipe -> recipe.assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
			helper.assertTrue(result.is(ModItems.HIHIIROKANE.get()), item + " smelted into " + result);
		}
		helper.succeed();
	}

	@GameTest(template = FLOOR, batch = "worldgen")
	public static void undergroundFeaturesPlace(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chunk = new BlockPos(helper.absolutePos(BlockPos.ZERO).getX() + 4096 & ~15, 0,
				helper.absolutePos(BlockPos.ZERO).getZ() & ~15);
		RandomSource random = RandomSource.create(42);

		// Deepslate below y = 0, as in the overworld
		fill(level, chunk, y -> y < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState());
		int veins = WorldGenOre.placeVeins(level, level.getChunkSource().getGenerator(), random, chunk, 16, 3);
		int ores = count(level, chunk, state -> state.is(ModBlocks.HIHIIROKANE_ORE.get()));
		int deepslateOres = count(level, chunk, state -> state.is(ModBlocks.DEEPSLATE_HIHIIROKANE_ORE.get()));
		helper.assertTrue(veins > 0 && ores > 0 && deepslateOres > 0,
				"Placed " + veins + " veins, " + ores + " ores and " + deepslateOres + " deepslate ores");

		// Layers of stone with air between, the plants only grow on the stone
		fill(level, chunk, y -> y % 2 == 0 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
		int shrooms = WorldGenPlants.placeShrooms(level, random, chunk, 25);
		helper.assertTrue(shrooms > 0 && shrooms == count(level, chunk, state -> state.getBlock() instanceof BlockShroom),
				"Placed " + shrooms + " shrooms");
		helper.assertTrue(WorldGenPlants.placeKyoumarubotan(level, random, chunk, 20), "No kyoumarubotan");
		helper.assertTrue(count(level, chunk, state -> state.is(ModBlocks.KYOUMARUBOTAN.get())) == 1, "More than one kyoumarubotan");

		fill(level, chunk, y -> Blocks.AIR.defaultBlockState());
		helper.succeed();
	}

	private interface Layer {
		BlockState at(int y);
	}

	private static void fill(ServerLevel level, BlockPos chunk, Layer layer) {
		for(BlockPos pos : BlockPos.betweenClosed(chunk.atY(WorldGenOre.MIN_Y), chunk.offset(15, 30, 15))) {
			level.setBlock(pos, layer.at(pos.getY()), 2);
		}
	}

	private static int count(ServerLevel level, BlockPos chunk, Predicate<BlockState> filter) {
		int count = 0;
		for(BlockPos pos : BlockPos.betweenClosed(chunk.atY(WorldGenOre.MIN_Y), chunk.offset(15, 30, 15))) {
			if(filter.test(level.getBlockState(pos))) {
				count++;
			}
		}
		return count;
	}
}
