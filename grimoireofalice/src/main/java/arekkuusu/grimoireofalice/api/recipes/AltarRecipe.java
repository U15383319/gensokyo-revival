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
package arekkuusu.grimoireofalice.api.recipes;

import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.item.crafting.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A recipe of the mini shrine. Each stone sphere around the shrine holds one of the ingredients, in any order.
 *
 * <p>In 1.12.2 these were registered in code, now they are data: {@code data/<namespace>/recipes/altar/*.json}.
 */
public class AltarRecipe implements Recipe<Container> {

	private final ResourceLocation id;
	private final NonNullList<Ingredient> ingredients;
	private final ItemStack result;
	private final AltarCondition condition;

	public AltarRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result, AltarCondition condition) {
		this.id = id;
		this.ingredients = ingredients;
		this.result = result;
		this.condition = condition;
	}

	public boolean matches(List<ItemStack> usedItems, Level level) {
		return condition.test(level) && matchesItems(usedItems);
	}

	/** If the items fit, whatever the condition. */
	public boolean matchesItems(List<ItemStack> usedItems) {
		return usedItems.size() == ingredients.size() && RecipeMatcher.findMatches(usedItems, ingredients) != null;
	}

	@Override
	public boolean matches(Container container, Level level) {
		List<ItemStack> items = new ArrayList<>();
		for(int i = 0; i < container.getContainerSize(); i++) {
			if(!container.getItem(i).isEmpty()) {
				items.add(container.getItem(i));
			}
		}
		return matches(items, level);
	}

	@Override
	public ItemStack assemble(Container container, RegistryAccess registryAccess) {
		return result.copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	@Override
	public ItemStack getResultItem(RegistryAccess registryAccess) {
		return result;
	}

	public ItemStack getResult() {
		return result;
	}

	public AltarCondition getCondition() {
		return condition;
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return ingredients;
	}

	@Override
	public ItemStack getToastSymbol() {
		return new ItemStack(ModBlocks.CRAFTING_ALTAR.get());
	}

	@Override
	public ResourceLocation getId() {
		return id;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ModRecipes.ALTAR_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType() {
		return ModRecipes.ALTAR_TYPE.get();
	}

	public static class Serializer implements RecipeSerializer<AltarRecipe> {

		/** The shrine looks for at most this many stone spheres. */
		public static final int MAX_INGREDIENTS = 16;

		@Override
		public AltarRecipe fromJson(ResourceLocation id, JsonObject json) {
			JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
			NonNullList<Ingredient> ingredients = NonNullList.create();
			for(int i = 0; i < array.size(); i++) {
				ingredients.add(Ingredient.fromJson(array.get(i), false));
			}
			if(ingredients.isEmpty() || ingredients.size() > MAX_INGREDIENTS) {
				throw new JsonParseException("An altar recipe needs 1 to " + MAX_INGREDIENTS + " ingredients");
			}
			ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
			@Nullable JsonObject condition = GsonHelper.getAsJsonObject(json, "condition", null);
			return new AltarRecipe(id, ingredients, result, AltarCondition.fromJson(condition));
		}

		@Override
		public AltarRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
			int size = buf.readVarInt();
			NonNullList<Ingredient> ingredients = NonNullList.create();
			for(int i = 0; i < size; i++) {
				ingredients.add(Ingredient.fromNetwork(buf));
			}
			return new AltarRecipe(id, ingredients, buf.readItem(), AltarCondition.fromNetwork(buf));
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, AltarRecipe recipe) {
			buf.writeVarInt(recipe.ingredients.size());
			recipe.ingredients.forEach(ingredient -> ingredient.toNetwork(buf));
			buf.writeItem(recipe.result);
			recipe.condition.toNetwork(buf);
		}
	}
}
