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
package arekkuusu.grimoireofalice.api;

import arekkuusu.grimoireofalice.api.recipes.AltarRecipe;
import arekkuusu.grimoireofalice.common.item.crafting.ModRecipes;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The altar recipes moved to data packs, see {@link AltarRecipe}. The registration methods for them are gone.
 */
public final class AliceAPI {

	private static final List<Item> FLY_ITEMS = new CopyOnWriteArrayList<>();
	private static final List<Item> FLY_ARMOR = new CopyOnWriteArrayList<>();

	private AliceAPI() {
	}

	public static List<AltarRecipe> getAltarRecipes(Level level) {
		return level.getRecipeManager().getAllRecipesFor(ModRecipes.ALTAR_TYPE.get());
	}

	public static Optional<AltarRecipe> findAltarRecipeMatch(List<ItemStack> stacks, Level level) {
		return getAltarRecipes(level).stream().filter(recipe -> recipe.matches(stacks, level)).findFirst();
	}

	public static List<Item> getFlyingItems() {
		return ImmutableList.copyOf(FLY_ITEMS);
	}

	public static List<Item> getFlyingArmor() {
		return ImmutableList.copyOf(FLY_ARMOR);
	}

	/**
	 * Holding this item lets the player fly.
	 */
	public static void registerFlyingItem(Item item) {
		FLY_ITEMS.add(item);
	}

	/**
	 * Wearing this armor lets the player fly.
	 */
	public static void registerFlyingArmor(Item item) {
		FLY_ARMOR.add(item);
	}
}
