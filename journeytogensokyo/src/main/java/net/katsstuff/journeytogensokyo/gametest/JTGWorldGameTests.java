/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.gametest;

import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.block.JTGBlocks;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Map;

@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JTGWorldGameTests {

    private static final String FLOOR = "floor9x9";

    private JTGWorldGameTests() {
    }

    private static boolean hasOre(ServerLevel level, ResourceKey<Biome> key, String ore) {
        Biome biome = level.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(key);
        HolderSet<PlacedFeature> features = biome.getGenerationSettings().features()
                .get(GenerationStep.Decoration.UNDERGROUND_ORES.ordinal());
        return features.stream().anyMatch(feature -> feature.is(JourneyToGensokyo.id(ore)));
    }

    @GameTest(template = FLOOR)
    public static void oresGenerateInTheirDimensions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(hasOre(level, Biomes.PLAINS, "ore_gensokyo"), "No Gensokyo ore in plains");
        helper.assertTrue(hasOre(level, Biomes.NETHER_WASTES, "ore_makai"), "No Makai ore in the nether");
        helper.assertTrue(hasOre(level, Biomes.END_HIGHLANDS, "ore_celestial"), "No Celestial ore in the end");
        helper.assertFalse(hasOre(level, Biomes.PLAINS, "ore_makai"), "Makai ore in plains");
        helper.assertFalse(hasOre(level, Biomes.NETHER_WASTES, "ore_gensokyo"), "Gensokyo ore in the nether");
        helper.succeed();
    }

    private static long spawns(ServerLevel level, ResourceKey<Biome> key, EntityType<?> type) {
        Biome biome = level.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(key);
        return biome.getMobSettings().getMobs(type.getCategory()).unwrap().stream().filter(data -> data.type == type)
                .count();
    }

    @GameTest(template = FLOOR)
    public static void mobsSpawnInTheirBiomes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(spawns(level, Biomes.PLAINS, JTGEntities.FAIRY.get()) == 1, "No fairies in plains");
        helper.assertTrue(spawns(level, Biomes.FOREST, JTGEntities.RUMIA_EASY.get()) == 1, "No Rumia in forests");
        helper.assertTrue(spawns(level, Biomes.PLAINS, JTGEntities.REIMU_NPC.get()) == 1, "No Reimu in plains");
        helper.assertTrue(spawns(level, Biomes.JAGGED_PEAKS, JTGEntities.TENGU_CROW.get()) == 1,
                "No crow tengu on mountains");
        helper.assertTrue(spawns(level, Biomes.NETHER_WASTES, JTGEntities.HELL_RAVEN.get()) == 1,
                "No hell ravens in the nether");
        helper.assertTrue(spawns(level, Biomes.NETHER_WASTES, JTGEntities.PHANTOM.get()) == 1,
                "No phantoms in the nether");
        helper.assertTrue(spawns(level, Biomes.DESERT, JTGEntities.FAIRY.get()) == 0, "Fairies in deserts");
        helper.assertTrue(spawns(level, Biomes.PLAINS, JTGEntities.HELL_RAVEN.get()) == 0, "Hell ravens in plains");
        // A hill and a forest at once, still only one spawn of each
        helper.assertTrue(spawns(level, Biomes.WINDSWEPT_FOREST, JTGEntities.FAIRY.get()) == 1,
                "Fairies were added twice to windswept forests");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void oresAreHardToBreak(GameTestHelper helper) {
        for (Block ore : new Block[]{JTGBlocks.GENSOKYO_ORE.get(), JTGBlocks.DEEPSLATE_GENSOKYO_ORE.get(),
                JTGBlocks.MAKAI_ORE.get(), JTGBlocks.CELESTIAL_ORE.get()}) {
            BlockState state = ore.defaultBlockState();
            helper.assertTrue(state.is(BlockTags.NEEDS_IRON_TOOL) && state.is(BlockTags.MINEABLE_WITH_PICKAXE),
                    ore + " doesn't need an iron pickaxe");
            helper.assertTrue(state.is(BlockTags.DRAGON_IMMUNE), "The dragon can break " + ore);
        }
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void oresDropCrystals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        ItemStack silkTouch = new ItemStack(Items.IRON_PICKAXE);
        silkTouch.enchant(Enchantments.SILK_TOUCH, 1);
        Map<Block, Item> crystals = Map.of(JTGBlocks.GENSOKYO_ORE.get(), JTGItems.GENSOKYO_CRYSTAL.get(),
                JTGBlocks.DEEPSLATE_GENSOKYO_ORE.get(), JTGItems.GENSOKYO_CRYSTAL.get(),
                JTGBlocks.MAKAI_ORE.get(), JTGItems.MAKAI_CRYSTAL.get(),
                JTGBlocks.CELESTIAL_ORE.get(), JTGItems.CELESTIAL_CRYSTAL.get());
        crystals.forEach((ore, crystal) -> {
            List<ItemStack> drops = Block.getDrops(ore.defaultBlockState(), level, pos, null, null, pickaxe);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(crystal) && drops.get(0).getCount() == 1,
                    ore + " dropped " + drops);
            drops = Block.getDrops(ore.defaultBlockState(), level, pos, null, null, silkTouch);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(ore.asItem()), ore + " dropped " + drops
                    + " with silk touch");
        });
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void oresSmeltIntoCrystals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Map<Item, Item> crystals = Map.of(JTGItems.MAKAI_ORE.get(), JTGItems.MAKAI_CRYSTAL.get(),
                JTGItems.DEEPSLATE_GENSOKYO_ORE.get(), JTGItems.GENSOKYO_CRYSTAL.get());
        crystals.forEach((ore, crystal) -> {
            Container input = new SimpleContainer(new ItemStack(ore));
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(recipe -> recipe.assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(crystal), ore + " smelted into " + result);
        });
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void chestsHoldSpells(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        LootTable dungeon = level.getServer().getLootData()
                .getLootTable(ResourceLocation.tryBuild("minecraft", "chests/simple_dungeon"));
        helper.assertTrue(dungeon.getPool(LibMod.MOD_ID + "_pool") != null, "Nothing was added to dungeon chests");

        LootTable injected = level.getServer().getLootData()
                .getLootTable(JourneyToGensokyo.id("inject/chests/simple_dungeon"));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, helper.absoluteVec(Vec3.ZERO))
                .create(LootContextParamSets.CHEST);
        boolean spell = false;
        for (int i = 0; i < 50 && !spell; i++) {
            spell = injected.getRandomItems(params).stream().anyMatch(stack -> stack.is(JTGItems.GENSOKYO_SPELL.get()));
        }
        helper.assertTrue(spell, "No Gensokyo spell in 50 dungeon chests");
        helper.succeed();
    }
}
