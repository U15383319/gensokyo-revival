// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.anvil;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Anvil recipes without enchanted books. Other mods may add their own recipes here too.
 */
@Mod.EventBusSubscriber(modid = Patchouli.MOD_ID)
public final class AnvilApi {
    private static final Map<String, AnvilRecipe> RECIPES = new LinkedHashMap<>();

    private AnvilApi() {
    }

    public static Map<String, AnvilRecipe> getRecipes() {
        return Collections.unmodifiableMap(RECIPES);
    }

    public static synchronized void register(String name, AnvilRecipe recipe) {
        RECIPES.put(name, recipe);
    }

    public static synchronized void unregister(String name) {
        RECIPES.remove(name);
    }

    public static boolean hasRecipe(String name) {
        return RECIPES.containsKey(name);
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        for (AnvilRecipe recipe : RECIPES.values()) {
            if (recipe.matches(event.getLeft(), event.getRight())) {
                recipe.apply(event);
                return;
            }
        }
    }
}
