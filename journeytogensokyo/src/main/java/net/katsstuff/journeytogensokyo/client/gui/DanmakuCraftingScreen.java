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
package net.katsstuff.journeytogensokyo.client.gui;

import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.crafting.DanmakuCrafting;
import net.katsstuff.journeytogensokyo.crafting.DanmakuCraftingMenu;
import net.katsstuff.journeytogensokyo.crafting.DanmakuRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The danmaku crafting table. The dark panel lists what the danmaku is and what the material adds, then the score it
 * costs, green if the player has it and red if not.
 */
public class DanmakuCraftingScreen extends AbstractContainerScreen<DanmakuCraftingMenu> {
    private static final ResourceLocation TEXTURE =
            JourneyToGensokyo.id("textures/gui/danmaku_crafting_table.png");
    private static final String DANMAKU = "item.kekkai.danmaku.";
    private static final String CRAFTING = "journeytogensokyo.crafting.danmaku.";
    private static final int LABEL = 0x404040;
    private static final int WHITE = 0xFFFFFF;

    public DanmakuCraftingScreen(DanmakuCraftingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 256;
        inventoryLabelX = 88;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, Component.translatable(CRAFTING + "copy"), 18, 150, LABEL, false);
        graphics.drawString(font, Component.translatable(CRAFTING + "amount"), 54, 150, LABEL, false);
        graphics.drawString(font, Component.translatable(CRAFTING + "pattern"), 20, 184, LABEL, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL, false);
        menu.crafting().ifPresent(crafting -> {
            List<Component> lines = lines(crafting);
            int y = 10;
            for (Component line : lines) {
                graphics.drawString(font, line, 14, y, WHITE, false);
                y += 10;
            }
            int cost = crafting.requiredScore();
            graphics.drawString(font, Component.translatable(CRAFTING + "scoreCost").append(" : " + cost), 14, y,
                    menu.score() >= cost ? 0x00FF00 : 0xFF0000, false);
        });
    }

    private static List<Component> lines(DanmakuCrafting crafting) {
        ShotData current = crafting.shotCurrent();
        DanmakuRecipe recipe = crafting.recipe();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(DANMAKU + "form",
                (recipe != null && recipe.form() != null ? recipe.form() : current.form()).getName()));
        lines.add(Component.translatable(DANMAKU + "edge_color", hex(recipe != null && recipe.mainColor() != null
                ? recipe.mainColor() : current.mainColor())));
        lines.add(Component.translatable(DANMAKU + "core_color", hex(recipe != null
                && recipe.secondaryColor() != null ? recipe.secondaryColor() : current.secondaryColor())));
        lines.add(Component.translatable(DANMAKU + "damage",
                plus(current.damage(), recipe == null ? 0 : recipe.damage())));
        lines.add(Component.translatable(DANMAKU + "size", plus(new Vector3(current.sizeX(), current.sizeY(),
                current.sizeZ()), recipe == null ? Vector3.ZERO : recipe.size())));
        lines.add(Component.translatable(DANMAKU + "speed",
                plus(crafting.speedCurrent(), recipe == null ? 0 : recipe.speed())));
        lines.add(Component.translatable(DANMAKU + "gravity",
                plus(crafting.gravityCurrent(), recipe == null ? Vector3.ZERO : recipe.gravity())));
        lines.add(Component.translatable(DANMAKU + "amount",
                plus(crafting.amountCurrent(), crafting.amountCombined() - crafting.amountCurrent())));
        lines.add(Component.translatable(DANMAKU + "pattern",
                Component.translatable(crafting.pattern().orElse(crafting.patternCurrent()).getDescriptionId())));
        lines.add(Component.translatable(CRAFTING + "delay")
                .append(" : " + plus(current.delay(), recipe == null ? 0 : recipe.delay())));
        lines.add(Component.translatable(CRAFTING + "end")
                .append(" : " + plus(current.end(), recipe == null ? 0 : recipe.end())));
        lines.add(Component.translatable(DANMAKU + "sub_entity",
                (recipe != null && recipe.subEntity() != null ? recipe.subEntity() : current.subEntity()).getName()));
        return lines;
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private static String format(double value) {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros()
                .toPlainString();
    }

    /** {@code current}, and {@code + added} when something is added. */
    private static String plus(double current, double added) {
        return added == 0 ? format(current) : format(current) + " + " + format(added);
    }

    private static String plus(Vector3 current, Vector3 added) {
        String values = "(" + format(current.x()) + ", " + format(current.y()) + ", " + format(current.z()) + ")";
        return added.equals(Vector3.ZERO) ? values
                : values + " + (" + format(added.x()) + ", " + format(added.y()) + ", " + format(added.z()) + ")";
    }
}
