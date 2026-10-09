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

import arekkuusu.grimoireofalice.api.AliceAPI;
import arekkuusu.grimoireofalice.api.recipes.AltarRecipe;
import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.block.AltarLayout;
import arekkuusu.grimoireofalice.common.block.BlockOnbashira;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.block.tile.TileMiniShrine;
import arekkuusu.grimoireofalice.common.block.tile.TileStoneSphere;
import arekkuusu.grimoireofalice.common.item.ItemBlockShroom;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

/**
 * Run with {@code gradlew :grimoireofalice:runGameTestServer}. The floor of the structure is at relative y = 1.
 */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AliceGameTests {

	private static final String FLOOR = "floor9x9";

	private AliceGameTests() {
	}

	private static List<ItemStack> stacks(Item... items) {
		return Stream.of(items).map(ItemStack::new).toList();
	}

	@GameTest(template = FLOOR)
	public static void altarRecipesLoad(GameTestHelper helper) {
		List<AltarRecipe> recipes = AliceAPI.getAltarRecipes(helper.getLevel());
		helper.assertTrue(recipes.size() == 81, "Loaded " + recipes.size() + " altar recipes");
		for(AltarRecipe recipe : recipes) {
			helper.assertFalse(recipe.getResult().isEmpty(), recipe.getId() + " has no result");
			recipe.getIngredients().forEach(ingredient ->
					helper.assertFalse(ingredient.isEmpty(), recipe.getId() + " has an ingredient matching nothing"));
		}
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void altarRecipesMatchAnyOrder(GameTestHelper helper) {
		// The red shroom powder counts as red dye through the forge:dyes/red tag
		List<ItemStack> hannya = stacks(Items.POISONOUS_POTATO, ModItems.SHROOM_POWDERS.get(DyeColor.RED).get(),
				ModItems.SOLIDIFIED_PAPER.get(), ModItems.MASK.get(), ModItems.HARDENED_LEATHER.get(), ModItems.NETHER_SHARD.get());
		ItemStack result = AliceAPI.findAltarRecipeMatch(hannya, helper.getLevel()).map(AltarRecipe::getResult).orElse(ItemStack.EMPTY);
		helper.assertTrue(result.is(ModItems.HANNYA_MASK.get()), "Got " + result + " instead of the hannya mask");

		List<ItemStack> missing = hannya.subList(0, 5);
		helper.assertTrue(AliceAPI.findAltarRecipeMatch(missing, helper.getLevel()).isEmpty(), "Matched with an ingredient missing");

		// Only in the end
		List<ItemStack> fuku = stacks(ModItems.MASK.get(), ModItems.NETHER_SHARD.get(), ModItems.HARDENED_LEATHER.get(),
				ModItems.SOLIDIFIED_PAPER.get(), Items.ORANGE_DYE, Items.BLAZE_POWDER);
		helper.assertTrue(AliceAPI.findAltarRecipeMatch(fuku, helper.getLevel()).isEmpty(), "Crafted the end only mask in the overworld");
		helper.succeed();
	}

	/** An onbashira pillar of three, with water around its base, and a stone sphere on top. */
	private static BlockPos pillar(GameTestHelper helper, int x, int z) {
		for(Direction direction : Direction.Plane.HORIZONTAL) {
			helper.setBlock(new BlockPos(x, 2, z).relative(direction), Blocks.WATER);
		}
		for(int y = 2; y <= 4; y++) {
			helper.setBlock(new BlockPos(x, y, z), ModBlocks.ONBASHIRA.get());
		}
		BlockPos sphere = new BlockPos(x, 5, z);
		helper.setBlock(sphere, ModBlocks.STONE_SPHERE.get());
		return sphere;
	}

	@GameTest(template = FLOOR, batch = "altar")
	public static void miniShrineCraftsFromStoneSpheres(GameTestHelper helper) {
		// A stone layer keeps the water in place
		for(int x = 0; x < 9; x++) {
			for(int z = 0; z < 9; z++) {
				helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
			}
		}
		List<BlockPos> spheres = List.of(pillar(helper, 1, 1), pillar(helper, 1, 7), pillar(helper, 7, 1),
				pillar(helper, 7, 7), pillar(helper, 4, 7));
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 2, 1)).getValue(BlockOnbashira.PIECE)
				== BlockOnbashira.OnbashiraPiece.LOWER, "Pillar base is not the lower piece");

		BlockPos shrinePos = new BlockPos(4, 3, 4);
		helper.setBlock(shrinePos, ModBlocks.CRAFTING_ALTAR.get());
		List<Item> ingredients = List.of(Items.CHORUS_FRUIT, Items.REDSTONE_BLOCK, Items.REDSTONE_BLOCK, Items.REDSTONE_BLOCK,
				Items.REDSTONE_BLOCK);
		for(int i = 0; i < spheres.size(); i++) {
			((TileStoneSphere) helper.getBlockEntity(spheres.get(i))).setItemStack(new ItemStack(ingredients.get(i)));
		}

		TileMiniShrine shrine = (TileMiniShrine) helper.getBlockEntity(shrinePos);
		helper.assertTrue(shrine.findSpheres().size() == 5, "Found " + shrine.findSpheres().size() + " stone spheres");
		shrine.craft();
		helper.assertTrue(shrine.getItemStack().is(ModItems.GAP.get()), "Crafted " + shrine.getItemStack());
		for(BlockPos sphere : spheres) {
			helper.assertFalse(((TileStoneSphere) helper.getBlockEntity(sphere)).hasItemStack(), "Ingredient left at " + sphere);
		}

		// A sphere whose pillar is no longer in water does not count
		helper.setBlock(new BlockPos(1, 2, 2), Blocks.STONE);
		helper.assertTrue(shrine.findSpheres().size() == 4, "A sphere without water still counts");
		helper.succeed();
	}

	private static void stoneLayer(GameTestHelper helper) {
		for(int x = 0; x < 9; x++) {
			for(int z = 0; z < 9; z++) {
				helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
			}
		}
	}

	private static String keyOf(@Nullable Component message) {
		return message != null && message.getContents() instanceof TranslatableContents translatable ? translatable.getKey() : "";
	}

	/** The layout shown to players builds an altar where all 16 stone spheres count. */
	@GameTest(template = FLOOR, batch = "altar_layout")
	public static void altarLayoutWorks(GameTestHelper helper) {
		stoneLayer(helper);
		BlockPos shrinePos = new BlockPos(4, 3, 4);
		helper.setBlock(shrinePos, ModBlocks.CRAFTING_ALTAR.get());
		for(AltarLayout.Part part : AltarLayout.parts()) {
			helper.setBlock(shrinePos.offset(part.offset()), part.state());
		}
		TileMiniShrine shrine = (TileMiniShrine) helper.getBlockEntity(shrinePos);
		List<TileStoneSphere> spheres = shrine.findSpheres();
		helper.assertTrue(spheres.size() == 16, "Found " + spheres.size() + " stone spheres");
		helper.assertTrue(keyOf(shrine.craft()).equals("grimoire.altar.no_items"), "Did not ask for ingredients");

		List<Item> ingredients = List.of(Items.CHORUS_FRUIT, Items.REDSTONE_BLOCK, Items.REDSTONE_BLOCK, Items.REDSTONE_BLOCK,
				Items.REDSTONE_BLOCK);
		for(int i = 0; i < ingredients.size(); i++) {
			spheres.get(i).setItemStack(new ItemStack(ingredients.get(i)));
		}
		helper.assertTrue(shrine.craft() == null, "Something went wrong");
		helper.assertTrue(shrine.getItemStack().is(ModItems.GAP.get()), "Crafted " + shrine.getItemStack());
		helper.succeed();
	}

	/** The shrine says why nothing was crafted. */
	@GameTest(template = FLOOR, batch = "altar_feedback")
	public static void altarExplainsFailures(GameTestHelper helper) {
		stoneLayer(helper);
		BlockPos shrinePos = new BlockPos(4, 3, 4);
		helper.setBlock(shrinePos, ModBlocks.CRAFTING_ALTAR.get());
		TileMiniShrine shrine = (TileMiniShrine) helper.getBlockEntity(shrinePos);
		helper.assertTrue(keyOf(shrine.craft()).equals("grimoire.altar.no_spheres"), "No spheres went unnoticed");

		BlockPos loose = new BlockPos(1, 3, 1);
		helper.setBlock(loose, ModBlocks.STONE_SPHERE.get());
		Component invalid = shrine.craft();
		helper.assertTrue(keyOf(invalid).equals("grimoire.altar.invalid_pillars"), "A loose sphere went unnoticed");
		helper.assertTrue(((TranslatableContents) invalid.getContents()).getArgs()[0].equals(1), "Wrong count of loose spheres");
		helper.setBlock(loose, Blocks.STONE);

		for(AltarLayout.Part part : AltarLayout.parts()) {
			helper.setBlock(shrinePos.offset(part.offset()), part.state());
		}
		List<TileStoneSphere> spheres = shrine.findSpheres();
		spheres.get(0).setItemStack(new ItemStack(Items.DIRT));
		helper.assertTrue(keyOf(shrine.craft()).equals("grimoire.altar.no_recipe"), "Dirt made something");

		// The kanako onbashira needs rain
		helper.getLevel().setWeatherParameters(6000, 0, false, false);
		AltarRecipe rainy = helper.getLevel().getRecipeManager().byKey(Alice.id("altar/kanako_onbashira"))
				.map(AltarRecipe.class::cast).orElseThrow();
		List<Ingredient> needed = rainy.getIngredients();
		helper.assertTrue(needed.size() <= spheres.size(), "Not enough spheres for the test recipe");
		for(int i = 0; i < spheres.size(); i++) {
			spheres.get(i).setItemStack(i < needed.size() ? needed.get(i).getItems()[0].copy() : ItemStack.EMPTY);
		}
		Component condition = shrine.craft();
		helper.assertTrue(keyOf(condition).equals("grimoire.altar.needs_condition"), "Crafted without rain: " + condition);
		helper.assertFalse(shrine.hasItemStack(), "Crafted anyway");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void shroomPowderDyesSheep(GameTestHelper helper) {
		Sheep sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new Vec3(4.5, 2, 4.5));
		sheep.setColor(DyeColor.WHITE);
		Player player = helper.makeMockPlayer();
		ItemStack powder = new ItemStack(ModItems.SHROOM_POWDERS.get(DyeColor.PURPLE).get(), 2);
		powder.getItem().interactLivingEntity(powder, player, sheep, InteractionHand.MAIN_HAND);
		helper.assertTrue(sheep.getColor() == DyeColor.PURPLE, "Sheep is " + sheep.getColor());
		helper.assertTrue(powder.getCount() == 1, "Powder was not used up");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void shroomsAndMortar(GameTestHelper helper) {
		helper.assertFalse(((ItemBlockShroom) ModItems.SHROOMS.get(DyeColor.WHITE).get()).isPoisonous(), "White shroom is poisonous");
		helper.assertTrue(((ItemBlockShroom) ModItems.SHROOMS.get(DyeColor.RED).get()).isPoisonous(), "Red shroom is safe");

		ItemStack mortar = new ItemStack(ModItems.MORTAR_AND_PESTLE.get());
		ItemStack left = mortar.getCraftingRemainingItem();
		helper.assertTrue(left.is(ModItems.MORTAR_AND_PESTLE.get()) && left.getDamageValue() == 1, "Mortar left " + left);
		mortar.setDamageValue(mortar.getMaxDamage() - 1);
		helper.assertTrue(mortar.getCraftingRemainingItem().isEmpty(), "A worn out mortar stays");

		helper.setBlock(new BlockPos(4, 2, 4), ModBlocks.SHROOMS.get(DyeColor.BLUE).get());
		helper.assertBlockPresent(ModBlocks.SHROOMS.get(DyeColor.BLUE).get(), new BlockPos(4, 2, 4));
		helper.succeed();
	}

	@GameTest(template = FLOOR, batch = "masks")
	public static void maskWeaknessHurtsTenTimes(GameTestHelper helper) {
		Pig weak = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(2.5, 2, 4.5));
		weak.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.FOX_MASK.get()));
		Pig normal = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(6.5, 2, 4.5));
		normal.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.FOX_MASK.get()));

		// The fox mask is weak to magic, but not to fire
		weak.hurt(weak.damageSources().magic(), 1);
		normal.hurt(normal.damageSources().onFire(), 1);
		helper.assertTrue(weak.isDeadOrDying(), "Magic did not hurt ten times more, pig has " + weak.getHealth());
		helper.assertFalse(normal.isDeadOrDying(), "Fire hurt too much");
		helper.succeed();
	}

	@GameTest(template = FLOOR, batch = "masks")
	public static void kokoroMasksAbsorbDamage(GameTestHelper helper) {
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 4.5));
		pig.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.KOKORO_MASKS.get()));
		pig.hurt(pig.damageSources().generic(), 50);
		helper.assertTrue(pig.getHealth() == pig.getMaxHealth(), "Pig took damage through Kokoro's masks");
		helper.succeed();
	}
}
