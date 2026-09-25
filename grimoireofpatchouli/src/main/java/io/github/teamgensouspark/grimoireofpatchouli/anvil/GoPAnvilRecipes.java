// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.anvil;

import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPItems;
import io.github.teamgensouspark.grimoireofpatchouli.util.ModCompat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

public final class GoPAnvilRecipes {
    private GoPAnvilRecipes() {
    }

    /**
     * Black Sakura is forged from Youmu's two swords when Grimoire of Alice is installed, and from a diamond sword and
     * a nether star otherwise.
     */
    public static void init() {
        ItemStack blackSakura = new ItemStack(GoPItems.BLACK_SAKURA.get());
        blackSakura.enchant(Enchantments.SMITE, 10);

        Item left = ModCompat.GOA.item("hakurouken").orElse(Items.DIAMOND_SWORD);
        Item right = ModCompat.GOA.item("roukanken").orElse(Items.NETHER_STAR);
        AnvilApi.register("black_sakura", new AnvilRecipe()
                .setCost(30)
                .setShaped(true)
                .setDisplay(new ItemStack(left), new ItemStack(right))
                .setLeft(stack -> stack.is(left))
                .setRight(stack -> stack.is(right))
                .setResult(blackSakura));
    }
}
