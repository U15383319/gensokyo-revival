// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.hud;

import io.github.teamgensouspark.kekkai.network.ClientboundSpellcardInfoPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Shows the names of nearby spellcards, sliding in from the bottom right of the screen.
 */
public final class SpellcardHud implements IGuiOverlay {
    public static final SpellcardHud INSTANCE = new SpellcardHud();
    private static final int RED = 0xFFFF0000;

    private final Map<UUID, Info> spellcards = new LinkedHashMap<>();

    private SpellcardHud() {
    }

    private static final class Info {
        Component name;
        boolean mirror;
        float posX;
        float posY;
        float prevPosX;
        float prevPosY;

        Info(Component name, boolean mirror, float posX, float posY) {
            this.name = name;
            this.mirror = mirror;
            this.posX = this.prevPosX = posX;
            this.posY = this.prevPosY = posY;
        }
    }

    public void handle(ClientboundSpellcardInfoPacket packet) {
        switch (packet.action()) {
            case ADD -> spellcards.put(packet.uuid(),
                    new Info(packet.name(), packet.mirror(), packet.posX(), packet.posY()));
            case REMOVE -> spellcards.remove(packet.uuid());
            case NAME -> {
                Info info = spellcards.get(packet.uuid());
                if (info != null) {
                    info.name = packet.name();
                }
            }
            case MIRROR -> {
                Info info = spellcards.get(packet.uuid());
                if (info != null) {
                    info.mirror = packet.mirror();
                }
            }
            case POS -> {
                Info info = spellcards.get(packet.uuid());
                if (info != null) {
                    info.prevPosX = packet.absolute() ? packet.posX() : info.posX;
                    info.prevPosY = packet.absolute() ? packet.posY() : info.posY;
                    info.posX = packet.posX();
                    info.posY = packet.posY();
                }
            }
        }
    }

    public void clear() {
        spellcards.clear();
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        if (spellcards.isEmpty() || Minecraft.getInstance().options.hideGui) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        int fontHeight = font.lineHeight;
        int i = 0;
        for (Info info : spellcards.values()) {
            int x = (int) (Mth.lerp(partialTick, info.prevPosX, info.posX) * width);
            int y = (int) (Mth.lerp(partialTick, info.prevPosY, info.posY) * height) + i * 16;
            int textWidth = font.width(info.name);
            if (info.mirror) {
                // Keep a small margin from the right edge
                x -= 4;
                graphics.drawString(font, info.name, x - textWidth, y, 0xFFFFFF, true);
                graphics.fill(x - textWidth, y + fontHeight, x - 2, y + fontHeight + 1, RED);
                graphics.fill(x - textWidth + 40, y + fontHeight + 2, x - 2, y + fontHeight + 3, RED);
            } else {
                graphics.drawString(font, info.name, x, y, 0xFFFFFF, true);
                graphics.fill(x, y + fontHeight, x + textWidth - 2, y + fontHeight + 1, RED);
                graphics.fill(x, y + fontHeight + 2, x + textWidth - 42, y + fontHeight + 3, RED);
            }
            i++;
        }
    }
}
