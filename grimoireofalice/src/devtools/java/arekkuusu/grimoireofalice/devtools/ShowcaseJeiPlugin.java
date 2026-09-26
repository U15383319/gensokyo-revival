// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import arekkuusu.grimoireofalice.api.recipes.AltarRecipe;
import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.compat.jei.AliceJeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.Arrays;
import java.util.List;

/**
 * Keeps the JEI runtime so the showcase can open recipe pages.
 */
@JeiPlugin
public class ShowcaseJeiPlugin implements IModPlugin {

	private static IJeiRuntime runtime;

	@Override
	public ResourceLocation getPluginUid() {
		return Alice.id("showcase");
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
		runtime = jeiRuntime;
	}

	static void showAltar() {
		if(runtime != null) {
			runtime.getRecipesGui().showTypes(List.of(AliceJeiPlugin.ALTAR));
		}
	}

	/** The altar recipes with the given ids, like {@code altar/fox_mask}. */
	static void showAltarRecipes(String... ids) {
		if(runtime == null || Minecraft.getInstance().level == null) {
			return;
		}
		RecipeManager recipes = Minecraft.getInstance().level.getRecipeManager();
		List<AltarRecipe> shown = Arrays.stream(ids)
				.flatMap(id -> recipes.byKey(Alice.id(id)).stream())
				.filter(AltarRecipe.class::isInstance)
				.map(AltarRecipe.class::cast)
				.toList();
		runtime.getRecipesGui().showRecipes(runtime.getRecipeManager().getRecipeCategory(AliceJeiPlugin.ALTAR), shown, List.of());
	}
}
