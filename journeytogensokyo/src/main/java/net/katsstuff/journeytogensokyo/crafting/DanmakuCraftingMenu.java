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
package net.katsstuff.journeytogensokyo.crafting;

import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.touhou.DanmakuCoreData;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.katsstuff.journeytogensokyo.block.JTGBlocks;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * The danmaku crafting table, laid out like 1.12.2's: the result, the danmaku, bullet cores to copy it and to add to
 * its amount, the material, a 3x3 grid of bullet cores for the pattern, and the player's inventory. Taking the
 * result costs the score and uses up everything else.
 */
public class DanmakuCraftingMenu extends AbstractContainerMenu {
    public static final int RESULT = 0;
    public static final int DANMAKU = 1;
    public static final int COPY = 2;
    public static final int AMOUNT = 3;
    public static final int MATERIAL = 4;
    public static final int GRID = 5;
    private static final int INVENTORY = GRID + 9;
    private static final int HOTBAR = INVENTORY + 27;
    private static final int END = HOTBAR + 9;

    private final ContainerLevelAccess access;
    private final Player player;
    /** Danmaku, copy, amount and material. */
    private final SimpleContainer ingredients = new SimpleContainer(4) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final SimpleContainer grid = new SimpleContainer(9) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final SimpleContainer result = new SimpleContainer(1);

    public DanmakuCraftingMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public DanmakuCraftingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(JTGMenus.DANMAKU_CRAFTING.get(), id);
        this.access = access;
        this.player = inventory.player;
        Predicate<ItemStack> isDanmaku = stack -> stack.is(KekkaiItems.DANMAKU.get());
        Predicate<ItemStack> isCore = stack -> stack.is(JTGItems.BULLET_CORE.get());
        addSlot(new ResultSlot(224, 142));
        addSlot(new InputSlot(ingredients, 0, 107, 142, isDanmaku, true));
        addSlot(new InputSlot(ingredients, 1, 20, 160, isCore, false));
        addSlot(new InputSlot(ingredients, 2, 56, 160, isCore, false));
        addSlot(new InputSlot(ingredients, 3, 161, 142, stack -> true, true));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new InputSlot(grid, column + row * 3, 20 + column * 18, 195 + row * 18, isCore, true));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 89 + column * 18, 173 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 89 + column * 18, 231));
        }
        slotsChanged(ingredients);
    }

    /** What would be crafted now, if there is a danmaku in its slot. */
    public Optional<DanmakuCrafting> crafting() {
        ItemStack danmaku = ingredients.getItem(0);
        if (danmaku.isEmpty()) {
            return Optional.empty();
        }
        SimpleContainer material = new SimpleContainer(ingredients.getItem(3));
        DanmakuRecipe recipe = player.level().getRecipeManager()
                .getRecipeFor(JTGRecipes.DANMAKU.get(), material, player.level()).orElse(null);
        return Optional.of(new DanmakuCrafting(danmaku, ingredients.getItem(1), ingredients.getItem(2), recipe,
                this::pattern));
    }

    /** The cores in the grid, for a number of danmaku a shot. The sphere needs 4, the ring 3. */
    private Optional<ItemDanmaku.Pattern> pattern(int amount) {
        if (filled(4)) {
            return Optional.of(ItemDanmaku.Pattern.LINE);
        } else if (filled(1, 4)) {
            return Optional.of(ItemDanmaku.Pattern.RANDOM_RING);
        } else if (filled(0, 1, 2)) {
            return Optional.of(ItemDanmaku.Pattern.WIDE);
        } else if (filled(0, 1, 2, 3, 5, 6, 7, 8)) {
            return Optional.of(ItemDanmaku.Pattern.CIRCLE);
        } else if (filled(0, 1, 2, 3, 4, 5, 6, 7, 8) && amount >= 4) {
            return Optional.of(ItemDanmaku.Pattern.SPHERE);
        } else if (filled(1, 3, 5, 7) && amount >= 3) {
            return Optional.of(ItemDanmaku.Pattern.RING);
        }
        return Optional.empty();
    }

    /** If exactly these grid slots have cores. */
    private boolean filled(int... slots) {
        boolean[] wanted = new boolean[9];
        for (int slot : slots) {
            wanted[slot] = true;
        }
        for (int i = 0; i < 9; i++) {
            if (grid.getItem(i).isEmpty() == wanted[i]) {
                return false;
            }
        }
        return true;
    }

    public int score() {
        return TouhouHelper.getDanmakuCoreData(player).map(DanmakuCoreData::getScore).orElse(0);
    }

    @Override
    public void slotsChanged(Container container) {
        ItemStack output = crafting().map(crafting -> crafting.createOutput(score())).orElse(ItemStack.EMPTY);
        result.setItem(0, output);
        super.slotsChanged(container);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> {
            clearContainer(player, ingredients);
            clearContainer(player, grid);
        });
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, JTGBlocks.DANMAKU_CRAFTING_TABLE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == RESULT) {
            if (!moveItemStackTo(stack, INVENTORY, END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        } else if (index >= INVENTORY) {
            // A danmaku goes to its slot, anything else between the inventory and the hotbar
            Slot danmakuSlot = slots.get(DANMAKU);
            if (stack.is(KekkaiItems.DANMAKU.get()) && !danmakuSlot.hasItem()) {
                danmakuSlot.set(stack.split(1));
            } else if (index < HOTBAR ? !moveItemStackTo(stack, HOTBAR, END, false)
                    : !moveItemStackTo(stack, INVENTORY, HOTBAR, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, INVENTORY, END, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    private static class InputSlot extends Slot {
        private final Predicate<ItemStack> valid;
        private final boolean single;

        InputSlot(Container container, int index, int x, int y, Predicate<ItemStack> valid, boolean single) {
            super(container, index, x, y);
            this.valid = valid;
            this.single = single;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !stack.isEmpty() && valid.test(stack);
        }

        @Override
        public int getMaxStackSize() {
            return single ? 1 : super.getMaxStackSize();
        }
    }

    private class ResultSlot extends Slot {

        ResultSlot(int x, int y) {
            super(result, 0, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        /** Pays the score, uses the material if it was a recipe, and the danmaku and every core. */
        @Override
        public void onTake(Player player, ItemStack stack) {
            crafting().ifPresent(crafting -> {
                int cost = crafting.requiredScore();
                if (score() >= cost && !player.level().isClientSide) {
                    TouhouHelper.changeAndSyncPlayerData(data -> data.addScore(-cost), player);
                }
                if (crafting.recipe() != null) {
                    ingredients.setItem(3, ItemStack.EMPTY);
                }
            });
            grid.clearContent();
            for (int i = 0; i < 3; i++) {
                ingredients.setItem(i, ItemStack.EMPTY);
            }
            super.onTake(player, stack);
        }
    }
}
