/*
 * Development tool of TeamGensouSpark (2026), not part of the mod jar.
 */
package net.katsstuff.journeytogensokyo.devtools;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.compat.jei.JTGJeiPlugin;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Lets the showcase open JEI pages. */
@JeiPlugin
public class ShowcaseJeiPlugin implements IModPlugin {
    @Nullable
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return JourneyToGensokyo.id("showcase");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    static void showDanmakuRecipes() {
        if (runtime != null) {
            runtime.getRecipesGui().showTypes(List.of(JTGJeiPlugin.DANMAKU));
        }
    }
}
