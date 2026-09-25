// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * The danmaku variants that come with kekkai, the same as DanmakuCore's.
 */
public final class KekkaiDanmakuVariants {
    public static final RegistryObject<DanmakuVariant> DEFAULT = variant("default", () -> LibShotData.SHOT_MEDIUM, 0.3);
    public static final RegistryObject<DanmakuVariant> CIRCLE = variant("circle", () -> LibShotData.SHOT_CIRCLE, 0.3);
    public static final RegistryObject<DanmakuVariant> CRYSTAL1 =
            variant("crystal1", () -> LibShotData.SHOT_CRYSTAL1, 0.4);
    public static final RegistryObject<DanmakuVariant> CRYSTAL2 =
            variant("crystal2", () -> LibShotData.SHOT_CRYSTAL2, 0.4);
    public static final RegistryObject<DanmakuVariant> OVAL = variant("oval", () -> LibShotData.SHOT_OVAL, 0.2);
    public static final RegistryObject<DanmakuVariant> SPHERE_DARK =
            variant("sphere_dark", () -> LibShotData.SHOT_SPHERE_DARK, 0.3);
    public static final RegistryObject<DanmakuVariant> PELLET =
            variant("pellet", () -> LibShotData.pellet(LibColor.COLOR_VANILLA_RED), 0.4);
    public static final RegistryObject<DanmakuVariant> STAR_SMALL =
            variant("star_small", () -> LibShotData.SHOT_SMALLSTAR, 0.3);
    public static final RegistryObject<DanmakuVariant> STAR = variant("star", () -> LibShotData.SHOT_STAR, 0.2);
    public static final RegistryObject<DanmakuVariant> TINY = variant("tiny", () -> LibShotData.SHOT_TINY, 0.4);
    public static final RegistryObject<DanmakuVariant> SMALL = variant("small", () -> LibShotData.SHOT_SMALL, 0.4);
    public static final RegistryObject<DanmakuVariant> KUNAI = variant("kunai", () -> LibShotData.SHOT_KUNAI, 0.4);
    public static final RegistryObject<DanmakuVariant> SCALE = variant("scale", () -> LibShotData.SHOT_SCALE, 0.4);
    public static final RegistryObject<DanmakuVariant> RICE = variant("rice", () -> LibShotData.SHOT_RICE, 0.4);
    public static final RegistryObject<DanmakuVariant> POINTED_LASER =
            variant("pointed_laser", () -> LibShotData.SHOT_POINTED_LASER, 0.35);
    public static final RegistryObject<DanmakuVariant> POINTED_LASER_SHORT =
            variant("pointed_laser_short", () -> LibShotData.SHOT_POINTED_LASER_SHORT, 0.4);
    public static final RegistryObject<DanmakuVariant> POINTED_LASER_LONG =
            variant("pointed_laser_long", () -> LibShotData.SHOT_POINTED_LASER_LONG, 0.3);
    public static final RegistryObject<DanmakuVariant> FIRE = variant("fire", () -> LibShotData.SHOT_FIRE, 0.4);
    public static final RegistryObject<DanmakuVariant> LASER = variant("laser", () -> LibShotData.SHOT_LASER, 0);
    public static final RegistryObject<DanmakuVariant> HEART = variant("heart", () -> LibShotData.SHOT_HEART, 0.4);
    public static final RegistryObject<DanmakuVariant> NOTE1 = variant("note1", () -> LibShotData.SHOT_NOTE1, 0.4);
    public static final RegistryObject<DanmakuVariant> BUBBLE = variant("bubble", () -> LibShotData.SHOT_BUBBLE, 0.4);
    public static final RegistryObject<DanmakuVariant> TALISMAN =
            variant("talisman", () -> LibShotData.SHOT_TALISMAN, 0.4);
    public static final RegistryObject<DanmakuVariant> HEART_CARD =
            variant("heart_card", () -> LibShotData.SHOT_HEART_CARD, 0.4);
    public static final RegistryObject<DanmakuVariant> RHOMB_CARD =
            variant("rhomb_card", () -> LibShotData.SHOT_RHOMB_CARD, 0.4);

    private KekkaiDanmakuVariants() {
    }

    private static RegistryObject<DanmakuVariant> variant(String name, Supplier<ShotData> shot, double speed) {
        return KekkaiRegistries.DANMAKU_VARIANTS_INTERNAL.register(name, () -> DanmakuVariant.withSpeed(shot, speed));
    }

    public static void init() {
    }
}
