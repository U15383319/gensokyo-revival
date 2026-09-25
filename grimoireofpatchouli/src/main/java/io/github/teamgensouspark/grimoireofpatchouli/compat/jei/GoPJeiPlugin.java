// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.compat.jei;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.grimoireofpatchouli.anvil.AnvilApi;
import io.github.teamgensouspark.grimoireofpatchouli.anvil.AnvilRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows the anvil recipes of {@link AnvilApi} in JEI. Only loaded when JEI is installed.
 */
@JeiPlugin
public class GoPJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return Patchouli.id("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        List<IJeiAnvilRecipe> recipes = new ArrayList<>();
        for (AnvilRecipe recipe : AnvilApi.getRecipes().values()) {
            recipes.add(factory.createAnvilRecipe(recipe.displayLeft(), recipe.displayRight(),
                    List.of(recipe.result())));
        }
        registration.addRecipes(RecipeTypes.ANVIL, recipes);
    }
}
