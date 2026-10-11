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
package net.katsstuff.journeytogensokyo.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.crafting.DanmakuRecipe;
import net.katsstuff.journeytogensokyo.crafting.JTGRecipes;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The materials of the danmaku crafting table, and a page on how to use it. */
@JeiPlugin
public class JTGJeiPlugin implements IModPlugin {

    public static final RecipeType<DanmakuRecipe> DANMAKU =
            RecipeType.create(LibMod.MOD_ID, "danmaku", DanmakuRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return JourneyToGensokyo.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new DanmakuRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level != null) {
            registration.addRecipes(DANMAKU, Minecraft.getInstance().level.getRecipeManager()
                    .getAllRecipesFor(JTGRecipes.DANMAKU.get()));
        }
        registration.addIngredientInfo(new ItemStack(JTGItems.DANMAKU_CRAFTING_TABLE.get()), VanillaTypes.ITEM_STACK,
                Component.translatable("journeytogensokyo.jei.danmaku_crafting_table"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(JTGItems.DANMAKU_CRAFTING_TABLE.get()), DANMAKU);
    }
}
