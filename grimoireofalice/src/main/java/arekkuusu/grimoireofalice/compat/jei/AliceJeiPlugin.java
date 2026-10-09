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
package arekkuusu.grimoireofalice.compat.jei;

import arekkuusu.grimoireofalice.api.recipes.AltarRecipe;
import arekkuusu.grimoireofalice.client.event.TooltipEvent;
import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.item.crafting.ModRecipes;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows the altar recipes and what the items do in JEI. Only loaded when JEI is installed.
 */
@JeiPlugin
public class AliceJeiPlugin implements IModPlugin {

	public static final RecipeType<AltarRecipe> ALTAR = RecipeType.create(LibMod.MOD_ID, "altar", AltarRecipe.class);

	@Override
	public ResourceLocation getPluginUid() {
		return Alice.id("jei_plugin");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new AltarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		if(Minecraft.getInstance().level != null) {
			registration.addRecipes(ALTAR, Minecraft.getInstance().level.getRecipeManager()
					.getAllRecipesFor(ModRecipes.ALTAR_TYPE.get()));
		}
		addDescriptions(registration);
	}

	/** The same text as the tooltips, see {@link TooltipEvent}. */
	private static void addDescriptions(IRecipeRegistration registration) {
		for(RegistryObject<Item> entry : ModItems.all()) {
			Item item = entry.get();
			String key = TooltipEvent.keyOf(item);
			if(key == null || !I18n.exists(key)) {
				continue;
			}
			List<Component> text = new ArrayList<>();
			text.add(Component.translatable(key));
			if(TooltipEvent.hasUsage(key)) {
				TooltipEvent.usageLines(key).forEach(line -> text.add(Component.literal(line)));
			}
			registration.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, text.toArray(Component[]::new));
		}
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addRecipeCatalyst(new ItemStack(ModItems.CRAFTING_ALTAR.get()), ALTAR);
	}
}
