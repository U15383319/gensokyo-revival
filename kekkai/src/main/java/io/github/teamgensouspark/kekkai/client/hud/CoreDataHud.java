// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.hud;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.touhou.DanmakuCoreData;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.Locale;

/**
 * Shows the player's power, score, lives and bombs in the bottom left corner.
 */
public final class CoreDataHud implements IGuiOverlay {
    public static final CoreDataHud INSTANCE = new CoreDataHud();

    private static final ResourceLocation LIFE_FULL = Kekkai.id("textures/gui/hud/life_full.png");
    private static final ResourceLocation LIFE_EMPTY = Kekkai.id("textures/gui/hud/life_empty.png");
    private static final ResourceLocation BOMB_FULL = Kekkai.id("textures/gui/hud/bomb_full.png");
    private static final ResourceLocation BOMB_EMPTY = Kekkai.id("textures/gui/hud/bomb_empty.png");
    private static final int STAR_SIZE = 9;
    private static final int MAX_STARS = 9;

    private CoreDataHud() {
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (!KekkaiConfig.CLIENT.showHud.get() || mc.options.hideGui || mc.player == null) {
            return;
        }
        DanmakuCoreData data = TouhouHelper.getDanmakuCoreData(mc.player).orElse(null);
        if (data == null) {
            return;
        }
        Font font = mc.font;
        int x = KekkaiConfig.CLIENT.hudX.get();
        int y = height - KekkaiConfig.CLIENT.hudY.get();

        drawStars(graphics, font, LIFE_FULL, LIFE_EMPTY, data.getLives(), x, y - 13);
        drawStars(graphics, font, BOMB_FULL, BOMB_EMPTY, data.getBombs(), x, y);

        String power = String.format(Locale.ROOT, "%.2f / %.2f", data.getPower(), data.getPowerBound());
        graphics.drawString(font, Component.translatable("kekkai.hud.power", power), x, y - 35, 0xFFFFFF, true);
        graphics.drawString(font, Component.translatable("kekkai.hud.score", data.getScore()), x, y - 25, 0xFFFFFF,
                true);
    }

    private static void drawStars(GuiGraphics graphics, Font font, ResourceLocation full, ResourceLocation empty,
                                  int amount, int x, int y) {
        if (amount > MAX_STARS) {
            graphics.blit(full, x, y, 0, 0, STAR_SIZE, STAR_SIZE, STAR_SIZE, STAR_SIZE);
            graphics.drawString(font, amount + "x", x + 12, y, 0xFFFFFF, true);
            return;
        }
        for (int i = 0; i < MAX_STARS; i++) {
            graphics.blit(i < amount ? full : empty, x + i * 11, y, 0, 0, STAR_SIZE, STAR_SIZE, STAR_SIZE, STAR_SIZE);
        }
    }
}
