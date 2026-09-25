// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.anvil;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;

import java.util.List;
import java.util.function.Predicate;

/**
 * A recipe for the anvil. If it's shaped, the left and right inputs must be in that order, otherwise either order
 * works. The display stacks are what JEI shows.
 */
public class AnvilRecipe {
    private int cost = 10;
    private boolean shaped;
    private ItemStack result = ItemStack.EMPTY;
    private Predicate<ItemStack> left = stack -> false;
    private Predicate<ItemStack> right = stack -> false;
    private ItemStack displayLeft = ItemStack.EMPTY;
    private List<ItemStack> displayRight = List.of();

    public AnvilRecipe setLeft(Predicate<ItemStack> left) {
        this.left = left;
        return this;
    }

    public AnvilRecipe setRight(Predicate<ItemStack> right) {
        this.right = right;
        return this;
    }

    /** Experience levels it costs. */
    public AnvilRecipe setCost(int cost) {
        this.cost = cost;
        return this;
    }

    public AnvilRecipe setShaped(boolean shaped) {
        this.shaped = shaped;
        return this;
    }

    public AnvilRecipe setResult(ItemStack result) {
        this.result = result;
        return this;
    }

    public AnvilRecipe setDisplay(ItemStack left, ItemStack right) {
        return setDisplay(left, List.of(right));
    }

    public AnvilRecipe setDisplay(ItemStack left, List<ItemStack> right) {
        this.displayLeft = left;
        this.displayRight = List.copyOf(right);
        return this;
    }

    public boolean matches(ItemStack leftStack, ItemStack rightStack) {
        boolean inOrder = left.test(leftStack) && right.test(rightStack);
        return shaped ? inOrder : inOrder || (left.test(rightStack) && right.test(leftStack));
    }

    public void apply(AnvilUpdateEvent event) {
        if (!result.isEmpty()) {
            event.setOutput(result.copy());
            event.setCost(cost);
        }
    }

    public ItemStack result() {
        return result;
    }

    public ItemStack displayLeft() {
        return displayLeft;
    }

    public List<ItemStack> displayRight() {
        return displayRight;
    }
}
