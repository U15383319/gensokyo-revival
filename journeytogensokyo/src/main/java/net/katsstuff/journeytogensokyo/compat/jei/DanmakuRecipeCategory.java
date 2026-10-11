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

import io.github.teamgensouspark.kekkai.math.Vector3;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.katsstuff.journeytogensokyo.crafting.DanmakuRecipe;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A material of the danmaku crafting table: what it changes, and the score it costs. */
public class DanmakuRecipeCategory implements IRecipeCategory<DanmakuRecipe> {
    private static final int WIDTH = 160;
    private static final int HEIGHT = 122;
    private static final String DANMAKU = "item.kekkai.danmaku.";
    private static final String CRAFTING = "journeytogensokyo.crafting.danmaku.";

    private final IGuiHelper guiHelper;
    private final IDrawable background;
    private final IDrawable icon;

    public DanmakuRecipeCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(JTGItems.DANMAKU_CRAFTING_TABLE.get()));
    }

    @Override
    public RecipeType<DanmakuRecipe> getRecipeType() {
        return JTGJeiPlugin.DANMAKU;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("journeytogensokyo.jei.danmaku.title");
    }

    @SuppressWarnings("removal")
    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DanmakuRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addIngredients(recipe.ingredient())
                .setBackground(guiHelper.getSlotDrawable(), -1, -1);
    }

    @Override
    public void draw(DanmakuRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX,
                     double mouseY) {
        Font font = Minecraft.getInstance().font;
        int y = 22;
        for (Component line : changes(recipe)) {
            graphics.drawString(font, line, 0, y, 0x404040, false);
            y += 10;
        }
        graphics.drawString(font, Component.translatable(CRAFTING + "scoreCost").append(" : " + recipe.scoreCost()),
                22, 6, 0x404040, false);
    }

    /** Only what the material changes. */
    private static List<Component> changes(DanmakuRecipe recipe) {
        List<Component> lines = new ArrayList<>();
        if (recipe.form() != null) {
            lines.add(Component.translatable(DANMAKU + "form", recipe.form().getName()));
        }
        if (recipe.mainColor() != null) {
            lines.add(Component.translatable(DANMAKU + "edge_color", hex(recipe.mainColor())));
        }
        if (recipe.secondaryColor() != null) {
            lines.add(Component.translatable(DANMAKU + "core_color", hex(recipe.secondaryColor())));
        }
        if (recipe.damage() != 0) {
            lines.add(Component.translatable(DANMAKU + "damage", signed(recipe.damage())));
        }
        if (!recipe.size().equals(Vector3.ZERO)) {
            lines.add(Component.translatable(DANMAKU + "size", vector(recipe.size())));
        }
        if (recipe.speed() != 0) {
            lines.add(Component.translatable(DANMAKU + "speed", signed(recipe.speed())));
        }
        if (!recipe.gravity().equals(Vector3.ZERO)) {
            lines.add(Component.translatable(DANMAKU + "gravity", vector(recipe.gravity())));
        }
        if (recipe.delay() != 0) {
            lines.add(Component.translatable(CRAFTING + "delay").append(" : " + signed(recipe.delay())));
        }
        if (recipe.end() != 0) {
            lines.add(Component.translatable(CRAFTING + "end").append(" : " + signed(recipe.end())));
        }
        if (recipe.subEntity() != null) {
            lines.add(Component.translatable(DANMAKU + "sub_entity", recipe.subEntity().getName()));
        }
        return lines;
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private static String signed(double value) {
        String plain = BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        return value > 0 ? "+" + plain : plain;
    }

    private static String vector(Vector3 vector) {
        return "(" + signed(vector.x()) + ", " + signed(vector.y()) + ", " + signed(vector.z()) + ")";
    }
}
