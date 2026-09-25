// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.lib;

import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Common danmaku colors, as RGB ints.
 */
@SuppressWarnings("unused")
public final class LibColor {
    public static final int COLOR_VANILLA_WHITE = dye(DyeColor.WHITE);
    public static final int COLOR_VANILLA_ORANGE = dye(DyeColor.ORANGE);
    public static final int COLOR_VANILLA_MAGENTA = dye(DyeColor.MAGENTA);
    public static final int COLOR_VANILLA_LIGHT_BLUE = dye(DyeColor.LIGHT_BLUE);
    public static final int COLOR_VANILLA_YELLOW = dye(DyeColor.YELLOW);
    public static final int COLOR_VANILLA_LIME = dye(DyeColor.LIME);
    public static final int COLOR_VANILLA_PINK = dye(DyeColor.PINK);
    public static final int COLOR_VANILLA_GRAY = dye(DyeColor.GRAY);
    public static final int COLOR_VANILLA_SILVER = dye(DyeColor.LIGHT_GRAY);
    public static final int COLOR_VANILLA_CYAN = dye(DyeColor.CYAN);
    public static final int COLOR_VANILLA_PURPLE = dye(DyeColor.PURPLE);
    public static final int COLOR_VANILLA_BLUE = dye(DyeColor.BLUE);
    public static final int COLOR_VANILLA_BROWN = dye(DyeColor.BROWN);
    public static final int COLOR_VANILLA_GREEN = dye(DyeColor.GREEN);
    public static final int COLOR_VANILLA_RED = dye(DyeColor.RED);
    public static final int COLOR_VANILLA_BLACK = dye(DyeColor.BLACK);

    public static final int COLOR_SATURATED_RED = 0xFF0000;
    public static final int COLOR_SATURATED_BLUE = 0x0000FF;
    public static final int COLOR_SATURATED_GREEN = 0x00FF00;
    public static final int COLOR_SATURATED_YELLOW = 0xFFFF00;
    public static final int COLOR_SATURATED_MAGENTA = 0xFF00FF;
    public static final int COLOR_SATURATED_CYAN = 0x00FFFF;
    public static final int COLOR_SATURATED_ORANGE = 0xFF8C00;
    public static final int COLOR_WHITE = COLOR_VANILLA_WHITE;

    private static final int[] SATURATED_COLORS = {
            COLOR_SATURATED_BLUE, COLOR_SATURATED_CYAN, COLOR_SATURATED_GREEN, COLOR_SATURATED_MAGENTA,
            COLOR_SATURATED_ORANGE, COLOR_SATURATED_RED, COLOR_WHITE, COLOR_SATURATED_YELLOW
    };

    private static final int[] VANILLA_COLORS = Arrays.stream(DyeColor.values()).mapToInt(LibColor::dye).toArray();

    private static final List<Integer> REGISTERED_COLORS = new ArrayList<>();

    private LibColor() {
    }

    private static int dye(DyeColor color) {
        float[] rgb = color.getTextureDiffuseColors();
        return (Mth.floor(rgb[0] * 255F) << 16) | (Mth.floor(rgb[1] * 255F) << 8) | Mth.floor(rgb[2] * 255F);
    }

    public static int[] saturatedColors() {
        return SATURATED_COLORS.clone();
    }

    public static int[] vanillaColors() {
        return VANILLA_COLORS.clone();
    }

    public static int randomSaturatedColor() {
        return SATURATED_COLORS[ThreadLocalRandom.current().nextInt(SATURATED_COLORS.length)];
    }

    public static int randomVanillaColor() {
        return VANILLA_COLORS[ThreadLocalRandom.current().nextInt(VANILLA_COLORS.length)];
    }

    /** Registers a color so that it can be given a custom name in tooltips. */
    public static synchronized void registerColor(int color) {
        REGISTERED_COLORS.add(color);
    }

    public static synchronized boolean isNormalColor(int color) {
        return REGISTERED_COLORS.contains(color);
    }

    public static synchronized List<Integer> getRegisteredColors() {
        return List.copyOf(REGISTERED_COLORS);
    }
}
