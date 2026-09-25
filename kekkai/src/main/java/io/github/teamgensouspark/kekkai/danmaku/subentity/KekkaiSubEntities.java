// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The sub entities that come with kekkai.
 */
public final class KekkaiSubEntities {
    private static final DeferredRegister<SubEntityType> TYPES = KekkaiRegistries.SUB_ENTITY_TYPES_INTERNAL;

    public static final RegistryObject<SubEntityType> DEFAULT =
            TYPES.register("default", () -> new SubEntityType(DefaultSubEntity::new));
    public static final RegistryObject<SubEntityType> FIRE =
            TYPES.register("fire", () -> new SubEntityType(() -> new BuiltinSubEntities.Fire(2F)));
    public static final RegistryObject<SubEntityType> EXPLOSION =
            TYPES.register("explosion", () -> new SubEntityType(() -> new BuiltinSubEntities.Explosion(3F)));
    public static final RegistryObject<SubEntityType> TELEPORT =
            TYPES.register("teleport", () -> new SubEntityType(BuiltinSubEntities.Teleport::new));
    public static final RegistryObject<SubEntityType> DANMAKU_EXPLOSION =
            TYPES.register("danmaku_explosion", () -> new SubEntityType(BuiltinSubEntities.DanmakuExplosion::new));
    public static final RegistryObject<SubEntityType> RAINBOW =
            TYPES.register("rainbow", () -> new SubEntityType(BuiltinSubEntities.Rainbow::new));
    public static final RegistryObject<SubEntityType> SHIFTING_RAINBOW =
            TYPES.register("shifting_rainbow", () -> new SubEntityType(BuiltinSubEntities.ShiftingRainbow::new));
    /** Turns towards the user's target. Not in DanmakuCore; replaces kekkai 1.x's {@code TrackingTargetSubEntity}. */
    public static final RegistryObject<SubEntityType> HOMING =
            TYPES.register("homing", () -> new SubEntityType(BuiltinSubEntities.Homing::new));

    private KekkaiSubEntities() {
    }

    public static void init() {
    }
}
