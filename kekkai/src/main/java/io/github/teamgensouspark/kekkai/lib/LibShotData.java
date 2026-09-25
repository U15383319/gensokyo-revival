// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.lib;

import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.danmaku.form.KekkaiForms;
import net.minecraftforge.registries.RegistryObject;

import java.awt.Color;

import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_VANILLA_RED;

/**
 * Preset shots from DanmakuCore.
 *
 * <p>These read the form registry when this class is first loaded, so don't touch this class before registries are
 * done (for example from a mod constructor or a static initializer that runs during loading).
 */
public final class LibShotData {
    public static final ShotData SHOT_TINY = shot(KekkaiForms.SPHERE, COLOR_VANILLA_RED, 0.5F, 0.1F);
    public static final ShotData SHOT_SMALL = shot(KekkaiForms.SPHERE, COLOR_VANILLA_RED, 1F, 0.2F);
    public static final ShotData SHOT_MEDIUM = shot(KekkaiForms.SPHERE, COLOR_VANILLA_RED, 1.5F, 0.3F);
    public static final ShotData SHOT_SPHERE_DARK =
            shot(KekkaiForms.SPHERE, COLOR_VANILLA_RED, 1.8F, 0.3F).setCoreColor(0x000000);
    public static final ShotData SHOT_CIRCLE = shot(KekkaiForms.CIRCLE, COLOR_VANILLA_RED, 1.5F, 0.3F);
    public static final ShotData SHOT_SCALE = shot(KekkaiForms.SCALE, COLOR_VANILLA_RED, 1.7F, 0.2F);
    public static final ShotData SHOT_SMALLSTAR = shot(KekkaiForms.STAR, COLOR_VANILLA_RED, 1F, 0.2F);
    public static final ShotData SHOT_STAR = shot(KekkaiForms.STAR, COLOR_VANILLA_RED, 2F, 0.4F);
    public static final ShotData SHOT_RICE =
            shot(KekkaiForms.SPHERE_POINTED, COLOR_VANILLA_RED, 1F, 0.05F, 0.05F, 0.45F);
    public static final ShotData SHOT_CRYSTAL1 = shot(KekkaiForms.CRYSTAL_1, COLOR_VANILLA_RED, 1F, 0.2F);
    public static final ShotData SHOT_CRYSTAL2 = shot(KekkaiForms.CRYSTAL_2, COLOR_VANILLA_RED, 1F, 0.2F);
    public static final ShotData SHOT_KUNAI = shot(KekkaiForms.KUNAI, COLOR_VANILLA_RED, 2F, 0.2F);
    public static final ShotData SHOT_OVAL = shot(KekkaiForms.SPHERE, COLOR_VANILLA_RED, 3F, 0.5F, 0.5F, 1F);
    public static final ShotData SHOT_POINTED_LASER =
            shot(KekkaiForms.SPHERE_POINTED, COLOR_VANILLA_RED, 3F, 0.2F, 0.2F, 1.25F);
    public static final ShotData SHOT_POINTED_LASER_SHORT =
            shot(KekkaiForms.SPHERE_POINTED, COLOR_VANILLA_RED, 1F, 0.2F, 0.2F, 1F);
    public static final ShotData SHOT_POINTED_LASER_LONG =
            shot(KekkaiForms.SPHERE_POINTED, COLOR_VANILLA_RED, 2F, 0.2F, 0.2F, 1.5F);
    public static final ShotData SHOT_FIRE = shot(KekkaiForms.FIRE, COLOR_VANILLA_RED, 1.7F, 0.3F);
    public static final ShotData SHOT_LASER =
            shot(KekkaiForms.LASER, COLOR_VANILLA_RED, 1.5F, 0.5F, 0.5F, 15F).setDelay(30).setEnd(60);
    public static final ShotData SHOT_HEART = shot(KekkaiForms.HEART, COLOR_VANILLA_RED, 1.5F, 0.4F);
    public static final ShotData SHOT_NOTE1 = shot(KekkaiForms.NOTE1, COLOR_VANILLA_RED, 1.3F, 0.4F);
    public static final ShotData SHOT_BUBBLE =
            shot(KekkaiForms.BUBBLE, 0xFFFFFF, 1.3F, 1F).setCoreColor(COLOR_VANILLA_RED);
    public static final ShotData SHOT_TALISMAN = shot(KekkaiForms.TALISMAN, COLOR_VANILLA_RED, 2F, 0.2F);
    public static final ShotData SHOT_HEART_CARD = shot(KekkaiForms.HEART_CARD, COLOR_VANILLA_RED, 2F, 0.2F);
    public static final ShotData SHOT_RHOMB_CARD = shot(KekkaiForms.RHOMB_CARD, COLOR_VANILLA_RED, 2F, 0.2F);

    private LibShotData() {
    }

    private static ShotData shot(RegistryObject<Form> form, int color, float damage, float size) {
        return ShotData.defaultShot().setForm(form.get()).setEdgeColor(color).setDamage(damage).setSize(size);
    }

    private static ShotData shot(RegistryObject<Form> form, int color, float damage, float sizeX, float sizeY,
                                 float sizeZ) {
        return ShotData.defaultShot().setForm(form.get()).setEdgeColor(color).setDamage(damage)
                .setSize(sizeX, sizeY, sizeZ);
    }

    /** A tiny sphere with a pale core of the same hue. */
    public static ShotData pellet(int color) {
        float[] hsb = Color.RGBtoHSB((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, null);
        int coreColor = Color.HSBtoRGB(hsb[0], 0.15F, 1F) & 0xFFFFFF;
        return ShotData.defaultShot()
                .setForm(KekkaiForms.SPHERE.get())
                .setEdgeColor(color)
                .setCoreColor(coreColor)
                .setDamage(0.5F)
                .setSize(0.05F);
    }
}
