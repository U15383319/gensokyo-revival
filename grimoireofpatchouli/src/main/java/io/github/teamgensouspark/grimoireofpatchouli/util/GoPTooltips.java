// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.util;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.List;

/**
 * Tooltips read from the language file. {@code <key>} is always shown, {@code <key>.more} replaces it while shift is
 * held. Lines are separated with {@code /n} in the language file.
 */
public final class GoPTooltips {
    private GoPTooltips() {
    }

    public static void append(String descriptionId, List<Component> tooltip) {
        String key = descriptionId + ".tooltip";
        String moreKey = key + ".more";
        Language language = Language.getInstance();
        boolean hasMore = language.has(moreKey);
        if (hasMore && isShiftDown()) {
            addLines(language.getOrDefault(moreKey), tooltip);
            return;
        }
        if (language.has(key)) {
            addLines(language.getOrDefault(key), tooltip);
        }
        if (hasMore) {
            addLines(language.getOrDefault("gop.tooltip.showmore"), tooltip);
        }
    }

    /** Adds the "User: <character>" line. */
    public static void appendUser(TouhouCharacter character, List<Component> tooltip) {
        tooltip.add(Component.translatable("gop.tooltip.user", character.getDisplayName())
                .withStyle(ChatFormatting.GRAY));
    }

    private static void addLines(String text, List<Component> tooltip) {
        for (String line : text.split("/n")) {
            tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
    }

    private static boolean isShiftDown() {
        return FMLEnvironment.dist == Dist.CLIENT && Screen.hasShiftDown();
    }
}
